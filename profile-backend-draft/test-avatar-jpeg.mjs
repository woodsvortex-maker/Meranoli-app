import {Buffer} from 'node:buffer';import assert from 'node:assert/strict';import jpeg from 'jpeg-js';import {optimizeAvatar} from './avatar-jpeg.mjs';
function make(w,h){const data=new Uint8Array(w*h*4);for(let y=0;y<h;y++)for(let x=0;x<w;x++){let p=(y*w+x)*4;data[p]=x%256;data[p+1]=y%256;data[p+2]=55;data[p+3]=255;}return new Uint8Array(jpeg.encode({data,width:w,height:h},75).data);}
const source=make(900,700);const result=optimizeAvatar(source),decoded=jpeg.decode(result,{useTArray:true});assert.equal(decoded.width,512);assert.equal(decoded.height,512);assert(result.length<=512*1024);
const small=jpeg.decode(optimizeAvatar(make(20,40)),{useTArray:true});assert.equal(small.width,20);assert.equal(small.height,20);
for(const bad of [new Uint8Array(0),new Uint8Array([255,216,1,2]),new Uint8Array(524289),new TextEncoder().encode('<svg>bad</svg>')])assert.throws(()=>optimizeAvatar(bad));
const oversized=make(2049,10);assert.throws(()=>optimizeAvatar(oversized));
console.log('Passed local JPEG optimizer tests: bounded decode, center crop, resize, no upscale, re-encode and invalid inputs. Not yet deployed.');
// Metadata must not be carried into the output. Inject a legal JPEG COM marker.
const marker=new TextEncoder().encode('PRIVATE_TEST_METADATA_abc123');
const segment=new Uint8Array(4+marker.length);segment.set([0xff,0xfe,0,(marker.length+2)],0);segment.set(marker,4);
const withComment=new Uint8Array(source.length+segment.length);withComment.set(source.subarray(0,2));withComment.set(segment,2);withComment.set(source.subarray(2),2+segment.length);
const rewritten=optimizeAvatar(withComment);assert.equal(Buffer.from(rewritten).includes(Buffer.from(marker)),false);
// Dimension bomb: manipulate frame header to 65,535 × 65,535.
const bomb=new Uint8Array(source);let found=false;for(let i=2;i<bomb.length-9;i++){if(bomb[i]===0xff&&bomb[i+1]===0xc0){bomb[i+5]=255;bomb[i+6]=255;bomb[i+7]=255;bomb[i+8]=255;found=true;break;}}assert.equal(found,true);assert.throws(()=>optimizeAvatar(bomb));
console.log('Passed metadata stripping and synthetic huge-dimension rejection.');
