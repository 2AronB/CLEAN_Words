// Build the offline Bee common-word bank from pinned local data. Node built-ins only.
import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { readFileSync, writeFileSync } from 'node:fs';
import { gunzipSync } from 'node:zlib';

const assetPath = 'app/src/main/assets/generation/bee/common-words-v1.txt';
const reportPath = 'tools/generation/bee/common-words-report.json';
const indexPath = 'app/src/main/assets/generation/bee/words-v1.tsv';
const supplementPath = 'app/src/main/assets/generation/bee/familiarity-supplement-v2.tsv';
const pinPath = 'app/src/main/java/dev/clean/words/generators/bee/BeeCommonWords.kt';
const sourcePath = process.argv.find(arg => arg.startsWith('--wordfreq-input='))?.slice('--wordfreq-input='.length) ??
  'content-staging/wordish-review/sources/wordfreq-3.1.1/wordfreq/data/large_en.msgpack.gz';
const version = 'bee-common-wordfreq-editorial-zipf350-v1';
const cutoff = 350;
const alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
const sha256 = bytes => createHash('sha256').update(bytes).digest('hex');

function readPinned(path, expectedHash) {
  const bytes = readFileSync(path);
  assert.equal(sha256(bytes), expectedHash, `Pinned source changed: ${path}`);
  return bytes;
}

// Read only the cBpack v1 header and the array/string forms in the pinned member.
function frequencies(packed, candidates) {
  const bytes = gunzipSync(packed);
  let offset = 0;
  function uint(size) {
    const value = bytes.readUIntBE(offset, size);
    offset += size;
    return value;
  }
  function arrayLength() {
    const tag = uint(1);
    if ((tag & 0xf0) === 0x90) return tag & 0x0f;
    if (tag === 0xdc) return uint(2);
    if (tag === 0xdd) return uint(4);
    throw Error(`Unexpected cBpack array tag ${tag}`);
  }
  function string() {
    const tag = uint(1);
    const length = (tag & 0xe0) === 0xa0 ? tag & 0x1f : tag === 0xd9 ? uint(1) : -1;
    assert.ok(length >= 0 && offset + length <= bytes.length, 'Invalid cBpack string');
    const value = bytes.toString('utf8', offset, offset + length);
    offset += length;
    return value;
  }
  const bucketCount = arrayLength() - 1;
  assert.equal(bucketCount, 800);
  assert.equal(uint(1), 0x82);
  assert.equal(string(), 'format');
  assert.equal(string(), 'cB');
  assert.equal(string(), 'version');
  assert.equal(uint(1), 1);
  const matched = new Map();
  for (let bucket = 0; bucket < bucketCount; bucket++) {
    const length = arrayLength();
    for (let i = 0; i < length; i++) {
      const token = string();
      if (!candidates.has(token)) continue;
      assert.ok(!matched.has(token), `Duplicate cBpack token: ${token}`);
      matched.set(token, 900 - bucket);
    }
  }
  assert.equal(offset, bytes.length, 'Trailing cBpack bytes');
  return matched;
}

const index = readPinned(indexPath, 'd9dcf290c0c057c0df9277bc1be855771336445991da6f09e60133829ba20143');
const supplement = readPinned(supplementPath, 'ef14949d1b720d6360d9d5e064c2199e3b85c07d014cbb8158b797592c0c6119');
const frequencySource = readPinned(sourcePath, 'dffae8066b78dce0a6667cf5f58e567054f902674667090a7ac8a8a44628b05c');
const entries = index.toString('utf8').trimEnd().split('\n').slice(1).map(line => {
  const [mask, word, familiar] = line.split('\t');
  return { mask: Number(mask), word, familiar: familiar === '1' };
});
const acceptedWords = new Set(entries.map(entry => entry.word));
const editorial = new Set(entries.filter(entry => entry.familiar).map(entry => entry.word));
assert.equal(acceptedWords.size, 98_144);
assert.equal(editorial.size, 3_636);
for (const word of supplement.toString('utf8').trimEnd().split('\n').slice(1)) {
  assert.ok(acceptedWords.has(word) && !editorial.has(word), `Invalid supplement word: ${word}`);
  editorial.add(word);
}
assert.equal(editorial.size, 3_982);
const frequency = frequencies(frequencySource, new Set([...editorial].map(word => word.toLowerCase())));
const commonAt = threshold => new Set([...editorial].sort().filter(word => frequency.get(word.toLowerCase()) >= threshold));
const common = commonAt(cutoff);
const asset = [...common].join('\n') + '\n';

