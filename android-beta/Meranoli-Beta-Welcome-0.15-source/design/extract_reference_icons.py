#!/usr/bin/env python3
"""Extract original light icon strokes from the provided Feed screenshot.
Pillow and numpy required. Output is transparent PNG, not redrawn paths.
"""
from pathlib import Path
import numpy as np
from PIL import Image
root=Path(__file__).resolve().parents[1]
src=Image.open(root/'design/feed-header-reference.png').convert('RGB')
# The source picture contains these strokes against a solid warm background.
areas={'reference_heart.png':(43,915,84,952),'reference_comment.png':(114,915,155,952),'reference_share.png':(187,915,225,952),
       'reference_reels.png':(375,113,420,159),'reference_notifications.png':(545,113,592,159)}
for name,box in areas.items():
 a=np.asarray(src.crop(box)).astype(float)
 lum=.299*a[:,:,0]+.587*a[:,:,1]+.114*a[:,:,2]
 opacity=np.clip((lum-90)*255/(228-90),0,255).astype('uint8')
 out=np.empty((a.shape[0],a.shape[1],4),dtype='uint8');out[:,:,:3]=[248,244,236];out[:,:,3]=opacity
 Image.fromarray(out).save(root/'app/src/main/assets'/name,optimize=True)
