'use strict'
const {worlds,plates}=atlas
const root=document.getElementById('pages')
const img=i=>`<img src="${plates[i].image}" alt="">`
const num=n=>String(n).padStart(2,'0')
const chapters=[...document.getElementById('chapters').content.querySelectorAll('.chapter')].map(d=>({title:d.querySelector('summary').textContent,body:[...d.querySelector('section').children]}))
const chapter=i=>chapters[i].body.map(n=>n.outerHTML).join('')
const parts=i=>{
  const a=['']
  for(const node of chapters[i].body){
    if(node.tagName==='H3')a.push('')
    else a[a.length-1]+=node.outerHTML
  }
  return a
}
const page=(id,section,body,style='reader',hue='#ffda94')=>{
  const el=document.createElement('article')
  el.id=id;el.className=style;el.style.setProperty('--hue',hue)
  el.innerHTML=`<header><a href="#contents">✦　AXIOM　 /　 UNIVERSE</a><span>${section}</span></header><div class="content">${body}</div><footer><a href="#contents">World index　↗</a><span>Design proposal　 /　 ${String(root.children.length+1).padStart(3,'0')}</span></footer>`
  root.append(el)
  return el
}
page('cover','28 December 2026',
  `<div class="poster">${img(0)}<b>AXIOM<br>Universe</b></div><div class="k">Expansion plan　 /　 Design atlas</div>
  <h1>A thousand ways<br>to play</h1><p>Catch a capsule. Guide a herd. Decide which train waits. A plan for turning one harbor into a universe of different games.</p>
  <div class="metrics"><span><b>12</b>new worlds</span><span><b>120</b>families</span><span><b>1,080</b>game concepts</span></div>`,'cover')
