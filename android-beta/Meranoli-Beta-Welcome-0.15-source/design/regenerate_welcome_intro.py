from PIL import Image, ImageDraw, ImageFont, ImageOps
import numpy as np
from pathlib import Path
D=Path(__file__).resolve().parent;ROOT=D.parent;W,H=720,1560;S=3
background=ImageOps.fit(Image.open(D/'welcome-social-background.png').convert('RGB'),(W,H),Image.Resampling.LANCZOS)
a=np.asarray(background).astype('float32')
# A very gradual dark falloff only behind the text preserves faces and setting.
y=np.arange(H)[:,None,None];u=np.clip((y-835)/360,0,1);u=u*u*(3-2*u)
a=a*(1-.80*u);im=Image.fromarray(np.uint8(a)).convert('RGBA').resize((W*S,H*S),Image.Resampling.LANCZOS)
d=ImageDraw.Draw(im);P=lambda v:round(v*S)
fp=str(D/'Inter.ttf')
def font(sz,weight):
 f=ImageFont.truetype(fp,round(sz*S));f.set_variation_by_name(weight);return f
white=(242,241,234,255); secondary=(225,214,203,255);border=(216,190,166,255)
def center(text,x,y,f,fill):d.text((P(x),P(y)),text,font=f,fill=fill,anchor='mm')
center('Welcome to',360,1095,font(29,'Medium'),secondary)
base=Image.open(D/'signup-logo-lockup.png').convert('RGB').crop((143,730,578,830));a=np.asarray(base).astype('float32');alpha=np.clip((a[:,:,0]-6)/(242-6)*255,0,255).astype('uint8');rgba=np.empty((*alpha.shape,4),dtype='uint8');rgba[:,:,:3]=(242,241,234);rgba[:,:,3]=alpha
logo=Image.fromarray(rgba,'RGBA').resize((P(348),P(80)),Image.Resampling.LANCZOS);im.alpha_composite(logo,(P(186),P(1120)))
center('Find your people. Share your world.',360,1245,font(24,'Regular'),secondary)
d.rounded_rectangle((P(220),P(1340),P(500),P(1412)),radius=P(36),outline=border,width=P(2))
center('Get started',360,1375,font(24,'SemiBold'),white)
im.convert('RGB').resize((W,H),Image.Resampling.LANCZOS).save(ROOT/'app/src/main/assets/onboarding_intro_approved.png',optimize=True)
