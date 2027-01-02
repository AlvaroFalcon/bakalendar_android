# Knowledge: instagram (automated account for the app)

Facts about the planned Instagram account. Each bullet states one fact with concrete numbers or
identifiers and says where it comes from. Update a fact in place when it changes; don't append
contradictions.

Sources: *measured on YYYY-MM-DD* · *official docs* (link) · *owner decision on YYYY-MM-DD*. Volatile
facts end with "re-check before relying on it". Everything here was read on 2026-12-24.

## Publishing API
- Standard Access is enough for an app that serves only your own professional account: no App Review
  ([overview](https://developers.facebook.com/docs/instagram-platform/overview/)).
- 100 API posts per 24 h, a carousel counts as one; images must be JPEG on a public URL
  ([publishing](https://developers.facebook.com/docs/instagram-platform/content-publishing/)).
- `is_ai_generated` discloses AI use; it is not available on the children of a carousel (same page
  and the media reference).
- Long-lived tokens last 60 days and must be refreshed (overview).

## Content rules
- Accounts that mostly re-upload others' photos, carousels or reels are not recommended to
  non-followers. A border, watermark or credit is not enough; new information or own design is
  ([Instagram, 2026-04-30](https://creators.instagram.com/blog/rewarding-original-creators-on-instagram)).
- Photorealistic AI images must be labelled since December 2026
  ([PetaPixel](https://petapixel.com/2026/12/03/ai-generated-photos-that-look-real-now-require-a-label-on-instagram/)).
- Tenrai gives no licence for covers or key art; see [data](data.md).
- Anime fans react badly to AI art: Wit Studio apologised for AI backgrounds
  ([Gizmodo](https://gizmodo.com/wit-studio-ai-anime-backlash-ascendance-of-a-bookworm-2000744962)).

## Costs and reach
- OpenAI bills image generation separately from a ChatGPT subscription; `gpt-image-2.6` output costs
  $30 per million tokens, half in batch ([pricing](https://platform.openai.com/docs/pricing)); about
  $0.03–0.21 per image according to
  [a third party](https://www.trezalabs.com/blog/gpt-image-2-6-api-pricing-through-a-pipeline).
  Re-check before relying on it.
- Median reach under 1,000 followers: 134 for a reel, 56 for a carousel, 23 for an image (*Metricool
  and HypeAuditor, January–June 2025, as reported by a third party*).
