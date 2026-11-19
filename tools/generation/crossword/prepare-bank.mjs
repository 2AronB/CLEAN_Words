import fs from 'node:fs';
import crypto from 'node:crypto';
const root='tools/generation/crossword';
let state=12273; const rand=n=>{state=(Math.imul(state,1664525)+1013904223)>>>0;return (state>>>8)%n};
function slots(mask,n){let out=[];for(let i=0;i<n*n;i++){if(mask[i]==='#')continue;for(const d of [1,n]){if(d===1?i%n>0&&mask[i-1]!== '#':i>=n&&mask[i-n]!=='#')continue;let a=[];for(let j=i;j<n*n&&mask[j]!== '#'&&(d!==1||Math.floor(j/n)===Math.floor(i/n));j+=d)a.push(j);if(a.length>1)out.push(a)}}return out}
function valid(mask,n,maxLength=5){const s=slots(mask,n),open=[...mask].flatMap((c,i)=>c==='.'?[i]:[]);if(s.some(a=>a.length<3||a.length>maxLength)||s.length<(n===5?6:10)||s.length>(n===5?10:16)||new Set(s.flat()).size!==open.length||![i=>i<n,i=>i>=n*(n-1),i=>i%n===0,i=>i%n===n-1].every(test=>open.some(test)))return false;let seen=new Set([open[0]]),q=[open[0]];for(const i of q)for(const j of [i-n,i+n,...(i%n?[i-1]:[]),...(i%n<n-1?[i+1]:[])])if(open.includes(j)&&!seen.has(j)){seen.add(j);q.push(j)}return seen.size===open.length}
function readClues(file) {
  const cluesByAnswer=new Map();
  for(const line of fs.readFileSync(`${root}/${file}`,'utf8').trim().split(/\r?\n/)) {
    const [answer,...clues]=line.split('\t');
    if(!/^[A-Z]{3,7}$/.test(answer)||clues.length!==2||clues.some(c=>!c.trim()||/[|\r\n\t]/.test(c))||cluesByAnswer.has(answer)) {
      throw Error(`Invalid or duplicate row in ${file}: ${line}`);
    }
    cluesByAnswer.set(answer,clues);
  }
  return cluesByAnswer;
}
const original=readClues('pilot.tsv');
const moderate=readClues('moderate.tsv');
if(original.size!==moderate.size||[...original.keys()].some(answer=>!moderate.has(answer))) {
  throw Error('The clue update must cover the original answer inventory exactly');
}
const long=readClues('long.tsv');
if([...long].some(([answer])=>answer.length<6||original.has(answer))) throw Error('Invalid long answer');
const entries=[...original,...[...long.keys()].map(answer=>[answer,[]])].map(([answer,oldClues])=>{
  const id=answer.toLowerCase();
  const clues=moderate.get(answer)??long.get(answer);
  const answerWord=new RegExp(`\\b${answer}\\b`,'i');
  if(new Set(clues).size!==2||clues.some(clue=>oldClues.includes(clue)||answerWord.test(clue))) {
    throw Error(`Reused or self-answering clue for ${answer}`);
  }
  return {id,answer,sense:`${id}-sense-1`,dialect:'general-American-English',familiarity:'AI-familiar-unrated',allowedness:'allowed',review:'ai-draft-needs-human-review',clues:clues.map((text,i)=>({id:`${id}-m${i+1}`,text,style:'context',difficulty:'moderate-intent-unrated',source:'original-clean-words-2026-11-05',review:'ai-draft-needs-human-review'}))};
});
// Author-time mask qualification only. Store masks, never completed fills.
const lengths=Object.groupBy(entries,e=>e.answer.length);
function fillable(t){const ss=slots(t.mask,t.width),grid=[...t.mask],selected=new Set,used=new Set;let steps=0;function dfs(){if(++steps>50000)return false;if(selected.size===ss.length)return true;let best=-1,opts=[];for(let i=0;i<ss.length;i++)if(!selected.has(i)){const fit=(lengths[ss[i].length]||[]).filter(a=>!used.has(a.answer)&&ss[i].every((j,k)=>grid[j]==='.'||grid[j]===a.answer[k]));if(!fit.length)return false;if(best<0||fit.length<opts.length){best=i;opts=fit}}for(const a of opts){const before=ss[best].map(j=>grid[j]);ss[best].forEach((j,k)=>grid[j]=a.answer[k]);selected.add(best);used.add(a.answer);if(dfs())return true;ss[best].forEach((j,k)=>grid[j]=before[k]);selected.delete(best);used.delete(a.answer);if(steps>50000)return false}return false}return dfs()}
// Keep the original qualified 5×5 profile.
const smallMasks=new Set();
for(let attempt=0;attempt<2000000&&smallMasks.size<512;attempt++) {
  const cells=Array(25).fill('#');
  for(let slot=0;slot<4;slot++) {
    const down=rand(2),len=3+rand(3);
    const row=rand(down?6-len:5),col=rand(down?5:6-len);
    for(let i=0;i<len;i++) cells[(row+(down?i:0))*5+col+(down?0:i)]='.';
  }
  const mask=cells.join('');
  if(valid(mask,5)) smallMasks.add(mask);
}
const templates=[];
for(const mask of smallMasks) {
  const candidate={id:`5x5-${templates.length+1}`,width:5,height:5,mask};
  if(fillable(candidate)) templates.push(candidate);
  if(templates.length===16) break;
}
if(templates.length!==16) throw Error('Insufficient fillable 5×5 layouts');

