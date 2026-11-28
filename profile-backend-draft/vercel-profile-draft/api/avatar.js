// DRAFT: do not deploy without WAF, moderation and end-to-end review.
import {handle} from '../lib/entry.mjs';
export default {fetch: handle};
