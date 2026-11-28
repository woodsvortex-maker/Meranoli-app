// Experimental server optimizer. Not deployed or wired to Storage.
// The client must apply EXIF orientation and send a normalized JPEG.
import jpeg from 'jpeg-js';
const MAX_INPUT=512*1024, MAX_SIDE=2048, MAX_PIXELS=4_000_000, OUTPUT=512;
export function optimizeAvatar(bytes) {
  if(!(bytes instanceof Uint8Array)||bytes.length<4||bytes.length>MAX_INPUT||bytes[0]!==0xff||bytes[1]!==0xd8)
    throw new Error('invalid_image');
  let input;
  try { input=jpeg.decode(bytes,{useTArray:true,formatAsRGBA:true,maxResolutionInMP:4,maxMemoryUsageInMB:48,tolerantDecoding:false}); }
  catch {throw new Error('invalid_image');}
  const w=input.width,h=input.height;
  if(!Number.isInteger(w)||!Number.isInteger(h)||w<1||h<1||w>MAX_SIDE||h>MAX_SIDE||w*h>MAX_PIXELS)throw new Error('invalid_image');
  const side=Math.min(w,h),dest=Math.min(side,OUTPUT),x0=Math.floor((w-side)/2),y0=Math.floor((h-side)/2),out=new Uint8Array(dest*dest*4);
  // Center crop and bounded bilinear resize; never enlarge small sources.
  for(let y=0;y<dest;y++)for(let x=0;x<dest;x++){
    const sx=x0+((x+.5)*side/dest)-.5,sy=y0+((y+.5)*side/dest)-.5;
    const xx=Math.max(x0,Math.min(x0+side-1,sx)),yy=Math.max(y0,Math.min(y0+side-1,sy));
    const ax=Math.floor(xx),ay=Math.floor(yy),bx=Math.min(x0+side-1,ax+1),by=Math.min(y0+side-1,ay+1),fx=xx-ax,fy=yy-ay,idx=(y*dest+x)*4;
    for(let c=0;c<3;c++){
      const a=input.data[(ay*w+ax)*4+c],b=input.data[(ay*w+bx)*4+c],d=input.data[(by*w+ax)*4+c],e=input.data[(by*w+bx)*4+c];
      out[idx+c]=Math.round((a*(1-fx)+b*fx)*(1-fy)+(d*(1-fx)+e*fx)*fy);
    }out[idx+3]=255;
  }
  // Bound the stored representation to 256 KiB, reducing quality if needed.
  for(const quality of [80,65,50,35]){
    const result=jpeg.encode({data:out,width:dest,height:dest},quality).data;
    if(result.length<=256*1024)return new Uint8Array(result);
  }
  throw new Error('output_too_large');
}
