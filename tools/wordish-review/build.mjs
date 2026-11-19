import {readFile,writeFile,mkdir} from 'node:fs/promises';
import {createHash} from 'node:crypto';
import {VERSION,classify,effectiveStatus,makePopulation,components,totalScore,assignTiers} from './model.mjs';
import {encode,decode} from './table.mjs';
const root=new URL('../../',import.meta.url),dir=new URL('content-staging/wordish-review/',root);
const sha=b=>createHash('sha256').update(b).digest('hex');
const read=p=>readFile(new URL(p,root));const local=p=>readFile(new URL(p,dir));
export function mergeChoices(store,rows,sourceHash){
 const next=structuredClone(store),seen=new Set(),changes=[];
 for(const row of rows){
  const word=row.word?.trim().toUpperCase();if(!word||seen.has(word))throw Error('Missing/duplicate word: '+word);seen.add(word);
  // Added words are retained as structural integration issues, never added to guesses.
  if(!/^[A-Z]{1,40}$/.test(word))throw Error('Word must be ASCII letters (1-40): '+word);
  const decision=(row.owner_decision??'').trim();if(!['','Include','Exclude','Undecided'].includes(decision))throw Error('Invalid owner_decision for '+word);
  const old=next.choices[word]??{decision:'',notes:''};
  const value={decision:decision||old.decision,notes:Object.hasOwn(row,'owner_notes')?row.owner_notes:old.notes};
  if(JSON.stringify(old)!==JSON.stringify(value)){changes.push({word,before:old,after:value});next.choices[word]=value;}
 }
 if(changes.length)next.imports.push({sequence:next.imports.length+1,sha256:sourceHash,changes});
 return next;
}
export async function build(args=process.argv.slice(2)){
 const check=args.includes('--check'),importAt=args.indexOf('--import'),outputAt=args.indexOf('--review-output');
 if(check&&importAt>=0)throw Error('--check cannot import');
 if(check&&outputAt>=0)throw Error('--check cannot change review output');
 let store=JSON.parse(await local('owner-overrides.json'));
 if(outputAt>=0){
  const name=args[outputAt+1];if(!name||!/^review(?:-[a-z]+)*\.tsv$/.test(name))throw Error('Review output must be a review*.tsv basename in the owned staging folder');
  store.reviewOutput=name;
  await writeFile(new URL('owner-overrides.json',dir),JSON.stringify(store,null,2)+'\n');
 }
 if(importAt>=0){
  if(!args[importAt+1])throw Error('Missing import path');
  const raw=await readFile(args[importAt+1]);const imported=decode(raw.toString('utf8'));
  if(!imported.length||!Object.hasOwn(imported[0],'word')||!Object.hasOwn(imported[0],'owner_decision'))throw Error('Import requires word and owner_decision columns');
  store=mergeChoices(store,imported,sha(raw));
  await mkdir(new URL('imports/',dir),{recursive:true});await writeFile(new URL('imports/'+sha(raw)+'.tsv',dir),raw);
  await writeFile(new URL('owner-overrides.json',dir),JSON.stringify(store,null,2)+'\n');
 }
 const evidenceBytes=await local('evidence.json'),evidence=JSON.parse(evidenceBytes),manifest=JSON.parse(await local('source-manifest.json'));
 if(sha(evidenceBytes)!==manifest.recordsSha256)throw Error('Evidence changed; rebuild evidence and manifest together');
 const source=await read('app/src/main/assets/dictionaries/enable1.txt');if(sha(source)!==manifest.enableSha256)throw Error('Pinned guesses changed');
 const sourceLexicon=new Set(source.toString().split(/\r?\n/).filter(w=>/^[a-z]+$/.test(w)));
 const guesses=new Set([...sourceLexicon].filter(w=>w.length===5));
 const existingBytes=await read('app/src/main/assets/generation/wordish/answers.tsv');
 const existing=new Set(existingBytes.toString().split(/\r?\n/).slice(1).filter(Boolean).map(l=>l.split('\t')[0]));
 const previousExclusions=JSON.parse(await read('tools/generation/wordish/exclusions.json'));
 const words=[...new Set([...Object.keys(evidence),...Object.keys(store.choices)])].sort();
 const rows=words.map(word=>{
  const ev=evidence[word]??{zipf:null,senses:[],exceptions:[]},c=classify(word,ev,guesses,sourceLexicon),choice=store.choices[word]??{decision:'',notes:''};
  const structural=!/^[A-Z]{5}$/.test(word)||!guesses.has(word.toLowerCase());
  return {word,existing_status:existing.has(word)?'Existing answer':previousExclusions[word]?'Previously editorially excluded':'Accepted guess only',...c,previous_exclusion:previousExclusions[word]??'',zipf:ev.zipf,frequency_evidence:ev.zipf===null?'Unknown':`wordfreq 3.1.1 large_en; Zipf ${ev.zipf.toFixed(2)}`,capitalization_evidence:'Unknown: casefolded frequencies combine names and ordinary senses',owner_decision:choice.decision,owner_notes:choice.notes,effective_status:effectiveStatus(c.proposed_status,choice.decision,structural),integration_issue:structural?'Absent from pinned guess policy or not five ASCII letters':'',provisional_tier:'Not eligible',rank:''};
 });
 const population=rows.filter(r=>r.effective_status==='Include').map(r=>r.word);const pop=makePopulation(population);
 for(const r of rows){
  if(r.integration_issue){r.total_score=null;r.provisional_tier='Integration issue';continue;}
  const c=components(r.word,r.zipf,pop);Object.assign(r,c);r.total_score=totalScore(c);
  if(r.effective_status==='Include')r.provisional_tier=r.total_score===null?'Unknown':'Pending';
 }
 const ranked=assignTiers(rows);
 const counts=key=>Object.fromEntries([...new Set(rows.map(r=>r[key]))].sort().map(v=>[v,rows.filter(r=>r[key]===v).length]));
 const summary={version:VERSION,candidates:8636,additionalOwnerWords:rows.length-8636,existingAnswers:existing.size,proposed:counts('proposed_status'),effective:counts('effective_status'),categories:counts('category'),frequency:{known:rows.filter(r=>r.zipf!==null).length,unknown:rows.filter(r=>r.zipf===null).length,includedKnown:ranked.length,includedUnknown:rows.filter(r=>r.effective_status==='Include'&&r.zipf===null).length},tiers:counts('provisional_tier'),humanWordDecisions:Object.values(store.choices).filter(c=>c.decision).length,pins:{evidenceSha256:sha(evidenceBytes),existingAnswersSha256:sha(existingBytes),populationSha256:sha(population.join('\n')+'\n'),ownerOverridesSha256:sha(await local('owner-overrides.json')),scoringImplementationSha256:sha(await read('tools/wordish-review/model.mjs')),sourceManifestSha256:sha(await local('source-manifest.json'))},examples:{easy:ranked.slice(0,12),expert:ranked.slice(-12),boundaries:rows.filter(r=>'GLASS SPEED CLAWS SHIED TIRED MIXED STANK STUNK VIXEN SCALP BLIND BOOZE CRIME GUAVA TAPIR FUGUE SPORE NYMPH GLYPH QUEUE JAZZY EERIE CIVIC LEVEL'.split(' ').includes(r.word))}};
 const columns=['word','existing_status','proposed_status','owner_decision','owner_notes','effective_status','category','reason','ordinary_meaning','meaning_source','frequency_evidence','zipf','capitalization_evidence','unfamiliarity','competition','letters','repeats','vowels','similar_count','similar_words','aeiou_count','y_count','effective_vowels','total_score','provisional_tier','rank','integration_issue','previous_exclusion'];
 const outputs={[store.reviewOutput??'review.tsv']:encode(rows,columns),'raw-candidates.txt':Object.keys(evidence).sort().join('\n')+'\n','proposed-answers.txt':population.join('\n')+'\n','summary.json':JSON.stringify(summary,null,2)+'\n'};
 for(const [name,value]of Object.entries(outputs)){if(check){if((await local(name)).toString('utf8')!==value)throw Error('Stale '+name);}else await writeFile(new URL(name,dir),value);}
 console.log(JSON.stringify({mode:check?'checked':'built',proposed:summary.proposed,effective:summary.effective,frequency:summary.frequency,tiers:summary.tiers,populationSha256:summary.pins.populationSha256},null,2));
 return {rows,summary};
}
if(process.argv[1]&&new URL('file:///'+process.argv[1].replaceAll('\\','/')).href===import.meta.url)await build();
