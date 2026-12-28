// The same discrete examples are used on screen and in the printable worked pairs.
function scenario(i,a,b,flip){
    let parts='',result='',win=false
    const accent=worlds[i].color,dim='#8591b6',white='#fff2d2',ink='#0a1024',yes='#7be8bc',no='#ffab95'
    function circle(x,y,r,fill,stroke='none',width=1){parts+=`<circle cx="${x}" cy="${y}" r="${r}" fill="${fill}" stroke="${stroke}" stroke-width="${width}"/>`}
    function line(x,y,u,v,c,width,dash=''){parts+=`<line x1="${x}" y1="${y}" x2="${u}" y2="${v}" stroke="${c}" stroke-width="${width}" stroke-dasharray="${dash}"/>`}
    function text(x,y,s,fill=white,size=13){parts+=`<text text-anchor="middle" x="${x}" y="${y}" font-size="${size}" font-family="system-ui,sans-serif" font-weight="600" fill="${fill}">${s}</text>`}
    function box(x,y,ww,hh,c,r=5){parts+=`<rect x="${x}" y="${y}" width="${ww}" height="${hh}" rx="${r}" fill="${c}"/>`}
    if(i===0){
      const t=b+2, port=[4,7][a], end=(1+(flip?-t:t)+8)%8
      win=end===port
      const point=(k,r)=>[180+r*Math.sin(Math.PI*k/4),120-r*Math.cos(Math.PI*k/4)]
      circle(180,120,88,'#161e38','#47547b',1.5)
      const [xx,yy]=point(port,88)
      line(...point(port,46),xx,yy,accent,3,'5 5')
      for(let j=0;j<=t;j++){
        const [x,y]=point(1+(flip?-j:j),88)
        if(j<t){const [u,v]=point(1+(flip?-j-1:j+1),88);line(x,y,u,v,yes,2)}
      }
      for(let k=0;k<8;k++){
        const [x,y]=point(k,88)
        circle(x,y,16,k===end?yes:ink,k===port?accent:dim,k===port?4:1)
        text(x,y+5,k,k===end?ink:white,14)
      }
      text(180,111,'Beat '+t,white,15);text(180,131,flip?'↺ Reverse':'↻ Forward',yes)
      text(180,152,'Rail '+port,accent)
      result=(win?'Caught! ':'Miss. ')+'At beat '+t+' the capsule reaches port '+end+' and your catcher reaches port '+port+'.'
    }else if(i===1){
      const tree=flip?0:2, left=a
      const lit=[0,1,2].map(k=>k===tree||k===left||k===left+1)
      win=lit.every(Boolean)
      box(0,80,360,110,'#113749',0)
      for(let k=0;k<3;k++){
        const x=96+84*k
        text(x,36,'ABC'[k],white,17)
        box(x-35,82,70,105,lit[k]?'#235557':'#695037',0)
        if(k===tree){
          box(x-4,65,8,22,'#cd9e65')
          for(const dx of [-12,0,12])circle(x+dx,dx===0?54:62,14,'#fa9d97')
        }
        const y=lit[k]?125:161
        circle(x+26,y-1,7,yes)
        for(const dx of [-13,13])for(const dy of [-16,16])circle(x+dx,y+dy,4,yes)
        circle(x,y,21,'#276f6b',yes,2)
        parts+=`<path d="M${x} ${y-16} l15 16 -15 15 -15 -15 Z" fill="#56bc99" stroke="${white}"/>`
        text(x,213,lit[k]?'Raised':'Gap',lit[k]?yes:no)
      }
      box(60+84*left,52,156,22,'#b4ebe1')
      text(138+84*left,68,'Canopy',ink)
      box(0,95,49,67,'#86755b');box(311,95,49,67,'#86755b')
      line(20,125,340,125,win?white:dim,2,'6 5')
      result=win?'Bridge complete. All three shells touch the path.':'The walker waits. Gap '+ 'ABC'[lit.indexOf(false)] +' is still in sunlight.'
    }else{
      const local=a===0?[0,3]:[2,5], express=a===0?[3,4]:[1,2]
      const due=flip?[3,4]:[5,2]
      win=local[1]<=due[0]&&express[1]<=due[1]
      const x=k=>75+k*50
      text(180,28,'One shared track',white,15)
      for(let k=0;k<=5;k++){line(x(k),62,x(k),181,'#3e496a',1);text(x(k),54,k)}
      for(const [n,range] of [local,express].entries()){
        const y=75+n*58,c=[accent,'#8ccdfb'][n]
        text(37,y+19,n?'Express':'Local',white,13)
        box(x(range[0])+1,y,(range[1]-range[0])*50-2,29,c)
        text((x(range[0])+x(range[1]))/2,y+20,range.join('–'),ink,13)
        line(x(due[n]),y-6,x(due[n]),y+37,range[1]<=due[n]?yes:no,3)
      }
      text(180,209,'Due by    Local '+due[0]+'    /    Express '+due[1])
      result=(win?'Both on time. ':local[1]>due[0]?'Local is late. ':'Express is late. ')+'Local clears at '+local[1]+', express at '+express[1]+'.'
    }
    const svg=`<svg viewBox="0 0 360 240" width="100%" role="img" aria-label="${result}">${parts}</svg>`
    return {svg,result,win}
}
