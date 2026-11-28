from PIL import Image,ImageDraw,ImageFont,ImageOps
import numpy as np
from pathlib import Path
D=Path(__file__).resolve().parent;ROOT=D.parent;S=3;W,H=720,1560
bg=ImageOps.fit(Image.open(D/'social-selected-background.png').convert('RGB'),(W*S,H*S),method=Image.Resampling.LANCZOS)
im=bg.convert('RGBA');draw=ImageDraw.Draw(im)
white=(242,241,234,255);muted=(191,179,168,255); dark=(23,22,21,255)
fontpath=str(D/'Inter.ttf')
def font(sz,weight='Medium'):
 f=ImageFont.truetype(fontpath,sz*S);f.set_variation_by_name(weight);return f
def pos(x):return round(x*S)
def text_center(text,x,y,ft,fill):
 draw.text((pos(x),pos(y)),text,font=ft,fill=fill,anchor='mm')
def rect(x1,y1,x2,y2,r,fill,outline=None,width=1):
 draw.rounded_rectangle(tuple(pos(v) for v in (x1,y1,x2,y2)),radius=pos(r),fill=fill,outline=outline,width=pos(width))
# User-approved mark + provisional wordmark and beta: re-use the exact still.
base=Image.open(D/'signup-logo-lockup.png').convert('RGB').crop((143,730,578,830));a=np.asarray(base).astype('float32');alpha=np.clip((a[:,:,0]-6)/(242-6)*255,0,255).astype('uint8');rgba=np.empty((*alpha.shape,4),dtype='uint8');rgba[:,:,:3]=(242,241,234);rgba[:,:,3]=alpha
lock=Image.fromarray(rgba,'RGBA').resize((pos(348),pos(80)),Image.Resampling.LANCZOS);im.alpha_composite(lock,(pos(186),pos(847)))
# Quiet, genuinely functional destinations from the current Beta, shown as a concept.
rect(60,1032,660,1122,45,(242,241,234,255))
rect(60,1145,660,1235,45,(35,34,33,255),(68,64,61,255),1)
# Google mark from Google's identity artwork, rather than a guessed symbol.
g=Image.open(D/'google-g.png').convert('RGBA').resize((pos(30),pos(31)),Image.Resampling.LANCZOS);im.alpha_composite(g,(pos(183),pos(1061)))
text_center('Continue with Google',381,1077,font(28,'SemiBold'),(17,17,17,255))
# Simple envelope icon, centered with its label.
x,y=187,1175
draw.rounded_rectangle((pos(x),pos(y),pos(x+32),pos(y+24)),radius=pos(3),outline=white,width=pos(2))
draw.line([(pos(x+2),pos(y+3)),(pos(x+16),pos(y+13)),(pos(x+30),pos(y+3))],fill=white,width=pos(2))
text_center('Sign up with email',388,1190,font(28,'SemiBold'),white)
text_center('Already have an account?',311,1315,font(23,'Regular'),(203,197,190,255))
text_center('Sign in',493,1315,font(23,'SemiBold'),white)
im.convert('RGB').resize((W,H),Image.Resampling.LANCZOS).save(ROOT/'app/src/main/assets/welcome_cinematic_social.png',optimize=True)
print('done')
