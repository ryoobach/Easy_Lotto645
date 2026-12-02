# Feedback / Agreed Requirements
- Android app Easy Lotto645 in ryoobach/Easy_Lotto645.
- Keep app version and artifact names synchronized; increment version only after successful builds.
- Use the exact repository-root `icon.png` as the single canonical app icon for Android launcher, home, and About. The same binary is copied to `app/src/main/res/drawable-nodpi/app_icon.png`.
- Creator line exactly "Ryoo Jaesang & 최피디"; put the previously approved JS + ChatGPT logo (`js_logo.png` from `ryoobach/build_standard`) before the names; this is separate from the app icon. Never append 공동제작.
- On the existing four-menu home screen, animate the denominator inside the canonical `icon.png` from 8,145,060 down to 1 in the bundled Bungee POP-style font; no separate splash screen.
- Home has four equally sized menu cards: 뿅뿅!, 구매 이력, 두근두근, 즐겨찾기. No repeated app icon or app name inside cards. Show version below app title and original icon + creator credit at the bottom.
- 뿅뿅 generates 10 unique six-number combinations per action, numbers 1–45, low/high mix 3:3, 2:4, 4:2; all ten must fit on one screen.
- Long-press combinations in 뿅뿅!, 구매 이력, 두근두근 to show 구매 and 즐겨찾기. In 즐겨찾기 show 구매 and 즐겨찾기 삭제 only. Hide 구매 labels in 구매 이력 and 두근두근; hide 즐겨찾기 labels in 즐겨찾기. Keep labels in a fixed two-line column and clear round-scoped markers when the round changes.
- Purchase history stores each purchased combination, purchase timestamp, and the upcoming draw round (latest official round + 1). Purchase history initially shows the latest official draw round. Purchase records and favorites are separate collections; one combination may be in both.
- 구매 이력 opens on latest draw round and allows round-by-round navigation.
- 두근두근 opens on latest draw round. Winning numbers and bonus appear at top; purchased games for that round appear below in a scrollable list with match count and rank. If no purchases exist, show only latest official winning and bonus numbers.
- Historical draw display includes round, date, six winning numbers, bonus, first-prize winner count and per-winner payout; pending official payout displays 집계 중.
- All lottery balls have the same 41dp diameter in every menu, including bonus balls. Every six-ball combination stays on one line. Insert a small vertical gap after every fifth game in all game lists.
- Official ball colors: 1–10 yellow, 11–20 blue, 21–30 red, 31–40 gray, 41–45 green.
- No QR, OCR, ticket scanning, or automatic purchase.

- Latest screen behavior correction (2026-12-02): 뿅뿅 action text is `제N회 회차정보 10게임 만들기`; purchased games show 구매 marker.
- 구매 이력 contains purchased games for the selected draw only; no 구매 marker, but favorites can be marked and added.
- 행운왔니/두근두근 shows only the latest draw, date, and first-prize per-winner payout (total first-prize pool divided by winner count), followed by purchased combinations for that draw with a gap after every five games. No round browsing or 구매 marker; 즐겨찾기 marker may appear.
- 즐겨찾기 hides its own marker and shows 구매 for any combination purchased in any draw round.

- 2026-12-02 icon animation correction: cover/replace the icon's original lower denominator lettering with large adaptive Bungee POP text in the same location; animate the denominator and finish with `1/1`. Preserve the top numeral and icon artwork. No tiny separate fraction overlay.


- 2026-12-02 latest clarification: In 뿅뿅!, long-press a generated game and choose 구매; show the 구매 marker on that same displayed combination and persist a purchase record under the upcoming draw round so it appears in that round in 구매 이력. Generating a fresh batch must preserve all existing purchase records.
- 2026-12-02 latest clarification: The first screen of every menu except 즐겨찾기 defaults to the latest official draw round (뿅뿅! labels the upcoming purchase round as latest official round + 1). 두근두근 fetches/displays only the latest official draw, with round, date, the six winning numbers, and first-prize payout per winner; below, show only the user's purchased combinations for that round, with a small gap after every five games. Do not show the bonus ball, prize-rank/match annotations, or round navigation on this screen.
- 2026-12-02 icon confirmation: finish the icon number animation with a large, clearly legible `1/1` in the lower number area.


- 2026-12-02 round/date clarification: 뿅뿅 shows the upcoming undrawn draw round (latest official round + 1), with title "제N회 10게임 만들기" and the upcoming draw date. 구매 이력 opens by default on the latest undrawn/upcoming round, not the latest completed draw; round navigation remains available. 두근두근 opens on the latest officially drawn round only. Display dates in Korean yyyy년 MM월 dd일 format.

- 2026-12-02 correction: Home icon animation begins with the canonical icon's original denominator 8,145,060, uses the POP-style bundled display face (Bungee-Regular), counts down smoothly, and ends with a large single "1" (not "1/1").
- 2026-12-02 round defaults: 뿅뿅 and 구매 이력 both default to the latest undrawn/upcoming round; 두근두근 defaults to the latest officially drawn round. All screens that show round information use the same two-line heading: "제N회" and "YYYY년 MM월 DD일 추첨". Ensure date parsing accepts official API date strings with dots as well as hyphens.
