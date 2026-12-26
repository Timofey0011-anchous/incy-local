const fs=require('fs'),net=require('net'),http=require('http'),crypto=require('crypto'),assert=require('assert/strict'),dgram=require('dgram')
const {spawn}=require('child_process'),delay=n=>new Promise(r=>setTimeout(r,n))
let c=JSON.parse(fs.readFileSync('test.json')), mixed=c.inbounds.find(i=>i.protocol==='mixed')
assert.equal(mixed.listen,'127.0.0.1');assert.equal(mixed.settings.auth,'password');assert.equal(mixed.settings.udp,true)
const user=crypto.randomBytes(10).toString('hex'),pass=crypto.randomBytes(18).toString('hex')
mixed.port=39178;mixed.settings.accounts=[{user,pass}]
const httpIn={protocol:'http',settings:{accounts:mixed.settings.accounts}}

httpIn.listen='127.0.0.1';httpIn.port=39179;httpIn.settings.accounts=mixed.settings.accounts
c.inbounds=[mixed,httpIn];c.log={loglevel:'none'}
let child,clients=[]
const local=http.createServer((req,res)=>res.end("LOCAL_OK"))
const udp=dgram.createSocket('udp4')
udp.on('message',(msg,peer)=>udp.send(msg,peer.port,peer.address))
async function open(port=39178){
 let s=net.connect(port,'127.0.0.1');clients.push(s)
 s.on('error',()=>{})
 await new Promise((ok,no)=>s.once('connect',ok).once('error',no))
 return s
}
async function request(s,data){
 return new Promise((ok,no)=>{
 let t=setTimeout(()=>no(Error("timeout")),3000)
 s.once('data',d=>{clearTimeout(t);ok(d)})
 s.write(Buffer.from(data))
 })
}
async function connect(p){
 const s=await open()
 let reply=await request(s,[5,1,p?2:0])
 if(!p){assert.equal(reply[1],255);return}
 assert.equal(reply[1],2)
 reply=await request(s,[1,user.length,...Buffer.from(user),p.length,...Buffer.from(p)])
 if(p!==pass){assert.notEqual(reply[1],0);return}
 assert.equal(reply[1],0);return s
}
;(async()=>{
 await new Promise(ok=>local.listen(0,'127.0.0.1',ok))
 await new Promise(ok=>udp.bind(0,'127.0.0.1',ok))
 const port=local.address().port
 child=spawn(process.env.XRAY_EXE||'xray.exe',['run','-config','stdin:'],{windowsHide:true,env:{...process.env,XRAY_LOCATION_ASSET:require('path').resolve('../shared')},stdio:['pipe','inherit','inherit']})
 child.stdin.end(JSON.stringify(c))
 await delay(1100);assert.equal(child.exitCode,null)
 await connect(null);console.log('no auth rejected')
 await connect('invalid');console.log('wrong password rejected')
 let s=await connect(pass)
 let r=await request(s,[5,1,0,1,127,0,0,1,port>>8,port&255]);assert.equal(r[1],0)
 assert.match((await request(s,'GET / HTTP/1.0\r\nHost: 127.0.0.1\r\n\r\n')).toString(),/LOCAL_OK/)
 console.log('SOCKS authenticated TCP direct loopback OK')
 for(let service of [39178,39179])for(let p of [null,'bad',pass]){
 let header=p?'Proxy-Authorization: Basic '+Buffer.from(user+':'+p).toString('base64')+'\r\n':''
 let rep=await request(await open(service),'GET http://127.0.0.1:'+port+'/ HTTP/1.1\r\nHost: 127.0.0.1:'+port+'\r\n'+header+'Connection: close\r\n\r\n')
 console.log('HTTP',service,rep.toString().split('\r')[0]);assert.match(rep.toString(),p===pass?/200 OK/:/407/)
 }
 let u=await connect(pass)
 r=await request(u,[5,3,0,1,0,0,0,0,0,0]);assert.equal(r[1],0)
 const sock=dgram.createSocket('udp4');clients.push(sock)
 const up=udp.address().port
 await new Promise((ok,no)=>{const t=setTimeout(()=>no(Error('UDP timeout')),3500)
 sock.once('message',d=>{clearTimeout(t);assert.equal(d.subarray(10).toString(),'PING');ok()})
 sock.send(Buffer.from([0,0,0,1,127,0,0,1,up>>8,up&255,80,73,78,71]),r.readUInt16BE(r.length-2),'127.0.0.1')})
 console.log('UDP direct loopback OK')
 for(const name of ['lkfl2.nalog.ru','lknpd.nalog.ru']){
   let du=await connect(pass);r=await request(du,[5,3,0,1,0,0,0,0,0,0]);let dnsSock=dgram.createSocket('udp4');clients.push(dnsSock); let raw=Buffer.concat([Buffer.from('123401000001000000000000','hex'),...name.split('.').map(l=>Buffer.from([l.length,...Buffer.from(l)])),Buffer.from([0,0,1,0,1])])
   let reply=await new Promise((ok,no)=>{const t=setTimeout(()=>no(Error('DNS timeout')),3500)
    dnsSock.once('message',d=>{clearTimeout(t);ok(d)})
    dnsSock.send(Buffer.from([0,0,0,1,198,18,0,2,0,53,...raw]),r.readUInt16BE(r.length-2),'127.0.0.1')})
   assert.equal([...reply.subarray(-4)].join('.'),c.dns.hosts[name]); console.log('DNS hosts',name,'OK')
 }
})().catch(e=>{console.error(e.message);process.exitCode=1}).finally(()=>{if(child)child.kill();for(let x of clients)x.destroy?x.destroy():x.close();local.close();udp.close()})
