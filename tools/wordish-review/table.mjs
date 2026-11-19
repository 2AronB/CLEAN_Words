// RFC-style quoted CSV/TSV, including embedded newlines and Excel UTF-8 BOM.
export const safe=s=>/^[=+@'\-\t\r]/.test(String(s))?"'"+s:String(s??'');
export function encode(rows,columns,delimiter='\t'){
 const cell=v=>'"'+safe(v).replaceAll('"','""')+'"';
 return '\uFEFF'+[columns,...rows.map(r=>columns.map(c=>r[c]??''))].map(r=>r.map(cell).join(delimiter)).join('\r\n')+'\r\n';
}
export function decode(text){
 text=text.replace(/^\uFEFF/,'');const delimiter=text.split(/\r?\n/,1)[0].includes('\t')?'\t':',';
 const records=[];let row=[],cell='',quoted=false;
 for(let i=0;i<text.length;i++){const c=text[i];if(c==='"'){if(quoted&&text[i+1]==='"'){cell+='"';i++;}else quoted=!quoted;}
 else if(!quoted&&(c===delimiter||c==='\n'||c==='\r')){row.push(cell);cell='';if(c!==delimiter){if(c==='\r'&&text[i+1]==='\n')i++;if(row.some(Boolean))records.push(row);row=[];}}
 else cell+=c;}
 if(quoted)throw Error('Unclosed quote');if(cell||row.length){row.push(cell);records.push(row);}
 if(!records.length)throw Error('Empty table');const columns=records.shift();if(new Set(columns).size!==columns.length)throw Error('Duplicate columns');
 return records.map(r=>{if(r.length!==columns.length)throw Error('Column count mismatch');return Object.fromEntries(columns.map((k,i)=>[k,r[i].replace(/^'(?=[=+@'\-\t\r])/,'')]));});
}
