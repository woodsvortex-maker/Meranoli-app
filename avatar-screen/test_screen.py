import numpy as np, cv2, sys
sys.path.insert(0, __file__.rsplit("/", 1)[0])
import screen

blank = np.full((300, 300, 3), 200, np.uint8)
ok, buf = cv2.imencode(".jpg", blank)
assert screen.screen_avatar(buf.tobytes())["result"] == "review"          # clean image -> review, never approve
assert screen.screen_avatar(b"not an image")["result"] == "review"        # bad input -> review
assert screen.screen_avatar(b"")["result"] == "review"                    # empty -> review
assert screen._get_detector() is screen._get_detector()                   # model loads once
print("screen tests passed")