const toc=page('contents','Reading guide','','contents')
const sheets=[]
function section(title,body,label='Product plan',display=title){
  const id='chapter'+sheets.length
  if(display)sheets.push([id,display,root.children.length+1])
  page(id,label,`<div class="k">${label}</div><h2>${title}</h2>${body}`)
}
section('Keep the harbor. Open the sky.',chapter(0)+'<h3>What the player sees</h3>'+chapter(1),'01　 /　 Purpose','The opening minute')
const pilots=parts(3)
for(let i=0;i<3;i++){
  const w=worlds[i],g=w.families[0].games[0]
  const choices=[[[0,1],[1,0]],[[0,0],[1,0]],[[1,0],[0,0]]][i]
  const labels=[['Clockwise · Wait 1 · Rail 4','Reverse · Launch now · Rail 7'],['Tree over C · Shade A + B','Tree over A · Shade B + C'],['Hold for the express','Local first']][i]
  const diagrams=choices.map(([a,b],flip)=>{
    const scene=scenario(i,a,b,!!flip)
    if(!scene.win)throw Error('Invalid worked example')
    return `<div><b>${labels[flip]}</b>${scene.svg}</div>`
  }).join('')
  section(g.name,`<div class="worked">${diagrams}</div>`+pilots[i+1],g.id+'　 /　 First playable')
}
section('The next nine signatures',pilots[4]+'<div class="note">Prototype in groups of three. Look for a new action that players can explain after one attempt. Keep each unbuilt world out of the live game selector.</div>','02　 /　 Selection','Nine follow-up pilots')
const replay=parts(4)
section('Design for replay',replay[0]+replay[1],'03　 /　 Generation')
section('Build a challenge',replay[2],'03　 /　 Generation')
section('Proof, variety and pacing',replay[3]+'<h3>Variety and pacing</h3>'+replay[4],'03　 /　 Generation')
section('What counts as a different game?',chapter(5),'04　 /　 Editorial review','Distinctness review')
section('The traveling observatory',chapter(6),'05　 /　 Art and interaction','Visual direction')
const engineering=parts(7)
section('A home for different rules',engineering[0],'06　 /　 Engineering','Technical boundaries')
section('Migrating from Wake',engineering[1]+'<h3>Future test plan</h3>'+engineering[2],'06　 /　 Engineering')
const release=parts(8)
const delivery=document.createElement('div')
delivery.innerHTML=release[0]
const tables=delivery.querySelector('table')
const early=tables.cloneNode(true),late=tables.cloneNode(true)
early.querySelectorAll('tbody tr').forEach((tr,i)=>{if(i>=6)tr.remove()})
late.querySelectorAll('tbody tr').forEach((tr,i)=>{if(i<6)tr.remove()})
section('First delivery sequence',delivery.querySelector('p').outerHTML+early.outerHTML+delivery.lastElementChild.outerHTML,'07　 /　 Production','Phases 27–32')
section('Expanding the catalog',late.outerHTML+'<div class="note">The first 120 games represent one seed concept per family. Prefer pilot evidence and team capacity over a fixed release date. The connected track can proceed on its own schedule.</div>','07　 /　 Production','Phases 33–38')
section('How to earn expansion',release[1]+'<h3>Content review card</h3>'+release[2],'07　 /　 Production','Evidence and review')
const entries=[]
for(const [i,w] of worlds.entries()){
  const first=root.children.length+1
  entries.push(`<a class="entry" href="#${w.code}"><b>${w.code}</b><strong>${w.name}</strong><span>${w.action}</span><em>${first}</em></a>`)
  const list=w.families.map((f,j)=>`<a href="#${w.code}-${j}"><i>${first+j+1}</i> ${f.title}</a>`).join('')
  page(w.code,plates[w.region].title+'　 /　 '+num(i+1),`
    <div class="poster">${img(w.region)}<span class="locator" style="left:${w.stars[0]}%;top:${w.stars[1]}%">${num(i+1)}</span><b>World ${num(i+1)}<br>${w.code}</b></div>
    <div class="k">First interaction　 /　 ${w.action}</div><h2>${w.name}</h2>
    <p>${w.premise} ${w.touch}</p><p><strong>Scene</strong>　${w.scene}</p>
    <p><strong>Teaching</strong>　${w.teaching}</p><p><strong>Check</strong>　${w.risk}</p><div class="families">${list}</div>`,'world',w.color)
  for(const [j,f] of w.families.entries()){
    page(w.code+'-'+j,w.name+'　 /　 '+num(j+1),`<div class="k"><a href="#${w.code}">←　${w.name}</a>　 /　 ${f.games[0].id} – ${f.games.at(-1).id}</div>
      <h2>${f.title}</h2><div class="note"><strong>Generation inputs</strong>　Vary ${f.vary}.</div>
      <div class="row labels"><span>Concept</span><span>What you do</span><span>Change on replay</span></div>
      ${f.games.map(g=>`<div class="row"><span><small>${g.id}</small><b>${g.name}</b></span><span>${g.act}</span><span>${g.twist}</span></div>`).join('')}
      <div class="foot"><strong>Acceptance check</strong>　${f.check}</div>`,'family')
  }
}
toc.querySelector('.content').innerHTML=`<div class="k">Contents　 /　 ${root.children.length} pages</div><h2>Find your starting point</h2>
<p>Tap a chapter or world to jump to it. Each game has a code, a goal and a replay variation.</p>
<div class="pages">${sheets.map(([id,name,n])=>`<a href="#${id}">${name}<b>${n}</b></a>`).join('')}</div>
<h3>Worlds　 /　 90 concepts each</h3>${entries.join('')}
<div class="note">1,080 proposed games. Wake remains separate in the Android prototype.</div>`
function layout(){
  const pages=[...root.children]
  const overflow=p=>p.querySelector('footer').getBoundingClientRect().bottom > p.getBoundingClientRect().bottom-32
  for(const p of pages){
    if(overflow(p))p.classList.add('tight')
    if(overflow(p))p.classList.add('dense')
  }
  return {pages:pages.length,overflow:pages.filter(overflow).map(p=>p.id),tight:pages.filter(p=>p.classList.contains('tight')).map(p=>p.id),rows:document.querySelectorAll('.family .row:not(.labels)').length}
}
window.ready=Promise.all([document.fonts.ready,...[...document.images].map(i=>i.decode())]).then(layout)
