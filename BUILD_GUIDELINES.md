# Easy Lotto645 — authoritative build and product requirements

## Identity and build
- Android app name: Easy Lotto645; repository: ryoobach/Easy_Lotto645.
- Exact credit: Ryoo Jaesang & 최피디. Never add “공동제작”.
- Use repository-root icon.png as the canonical app icon; copy its exact binary to app/src/main/res/drawable-nodpi/app_icon.png. Keep the approved JS + ChatGPT creator logo distinct from the app icon.
- Home icon animation replaces the original lower denominator lettering in-place. Begin at 8,145,060, count down to a single large “1”, using the bundled Bungee POP-style font with a clear outline. Preserve the original upper numeral and artwork; no tiny fraction overlay.
- Keep all version labels and APK artifact names synchronized. Increment only after a successful build; failed builds do not consume a version.

## Home
- Three equal menu cards only: 뿅뿅!, 두근두근, 즐겨찾기. The separate 구매 이력 menu has been removed.
- Show Easy Lotto645 title, version below it, and footer with creator logo + exact credit.

## Round rules
- Use official Lotto 6/45 draw data and the latest officially completed draw as the source of truth.
- 뿅뿅 always targets exactly one round: the next upcoming purchasable Saturday draw (latest officially completed round + 1). Never generate games for past rounds, next week's additional round, or any farther future round.
- Never display a default, stale, or placeholder 0회차/1회차. Wait for a valid latest official draw response (round > 0 and valid draw date) before displaying or enabling game generation. If unavailable, show a neutral loading message and disable generation.
- The target round number is derived from the latest official draw round + 1, and its date is derived from that same official draw date + 7 days. The round/date pair must always represent the same single upcoming Saturday draw.
- The 뿅뿅 heading is two lines: “제N회차” then “YYYY년 MM월 DD일 추첨”. Show the actual upcoming draw date; do not invent a date or round.
- 두근두근 opens on exactly the same single upcoming purchasable Saturday draw as 뿅뿅 (latest officially completed round + 1). It supports browsing completed rounds and that one upcoming round only; never show a farther future round. When the official result is published, the default target advances automatically to the new next purchasable round.
- Every 두근두근 round uses the same heading format: “제N회차” then “YYYY년 MM월 DD일 추첨”. The round heading and date remain fixed while only the purchased-game list below scrolls.
- For completed rounds show official winning numbers and first-prize per-winner payout. For the one upcoming undrawn round, show neither winning numbers nor prize payout, but do show its purchased games.
- Each selected round displays only purchase records assigned to that exact round. Display purchases in separated groups of five; scroll the list independently while keeping round/date and any completed-draw prize information fixed. A purchase made in 뿅뿅 for the upcoming round must appear under that round in 두근두근. Keep purchase records when a new batch is generated or the draw advances.
- Date parsing must accept official API dates containing hyphens or dots.

## Games and purchases
- Generate 10 combinations per action; each combination has six unique numbers from 1–45; no duplicate combinations within a batch.
- Mix low/high numbers 1–22 and 23–45 using 3:3, 2:4, and 4:2 ratios.
- Show all ten newly generated combinations together; a purchased game remains visible in the current batch with its 구매 marker.
- Long-press a game to choose 구매 or 즐겨찾기. Persist purchase timestamp and exact target draw round. Favorites are independent of purchases.
- All lotto balls are 41dp and use official colors: 1–10 yellow, 11–20 blue, 21–30 red, 31–40 gray, 41–45 green. Keep six balls on one line and add a small gap after every five games.

## 두근두근 and prize checks
- Show the selected round/date, and for completed rounds the six official winning numbers plus the clearly labelled bonus number, and first-prize per-winner payout.
- Below, show all games purchased for that selected round, including upcoming undrawn round purchases. Keep groups of five visually separated.
- As soon as official draw data is available, automatically check every purchased game in the selected round. Never require per-group or whole-list manual “당첨확인” actions.
- For completed rounds, immediately display each game's rank and official prize amount, or “당첨되지 않았습니다.” Also show a round summary with purchased-game count, winning-game count, highest rank, and the sum of all prize amounts.
- Show one playful overall message based on the best result and the total outcome, plus one playful message beside each individual game's result.
- Maintain separate pools of multiple varied messages for no win and each rank from 1st through 5th. Select a message deterministically from the round/result/game identity so it stays unchanged when the same round is reopened or recomposed; a different round or result can produce a different message.
- If there are no purchases, show a playful no-purchase message. Use a different tone for an upcoming undrawn round versus a completed draw.
- Do not show a zero-win result or summary while official draw data is still loading or unavailable. Upcoming undrawn rounds show purchases without results or prize summary.

## Sales cutoff
- Enforce official online sales hours in Korea time: 06:00–24:00 Sunday–Friday and 06:00–20:00 Saturday. During the Saturday 20:00–Sunday 06:00 closure (and before daily 06:00 opening), disable game generation and purchase marking and show a clear reopening message. Refresh official draw data periodically so that after results publish, both 뿅뿅 and the default 두근두근 round advance together.

## Favorites and persistence
- Favorites remain saved independently of round changes. Hide the favorite marker in the favorites menu; show a purchase marker for a favorite if that combination has been purchased in any round.
- Persist generated games, purchase records, and favorites locally.
- No QR/OCR/ticket scanning or automatic purchase.

