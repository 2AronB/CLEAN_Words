import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { decode } from '../wordish-review/table.mjs';

const dir = 'artifacts/gemini-word-review';
const staging = 'content-staging/wordish-review/';
const strata = new Map([
  ['uncommon vocabulary review', 10],
  ['lexical inflection review', 5],
  ['specialist or spelling review', 4],
  ['ambiguous content', 3],
  ['spelling or regional usage', 2]
]);
const hash = value => createHash('sha256').update(value).digest('hex');
const draw = (a, b) => a.draw < b.draw ? -1 : a.draw > b.draw ? 1 : 0;

function prepare() {
  const source = readFileSync(staging + 'review-applied.tsv', 'utf8');
  const evidenceSource = readFileSync(staging + 'evidence.json', 'utf8');
  const evidence = JSON.parse(evidenceSource);
  const candidates = decode(source).filter(row => row.proposed_status === 'Undecided')
    .map(row => ({ ...row, draw: hash('triage-v1:sample:' + row.word) }));
  const sample = [];
  for (const [category, count] of strata) {
    for (const label of ['Include', 'Exclude']) {
      const matches = candidates.filter(row => row.category === category && row.owner_decision === label);
      assert.ok(matches.length >= count, `Too few labels for ${category}: ${label}`);
      matches.sort(draw);
      for (const row of matches.slice(0, count)) {
        const lexical = evidence[row.word];
        assert.ok(lexical, `Missing evidence for ${row.word}`);
        const lemma = lexical.senses.some(sense => sense.lowercaseLemma);
        const zipf = row.zipf === '' ? null : Number(row.zipf);
        assert.ok(zipf === null || Number.isFinite(zipf));
        const frequency = zipf === null ? 'UNKNOWN' : zipf < 2.5 ? 'LOW' : zipf < 3.5 ? 'MID' : 'HIGH';
        sample.push({
          word: row.word, label, category, lemma, frequency, draw: hash('triage-v1:order:' + row.word)
        });
      }
    }
  }
  sample.sort(draw);
  assert.equal(new Set(sample.map(row => row.word)).size, 48);
  assert.ok(sample.every(row => /^[A-Z]{5}$/.test(row.word)));
  const instructions = readFileSync(new URL('./word-review-instructions.txt', import.meta.url), 'utf8').trimEnd();
  const rows = sample.map(row => [row.word, row.frequency, row.lemma ? 'YES' : 'NO'].join('\t'));
  mkdirSync(dir, { recursive: true });
  writeFileSync(dir + '/prompt.txt', instructions + '\n\n' + rows.join('\n') + '\n', { flag: 'wx' });
  writeFileSync(dir + '/key.json', JSON.stringify({
    reviewSha256: hash(source), evidenceSha256: hash(evidenceSource), sample
  }, null, 2) + '\n', { flag: 'wx' });
  console.log('Prepared 48 candidates with explicit owner decisions held locally.');
}

function score() {
  const { sample } = JSON.parse(readFileSync(dir + '/key.json', 'utf8'));
  const raw = readFileSync(dir + '/response.tsv', 'utf8').replace(/\r\n/g, '\n').replace(/\n$/, '');
  const lines = raw.split('\n').map(row => {
    const match = /^([A-Z]{5})\t(KEEP|FLAG|DEFER)\t([^\t\r]+)$/.exec(row);
    if (!match) return null;
    const [, word, action, text] = match;
    const reason = text.trim();
    if (!reason || reason.split(/\s+/).length > 10) return null;
    return { word, action, reason };
  });
  const clean = lines.length === sample.length && lines.every((row, index) => row?.word === sample[index].word);
  const details = sample.map(({ word, label, category, frequency, lemma }) => {
    const rows = lines.filter(row => row?.word === word);
    const model = rows.length === 1 ? rows[0] : null;
    return {
      word, label, category, frequency, lemma, gemini: model?.action ?? 'INVALID', reason: model?.reason ?? null,
      evidenceRule: lemma && ['MID', 'HIGH'].includes(frequency) ? 'KEEP' : 'FLAG'
    };
  });
  const tally = (method, action, label) => details.filter(row => row[method] === action && row.label === label).length;
  const matrix = method => Object.fromEntries(['KEEP', 'FLAG', 'DEFER', 'INVALID'].map(action => [
    action, { included: tally(method, action, 'Include'), excluded: tally(method, action, 'Exclude') }
  ]));
  console.log(JSON.stringify({ clean, count: details.length, gemini: matrix('gemini'),
    evidenceRule: matrix('evidenceRule'), details }, null, 2));
}

if (process.argv[2] === '--prepare') prepare();
else if (process.argv[2] === '--score') score();
else throw new Error('Use --prepare or --score from the project root');