const openMasks=fs.readFileSync(`${root}/open-masks.txt`,'utf8').trim().split(/\r?\n/);
const seen=new Set();
for(const [index,rows] of openMasks.entries()) {
  const mask=rows.replaceAll('/','');
  const candidate={id:`7x7-open-${index+1}`,width:7,height:7,mask};
  const longEntries=slots(mask,7).filter(cells=>cells.length>=6).length;
  const openCells=[...mask].filter(cell=>cell==='.').length;
  if(!/^[.#]{7}(\/[.#]{7}){6}$/.test(rows)||!valid(mask,7,7)||seen.has(mask)||openCells<30||longEntries<2||!fillable(candidate)) {
    throw Error(`Invalid open layout ${candidate.id}: ${rows}`);
  }
  seen.add(mask);
  templates.push(candidate);
}
if(seen.size<10) throw Error('Insufficient fillable 7×7 layouts');
const bank={version:'crossword-original-open-v4',provenance:'Original CLEAN Words context clues and open layouts. Human playtesting pending.',entries,templates};
const json=JSON.stringify(bank,null,2)+'\n',hash=crypto.createHash('sha256').update(json).digest('hex');
const canonical=[bank.version,bank.provenance,...entries.flatMap(a=>['answer',a.id,a.answer,a.sense,a.dialect,a.familiarity,a.allowedness,a.review,...a.clues.flatMap(c=>['clue',c.id,c.text,a.sense,c.style,c.difficulty,c.source,c.review])]),...templates.flatMap(t=>['template',t.id,''+t.width,''+t.height,t.mask])].map(s=>`${s.length}:${s}`).join('');
const contentHash=crypto.createHash('sha256').update(canonical).digest('hex');
function output(path,text){if(process.argv.includes('--check')){if(fs.readFileSync(path,'utf8')!==text)throw Error('Stale '+path)}else fs.writeFileSync(path,text)}
output('app/src/main/assets/generation/crossword/pilot.json',json);
const quote=s=>JSON.stringify(s).replaceAll('$','\\$');
const kotlin=`package dev.clean.words.generators.crossword\n\n/** Generated by prepare-bank.mjs from the clue and mask sources. Do not hand edit. */\nobject BundledCrosswordBank {\n const val version=${quote(bank.version)}\n const val sourceSha256=${quote(hash)}\n val bank=CrosswordBank(version, ${quote(bank.provenance)}, listOf(\n${entries.map(e=>`  CrosswordAnswer(${quote(e.id)},${quote(e.answer)},${quote(e.sense)},listOf(${e.clues.map(c=>`CrosswordClue(${quote(c.id)},${quote(c.text)},${quote(e.sense)},${quote(c.style)},${quote(c.difficulty)},${quote(c.source)})`).join(',')}))`).join(',\n')}\n ),listOf(\n${templates.map(t=>`  CrosswordTemplate(${quote(t.id)},${t.width},${t.height},${quote(t.mask)})`).join(',\n')}\n ),sourceSha256)\n val contentSha256=bank.contentSha256\n}\n`;
output('app/src/main/java/dev/clean/words/generators/crossword/BundledCrosswordBank.kt',kotlin.replace('val contentSha256=bank.contentSha256',`const val contentSha256=${quote(contentHash)}`));
output(`${root}/validation-report.json`,JSON.stringify({answers:entries.length,clues:entries.length*2,templates:templates.length,sourceSha256:hash,contentSha256:contentHash,humanReviews:0},null,2)+'\n');
console.log({answers:entries.length,templates:templates.length,sourceSha256:hash});