// Enumerate every existing candidate using the original shortlist and base filters.
const byMask = new Map();
for (const entry of entries) {
  if (!byMask.has(entry.mask)) byMask.set(entry.mask, []);
  byMask.get(entry.mask).push(entry);
}
const masks = [...new Set(entries.filter(entry => entry.familiar && new Set(entry.word).size === 7).map(entry => entry.mask))].sort((a,b) => a-b);
assert.equal(masks.length, 310);
const boards = [];
for (const mask of masks) {
  const letters = [...alphabet].filter((_, index) => mask & (1 << index)).join('');
  const matching = [];
  for (let subset = mask; subset > 0; subset = (subset - 1) & mask) {
    matching.push(...(byMask.get(subset) ?? []));
  }
  for (const center of letters) {
    const accepted = matching.filter(entry => entry.word.includes(center));
    const familiar = accepted.filter(entry => entry.familiar);
    if (accepted.length < 20 || accepted.length > 400 || familiar.length < 12 ||
        new Set(familiar.map(entry => entry.word.length)).size < 3 ||
        !familiar.some(entry => entry.word.length === 4) || !familiar.some(entry => entry.mask === mask)) continue;
    boards.push({ letters, center, accepted });
  }
}
assert.equal(boards.length, 1_489);

function coverage(wordSet) {
  const counts = boards.map(({ letters, center, accepted }) => ({
    letters, center, common: accepted.filter(entry => wordSet.has(entry.word)).length,
  }));
  const distribution = counts.map(row => row.common).sort((a,b) => a-b);
  const belowTen = counts.filter(row => row.common < 10);
  const eligible = counts.filter(row => row.common >= 10);
  return {
    words: wordSet.size, boardsWithTen: eligible.length,
    letterSetsWithTen: new Set(eligible.map(row => row.letters)).size,
    min: distribution[0], median: distribution[Math.floor(distribution.length / 2)], max: distribution.at(-1),
    belowTen,
  };
}

const report = {
  version,
  source: {
    name: 'wordfreq 3.1.1 English large list by Robyn Speer',
    releaseUrl: 'https://pypi.org/project/wordfreq/3.1.1/',
    archiveSha256: '7943098975f25c2a70e1151ee5a62083b14a5f86f6cc5703cc9526f716ceb408',
    packedMember: 'wordfreq/data/large_en.msgpack.gz',
    packedSha256: sha256(frequencySource),
    license: 'CC BY-SA 4.0',
    indexSha256: sha256(index),
    supplementSha256: sha256(supplement),
  },
  method: 'Select exact lowercase single-token matches in the base or supplement AI editorial shortlist with wordfreq Zipf at or above the cutoff. Missing or lower-frequency words are outside the common scoring list.',
  zipfCutoff: cutoff / 100,
  editorialWords: editorial.size,
  editorialWordsWithFrequency: frequency.size,
  commonFromBase: entries.filter(entry => entry.familiar && common.has(entry.word)).length,
  oldQualifiedBoards: boards.length,
  currentCoverage: coverage(common),
  thresholds: [300, 325, 350, 375, 400].map(threshold => {
    const { belowTen, ...stats } = coverage(commonAt(threshold));
    return { zipfCutoff: threshold / 100, boardsBelowTen: belowTen.length, ...stats };
  }),
  asset: { path: assetPath, bytes: Buffer.byteLength(asset), sha256: sha256(asset) },
};
const outputs = [[assetPath, asset], [reportPath, JSON.stringify(report, null, 2) + '\n']];
for (const [path, contents] of outputs) {
  if (process.argv.includes('--check')) {
    assert.deepEqual(readFileSync(path), Buffer.from(contents), `Stale output: ${path}`);
  } else {
    writeFileSync(path, contents, 'utf8');
  }
}
if (process.argv.includes('--check')) {
  const pins = readFileSync(pinPath, 'utf8');
  assert.ok(pins.includes(`const val version = "${version}"`), 'Stale runtime version');
  assert.ok(pins.includes(`const val sha256 = "${report.asset.sha256}"`), 'Stale runtime checksum');
  assert.ok(pins.includes(`const val wordCount = ${common.size}`), 'Stale runtime word count');
  assert.ok(pins.includes(`const val byteCount = ${report.asset.bytes}`), 'Stale runtime byte count');
}
console.log(JSON.stringify({ ...report, currentCoverage: { ...report.currentCoverage, belowTen: report.currentCoverage.belowTen.length } }, null, 2));
