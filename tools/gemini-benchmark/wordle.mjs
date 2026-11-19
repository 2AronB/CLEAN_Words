import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { decode } from '../wordish-review/table.mjs';

const dir = 'artifacts/gemini-wordle';
const openers = ['CRANE', 'SLATE', 'TRACE'];
const perfect = 242; // Five green tiles encoded as base-three digits.

function feedback(answer, guess) {
  let code = 0;
  let used = 0;
  const place = [1, 3, 9, 27, 81];
  for (let i = 0; i < 5; i++) {
    if (answer[i] === guess[i]) {
      used |= 1 << i;
      code += 2 * place[i];
    }
  }
  for (let i = 0; i < 5; i++) {
    if (answer[i] === guess[i]) continue;
    for (let j = 0; j < 5; j++) {
      if ((used & (1 << j)) === 0 && answer[j] === guess[i]) {
        used |= 1 << j;
        code += place[i];
        break;
      }
    }
  }
  return code;
}

function partition(words, guess) {
  const buckets = new Map();
  for (const word of words) {
    const code = feedback(word, guess);
    if (!buckets.has(code)) buckets.set(code, []);
    buckets.get(code).push(word);
  }
  return buckets;
}

function simulate(words, opener) {
  const attempts = new Map();
  function play(candidates, guess, turn) {
    for (const [code, remaining] of partition(candidates, guess)) {
      if (code === perfect || turn === 6) {
        for (const word of remaining) attempts.set(word, code === perfect ? turn : 7);
        continue;
      }
      let best = remaining[0];
      let smallest = Infinity;
      for (const next of remaining) {
        // Minimize expected survivors under a uniform prior. Sorted candidates
        // make the first minimum the alphabetical tie break.
        let cost = 0;
        for (const bucket of partition(remaining, next).values()) cost += bucket.length ** 2;
        if (cost < smallest) {
          best = next;
          smallest = cost;
        }
      }
      play(remaining, best, turn + 1);
    }
  }
  play(words, opener, 1);
  return attempts;
}

function prepare() {
  assert.equal(feedback('APPLE', 'ALLEY'), 2 + 3 + 27); // Green A, one yellow L, yellow E.
  assert.equal(feedback('APPLE', 'APPLE'), perfect);
  assert.equal(feedback('APPLE', 'SIGHT'), 0);
  const source = readFileSync('content-staging/wordish-review/review-applied.tsv', 'utf8');
  const records = decode(source).filter(row => row.effective_status === 'Include').map(row => ({
    word: row.word,
    zipf: Number(row.zipf),
    neighbors: Number(row.similar_count),
    heuristic: Number(row.total_score)
  })).sort((a, b) => a.word < b.word ? -1 : a.word > b.word ? 1 : 0);
  const words = records.map(row => row.word);
  assert.equal(new Set(words).size, 2406);
  assert.ok(records.every(row => /^[A-Z]{5}$/.test(row.word) && row.zipf > 0 &&
    row.heuristic > 0 && Number.isInteger(row.neighbors) && row.neighbors >= 0));
  const accepted = new Set(readFileSync('app/src/main/assets/dictionaries/enable1.txt', 'utf8')
    .toUpperCase().split(/\r?\n/));
  assert.ok([...words, ...openers].every(word => accepted.has(word)));
  const runs = openers.map(opener => simulate(words, opener));
  assert.ok(runs.every(run => run.size === words.length));

  const hash = value => createHash('sha256').update(value).digest('hex');
  const candidates = records.filter(row => row.zipf >= 3 && !openers.includes(row.word)).map(row => ({
    ...row,
    draw: hash('gemini-wordle-v1:' + row.word),
    attempts: runs.map(run => run.get(row.word))
  })).sort((a, b) => a.draw < b.draw ? -1 : 1);
  const sum = row => row.attempts.reduce((total, value) => total + value, 0);
  const pairs = [];
  for (let i = 0; i < candidates.length - 1 && pairs.length < 24; i += 2) {
    const [a, b] = candidates.slice(i, i + 2);
    if (Math.abs(sum(a) - sum(b)) < 2) continue;
    pairs.push({ id: String(pairs.length + 1).padStart(2, '0'), a, b, harder: sum(a) > sum(b) ? 'A' : 'B' });
  }
  assert.equal(pairs.length, 24);
  const task = readFileSync(new URL('./wordle-instructions.txt', import.meta.url), 'utf8').trimEnd();
  const describe = row => `${row.word}, ${row.neighbors}`;
  const prompt = task + '\n\n' + pairs.map(({ id, a, b }) =>
    `${id}\t${describe(a)}\t${describe(b)}`).join('\n') + '\n';
  mkdirSync(dir, { recursive: true });
  writeFileSync(dir + '/prompt.txt', prompt, { flag: 'wx' });
  writeFileSync(dir + '/key.json', JSON.stringify({ sourceSha256: hash(source), openers, pairs }, null, 2) + '\n', { flag: 'wx' });
  console.log(`Prepared ${pairs.length} disjoint pairs from ${words.length} words.`);
}

function score() {
  const { pairs } = JSON.parse(readFileSync(dir + '/key.json', 'utf8'));
  const rows = readFileSync(dir + '/response.tsv', 'utf8').replace(/\r\n/g, '\n').replace(/\n$/, '').split('\n');
  const choices = rows.map(row => /^(\d{2})\t([AB])$/.exec(row));
  const clean = choices.length === pairs.length && choices.every((row, i) => row?.[1] === pairs[i].id);
  const details = pairs.map(({ id, a, b, harder }) => {
    const matches = choices.filter(row => row?.[1] === id);
    const compare = (left, right) => left > right ? 'A' : right > left ? 'B' : null;
    return {
      id, a: a.word, b: b.word, aAttempts: a.attempts, bAttempts: b.attempts,
      harder, gemini: matches.length === 1 ? matches[0][2] : null,
      heuristic: compare(a.heuristic, b.heuristic),
      neighbors: compare(a.neighbors, b.neighbors)
    };
  });
  const tally = key => ({
    correct: details.filter(pair => pair[key] === pair.harder).length,
    wrong: details.filter(pair => pair[key] && pair[key] !== pair.harder).length,
    unanswered: details.filter(pair => !pair[key]).length
  });
  console.log(JSON.stringify({
    pairs: pairs.length, clean,
    gemini: tally('gemini'), heuristic: tally('heuristic'), neighbors: tally('neighbors'),
    details
  }, null, 2));
}

if (process.argv[2] === '--prepare') prepare();
else if (process.argv[2] === '--score') score();
else throw new Error('Use --prepare or --score from the project root');
