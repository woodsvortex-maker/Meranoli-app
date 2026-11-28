from pathlib import Path
from PIL import Image,ImageDraw,ImageFont
import math
HERE=Path(__file__).resolve().parent
OUT=HERE.parent/'app/src/main/assets'
S=3
font=ImageFont.truetype(str(HERE/'Inter-Italic.ttf'),58*S)
font.set_variation_by_name('Bold Italic')
bbox=font.getbbox('Meranoli');ww=math.ceil((bbox[2]-min(0,bbox[0]))/S)+4;wh=84
word=Image.new('RGBA',(ww*S,wh*S),(0,0,0,0));d=ImageDraw.Draw(word)
y=round((wh*S-(bbox[3]-bbox[1]))/2-bbox[1]);d.text((2*S,y),'Meranoli',font=font,fill=(242,241,234,255))
word.resize((ww,wh),Image.Resampling.LANCZOS).save(OUT/'splash_balanced_italic_word.png')
Image.open(OUT/'splash_optical_beta.png').convert('RGBA').resize((50,26),Image.Resampling.LANCZOS).save(OUT/'splash_balanced_beta.png')
print('Regenerated balanced wordmark and beta assets')
