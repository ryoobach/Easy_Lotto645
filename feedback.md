# Easy Lotto645 — current agreed feedback

This file is the current authoritative summary. If older requirements conflict, follow this file and BUILD_GUIDELINES.md.

- Home has exactly three equal menus: 뿅뿅!, 두근두근, 즐겨찾기. Remove the separate 구매 이력 menu.
- 뿅뿅 shows only the one next purchasable Saturday draw, with “제N회차” and “YYYY년 MM월 DD일 추첨”. The number is latest official draw round + 1 and the date is that same draw date + 7 days. Never show 0회차, 1회차 placeholders, stale values, or a farther future round. Wait for valid official round/date data before enabling generation. Generate ten games for that one round only. Keep a purchased game visible in the current batch with its 구매 marker.
- Long-press a generated game to mark it purchased. Save it under the exact upcoming draw round. Preserve purchase records when generating new batches and after the draw advances.
- 두근두근 initially shows exactly the same one upcoming purchasable draw as 뿅뿅 (latest officially completed draw + 1), with no winning numbers or prize amount until results are published. It lets the user move through past completed rounds and that one upcoming round only; never expose farther future rounds. When the official result publishes, refresh and advance both menus together.
- Every 두근두근 round shows “제N회차” and “YYYY년 MM월 DD일 추첨”. Completed rounds show official winning numbers and first-prize per-winner payout; the upcoming round shows neither until the draw result is published.
- Under the round details, show only the user's purchases for that selected round, including purchases for the upcoming round. Add visual separation after each five games. The round/date and completed-round prize details stay fixed while only the purchased-game list scrolls.
- On completed rounds, automatically check every purchase in the selected round as soon as official results are available; no manual result-check buttons.
- Show every game's rank/prize or no-win result, plus a summary of purchased count, winning count, highest rank, and total winnings.
- Add one playful overall result message and a varied playful message for each game's result. Maintain multiple distinct message candidates for no-win and each rank 1st–5th; choose deterministically so the same round/result/game keeps its message on reopen, while other outcomes can show different wording.
- If no games were purchased, show a playful no-purchase message, with separate wording for an undrawn upcoming round and a completed draw. Never show a no-win result until official draw data has loaded.
- Icon animation starts from the canonical icon's original 8,145,060 lettering, uses the bundled Bungee POP-style font, is substantially larger and finishes with one large “1” in the same lower icon area. Preserve the top numeral and original artwork.
- Three menus only; no separate purchase-history page.
- Exact creator credit: Ryoo Jaesang & 최피디. App title Easy Lotto645. Use canonical icon.png for launcher/home/About.
- Generate ten unique six-number combinations from 1–45 per action, with low/high ratios 3:3, 2:4, 4:2. Official ball colors and 41dp ball size remain consistent. Keep all six balls on one line and add a gap after every five games.
- Favorites remain independent from purchase records; a favorite shows 구매 if bought in any round.
- Version/artifact labels match. Increase version only after successful builds; failed attempts do not consume a version.

- Respect Korea online sales hours: Sunday–Friday 06:00–24:00, Saturday 06:00–20:00. Disable game generation and purchase marking during closure and show when sales reopen. Refresh official draw data periodically so both menus advance together after the official result is published.
- Completed-round results display seven numbers: six official winning numbers plus a clearly distinguished and labelled bonus number.
- In 즐겨찾기, show the 구매 marker only while the purchase belongs to the current upcoming round and its scheduled draw date has not passed. After the draw date, automatically hide/reset that marker while preserving the favorite and historical purchase record.


## UI refinements (2026-12-03)
- On 뿅뿅, reduce the width of “10게임 만들기” and place “일괄 구매” immediately beside it. Bulk purchase marks all ten currently displayed generated games as purchased for the current upcoming draw.
- Tapping the individual “구매” action toggles that game's purchase state: if it is already marked purchased for the same draw, selecting 구매 again cancels/removes that purchase mark; otherwise it marks the game purchased. Persist the change.
- The three main pages (뿅뿅!, 두근두근, 즐겨찾기) must support horizontal page-swipe navigation, not only separate menu taps. Keep the current page content and data intact while swiping.
- Display the development date immediately before the version number, e.g. “개발일 2026.12.03 · 버전 1.20”, on the home and app-information screens.
- Move the creator icon/credit row slightly upward on the home screen and show the same creator icon and exact “Ryoo Jaesang & 최피디” credit in a consistent footer on every page.

- In 두근두근, long-pressing a game already purchased for the currently selected round must show “구매취소” instead of “구매”. Selecting it removes only that game's purchase record for that selected round; keep the separate 즐겨찾기 action available. The purchase toggle must operate on the selected round, not always the upcoming round.

- Horizontal swiping must also work from the HOME main-menu screen, cycling through HOME → 뿅뿅! → 두근두근 → 즐겨찾기; retain swipe navigation among the three feature pages. Reduce the vertical gap between each page title/header and its round/date information consistently across 뿅뿅!, 두근두근, and 즐겨찾기 by tightening shared header spacing.

- Tighten the shared header on all feature pages: reduce the title row's vertical padding and back-button footprint so the round/date information and game list sit closer to the page title. Apply consistently to 뿅뿅!, 두근두근, and 즐겨찾기.

- 두근두근에서 선택 회차에 구매 게임이 없을 때는 “이 회차에 구매한 게임이 없습니다.” 같은 딱딱한 문구 대신 익살스럽고 친근한 무구매 멘트를 보여준다. 미추첨 회차와 추첨 완료 회차의 문구를 구분한다.
- 구매 게임의 당첨확인 결과에는 기존 등수·당첨금과 함께 등수별 축하 또는 아쉬움의 장난스러운 한마디를 표시한다. 1등부터 5등까지 당첨금에 어울리는 축하 멘트, 꽝에는 가벼운 위로 멘트를 사용한다.
- 다음 배포 대상은 사용자가 지정한 1.23(versionCode 24)이다. 1.23 빌드 시도는 컴파일 실패했으므로 성공 빌드로 간주하지 않는다.


## 2026-12-03 follow-up — HOME swipe and 1.24
- Horizontal page navigation uses the ordered sequence HOME → 뿅뿅! → 두근두근 → 즐겨찾기. A right swipe from 뿅뿅! returns to HOME; swipes at either end stop at the boundary. Swiping remains available from all four main pages.
- Next build target is 1.24 / versionCode 25. Keep all app, APK and artifact labels synchronized; 1.23 completed successfully.


## 2026-12-03 — 1.25 회차별 당첨 확인 수정
- 두근두근 화면은 선택한 회차와 동일한 회차의 공식 추첨 데이터만 표시하고 비교한다. 다른 회차의 데이터가 남아 있거나 늦게 도착해도 선택 회차와 불일치하면 당첨번호·당첨금·게임 결과를 표시하지 않는다.
- 공식 최신 회차 정보를 갱신하는 과정은 최신 완료 회차 메타데이터만 갱신하며, 그 데이터를 선택 회차의 추첨 결과로 재사용하지 않는다.
- HOME에서 스와이프로 두근두근에 진입해도 기본 선택 회차를 다음 구매 가능 회차(최신 완료 회차 + 1)로 맞춘다. 회차 이동 버튼으로 과거 회차를 선택한 동안에는 해당 회차만 조회한다.
- 다음 빌드 대상: 1.25 / versionCode 26. 버전 표기는 성공 빌드 후에만 확정한다.
