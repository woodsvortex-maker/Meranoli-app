// DRAFT: do not deploy without WAF, moderation and end-to-end review.
import {handle} from '../lib/entry.mjs';
import {nodeAdapter} from '../lib/node-adapter.mjs';
export default nodeAdapter(handle);
