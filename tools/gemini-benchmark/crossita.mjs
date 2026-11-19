import { readFileSync } from 'node:fs';

const prompt = readFileSync(new URL('./crossita-prompt.txt', import.meta.url), 'utf8');
const answers = [...prompt.matchAll(/^([A-Z]+) — /gm)].map(match => match[1]);
const output = 'artifacts/gemini-crossita.tsv';
const lines = text => text.replace(/^\uFEFF/, '').replace(/\r\n/g, '\n').replace(/\n$/, '').split('\n');
const normalize = text => text.normalize('NFKC').toLowerCase().replace(/[^\p{L}\p{N}]+/gu, ' ').trim();

function check(response) {
  const rows = new Map(answers.map(answer => [answer, []]));
  const issues = [];
  const seen = new Map();
  const prior = new Set(['pilot', 'moderate', 'long'].flatMap(name =>
    lines(readFileSync(new URL(`../generation/crossword/${name}.tsv`, import.meta.url), 'utf8'))
      .flatMap(line => line.split('\t').slice(1).map(normalize))));
  const submitted = lines(response);
  if (submitted.length !== answers.length) issues.push(`Expected ${answers.length} rows, got ${submitted.length}`);
  let ordered = true;
  for (const [index, line] of submitted.entries()) {
    const [answer, ...clues] = line.split('\t');
    ordered &&= answer === answers[index];
    if (!rows.has(answer)) {
      issues.push(`Unexpected answer or extra line at row ${index + 1}`);
      continue;
    }
    rows.get(answer).push(clues);
  }
  if (!ordered) issues.push('Rows do not match the requested answer order');

  const candidates = [];
  for (const [answer, matches] of rows) {
    if (matches.length !== 1 || matches[0].length !== 2) {
      issues.push(`${answer}: ${matches.length === 0 ? 'missing' : 'expected one row with two clues'}`);
      continue;
    }
    for (const [index, clue] of matches[0].entries()) {
      const id = `${answer}-${index === 0 ? 'A' : 'B'}`;
      const problems = [];
      const normalized = normalize(clue);
      const word = answer.toLowerCase();
      const variants = new Set([word, word + 's', word + 'es', word + 'ed', word + 'ing']);
      if (word.endsWith('e')) {
        variants.add(word + 'd');
        variants.add(word.slice(0, -1) + 'ing');
      }
      if (word.endsWith('y')) variants.add(word.slice(0, -1) + 'ies');
      // This catches common regular forms. Editorial review covers other derivatives.
      if (normalized.split(' ').some(token => variants.has(token))) problems.push('contains the answer or an inflection');
      if (!normalized || clue !== clue.trim() || [...clue].length > 70 || /[|\p{Cc}]/u.test(clue) || /^"[^"]*"$/.test(clue)) {
        problems.push('invalid clue text or length');
      }
      if (prior.has(normalized)) problems.push('repeats an existing or historical clue');
      const record = { id, clue, problems };
      candidates.push(record);
      if (normalized) {
        if (!seen.has(normalized)) seen.set(normalized, []);
        seen.get(normalized).push(record);
      }
    }
  }
  for (const group of seen.values()) {
    if (group.length > 1) for (const record of group) record.problems.push('duplicate within response');
  }
  const eligible = candidates.filter(record => record.problems.length === 0);
  return {
    expectedClues: answers.length * 2,
    eligibleClues: eligible.length,
    formatIssues: issues,
    mechanicalRejections: candidates.filter(record => record.problems.length),
    eligibleForEditorialReview: eligible.map(({ id, clue }) => ({ id, clue }))
  };
}

try {
  const [mode, file, ...extra] = process.argv.slice(2);
  if (mode !== '--check' || extra.length) throw new Error('Usage: node tools/gemini-benchmark/crossita.mjs --check [response.tsv]');
  console.log(JSON.stringify(check(readFileSync(file ?? output, 'utf8')), null, 2));
} catch (error) {
  console.error(error.message);
  process.exitCode = 1;
}
