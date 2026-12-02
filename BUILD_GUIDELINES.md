# Easy Lotto645 Build Guidelines
- Android app; package com.ryoobach.easylotto645; app name Easy Lotto645.
- Version labels must match. Increment only after successful builds; failed builds do not consume a version.
- Use the repository-root `icon.png` as the single canonical app icon. Copy the exact binary to `app/src/main/res/drawable-nodpi/app_icon.png` and use this same resource for the launcher icon, home icon, and About app mark. Do not substitute or redraw it. Keep any previous artwork under a different resource name.
- Exact credit: Ryoo Jaesang & 최피디. Place the previously approved JS + ChatGPT creator logo (`js_logo.png`, sourced from `ryoobach/build_standard`) immediately before the creator names. This creator mark is distinct from the app icon. Never append 공동제작.
- Home icon animation: use the canonical `icon.png` app icon and animate the denominator inside the ball from 8,145,060 down to 1 using the bundled Bungee POP-style font with an outline. The icon is not replaced by a separate splash screen.
- Home: original icon with in-ball animated odds, Easy Lotto645 title, version immediately below title, four equal menu cards without repeated app icons or app titles, and bottom footer with original icon + exact creator credit.
- Generate 10 unique games per action, six unique numbers 1–45. Mix low/high 1–22 vs 23–45 ratios 3:3, 2:4, 4:2. Show all 10 games on one screen without scrolling.
- All lottery balls have the same 41dp diameter in every menu, including bonus balls. Every six-ball combination stays on one line. Insert a small vertical gap after every fifth game in all game lists.
- Official ball colors: 1–10 yellow, 11–20 blue, 21–30 red, 31–40 gray, 41–45 green.
- Long-press any combination in 뿅뿅!, 구매 이력, or 두근두근: popup actions 구매 and 즐겨찾기. In 즐겨찾기: 구매 and 즐겨찾기 삭제; do not offer adding it to favorites again. Status markers occupy a fixed two-line column (구매 above 즐겨찾기), and are scoped to the active/upcoming draw round so they clear when the round changes. Hide the 구매 marker in 구매 이력 and 두근두근; hide the 즐겨찾기 marker in 즐겨찾기.
- Purchase action records combination, purchase date/time, and the upcoming draw round (latest official round + 1), regardless of which historical round is being viewed. Purchase history defaults to the latest official draw round and allows browsing rounds. Do not show a redundant 구매 marker in 구매 이력 or 두근두근 because those rows are already purchased. Favorites remain independent from purchase records.
- 두근두근 defaults to latest official draw. Show winning numbers and bonus above; purchased combinations for selected round below in a scrollable list, with match count and prize rank. If no purchases exist, show only official winning and bonus numbers.
- Historical results show selected round/date, six numbers, bonus, first-prize winner count, and per-winner payout; show 집계 중 until official payout is available.
- Persist generated games, purchases, and favorites locally. No QR/OCR/ticket scanning or automatic purchase.

- 뿅뿅 generation action label includes the upcoming draw round and reads `제N회 회차정보 10게임 만들기`; purchased games show 구매 marker.
- 구매 이력 shows only purchased games for the selected round, hides 구매 marker, and allows favorite action/marker.
- 행운왔니 (두근두근) shows only the latest official draw: round, draw date, first-prize per-winner payout (total first-prize pool divided by winner count), then that round's purchased games. Do not show round navigation or redundant purchase markers; favorite markers are allowed. Insert a gap after every five games.
- 즐겨찾기 hides favorite markers and shows 구매 marker whenever a saved favorite combination has been purchased, regardless of purchase round.

- The home app-icon number animation must replace the icon's original lower `8,145,060` lettering in-place, using the Bungee POP font at a large, adaptive size. Do not overlay a tiny fraction across the icon. The final display is `1/1` in the lower number area while preserving the top `1` and the icon artwork.


- 2026-12-02 latest clarification: In 뿅뿅!, long-press a generated game and choose 구매; show the 구매 marker on that same displayed combination and persist a purchase record under the upcoming draw round so it appears in that round in 구매 이력. Generating a fresh batch must preserve all existing purchase records.
- 2026-12-02 latest clarification: The first screen of every menu except 즐겨찾기 defaults to the latest official draw round (뿅뿅! labels the upcoming purchase round as latest official round + 1). 두근두근 fetches/displays only the latest official draw, with round, date, the six winning numbers, and first-prize payout per winner; below, show only the user's purchased combinations for that round, with a small gap after every five games. Do not show the bonus ball, prize-rank/match annotations, or round navigation on this screen.
- 2026-12-02 icon confirmation: finish the icon number animation with a large, clearly legible `1/1` in the lower number area.


- 2026-12-02 round/date clarification: 뿅뿅 shows the upcoming undrawn draw round (latest official round + 1), with title "제N회 10게임 만들기" and the upcoming draw date. 구매 이력 opens by default on the latest undrawn/upcoming round, not the latest completed draw; round navigation remains available. 두근두근 opens on the latest officially drawn round only. Display dates in Korean yyyy년 MM월 dd일 format.

- 2026-12-02 correction: Home icon animation begins with the canonical icon's original denominator 8,145,060, uses the POP-style bundled display face (Bungee-Regular), counts down smoothly, and ends with a large single "1" (not "1/1").
- 2026-12-02 round defaults: 뿅뿅 and 구매 이력 both default to the latest undrawn/upcoming round; 두근두근 defaults to the latest officially drawn round. All screens that show round information use the same two-line heading: "제N회" and "YYYY년 MM월 DD일 추첨". Ensure date parsing accepts official API date strings with dots as well as hyphens.
