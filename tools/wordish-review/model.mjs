// Versioned, explicit rules; no model-assigned numeric ratings.
export const VERSION='wordish-review-v1';
export const weights={unfamiliarity:.40,competition:.30,letters:.15,repeats:.10,vowels:.05};
export const clamp=x=>Math.max(0,Math.min(1,x));
const content=/\b(vulgar|obscene|offensive|slur|derogatory|sexual|copulat\w*|masturbat\w*|erotic|pornograph\w*|genital\w*|prostitut\w*|sodom\w*|orgasm\w*|ejaculat\w*|penis|vagina|excrement|feces|faeces|mutilat\w*|disembowel\w*)\b/i;
const dated=/\b(archaic|obsolete|antiquated|old-fashioned)\b/i;
const specialist=/\b(genus|genera|family of|species of|chemical|enzyme|protein|molecular|anatomy|anatomical|mathematics|physics|biochemistry|botany|zoology|pathology|geology)\b/i;
const spelling=/\b(British|Scottish|Scots|variant spelling|variant of|alternate spelling|alternative spelling|chiefly)\b/i;
const exclusive=new Set('FUCKS FUCKED SHITS SHITE CUNTS NIGGA KIKES SPICS DILDO PORNO TITTY'.split(' '));
const archaic=new Set('SOOTH HATHS SAYST DIDST WROTH NEEDS'.split(' '));
// Explicit lexical cases avoid treating suffixes as proof.
export const lexical=new Map(Object.entries({
 GLASS:'hard transparent material',SPEED:'rate of motion',DRESS:'a garment or the act of clothing',CHESS:'a board game',BRASS:'a copper-zinc alloy',
 TIRED:'needing rest',MIXED:'composed of different kinds',FIXED:'firmly set or established',NOTED:'well known or distinguished',DRIED:'preserved by removing moisture',MUTED:'softened in sound or color',BAKED:'cooked by dry heat, as in baked goods',
 STANK:'familiar irregular past of stink',STUNK:'familiar irregular participle of stink',WOMEN:'familiar irregular plural of woman',TEETH:'familiar irregular plural of tooth',GEESE:'familiar irregular plural of goose',MICE:'four letters; structural issue',
 VIXEN:'a female fox',SCALP:'skin covering the head',BLIND:'unable to see; also a window covering',BOOZE:'alcoholic drink (informal)',CRIME:'an unlawful act',
 CIGAR:'a roll of tobacco for smoking',CRAZY:'wildly enthusiastic or impractical (informal)',DWARF:'a small plant or star',FREAK:'an unusual occurrence',CHINA:'porcelain',FATAL:'causing death',FRAUD:'deception for gain',SKULL:'the bony framework of the head',VENOM:'animal toxin',VODKA:'a distilled alcoholic drink',WIDOW:'a woman whose spouse has died',
 GUAVA:'a tropical fruit',TAPIR:'a large tropical mammal',FUGUE:'a musical composition with interwoven parts',SPORE:'a reproductive cell',SINEW:'a tendon; also strength',PRONG:'a projecting point',GNASH:'grind the teeth',TRAWL:'fish with a dragged net; search systematically',WHELP:'a young dog',DRAKE:'a male duck',ENVOY:'a diplomatic representative',EPOCH:'a period of time',MAXIM:'a concise general rule',WAXEN:'made of or resembling wax',TRIPE:'edible stomach lining; also nonsense',DOWRY:'property brought to a marriage'
}));
const flaggedSpelling=new Set('VELDT TEPEE WRACK SABER MOULD DEBUT MELEE BALLY'.split(' '));
const specialistCases=new Set('ILEUM XYLAN ILEUS ILIUM ILIAC XYLOL XYLYL XYLEM AXION QUARK BOSON MESON MUONS PIONS HADRO'.split(' '));
const ambiguous=new Set('SPUNK GIPSY IDIOT BITCH PRICK COCKS DICKS PUSSY QUEER FAGOT BONER FANNY WHORE HUSSY TWERP MAMMY'.split(' '));
const routineKnown=new Map([['CLAWS','CLAW'],['SHIED','SHY']]);
export function routineBases(word,guessSet){
 const w=word.toLowerCase(),bases=[];
 if(w.endsWith('s')&&!w.endsWith('ss'))bases.push(w.slice(0,-1));
 if(w.endsWith('es'))bases.push(w.slice(0,-2));
 if(w.endsWith('ies'))bases.push(w.slice(0,-3)+'y');
 if(w.endsWith('ed')){bases.push(w.slice(0,-1),w.slice(0,-2));if(w.at(-3)===w.at(-4))bases.push(w.slice(0,-3));}
 if(w.endsWith('ied'))bases.push(w.slice(0,-3)+'y');
 if(w.endsWith('ing'))bases.push(w.slice(0,-3),w.slice(0,-3)+'e');
 return [...new Set(bases.filter(x=>guessSet.has(x)))];
}
export function classify(word,ev,guessSet,sourceLexicon=guessSet){
 const result=(status,category,reason,meaning='',sense='')=>({proposed_status:status,category,reason,ordinary_meaning:meaning,meaning_source:sense});
 if(!/^[A-Z]{5}$/.test(word)||!guessSet.has(word.toLowerCase()))return result('Undecided','structural issue','Wrong length/characters or absent from pinned enable-five-v1; owner Include cannot change acceptance');
 if(exclusive.has(word))return result('Exclude','explicit content','Primarily strong profanity, sexual explicitness or targeted slur; owner may override');
 if(archaic.has(word))return result('Exclude','archaic form','Explicit editorial archaic standalone form; current words with independent senses require review');
 if(routineKnown.has(word))return result('Exclude','routine inflection','Routine inflection of '+routineKnown.get(word));
 const senses=(ev?.senses??[]).filter(s=>s.lowercaseLemma);
 const ordinary=senses.find(s=>!content.test(s.gloss)&&!dated.test(s.gloss)&&!specialist.test(s.gloss)&&!spelling.test(s.gloss));
 const best=ordinary??senses[0];const meaning=lexical.get(word)??best?.gloss??'';
 const source=lexical.has(word)?'AI editorial meaning; lexical exception v1':best?'WordNet 3.0 '+best.id:'';
 if(ambiguous.has(word))return result('Undecided','ambiguous content','Owner requested individual review of ambiguous ordinary/explicit or derogatory senses',meaning,source);
 if(flaggedSpelling.has(word))return result('Undecided','spelling or regional usage','Review alternate spelling, accent removal or regional familiarity',meaning,source);
 if(specialistCases.has(word))return result('Undecided','specialist or spelling review','Explicit specialist-domain flag; owner may Include',meaning,source);
 if(lexical.has(word))return result('Include','established lexical word','Explicit ordinary sense or established adjective/familiar irregular; owner-approved category',meaning,source);
 if(senses.length&&senses.every(s=>dated.test(s.gloss)))return result('Exclude','archaic form','All available lowercase WordNet senses marked archaic/obsolete/old-fashioned',meaning,source);
 const sensitiveSecondary=senses.some(s=>content.test(s.gloss));
 if(sensitiveSecondary&&!ordinary)return result('Undecided','ambiguous content','Potential explicit/derogatory sense; no unflagged ordinary meaning established',meaning,source);
 if(senses.length&&!ordinary)return result('Undecided','specialist or spelling review','Available senses trigger explicit domain, dated or regional markers',meaning,source);
 if(senses.length&&routineBases(word,sourceLexicon).length)return result('Undecided','lexical inflection review','Independent lemma also has a regular morphological base; review whether meaning is established independently (not a suffix-only exclusion)',meaning,source);
 // A dictionary lemma is independent evidence; suffix alone never excludes it.
 if(!senses.length){
  const bases=routineBases(word,sourceLexicon);const exceptions=ev?.exceptions??[];
  if(bases.length&&!exceptions.length)return result('Exclude','probable routine inflection','No independent lowercase WordNet lemma; mechanically related to '+bases.join(', ')+'; fallible morphology recommendation',meaning,source);
  if(exceptions.length)return result('Undecided','irregular form review','WordNet exception mapping exists; ordinary familiarity not established',meaning,source);
  return result('Undecided','lexical evidence missing','ENABLE alone does not establish ordinary meaning; not declared non-English',meaning,source);
 }
 if(/\b(plural|past tense|past participle|third.person)\b/i.test(best.gloss))return result('Undecided','lexical inflection review','Independent lemma describes an inflection; check lexicalized meaning or familiar irregular',meaning,source);
 if(ev.zipf===null||ev.zipf===undefined)return result('Undecided','frequency unknown','Independent lexical evidence; usage evidence unavailable',meaning,source);
 if(ev.zipf<2.5)return result('Undecided','uncommon vocabulary review','Independent lexical evidence; Zipf below provisional 2.5 screening threshold',meaning,source);
 return sensitiveSecondary?result('Include','ordinary dual-use word','Independent ordinary lowercase meaning and Zipf >= 2.5; sensitive secondary sense recorded, not a blanket exclusion',meaning,source):result('Include','lexical and frequency evidence','Independent lowercase WordNet lemma and Zipf >= 2.5; broad-vocabulary automatic proposal, not human review',meaning,source);
}
export function effectiveStatus(proposed,decision,structural=false){
 if(structural)return 'Integration issue';
 return decision||proposed;
}
export function makePopulation(words){
 const counts=Array.from({length:5},()=>new Map());const global=new Map();
 for(const w of words)for(let i=0;i<5;i++){counts[i].set(w[i],(counts[i].get(w[i])??0)+1);global.set(w[i],(global.get(w[i])??0)+1);}
 return {words,counts,global};
}
export function components(word,zipf,pop){
 const n=pop.words.length;
 const similar=pop.words.filter(w=>w!==word&&[...w].filter((c,i)=>c!==word[i]).length===1);
 // Laplace-smoothed per-position and marginal letter surprisal, average then /8 bits.
 const letterBits=[...word].map((c,i)=>(-Math.log2(((pop.counts[i].get(c)??0)+1)/(n+26))-Math.log2(((pop.global.get(c)??0)+1)/(5*n+26)))/2);
 const conventional=[...word].filter(c=>'AEIOU'.includes(c)).length;
 const yCount=[...word].filter(c=>c==='Y').length;
 // Y acts as a vowel only in words with no AEIOU, e.g. NYMPH, GLYPH.
 const effectiveVowels=conventional||(yCount?1:0);
 const vowelBurden=effectiveVowels===0?1:effectiveVowels===1?.5:effectiveVowels===2?0:effectiveVowels===3?.5:1;
 return {unfamiliarity:zipf==null?null:clamp((6-zipf)/4),competition:clamp(Math.log2(1+similar.length)/Math.log2(21)),letters:clamp(letterBits.reduce((a,b)=>a+b,0)/5/8),repeats:(5-new Set(word).size)/4,vowels:vowelBurden,similar_count:similar.length,similar_words:similar.join(' '),aeiou_count:conventional,y_count:yCount,effective_vowels:effectiveVowels};
}
export function totalScore(c){return c.unfamiliarity===null?null:Math.round(100*Object.entries(weights).reduce((sum,[k,v])=>sum+c[k]*v,0)*1e6)/1e6;}
export function assignTiers(rows){
 const ranked=rows.filter(r=>r.effective_status==='Include'&&r.total_score!==null).sort((a,b)=>a.total_score-b.total_score||(a.word<b.word?-1:a.word>b.word?1:0));
 ranked.forEach((r,i)=>{r.rank=i+1;r.provisional_tier=i<Math.floor(.3*ranked.length)?'Easy':i<Math.floor(.6*ranked.length)?'Medium':i<Math.floor(.8*ranked.length)?'Hard':'Expert';});
 return ranked;
}
