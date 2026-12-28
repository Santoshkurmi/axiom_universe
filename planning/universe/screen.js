'use strict'
const {worlds,plates}=atlas
const app=document.getElementById('app')
const fmt=n=>String(n).padStart(2,'0')
const escapeText=s=>String(s).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;')
const games=worlds.flatMap((w,i)=>w.families.flatMap((f,j)=>f.games.map(g=>({...g,w,i,f,j}))))
const byId=new Map(games.map(g=>[g.id,g]))
const storageKey='axiom-design-atlas-1'
const pins=new Set()
try{for(const id of JSON.parse(localStorage.getItem(storageKey)||'[]'))if(byId.has(id))pins.add(id)}catch{}
let randomId='',region=0,view='map',world=0,family=0,query='',filter='',page=0,temporary=false
const color=w=>'--accent:'+w.color
function nav(){
  document.getElementById('total').textContent=pins.size
  for(const item of document.querySelectorAll('nav button')){
    if(item.dataset.view===(view==='world'?'map':view)) item.setAttribute('aria-current','page')
    else item.removeAttribute('aria-current')
  }
}
function button(w,i){
  return `<button class="dest" style="${color(w)}" data-world="${i}"><span class="num">${fmt(i+1)}</span><span><b>${w.name}</b><small>${w.action}</small></span><span class="go" aria-hidden="true">↗</span></button>`
}
function mapView(){
  const p=plates[region], group=worlds.slice(region*3,region*3+3)
  app.innerHTML=`<div class="homehead"><h1>World atlas</h1><small>1,080 concepts</small></div>
  <div class="between region"><span class="kicker">Design atlas &nbsp; / &nbsp; 12 new worlds</span><div class="tabs" role="group" aria-label="Regions">${plates.map((a,i)=>`<button aria-pressed="${region===i}" data-region="${i}">${a.title}</button>`).join('')}</div></div>
  <div class="map"><div class="sky"><img alt="${group.map(w=>w.name).join(', ')} floating in the night sky" width="1774" height="887" src="${p.image}">
  ${group.map((w,j)=>`<button class="pin" style="${color(w)};--x:${w.stars[0]}%;--y:${w.stars[1]}%" data-world="${region*3+j}" aria-label="Explore ${w.name}"><span>${fmt(region*3+j+1)}</span></button>`).join('')}</div>
  <div class="mapcopy"><div class="kicker">Sky ${fmt(region+1)} &nbsp; / &nbsp; 04</div><h1>${p.title}</h1><p>${p.tag}.</p><span class="sm soft">1,080 game concepts<br>across four skies</span></div></div>
  <div class="between section"><h2>Choose a world</h2><button class="link" data-view="all">Browse all games →</button></div>
  <div class="destinations">${group.map((w,j)=>button(w,region*3+j)).join('')}</div>
  <div class="between bottom"><div><b>${region===0?'Try the first three decisions':'90 concepts in each world'}</b><br><small>${region===0?'Open a world to try a teaching example.':'Each world has ten families of nine games.'}</small></div>
  <button class="ghost" data-region="${(region+1)%4}">Next sky · ${plates[(region+1)%4].title} →</button></div>`
}
function card(g,detailed=false){
  const saved=pins.has(g.id)
  return `<article class="tile" id="${g.id}" style="${color(g.w)}">
  <div><span class="code">${g.id}　 ${detailed?g.w.name:g.f.title}</span><h3>${g.name}</h3></div>
  <button class="pin-save" aria-label="${saved?'Remove':'Save'} ${g.name}" aria-pressed="${saved}" data-pin="${g.id}">${saved?'★':'☆'}</button>
  <p>${g.act}</p><div class="twist"><strong>Next run</strong> &nbsp;${g.twist}</div>
  ${detailed?`<details><summary>${g.f.title}</summary><p class="sm">Vary ${g.f.vary}. ${g.f.check}</p><button class="link" data-world="${g.i}" data-fam="${g.j}">See family →</button></details>`:''}
  </article>`
}
function worldView(){
  const w=worlds[world], art=plates[w.region].image
  const pos=['29% 1%','57% 93%','100% 12%'][world%3]
  app.innerHTML=`<div class="between" style="padding-block:12px"><button class="link" data-view="map">← ${plates[region].title}</button><button class="link" data-world="${(world+1)%12}">Next world →</button></div>
    <div class="world-hero"><div class="art" style="background-image:url('${art}');background-position:${pos}"></div>
    <div class="brief"><div class="kicker">World ${fmt(world+1)} · 90 concepts</div>
    <h1>${w.name}</h1><p>${w.premise}</p><b>${w.touch}</b>
    <div class="flex"><button class="cta" data-jump="${world<3?'try':'families'}">${world<3?'Try the decision':'Browse families'} ↓</button>${world<3?'<button class="link" data-jump="families">90 games</button>':''}</div>
    </div></div>
    <details class="chapter"><summary>Visual direction &amp; first lesson</summary><section><p>${w.scene}</p><p>${w.teaching}</p><strong>Design check</strong><p>${w.risk}</p></section></details>
    ${world<3?'<section class="demo box" id="try"></section>':''}
    <div id="families" class="between section"><h2>Game families</h2><span class="tag">10 × 9</span></div>
    <div class="family-list" role="group" aria-label="Game family">${w.families.map((f,j)=>`<button class="chip" data-family="${j}">${fmt(j+1)}　${f.title}</button>`).join('')}</div>
    <section id="family-panel" aria-live="polite"></section>
    <div class="between bottom"><button class="ghost" data-jump="families">↑ All families</button><button class="ghost" data-view="map">World map</button></div>`
  if(world<3)demo(world)
  familyView()
}
function familyView(){
  const f=worlds[world].families[family]
  document.querySelectorAll('[data-family]').forEach(b=>b.setAttribute('aria-pressed',+b.dataset.family===family))
  document.getElementById('family-panel').innerHTML=`<div class="family"><h3>${f.title}</h3><p><strong>Generate with</strong> &nbsp;${f.vary}.</p><p><strong>Check</strong> &nbsp;${f.check}</p></div><div class="tiles">${f.games.map(g=>card(byId.get(g.id))).join('')}</div>`
}
function library(){
  const keep=view==='pins'
  app.innerHTML=`<div class="intro"><div class="kicker">${keep?'Your shortlist':'12 worlds • 120 families'}</div>
    <h1>${keep?'Saved concepts':'1,080 game concepts'}</h1>
    <p>${keep?'Star any concept to compare it here. '+(temporary?'Picks last for this session.':'Picks stay in this browser when local storage is available.'):'Search by action, world or ID. Each card proposes a game and a way to change the next run.'}</p></div>
    <div class="tools"><input type="search" id="search" aria-label="Search concepts" placeholder="Search a game, action or ID…" value="${escapeText(query)}">
    <select aria-label="World filter" id="worldfilter"><option value="">All worlds</option>${worlds.map(w=>`<option value="${w.code}" ${w.code===filter?'selected':''}>${w.name}</option>`).join('')}</select>
    <button data-random class="ghost">Surprise me</button></div>
    <div class="between"><span id="count" role="status"></span><button class="link" data-clear>Clear filters</button></div>
    <div class="tiles" id="results"></div><div class="pagination" id="pager"></div>`
  document.getElementById('search').oninput=e=>{query=e.target.value;page=0;results()}
  document.getElementById('worldfilter').onchange=e=>{filter=e.target.value;page=0;results()}
  results()
}
function matching(){
  const terms=query.toLowerCase().trim().split(/\s+/)
  return games.filter(g=>(view!=='pins'||pins.has(g.id))&&(!filter||g.w.code===filter)&&terms.every(t=>
    [g.id,g.w.name,g.name,g.act,g.twist,g.f.title].join(' ').toLowerCase().includes(t)))
}
function results(){
  const data=matching(), size=12, pages=Math.ceil(data.length/size)
  page=Math.max(0,Math.min(page,pages-1))
  const offset=page*size
  document.querySelector('[data-random]').disabled=data.length===0
  document.getElementById('count').textContent=data.length?`${offset+1}–${Math.min(data.length,offset+size)} of ${data.length.toLocaleString('en-US')}`:(view==='pins'&&!pins.size?'Your shortlist is empty.':'No matches. Try a different action.')
  document.getElementById('results').innerHTML=data.slice(offset,offset+size).map(g=>card(g,true)).join('')
  document.getElementById('pager').innerHTML=pages>1?`<button class="ghost" data-page="${page-1}" ${page===0?'disabled':''}>Previous</button><span>${page+1} / ${pages}</span><button class="ghost" data-page="${page+1}" ${page===pages-1?'disabled':''}>Next</button>`:''
}
function planView(){
  app.innerHTML='<div class="intro"><span class="kicker">Product plan • Proposal</span><h1>From one harbor to twelve new worlds</h1><p>Keep existing saves. Start with three new games. Decide what earns a permanent place through play.</p></div>'
  app.append(document.getElementById('chapters').content.cloneNode(true))
}
function show(next){
  view=next;app.style.setProperty('--accent',view==='world'?worlds[world].color:'#ffda94')
  if(next==='map')mapView()
  else if(next==='world')worldView()
  else if(next==='plan')planView()
  else library()
  nav();window.scrollTo(0,0);app.focus({preventScroll:true})
}
function jump(id){document.getElementById(id)?.scrollIntoView({block:'start'})}
document.addEventListener('click',e=>{
  const b=e.target.closest('button')
  if(!b||b.disabled)return
  const d=b.dataset
  if('view' in d){randomId='';query='';filter='';page=0;show(d.view)}
  else if('region' in d){region=+d.region;show('map');document.querySelector('.tabs [aria-pressed=true]').focus({preventScroll:true})}
  else if('world' in d){world=+d.world;region=Math.floor(world/3);family=+(d.fam||0);show('world');if('fam' in d)jump('family-panel')}
  else if('family' in d){family=+d.family;familyView();jump('family-panel')}
  else if('jump' in d)jump(d.jump)
  else if('pin' in d){
    const id=d.pin
    if(pins.has(id))pins.delete(id);else pins.add(id)
    try{localStorage.setItem(storageKey,JSON.stringify([...pins]))}catch{temporary=true}
    if(view==='pins')results()
    else{b.setAttribute('aria-pressed',pins.has(id));b.setAttribute('aria-label',(pins.has(id)?'Remove ':'Save ')+byId.get(id).name);b.textContent=pins.has(id)?'★':'☆'}
    nav()
  }else if('page' in d){page=+d.page;results();jump('count')}
  else if('clear' in d){query='';filter='';page=0;library()}
  else if('random' in d){if(query===randomId)query='';const matches=matching();const g=matches[Math.floor(Math.random()*matches.length)];if(g){randomId=g.id;query=g.id;document.getElementById('search').value=query;page=0;results()}}
})