## Android update/install compatibility (mandatory)
- Every distributed APK must install as an in-place update over the previously distributed app. Users must never be instructed to uninstall the existing app for a normal version update.
- Keep `applicationId` exactly `com.ryoobach.easylotto645` across all builds. Do not change the package ID, signing certificate, or signing key between versions.
- Do not distribute APKs signed with the runner-generated Android debug keystore. GitHub-hosted runners are clean between jobs, so their automatically generated debug keystores can differ and Android will reject an update over an APK signed with a different certificate.
- Create/use one persistent Android signing keystore for the app and store the keystore and passwords only in GitHub Actions Secrets (never commit the keystore, passwords, or private key to the repository). Configure Gradle/GitHub Actions to sign every distributed APK with that same key. Keep the key securely backed up; losing or replacing it breaks future in-place updates.
- Before publishing an APK, verify that its package/application ID matches the app and that its signing-certificate SHA-256 fingerprint matches the established signing certificate. Also verify that `versionCode` is greater than the installed/released version and that the APK installs as an update without uninstalling or clearing app data.
- If the signing certificate used by an already-installed historical APK cannot be recovered or is not the persistent key, clearly identify that one-time compatibility limitation before release. Do not claim seamless update compatibility until the signature match has been verified. After migration to the persistent key, preserve that key for every subsequent build.
- Keep the signing setup and update-compatibility checks in this build standard; do not ask the user to repeat this requirement on future builds.
- For every completed draw shown in 두근두근 or historical-round browsing, display all six official winning numbers plus the official bonus number (seven balls total). Visually distinguish and label the bonus number; never omit it.
- In 즐겨찾기, the 구매 marker is temporary for the current upcoming draw only. It automatically disappears after that draw date has passed (or once the official draw advances); keep the favorite itself and the underlying purchase record. Do not carry an expired purchase marker into later rounds.

- Migration caveat: if an already-installed historical APK was signed by a GitHub-hosted runner's temporary debug keystore and that private keystore was not preserved, its signing identity cannot be recreated from the APK. Explain that a one-time uninstall/reinstall may be unavoidable to migrate to the persistent signing key; never promise an in-place update across different signing certificates. Once the persistent key is established, all later versions must update in place.


## UI refinements (2026-12-03)
- On 뿅뿅, place a compact “일괄 구매” button beside the reduced “10게임 만들기” button. Bulk purchase marks all ten currently displayed generated games as purchased for the current upcoming draw.
- Individual purchase is a toggle: selecting 구매 for a game already purchased for that same draw cancels that purchase mark. Persist both purchase and cancellation.
- Provide horizontal swipe/page-turn navigation among the three main pages: 뿅뿅!, 두근두근, 즐겨찾기.
- Show the development date before the version on home and app-information screens (e.g. “개발일 2026.12.03 · 버전 1.20”).
- Keep the creator icon and exact “Ryoo Jaesang & 최피디” credit in a shared, consistent footer on every page; on home, position it slightly higher than before.

- In 두근두근, long-pressing a game already purchased for the currently selected round must show “구매취소” instead of “구매”. Selecting it removes only that game's purchase record for that selected round; keep the separate 즐겨찾기 action available. The purchase toggle must operate on the selected round, not always the upcoming round.

- Horizontal swiping must also work from the HOME main-menu screen, cycling through HOME → 뿅뿅! → 두근두근 → 즐겨찾기; retain swipe navigation among the three feature pages. Reduce the vertical gap between each page title/header and its round/date information consistently across 뿅뿅!, 두근두근, and 즐겨찾기 by tightening shared header spacing.


## Shared feature-page header spacing
- Keep the title row compact on 뿅뿅!, 두근두근, and 즐겨찾기. Reduce its vertical padding and back-button footprint so round/date information and game content move upward and sit closer to the title. Apply through the shared Header component to keep all feature pages consistent.

- 두근두근에서 선택 회차에 구매 게임이 없을 때는 “이 회차에 구매한 게임이 없습니다.” 같은 딱딱한 문구 대신 익살스럽고 친근한 무구매 멘트를 보여준다. 미추첨 회차와 추첨 완료 회차의 문구를 구분한다.
- 구매 게임의 당첨확인 결과에는 기존 등수·당첨금과 함께 등수별 축하 또는 아쉬움의 장난스러운 한마디를 표시한다. 1등부터 5등까지 당첨금에 어울리는 축하 멘트, 꽝에는 가벼운 위로 멘트를 사용한다.

## Current build target
- The 1.21 / versionCode 22 build completed successfully. The next build, including the playful 두근두근 result-message update, must use 1.23 / versionCode 24.
- Keep the in-app version label, Gradle versionName/versionCode, APK filename, and uploaded artifact name synchronized at 1.23.


## HOME swipe correction (2026-12-03)
- Horizontal swipe order is HOME → MAKE → CHECK → FAV. Swipe left advances one page; swipe right returns one page, including MAKE → HOME. Clamp at HOME and FAV boundaries. ABOUT is not part of the swipe sequence.

## Current build target
- 1.23 / versionCode 24 completed successfully. The HOME swipe correction is the next build: 1.24 / versionCode 25.


## 1.25 회차 데이터 분리 수정 (2026-12-03)
- 최신 공식 완료 회차 조회와 두근두근의 선택 회차 조회 데이터를 분리한다. 최신 회차 조회 응답을 선택 회차의 당첨 결과로 재사용하지 않는다.
- 두근두근에 전달되는 추첨 데이터는 반드시 선택 회차 번호와 일치해야 한다. 불일치하거나 아직 추첨 전이면 당첨번호, 당첨금, 당첨 결과를 표시하지 않는다.
- HOME에서 두근두근으로 스와이프 진입할 때도 다음 구매 가능 회차를 기본 선택한다.
- 다음 빌드: 1.25 / versionCode 26. 앱 표시, Gradle, APK 및 artifact 이름을 모두 일치시킨다.
