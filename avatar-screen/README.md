# Avatar pre-screen service

Checks avatar photos for nudity before they are stored. Deployed separately from the
Vercel profile API because the detector is too large for Vercel.

Render settings (free web service):
- Root directory: `avatar-screen`
- Build command: `pip install -r requirements.txt`
- Start command: `gunicorn app:app --bind 0.0.0.0:$PORT --workers 1 --timeout 60`
- Environment variable: `SCREEN_SECRET` (set in Render's dashboard, never in git)

Image bytes are never logged. Results are `rejected` or `review` only.
