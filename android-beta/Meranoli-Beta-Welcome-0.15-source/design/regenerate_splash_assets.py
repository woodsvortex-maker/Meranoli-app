from PIL import Image, ImageDraw, ImageFont, ImageChops, ImageFilter
import numpy as np, math, subprocess, sys, os
from pathlib import Path
HERE=Path(__file__).resolve().parent
ROOT=HERE.parent
W,H=720,1560; BG=(6,7,6); WHITE=(242,241,234); FPS=60; N=210
base=Image.open(HERE/'splash-approved-base.png').convert('RGB')
def extract(box):
 arr=np.asarray(base.crop(box)).astype('float32');a=np.clip((arr[:,:,0]-BG[0])/(WHITE[0]-BG[0])*255,0,255).astype('uint8')
 rgba=np.empty((arr.shape[0],arr.shape[1],4),dtype='uint8');rgba[:,:,:3]=WHITE;rgba[:,:,3]=a
 return Image.fromarray(rgba,'RGBA')
icon=extract((176,730,281,830));word=extract((294,730,545,830))
# New beta outline uses the same Inter family as the wordmark.
B=3;badge=Image.new('RGBA',(54*B,28*B),(0,0,0,0));bd=ImageDraw.Draw(badge)
bd.rounded_rectangle((2,2,54*B-3,28*B-3),radius=7*B,outline=WHITE+(255,),width=2*B)
f=ImageFont.truetype(str(HERE/'Inter.ttf'),15*B);f.set_variation_by_name('Medium')
bb=bd.textbbox((0,0),'beta',font=f);bd.text(((54*B-(bb[2]-bb[0]))/2,(28*B-(bb[3]-bb[1]))/2-bb[1]),'beta',font=f,fill=WHITE+(255,))
badge=badge.resize((54,28),Image.Resampling.LANCZOS)
# Group remains centered after adding the badge. The main logo/wordmark are
# unchanged; only the lockup's horizontal placement moves for balance.
LX=143; WX=LX+118; BX=WX+251+12; Y=730
still=Image.new('RGBA',(W,H),BG+(255,));still.alpha_composite(icon,(LX,Y));still.alpha_composite(word,(WX,Y));still.alpha_composite(badge,(BX,766))
# Centerline following the two tails and the loop of the existing symbol.
anchors=[(9,73),(16,81),(26,87),(37,89),(48,86),(58,80),(66,71),(72,61),(76,49),(77,39),(75,30),(69,22),(61,17),(52,15),(43,17),(35,22),(31,30),(31,39),(33,48),(38,57),(46,65),(55,71),(64,76),(74,79),(84,81),(94,80),(100,77)]
pts=[]
for a,b in zip(anchors,anchors[1:]):
 for j in range(8):
  t=j/8;pts.append((a[0]*(1-t)+b[0]*t,a[1]*(1-t)+b[1]*t))
pts.append(anchors[-1]);ia=icon.getchannel('A'); iarr=np.asarray(ia).astype('float32')
def ease(x):x=max(0.,min(1.,x));return x*x*(3-2*x)
def opacity(im,a):
 a=max(0.,min(1.,a))
 if a>.999:return im
 v=im.copy();v.putalpha(v.getchannel('A').point(lambda p:round(p*a)));return v
def traced(t):
 q=ease(t);R=4;m=Image.new('L',(icon.width*R,icon.height*R),0);d=ImageDraw.Draw(m);n=max(1,round(len(pts)*q));p=pts[:n]
 if len(p)>1:d.line([(round(x*R),round(y*R)) for x,y in p],fill=255,width=28*R)
 for x,y in p[::8]+[p[-1]]:d.ellipse(((x-14)*R,(y-14)*R,(x+14)*R,(y+14)*R),fill=255)
 m=m.resize(icon.size,Image.Resampling.LANCZOS);a=np.asarray(m).astype('float32')/255
 # The settled mark is always the original approved pixel shape.
 a=np.maximum(a,ease((q-.82)/.18))
 out=icon.copy();out.putalpha(Image.fromarray(np.uint8(iarr*a)));return out
# Letters softly fade upward in sequence rather than being wiped/retracted.
font=ImageFont.truetype(str(HERE/'Inter.ttf'),58);font.set_variation_by_name('SemiBold')
# word layer has 3px left padding relative to its drawn text; derive slices
# from actual font advances; neighbouring glyph boundaries remain unchanged.
widths=[font.getlength('Meranoli'[:i]) for i in range(9)]; xoffset=3
cuts=[0]+[round(xoffset+widths[i]) for i in range(1,8)]+[word.width]
def sweep_icon(progress,dim):
 R=2;m=Image.new('L',(icon.width*R,icon.height*R),0)
 center=progress*(len(pts)+24)-12
 for j in range(max(0,int(center-16)),min(len(pts),int(center+16)+1),2):
  strength=max(0.,1-abs(j-center)/18)**1.5
  x,y=pts[j];r=11*R
  layer=Image.new('L',m.size,0);d=ImageDraw.Draw(layer)
  d.ellipse((round(x*R-r),round(y*R-r),round(x*R+r),round(y*R+r)),fill=round(255*strength))
  m=ImageChops.lighter(m,layer)
 m=m.resize(icon.size,Image.Resampling.LANCZOS).filter(ImageFilter.GaussianBlur(4))
 mask=np.asarray(m).astype('float32')/255
 strength=np.clip(dim+(1-dim)*mask,0,1)
 out=icon.copy();out.putalpha(Image.fromarray(np.uint8(iarr*strength)));return out

# Asset regeneration only; run from any directory with Pillow and numpy installed.
out=ROOT/'app'/'src'/'main'/'assets'
out.mkdir(parents=True,exist_ok=True)
word.save(out/'splash_optical_word.png');badge.save(out/'splash_optical_beta.png')
sheet=Image.new('RGBA',(185*7,180*7),(0,0,0,0))
for n in range(49):
 t=n/30.;tile=Image.new('RGBA',(185,180),(0,0,0,0))
 glow=(.24+.08*math.sin(math.pi*ease(t/1.10)))*(1-ease((t-1.40)/.55))
 if glow>0:
  halo=Image.new('RGBA',tile.size,WHITE+(0,));m=Image.new('L',tile.size,0)
  m.paste(icon.getchannel('A'),(40,40));m=m.filter(ImageFilter.GaussianBlur(15))
  halo.putalpha(m.point(lambda p:round(p*glow)));tile.alpha_composite(halo)
 dim=1-.25*ease(t/.22)*(1-ease((t-1.30)/.3))
 ic=sweep_icon(ease(t/1.40),dim) if t<1.45 else icon
 tile.alpha_composite(ic,(40,40));sheet.alpha_composite(tile,((n%7)*185,(n//7)*180))
sheet.save(out/'splash_optical_mark_sheet.png',optimize=True)
print('Regenerated three splash assets in',out)
