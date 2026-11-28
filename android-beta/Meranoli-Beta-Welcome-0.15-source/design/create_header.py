#!/usr/bin/env python3
"""Recreate the embedded bar from the user's supplied screenshot.
Requires Pillow, NumPy and OpenCV. Source branding asset ships with app.
"""
from pathlib import Path
import cv2
import numpy as np
from PIL import Image, ImageDraw
root=Path(__file__).resolve().parents[1]
ref=Image.open(root/'design/feed-header-reference.png').convert('RGB')
# Capture the original full pill at native resolution.
bar=np.array(ref.crop((27,85,693,181)))
# Remove only the existing Loop lettering, retaining its original logo and bar.
mask=np.zeros(bar.shape[:2],dtype=np.uint8)
region=bar[24:75,75:150,:]
mask[24:75,75:150]=((region.min(axis=2)>150)*255).astype('uint8')
mask=cv2.dilate(mask,np.ones((3,3),np.uint8),iterations=1)
bar=cv2.inpaint(bar,mask,3,cv2.INPAINT_TELEA)
image=Image.fromarray(bar).convert('RGBA')
word=Image.open(root/'app/src/main/assets/wordmark_transparent.png').convert('RGBA')
word.thumbnail((160,28),Image.Resampling.LANCZOS)
image.alpha_composite(word,(82,(96-word.height)//2))
# Transparent exterior while keeping the screenshot's rounded outline intact.
alpha=Image.new('L',image.size,0);draw=ImageDraw.Draw(alpha);draw.rounded_rectangle((0,0,665,95),radius=47,fill=255)
image.putalpha(alpha)
image.save(root/'app/src/main/assets/feed_header_reference.png',optimize=True)
