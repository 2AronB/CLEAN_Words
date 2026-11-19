import test from 'node:test';
import assert from 'node:assert/strict';
import {readFile,writeFile,mkdir,copyFile,rm} from 'node:fs/promises';
import {execFileSync} from 'node:child_process';
import {classify,effectiveStatus,makePopulation,components,totalScore,assignTiers,weights,routineBases} from './model.mjs';
import {decode,encode} from './table.mjs';
import {decodeMessagePack} from './prepare-evidence.mjs';
import {mergeChoices,build} from './build.mjs';
const root=new URL('../../',import.meta.url);
const source=await readFile(new URL('app/src/main/assets/dictionaries/enable1.txt',root),'utf8');
const all=new Set(source.split(/\r?\n/)),guesses=new Set([...all].filter(w=>/^[a-z]{5}$/.test(w)));
const ev=JSON.parse(await readFile(new URL('content-staging/wordish-review/evidence.json',root),'utf8'));
const classifyActual=w=>classify(w,ev[w],guesses,all);
test('all 8636 raw guesses retained; source known coverage and lexical join',()=>{
 assert.equal(guesses.size,8636);assert.equal(Object.keys(ev).length,8636);
 assert.equal(Object.values(ev).filter(r=>r.zipf!==null).length,7042);
 assert.equal(ev.APPLE.zipf,4.76);assert.match(ev.APPLE.senses[0].gloss,/fruit/);
 assert.equal(ev.APPLE.senses[0].id,'noun:07739125');
});
test('suffix endings never automatically exclude independent lexical words',()=>{
 for(const w of ['GLASS','SPEED','DRESS','CHESS','BRASS','TIRED','MIXED','FIXED','NOTED','DRIED','MUTED'])assert.equal(classifyActual(w).proposed_status,'Include',w);
 for(const w of ['CLAWS','SHIED'])assert.equal(classifyActual(w).proposed_status,'Exclude',w);
 assert.ok(routineBases('BAKED',all).includes('bake'));
 assert.equal(classifyActual('BAKED').proposed_status,'Include');
 for(const w of ['BOXED','LOVED','SAVED','USING','WORDS'])assert.equal(classifyActual(w).proposed_status,'Undecided',w);
 assert.equal(classifyActual('NEEDS').proposed_status,'Exclude');
});
test('familiar irregulars and neutral/dual-use ordinary meanings follow owner policy',()=>{
 for(const w of ['STANK','STUNK','WOMEN','TEETH','GEESE','VIXEN','SCALP','BLIND','BOOZE','CRIME','GUAVA','TAPIR','FUGUE','SPORE'])assert.equal(classifyActual(w).proposed_status,'Include',w);
 for(const w of ['SPUNK','GIPSY','IDIOT'])assert.equal(classifyActual(w).proposed_status,'Undecided',w);
 assert.equal(classifyActual('LIGHT').proposed_status,'Include');
});
test('specialist, spelling, archaic and explicit categories remain distinct',()=>{
 for(const w of ['ILEUM','XYLAN','VELDT','TEPEE','WRACK'])assert.equal(classifyActual(w).proposed_status,'Undecided',w);
 assert.equal(classifyActual('SOOTH').category,'archaic form');
 assert.equal(classifyActual('CUNTS').category,'explicit content');
 for(const w of ['DILDO','PORNO','TITTY','SHITS'])assert.equal(classifyActual(w).proposed_status,'Exclude',w);
 assert.equal(classifyActual('SHITE').category,'structural issue');
 const g=new Set(['abcde']);assert.equal(classify('ABCDE',{zipf:5,senses:[]},g).proposed_status,'Undecided');
});
test('proper-name-only lexical evidence is not ordinary lowercase evidence',()=>{
 assert.equal(classify('ABCDE',{zipf:6,senses:[{lowercaseLemma:false,gloss:'a proper name'}]},new Set(['abcde'])).proposed_status,'Undecided');
});
test('missing usage stays Unknown and is not the hardest value; known zero is known',()=>{
 const pop=makePopulation(['APPLE','AMPLE']);
 const c=components('APPLE',null,pop);assert.equal(c.unfamiliarity,null);assert.equal(totalScore(c),null);
 assert.equal(components('APPLE',0,pop).unfamiliarity,1);
 const rows=[{word:'APPLE',effective_status:'Include',total_score:null,provisional_tier:'Unknown'}];assignTiers(rows);assert.equal(rows[0].provisional_tier,'Unknown');
 const empty=components('APPLE',4,makePopulation([]));assert.ok(Number.isFinite(totalScore(empty)));assert.equal(empty.similar_count,0);
});
test('exact weighted total and component endpoints',()=>{
 assert.equal(Object.values(weights).reduce((a,b)=>a+b),1);
 assert.equal(totalScore({unfamiliarity:1,competition:0,letters:0,repeats:0,vowels:0}),40);
 assert.equal(totalScore({unfamiliarity:0,competition:1,letters:1,repeats:1,vowels:1}),60);
});
test('competition counts distinct positional neighbours only in eligible population',()=>{
 const c=components('LIGHT',4,makePopulation(['LIGHT','NIGHT','MIGHT','SIGHT','RIGHT','THING']));
 assert.equal(c.similar_count,4);assert.equal(c.competition,Math.log2(5)/Math.log2(21));assert.ok(!c.similar_words.includes('THING'));
 assert.equal(components('LIGHT',4,makePopulation(['LIGHT'])).competition,0);
});
test('repeats and vowels explicitly handle Y and repeated vowels',()=>{
 const pop=makePopulation(['APPLE','EERIE','QUEUE','NYMPH','GLYPH','YUMMY']);
 assert.equal(components('APPLE',4,pop).repeats,.25);assert.equal(components('EERIE',4,pop).repeats,.5);
 assert.equal(components('QUEUE',4,pop).aeiou_count,4);
 for(const w of ['NYMPH','GLYPH']){const c=components(w,4,pop);assert.equal(c.aeiou_count,0);assert.equal(c.effective_vowels,1);assert.equal(c.vowels,.5);}
 assert.equal(components('YUMMY',4,pop).effective_vowels,1);
});
test('ties use rounded score then ASCII word; exact deterministic 30/30/20/20 cuts',()=>{
 const rows='J I H G F E D C B A'.split(' ').map(word=>({word,effective_status:'Include',total_score:20}));
 const ranked=assignTiers(rows);assert.equal(ranked.map(r=>r.word).join(''),'ABCDEFGHIJ');
 assert.deepEqual(['Easy','Medium','Hard','Expert'].map(t=>ranked.filter(r=>r.provisional_tier===t).length),[3,3,2,2]);
 assert.equal(assignTiers([{word:'A',effective_status:'Exclude',total_score:1}]).length,0);
});
test('Include overrides recommendations; structural compatibility remains explicit',()=>{
 assert.equal(effectiveStatus('Exclude','Include'),'Include');assert.equal(effectiveStatus('Include','Exclude'),'Exclude');
 assert.equal(effectiveStatus('Include','Undecided'),'Undecided');assert.equal(effectiveStatus('Exclude','Include',true),'Integration issue');
});
test('CSV/TSV round trip notes, quotes, newlines, Unicode and formula-safe fields',()=>{
 const rows=[{word:'APPLE',owner_decision:'Include',owner_notes:'A "quote"\ncomma, tab\tΩ'},{word:'QUEUE',owner_decision:'Undecided',owner_notes:'=unsafe()'},{word:'EERIE',owner_decision:'',owner_notes:"'=literal"}];
 for(const sep of ['\t',','])assert.deepEqual(decode(encode(rows,Object.keys(rows[0]),sep)),rows);
 assert.throws(()=>decode('word\tword\nA\tB'),/Duplicate/);assert.throws(()=>decode('word\tnotes\n"APPLE'),/Unclosed/);
});
test('imports preserve unmentioned choices and audit changes, reject invalid input',()=>{
 const initial={choices:{APPLE:{decision:'Include',notes:'keep'}},imports:[]};
 const next=mergeChoices(initial,[{word:'queue',owner_decision:'Exclude',owner_notes:'why\nnot'}],'hash');
 assert.deepEqual(next.choices.APPLE,initial.choices.APPLE);assert.equal(next.choices.QUEUE.decision,'Exclude');assert.equal(next.imports[0].changes.length,1);
 assert.equal(mergeChoices(next,[{word:'APPLE',owner_decision:''}],'hash2').choices.APPLE.decision,'Include');
 assert.equal(mergeChoices(next,[{word:'APPLE',owner_decision:'Undecided'}],'hash3').choices.APPLE.decision,'Undecided');
 assert.throws(()=>mergeChoices(initial,[{word:'APPLE',owner_decision:'Yes'}],'h'),/Invalid/);
 assert.throws(()=>mergeChoices(initial,[{word:'APPLE'},{word:'apple'}],'h'),/duplicate/);
 assert.equal(initial.imports.length,0);
 assert.equal(mergeChoices(initial,[{word:'ORANGES',owner_decision:'Include'}],'h').choices.ORANGES.decision,'Include');
});
test('MessagePack decoder rejects truncation and trailing bytes; reads bucket arrays',()=>{
 assert.deepEqual(decodeMessagePack(Buffer.from([0x92,0x90,0x91,0xa1,0x61])),[[],['a']]);
 assert.throws(()=>decodeMessagePack(Buffer.from([0xa2,0x61])),/Truncated/);
 assert.throws(()=>decodeMessagePack(Buffer.from([0x90,0])),/Trailing/);
});
test('complete offline rebuild is byte-reproducible and counts reconcile',async()=>{
 const {rows,summary}=await build(['--check']);assert.equal(rows.length,8636+summary.additionalOwnerWords);
 assert.equal(Object.values(summary.proposed).reduce((a,b)=>a+b),rows.length);
 assert.ok(summary.proposed.Include>2000);
 const original=rows.filter(r=>r.existing_status==='Existing answer');assert.equal(original.length,1387);
});
test('real CLI subset import, Unknown Include and structural issue survive rebuild in isolated fixture',async()=>{
 const sandbox=new URL('.test-workspace/',import.meta.url);
 const files=['tools/wordish-review/build.mjs','tools/wordish-review/model.mjs','tools/wordish-review/table.mjs','app/src/main/assets/dictionaries/enable1.txt','app/src/main/assets/generation/wordish/answers.tsv','tools/generation/wordish/exclusions.json',...['evidence.json','source-manifest.json','owner-overrides.json'].map(n=>'content-staging/wordish-review/'+n)];
 try{
  for(const file of files){const target=new URL(file,sandbox);await mkdir(new URL('.',target),{recursive:true});await copyFile(new URL(file,root),target);}
  await writeFile(new URL('content-staging/wordish-review/owner-overrides.json',sandbox),JSON.stringify({schema:'wordish-owner-choices-v1',choices:{APPLE:{decision:'Include',notes:'prior'}},imports:[]}));
  const unknown=Object.keys(ev).find(w=>ev[w].zipf===null);
  const input=new URL('choices.tsv',sandbox);await writeFile(input,encode([{word:unknown,owner_decision:'Include',owner_notes:'unknown usage'},{word:'ORANGES',owner_decision:'Include',owner_notes:'too long'},{word:'SOOTH',owner_decision:'Include',owner_notes:'owner override'}],['word','owner_decision','owner_notes']));
  const {fileURLToPath}=await import('node:url');const run=args=>execFileSync(process.execPath,['tools/wordish-review/build.mjs',...args],{cwd:fileURLToPath(sandbox),encoding:'utf8',stdio:['pipe','pipe','pipe']});
  const originalReview=new URL('content-staging/wordish-review/review.tsv',sandbox);await writeFile(originalReview,'owner input remains unchanged');
  run(['--review-output','review-applied.tsv','--import',fileURLToPath(input)]);run(['--check']);
  assert.equal(await readFile(originalReview,'utf8'),'owner input remains unchanged');
  const rows=decode(await readFile(new URL('content-staging/wordish-review/review-applied.tsv',sandbox),'utf8'));
  assert.equal(rows.find(r=>r.word===unknown).provisional_tier,'Unknown');assert.equal(rows.find(r=>r.word===unknown).total_score,'');
  assert.equal(rows.find(r=>r.word==='ORANGES').effective_status,'Integration issue');assert.equal(rows.find(r=>r.word==='SOOTH').effective_status,'Include');
  assert.equal(rows.find(r=>r.word==='APPLE').owner_notes,'prior');
  const before=await readFile(new URL('content-staging/wordish-review/owner-overrides.json',sandbox),'utf8');
  await writeFile(input,'word\towner_decision\nAPPLE\tYes\n');assert.throws(()=>run(['--import',fileURLToPath(input)]));
  assert.equal(await readFile(new URL('content-staging/wordish-review/owner-overrides.json',sandbox),'utf8'),before);
 }finally{await rm(sandbox,{recursive:true,force:true});}
});
test('source preparation refuses tampered extracted frequency data',async()=>{
 const sandbox=new URL('.test-source/',import.meta.url);
 try{
  for(const file of ['tools/wordish-review/prepare-evidence.mjs','content-staging/wordish-review/source-pins.json','content-staging/wordish-review/sources/wordfreq-3.1.1.tar.gz','app/src/main/assets/dictionaries/enable1.txt']){const target=new URL(file,sandbox);await mkdir(new URL('.',target),{recursive:true});await copyFile(new URL(file,root),target);}
  const target=new URL('content-staging/wordish-review/sources/wordfreq-3.1.1/wordfreq/data/large_en.msgpack.gz',sandbox);await mkdir(new URL('.',target),{recursive:true});await writeFile(target,'tampered');
  const {fileURLToPath}=await import('node:url');
  assert.throws(()=>execFileSync(process.execPath,['tools/wordish-review/prepare-evidence.mjs'],{cwd:fileURLToPath(sandbox),stdio:['pipe','pipe','pipe']}),e=>e.stderr.toString().includes('Extracted frequency file mismatch'));
 }finally{await rm(sandbox,{recursive:true,force:true});}
});
