"""HTTP wrapper for the avatar pre-screen. Called only by the profile API, never by the app.

POST /screen   header X-Screen-Secret: <secret>   body: raw image bytes (jpeg/png)
  -> {"result": "rejected"|"review", ...}
GET  /healthz  -> {"ok": true}   (no image data, no secret)

Fails closed: missing secret -> 503, bad secret -> 401, oversized -> 413.
"""
import hmac
import os

from flask import Flask, jsonify, request

from screen import screen_avatar

MAX_BYTES = 2 * 1024 * 1024  # avatar uploads are capped well below this

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = MAX_BYTES


@app.get("/healthz")
def healthz():
    return jsonify(ok=True)


@app.post("/screen")
def screen():
    expected = os.environ.get("SCREEN_SECRET", "")
    if not expected:
        return jsonify(error="not_configured"), 503
    given = request.headers.get("X-Screen-Secret", "")
    if not hmac.compare_digest(given.encode(), expected.encode()):
        return jsonify(error="unauthorized"), 401
    data = request.get_data(cache=False)
    if not data:
        return jsonify(error="empty_body"), 400
    return jsonify(screen_avatar(data))


@app.errorhandler(413)
def too_big(_e):
    return jsonify(error="too_large"), 413