function demo(i){
  const w=worlds[i], game=w.families[0].games[0]
  const host=document.getElementById('try')
  host.innerHTML=`<div class="field"></div><div class="explain">
   <div class="kicker">Teaching case · ${game.id}</div><h2>${game.name}</h2>
   <p>${['Catch the capsule at the same port. Your launcher takes two beats to arrive.',
    'Three animals rise when shaded. Cover all three gaps with one tree and a two-gap canopy.',
    'One shared track. Local needs 3 beats, express needs 1 and is ready at beat 1. Meet both deadlines.'][i]}</p>
   <div class="choices" id="primary"></div><div class="choices" id="secondary"></div>
   <label><input type="checkbox" id="flip"> ${['Reverse the capsule','Move tree shade to A','Change both deadlines'][i]}</label>
   <output aria-live="polite"></output></div>`
  let a=0,b=0,flip=false
  const field=host.querySelector('.field'),out=host.querySelector('output')
  const row=(id,label,list,set)=>{
    const block=host.querySelector('#'+id)
    if(!list.length){block.remove();return}
    block.innerHTML='<span>'+label+'</span>'+list.map((s,k)=>`<button aria-pressed="${k===0}">${s}</button>`).join('')
    const btns=[...block.querySelectorAll('button')]
    btns.forEach((btn,j)=>btn.onclick=()=>{set(j);btns.forEach((el,k)=>el.setAttribute('aria-pressed',j===k));draw()})
  }
  row('primary',['Rail','Shade','First'][i],[['Port 4','Port 7'],['A + B','B + C'],['Local','Express']][i],k=>a=k)
  row('secondary','Wait',['0','1','2'].filter(()=>i===0),k=>b=k)
  host.querySelector('#flip').onchange=e=>{flip=e.target.checked;draw()}
  function draw(){
    const {svg,result,win}=scenario(i,a,b,flip)
    field.innerHTML=svg
    out.textContent=result;out.style.borderColor=win?'#7be8bc':'#ffab95'
  }
  draw()
}
show('map')
