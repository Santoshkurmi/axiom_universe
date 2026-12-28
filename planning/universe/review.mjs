import {spawn} from 'node:child_process'
import fs from 'node:fs'
import {fileURLToPath,pathToFileURL} from 'node:url'
import {resolve,dirname} from 'node:path'
// Run only against the separately generated design documents. No Android app,
// Rust binary, test suite, production browser profile or network service is used.
process.chdir(resolve(dirname(fileURLToPath(import.meta.url)), '../..'))
const out='build/universe/'
const chrome=process.env.CHROME_BIN || 'chromium'
if(!['pdf','screen'].includes(process.argv[2]))throw Error('Choose pdf or screen')
const profile=fs.mkdtempSync(resolve(out,'preview-'))
const browser=spawn(chrome,['--headless','--remote-debugging-pipe','--disable-gpu','--disable-background-networking','--user-data-dir='+profile,'--disable-extensions','--hide-scrollbars','about:blank'],{stdio:['ignore','ignore','ignore','pipe','pipe']})
const pending=new Map()
let id=0,sessionId,buf='',errors=[]
browser.once('exit',()=>fs.rmSync(profile,{recursive:true,force:true}))
browser.stdio[4].setEncoding('utf8')
browser.stdio[4].on('data',data=>{
  buf+=data
  const messages=buf.split('\0')
  buf=messages.pop()
  for(const msg of messages){
    const r=JSON.parse(msg)
    if(r.method==='Runtime.exceptionThrown'){errors.push(r.params);console.error(r.params)}
    const ok=pending.get(r.id)
    if(ok){ok(r);pending.delete(r.id)}
  }
})
async function call(method,params={}){
 const r=await new Promise(ok=>{
   pending.set(++id,ok)
   browser.stdio[3].write(JSON.stringify({id,method,params,sessionId})+'\0')
 })
 if(r.error)throw Error(JSON.stringify(r.error))
 return r.result
}
async function ev(expression){
 const r=await call('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true})
 if(r.exceptionDetails)throw Error(r.exceptionDetails.exception?.description||r.exceptionDetails.text)
 return r.result.value
}
const wait=n=>new Promise(ok=>setTimeout(ok,n))
async function size(width,height){ await call('Emulation.setDeviceMetricsOverride',{width,height,deviceScaleFactor:1,mobile:false}) }
async function load(path){
 await call('Page.navigate',{url:pathToFileURL(resolve(path)).href})
 for(let n=0;n<100;n++){
   if(await ev('document.readyState==="complete" && document.URL!=="about:blank"'))break
   await wait(50)
 }
 await ev('Promise.all([...document.images].map(i=>i.decode())).then(()=>true)')
}
async function shot(name){
 await wait(120)
 let r=await call('Page.captureScreenshot',{format:'png',fromSurface:true})
 fs.writeFileSync(out+name+'.png',Buffer.from(r.data,'base64'))
}
const timer=setTimeout(()=>{browser.kill();process.exit(1)},90000)
try{
 const {targetId}=await call('Target.createTarget',{url:'about:blank'})
 sessionId=(await call('Target.attachToTarget',{targetId,flatten:true})).sessionId
 await call('Page.enable')
 await call('Runtime.enable')
 if(process.argv[2]==='pdf'){
   await size(794,1123)
   await call('Emulation.setEmulatedMedia',{media:'print'})
   await load(out+'print.html')
   const info=await ev('window.ready')
   console.log(info)
   const badLinks=await ev('[...document.links].filter(a=>!document.getElementById(a.hash.slice(1))).length')
   if(!info||info.overflow.length||info.rows!==1080||badLinks)throw Error('Print validation failed')
   const pdf=await call('Page.printToPDF',{printBackground:true,preferCSSPageSize:true,generateDocumentOutline:true})
   fs.writeFileSync(out+'AXIOM-Universe.pdf',Buffer.from(pdf.data,'base64'))
 }else{
   await size(390,844)
   await load('planning/universe/index.html')
   console.log('Entries',await ev('games.length'))
   await shot('mobile-map')
   await ev('document.querySelector("[data-world]").click()')
   await shot('pilot')
   await ev('jump("try")')
   await shot('orbit')
   await ev('world=1;show("world");jump("try")')
   await shot('garden')
   await ev('world=2;show("world");jump("try")')
   await shot('railway')
   await ev('document.querySelector("[data-view=all]").click()')
   await shot('catalog')
   await ev('document.querySelector("[data-view=plan]").click()')
   await shot('plan')
   for(const w of [320,360,412,768,1200]){
     await size(w,860)
     const result=await ev(`(()=>{
       const issues=[],check=(tag)=>{if(document.documentElement.scrollWidth>innerWidth+1)issues.push(tag)}
       for(let i=0;i<4;i++){
         region=i;show('map');check('map '+i)
         if(document.querySelectorAll('.pin').length!==3)issues.push('pins')
         for(const p of document.querySelectorAll('.pin')){
           const r=p.getBoundingClientRect()
           if(r.x<0||r.right>innerWidth)issues.push('pin clipped')
         }
       }
       for(let i=0;i<12;i++){
          world=i;region=Math.floor(i/3);family=0;show('world');check('world '+i)
          if(i<3){
             const primary=[...document.querySelectorAll('#primary button')],sec=[...document.querySelectorAll('#secondary button')],flip=document.querySelector('#flip'),out=document.querySelector('output')
             const wins=[]
             for(let rev=0;rev<2;rev++){
              if(rev)flip.click()
              let matches=[]
              for(const [idx,a] of primary.entries())for(const [k,b] of (sec.length?sec:[null]).entries()){
               a.click();if(b)b.click()
               if(/^(Caught!|Bridge complete|Both on time)/.test(out.textContent))matches.push([idx,k])
              }
              wins.push(matches)
             }
             if(JSON.stringify(wins)!==JSON.stringify([[[[0,1]],[[1,0]]],[[[0,0]],[[1,0]]],[[[1,0]],[[0,0]]]][i]))issues.push(['worked pair',i,wins])
          }
          for(let j=0;j<10;j++){
           family=j;familyView();check('family '+i+' '+j)
           if(document.querySelectorAll('.tile').length!==9)issues.push('tiles')
          }
       }
       query='';filter='';page=0;show('all')
       for(let i=0;i<90;i++){ page=i;results();check('page '+i);if(document.querySelectorAll('.tile').length!==12)issues.push('page size') }
       for(const w of worlds){filter=w.code;page=0;results();if(matching().length!==90)issues.push(['filter',w.code])}
       filter='';query='GD-01';page=0;results()
       if(document.querySelectorAll('.tile').length!==1||!document.getElementById('GD-01'))issues.push('ID')
       document.querySelector('[data-pin]').click()
       document.querySelector('[data-view=pins]').click()
       if(!document.getElementById('GD-01'))issues.push('bookmark')
       document.querySelector('[data-pin]').click()
       query='';show('plan')
       for(const c of document.querySelectorAll('details'))c.open=true
       check('plan')
       return {width:innerWidth,issues}
      })()`)
     console.log(JSON.stringify(result))
     if(result.issues.length)throw Error('Catalog review failed')
   }
 }
 if(errors.length)throw Error('browser exceptions')
}finally{clearTimeout(timer);browser.kill()}
