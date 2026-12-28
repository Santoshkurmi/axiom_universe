import { readFileSync, writeFileSync, readdirSync, mkdirSync } from 'node:fs'
import { fileURLToPath } from 'node:url'
import assert from 'node:assert/strict'
import {execFileSync} from 'node:child_process'
import { regions, worlds } from './worlds.mjs'

process.chdir(fileURLToPath(new URL('.',import.meta.url)))
const read = path => readFileSync(path,'utf8')
const names = new Set(), actions = new Set(), ids = new Map(), familyNames = new Set()
const files = readdirSync('catalog').filter(x=>x.endsWith('.txt')).sort()
const norm = text => text.normalize('NFKC').toLowerCase().replace(/[^a-z0-9]+/g,'')
assert.equal(worlds.length,12)
assert.equal(files.length,worlds.length)
assert.equal(regions.length,4)
const plates = regions.map(([title,tag,slug])=>({
  title,tag,slug, image:'data:image/webp;base64,' + readFileSync('art/'+slug+'.webp').toString('base64')
}))
for(const [i,w] of worlds.entries()){
  const file=files[i]
  assert(file.startsWith(String(i+1).padStart(2,'0')+'-'))
  assert.equal(w.stars.length,2)
  const data=read('catalog/'+file).trim().split(/\r?\n/)
  assert.equal(data.length,100,file)
  w.region=Math.floor(i/3)
  w.families=[]
  w.file=file
  let local=0
  data.forEach((row,j)=>{
    const cols=row.split('|').map(s=>s.trim())
    const label=file+' line '+(j+1)
    assert.equal(cols.length,3,label)
    assert(cols.every(v=>v.length>1 && !/[<>]/.test(v)),label)
    assert.equal(cols[0].startsWith('#'),j%10===0,label)
    if(j%10===0){
      const title=cols[0].slice(1)
      assert(!familyNames.has(norm(title)),label+' duplicate '+title)
      familyNames.add(norm(title))
      w.families.push({title,vary:cols[1],check:cols[2],games:[]})
      return
    }
    const [name,act,twist]=cols
    const id=w.code+'-'+String(++local).padStart(2,'0')
    assert(!ids.has(id),label)
    assert(!names.has(norm(name)),label+' duplicate '+name)
    assert(!actions.has(norm(act)),label+' duplicate action')
    assert(act.split(' ').length>=5 && twist.split(' ').length>=3,label)
    names.add(norm(name));actions.add(norm(act));ids.set(id,name)
    w.families.at(-1).games.push({id,name,act,twist})
  })
  assert(w.families.every(f=>f.games.length===9))
}
assert.equal(ids.size,1080)
const plan=read('plan.md')
for(const [,id] of plan.matchAll(/\b([A-Z]{2}-[0-9]{2})\b/g))assert(ids.has(id),id)
for(const [,id,name] of plan.matchAll(/\b([A-Z]{2}-[0-9]{2}) ([A-Z][^|\n]*?)(?= and [A-Z]{2}-| \|)/g))
  assert.equal(ids.get(id),name,id)
console.log('Validated',plates.length,'regions,',worlds.length,'worlds,',familyNames.size,'families,',ids.size,'IDs,',names.size,'titles,',actions.size,'action statements.')
const output='../../build/universe'
mkdirSync(output,{recursive:true})
const esc = s=>s.replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;')
function intro(md) {
  return esc(md).replace(/\*\*(.+?)\*\*/g,'<strong>$1</strong>').replace(/\*([^*]+)\*/g,'<em>$1</em>')
    .replace(/`([^`]+)`/g,'<code>$1</code>').replace(/\[([^\]]+)\]\([^)]+\)/g,'$1')
}
function reader(md) {
  const chapters = md.split(/^## /m).slice(1,-1)
  return chapters.map((chunk,i)=>{
    const [title,...lines]=chunk.trim().split('\n')
    let html='',table=false,list=''
    const close=()=>{ if(table)html+='</tbody></table></div>'; if(list)html+='</'+list+'>';table=false;list='' }
    for(const row of lines.map(x=>x.trim())){
      if(!row){close();continue}
      if(row.startsWith('|')){
        if(row.startsWith('|---'))continue
        const cells=row.slice(1,-1).split('|').map(s=>intro(s.trim()))
        if(!table){ table=true;html+='<div class="scroll"><table><thead><tr><th>'+cells.join('</th><th>')+'</th></tr></thead><tbody>' }
        else html+='<tr><td>'+cells.join('</td><td>')+'</td></tr>'
      }else if(row.startsWith('### ')){close();html+='<h3>'+intro(row.slice(4))+'</h3>'}
      else if(/^(- |\d+\. )/.test(row)){
        if(!list){ list=row.startsWith('-')?'ul':'ol';html+='<'+list+'>' }
        html+='<li>'+intro(row.replace(/^(- |\d+\. )/,''))+'</li>'
      }else{close(); html+='<p>'+intro(row)+'</p>'}
    }
    close()
    return '<details class="chapter" '+(i===0?'open':'')+'><summary>'+esc(title)+'</summary><section>'+html+'</section></details>'
  }).join('')
}
const model=JSON.stringify({plates,worlds}).replaceAll('<','\\u003c')
const assemble=(template,js,json=model)=>read(template).replace('<!--PLAN-->',()=>reader(plan))
  .replace('/*ATLAS_DATA*/',()=>json).replace('/*ATLAS_SCRIPT*/',()=>read('diagrams.js')+'\n'+read(js))
writeFileSync('index.html',assemble('screen.html','screen.js'))
// JPEG allows Chromium to embed the four paintings directly in the PDF.
const printPlates=process.argv.includes('--compact')?plates.map(p=>({
  ...p,image:'data:image/jpeg;base64,'+execFileSync('magick',['-limit','thread','1','art/'+p.slug+'.webp','-quality','92','jpeg:-']).toString('base64')
})):plates
writeFileSync(output+'/print.html',assemble('paper.html','paper.js',JSON.stringify({plates:printPlates,worlds}).replaceAll('<','\\u003c')))
const csv=['id,world,family,title,action_and_goal,replay_variation,family_inputs,review_check']
for(const w of worlds) for(const f of w.families) for(const g of f.games){
  csv.push([g.id,w.name,f.title,g.name,g.act,g.twist,f.vary,f.check].map(x=>'"'+x.replaceAll('"','""')+'"').join(','))
}
writeFileSync(output+'/axiom-1080.csv','\uFEFF'+csv.join('\r\n')+'\r\n')
