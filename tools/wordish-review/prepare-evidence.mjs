// Extract evidence only; no package installation or runtime app changes.
import {readFile,writeFile} from 'node:fs/promises';
import {gunzipSync} from 'node:zlib';
import {createHash} from 'node:crypto';
const root=new URL('../../',import.meta.url);
const dir=new URL('content-staging/wordish-review/',root);
const read=p=>readFile(new URL(p,root));
const sha=b=>createHash('sha256').update(b).digest('hex');
export function decodeMessagePack(b) {
 let i=0;
 const uint=n=>{if(i+n>b.length)throw Error('Truncated MessagePack');const v=b.readUIntBE(i,n);i+=n;return v;};
 const str=n=>{if(i+n>b.length)throw Error('Truncated string');const s=b.subarray(i,i+n).toString('utf8');i+=n;return s;};
 const arr=n=>Array.from({length:n},()=>parse());
 const map=n=>Object.fromEntries(Array.from({length:n},()=>[parse(),parse()]));
 function parse(){const t=uint(1);if(t<128)return t;if((t&0xe0)===0xa0)return str(t&31);if((t&0xf0)===0x90)return arr(t&15);if((t&0xf0)===0x80)return map(t&15);
  if(t===0xdc)return arr(uint(2));if(t===0xdd)return arr(uint(4));if(t===0xde)return map(uint(2));if(t===0xdf)return map(uint(4));
  if(t===0xd9)return str(uint(1));if(t===0xda)return str(uint(2));if(t===0xdb)return str(uint(4));if(t===0xcc)return uint(1);if(t===0xcd)return uint(2);if(t===0xce)return uint(4);throw Error(`Unsupported MessagePack ${t}`);}
 const value=parse();if(i!==b.length)throw Error('Trailing MessagePack bytes');return value;
}
export async function prepare(){
 const emit=async(name,data)=>{if(process.argv.includes('--check')){if(!Buffer.from(data).equals(await readFile(new URL(name,dir))))throw Error('Stale '+name);}else await writeFile(new URL(name,dir),data);};
 const pins=JSON.parse(await read('content-staging/wordish-review/source-pins.json'));
 const archive=await read('content-staging/wordish-review/sources/wordfreq-3.1.1.tar.gz');
 if(sha(archive)!=='7943098975f25c2a70e1151ee5a62083b14a5f86f6cc5703cc9526f716ceb408')throw Error('wordfreq archive mismatch');
 const source=await read('app/src/main/assets/dictionaries/enable1.txt');
 if(sha(source)!=='3f16130220645692ed49c7134e24a18504c2ca55b3c012f7290e3e77c63b1a89')throw Error('ENABLE mismatch');
 const words=[...new Set(source.toString().split(/\r?\n/).filter(w=>/^[a-z]{5}$/.test(w)))].sort();
 if(words.length!==8636)throw Error('Guess count mismatch');
 const wfBase='content-staging/wordish-review/sources/wordfreq-3.1.1/';
 const packed=await read(wfBase+'wordfreq/data/large_en.msgpack.gz');
 if(sha(packed)!==pins.wordfreqPacked)throw Error('Extracted frequency file mismatch');
 if(sha(await read('content-staging/wordish-review/sources/wordnet.zip'))!==pins.wordnetArchive)throw Error('WordNet archive mismatch');
 const buckets=decodeMessagePack(gunzipSync(packed));
 if(buckets[0].format!=='cB'||buckets[0].version!==1)throw Error('Unexpected cBpack header');
 const frequency=new Map();buckets.slice(1).forEach((ws,i)=>ws.forEach(w=>{if(frequency.has(w))throw Error('Duplicate frequency token');frequency.set(w,(900-i)/100);}));
 const wnBase='content-staging/wordish-review/sources/wordnet-3.0/wordnet/';
 const hashes={};const records={};for(const w of words)records[w.toUpperCase()]={zipf:frequency.get(w)??null,senses:[],exceptions:[]};
 for(const pos of ['noun','verb','adj','adv']){
  const data=await read(wnBase+'data.'+pos);hashes['data.'+pos]=sha(data);
  const synsets=new Map();for(const line of data.toString().split(/\r?\n/)){
   if(!/^\d{8} /.test(line))continue;
   const [left,...gloss]=line.split('|');const t=left.trim().split(/\s+/);const n=parseInt(t[3],16);
   const lemmas=Array.from({length:n},(_,i)=>t[4+2*i].replace(/\((?:a|p|ip)\)$/,''));
   synsets.set(t[0],{pos,lexfile:t[1],gloss:gloss.join('|').trim(),lemmas});
  }
  const index=await read(wnBase+'index.'+pos);hashes['index.'+pos]=sha(index);
  for(const line of index.toString().split(/\r?\n/)){
   if(!/^[a-z]{5} /.test(line))continue;const t=line.trim().split(/\s+/);const rec=records[t[0].toUpperCase()];if(!rec)continue;
   const n=Number(t[2]),p=Number(t[3]);const offsets=t.slice(6+p,6+p+n);
   for(const offset of offsets){const s=synsets.get(offset);if(!s)throw Error('Missing synset');rec.senses.push({id:pos+':'+offset,...s,lowercaseLemma:s.lemmas.includes(t[0])});}
  }
  const exc=await read(wnBase+pos+'.exc');hashes[pos+'.exc']=sha(exc);
  for(const line of exc.toString().split(/\r?\n/)){const [w,...bases]=line.trim().split(/\s+/);const rec=records[w?.toUpperCase()];if(rec)rec.exceptions.push({pos,bases});}
 }
 for(const [file,digest]of Object.entries(hashes))if(digest!==pins.wordnetFiles[file])throw Error('WordNet extracted file mismatch: '+file);
 await emit('WORDNET-LICENSE.txt',await read(wnBase+'LICENSE'));
 await emit('WORDFREQ-LICENSE.txt',await read(wfBase+'LICENSE.txt'));
 // Release 3.1.1 places its data attribution/terms in README, not NOTICE.md.
 await emit('WORDFREQ-NOTICE.md',await read(wfBase+'README.md'));
 const manifest={schema:'wordish-evidence-v1',enableSha256:sha(source),wordfreq:{version:'3.1.1',archiveSha256:sha(archive),packedSha256:sha(packed),url:'https://files.pythonhosted.org/packages/4c/cd/9581ff0ea2c581012d0caae4bba024f3ff6b46e030a55ddec1ce545e2caf/wordfreq-3.1.1.tar.gz',dataLicense:'CC-BY-SA-4.0',transform:'Filter lowercase ASCII five-letter ENABLE tokens; Zipf=(900-bucketIndex)/100; no zero imputation',capitalization:'Unavailable; lowercase/name uses aggregated'},wordnet:{version:'3.0',archiveSha256:sha(await read('content-staging/wordish-review/sources/wordnet.zip')),url:'https://raw.githubusercontent.com/nltk/nltk_data/gh-pages/packages/corpora/wordnet.zip',files:hashes,transform:'Join exact lowercase five-letter index lemmas to ranked synsets; preserve uppercase lemma distinction and exceptions'},recordsSha256:sha(JSON.stringify(records,null,2)+'\n')};
 await emit('evidence.json',JSON.stringify(records,null,2)+'\n');
 await emit('source-manifest.json',JSON.stringify(manifest,null,2)+'\n');
 await emit('frequency.json',JSON.stringify({source:'wordfreq 3.1.1 large_en',sourceSha256:sha(packed),license:'CC BY-SA 4.0',licenseUrl:'https://creativecommons.org/licenses/by-sa/4.0/',attribution:'Robyn Speer; underlying source credits and freely available SUBTLEX attribution retained in WORDFREQ-NOTICE.md',changes:'Exact lowercase ENABLE five-letter subset, bucket index converted to Zipf=(900-i)/100; missing=null; no name/sense separation',words:Object.fromEntries(Object.entries(records).map(([w,r])=>[w,r.zipf]))},null,2)+'\n');
 console.log(JSON.stringify({candidates:words.length,frequencyKnown:Object.values(records).filter(r=>r.zipf!==null).length,lexicalEvidence:Object.values(records).filter(r=>r.senses.length).length}));
}
if(process.argv[1]&&new URL('file:///'+process.argv[1].replaceAll('\\','/')).href===import.meta.url)await prepare();
