"""Avatar pre-screen. Routes uploads; never approves anything.

Outcomes:
  "rejected" - a nudity class was found with high confidence. Not shown to anyone.
  "review"   - everything else, plus any error. An owner must approve it.
Violence is not detected here; owner review covers it.
"""
from nudenet import NudeDetector

# Classes that count as exposed nudity. Covered variants are ignored.
BLOCK_CLASSES = {
    "FEMALE_BREAST_EXPOSED",
    "FEMALE_GENITALIA_EXPOSED",
    "MALE_GENITALIA_EXPOSED",
    "BUTTOCKS_EXPOSED",
    "ANUS_EXPOSED",
}
BLOCK_SCORE = 0.50

_detector = None


def _get_detector():
    global _detector
    if _detector is None:
        _detector = NudeDetector()  # bundled 320n model
    return _detector


def screen_avatar(image_path_or_bytes):
    try:
        hits = [
            d for d in _get_detector().detect(image_path_or_bytes)
            if d["class"] in BLOCK_CLASSES and d["score"] >= BLOCK_SCORE
        ]
    except Exception as exc:  # fail closed: a human looks at it
        return {"result": "review", "reason": "screen_error", "detail": type(exc).__name__}
    if hits:
        return {"result": "rejected", "reason": "nudity",
                "labels": sorted({h["class"] for h in hits})}
    return {"result": "review", "reason": "owner_review"}
