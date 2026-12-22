// Reviewed, pinned offline bundles. Verify every file before copying.
import fs from 'node:fs';
import path from 'node:path';
import crypto from 'node:crypto';
import {fileURLToPath} from 'node:url';
const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const vendor=path.join(root,'vendor/reviewed-games');
const manifest=JSON.parse(fs.readFileSync(path.join(vendor,'manifest.json'),'utf8'));
const arg=process.argv[2];
const slugs=arg==='--verify'?Object.keys(manifest):[arg];
function files(dir,prefix=''){
 return fs.readdirSync(dir,{withFileTypes:true}).flatMap(e=>{
  const rel=prefix+e.name;
  if(e.isDirectory()) return files(path.join(dir,e.name),rel+'/');
  if(!e.isFile() || e.isSymbolicLink()) throw new Error('Unexpected file: '+rel);
  return [rel];
 });
}
for(const slug of slugs){
 if(!Object.hasOwn(manifest,slug)) throw new Error('Unknown reviewed bundle '+slug);
 const src=path.join(vendor,slug), actual=files(src).sort(), expected=Object.keys(manifest[slug]).sort();
 if(JSON.stringify(actual)!==JSON.stringify(expected)) throw new Error('Bundle file list mismatch '+slug);
 for(const f of expected){
  const hash=crypto.createHash('sha256').update(fs.readFileSync(path.join(src,f))).digest('hex');
  if(hash!==manifest[slug][f]) throw new Error('Bundle hash mismatch '+slug+'/'+f);
 }
 if(arg!=='--verify'){
  const dest=path.join(root,'frontend/public/play',slug);
  fs.rmSync(dest,{recursive:true,force:true});fs.cpSync(src,dest,{recursive:true});
 }
 console.log('[OK] reviewed bundle '+slug);
}
