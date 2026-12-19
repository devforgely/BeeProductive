# Bee Productive

Bee Productive is a goal-driven Android app built around a short term life reset. You meet a companion bee, choose the parts of life you want support with, and turn that into a small daily plan. Completing goals earns honey, fills hive cells, and keeps a streak going with your bee.

The app is meant to feel supportive rather than strict: skip or snooze a goal, repair a missed streak day, decorate the hive from the shop, and keep every feature free. An optional gift supports the developer.

## How to run

Requirements:

- Android Studio or a JDK 11+ install
- Android SDK with `minSdk 26` and `compileSdk 36`
- An emulator or device running Android 8.0 or newer

From the project root on Windows:

```bat
gradlew.bat :app:installDebug
```

Or open the project in Android Studio and run the **app** configuration.

The first launch starts onboarding. After that, the app opens on Home.

## How to use the app

1. **Meet your bee.** Onboarding asks for pronouns, a bee name, a personality, your name, and the life areas you want help with.
2. **Start from a starter plan.** The bee generates a few easy goals for the areas you chose.
3. **Work through today.** On Home, complete goals, set a goal of the day, skip, snooze, or add a new goal. Completing goals fills energy and earns honey.
4. **Use the other tabs.** Quests groups goals by life area. Hive shows finished goals as colored cells. Shop spends honey on furniture, wallpaper, flooring, and travel items. The bee tab is the passport, streak, and collection.
5. **Keep the rhythm.** Visit the calendar to see the streak. A missed day can be mended once per cycle stage. Focus mode adds honey while you stay with a timer.

## Screen tour
### Onboarding

Onboarding meets the bee, collects a name and personality, asks which life areas to support, then builds a starter plan.

<p>
  <a href="screenshots/01-onboarding-welcome.png"><img src="screenshots/01-onboarding-welcome.png" alt="Welcome" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/02-onboarding-hive-intro.png"><img src="screenshots/02-onboarding-hive-intro.png" alt="Hive intro" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/03-onboarding-pronoun.png"><img src="screenshots/03-onboarding-pronoun.png" alt="Pronouns" width="200" /></a>
  <br/>Welcome · Hive intro · Pronouns
</p>
<p>
  <a href="screenshots/04-onboarding-bee-name.png"><img src="screenshots/04-onboarding-bee-name.png" alt="Bee name" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/05-onboarding-trait.png"><img src="screenshots/05-onboarding-trait.png" alt="Trait" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/06-onboarding-user-name.png"><img src="screenshots/06-onboarding-user-name.png" alt="Your name" width="200" /></a>
  <br/>Bee name · Personality · Your name
</p>
<p>
  <a href="screenshots/07-onboarding-support.png"><img src="screenshots/07-onboarding-support.png" alt="Support areas" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/08-onboarding-generating.png"><img src="screenshots/08-onboarding-generating.png" alt="Generating plan" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/09-onboarding-plan.png"><img src="screenshots/09-onboarding-plan.png" alt="Starter plan" width="200" /></a>
  <br/>Support areas · Generating plan · Starter plan
</p>

### Home

Home is the daily room: the bee, energy, and today's goals. Tap a goal for skip, snooze, complete, or edit. When every due goal is done, Home switches to the completed state.

<p>
  <a href="screenshots/10-home.png"><img src="screenshots/10-home.png" alt="Home" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/11-home-goal-sheet.png"><img src="screenshots/11-home-goal-sheet.png" alt="Goal action sheet" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/24-home-all-done.png"><img src="screenshots/24-home-all-done.png" alt="Home all done" width="200" /></a>
  <br/>Home · Goal actions · All done
</p>

### Goals, focus, and streaks

The goal editor has a concise form and an expanded More options form. Focus is a timed honey session. The calendar tracks the streak, and celebration appears after a strong finish.

<p>
  <a href="screenshots/12-goal-editor.png"><img src="screenshots/12-goal-editor.png" alt="Goal editor" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/12-goal-editor-expanded.png"><img src="screenshots/12-goal-editor-expanded.png" alt="Expanded goal editor" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/13-focus.png"><img src="screenshots/13-focus.png" alt="Focus" width="200" /></a>
  <br/>Goal editor · More options · Focus
</p>
<p>
  <a href="screenshots/14-calendar.png"><img src="screenshots/14-calendar.png" alt="Calendar" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/23-celebration.png"><img src="screenshots/23-celebration.png" alt="Celebration" width="200" /></a>
  <br/>Calendar · Celebration
</p>

### Quests, hive, shop, and bee

Quests groups goals by life area. Hive turns finished goals into colored cells. Shop spends honey on cosmetics. The bee tab is the passport, streak, and collection.

<p>
  <a href="screenshots/15-quests.png"><img src="screenshots/15-quests.png" alt="Quests" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/16-quest-detail.png"><img src="screenshots/16-quest-detail.png" alt="Quest detail" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/17-hive.png"><img src="screenshots/17-hive.png" alt="Hive" width="200" /></a>
  <br/>Quests · Quest detail · Hive
</p>
<p>
  <a href="screenshots/18-shop.png"><img src="screenshots/18-shop.png" alt="Shop" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/19-bee.png"><img src="screenshots/19-bee.png" alt="Bee passport" width="200" /></a>
  <br/>Shop · Bee passport
</p>

### Settings and support

Settings holds the morning and evening notification toggles. Bee supporter lists optional gifts and prices when Play Billing is available. Every feature stays free.

<p>
  <a href="screenshots/21-settings.png"><img src="screenshots/21-settings.png" alt="Settings" width="200" /></a>
  &nbsp;&nbsp;&nbsp;
  <a href="screenshots/22-supporter.png"><img src="screenshots/22-supporter.png" alt="Supporter" width="200" /></a>
  <br/>Settings · Supporter
</p>

## For developers

- **UI:** Jetpack Compose, Navigation Compose, Material 3
- **State and DI:** Hilt, ViewModels, Kotlin Flow
- **Storage:** Room (`bee_hive.db`) and DataStore preferences
- **Other:** WorkManager notifications, Lottie, Coil SVG cosmetics, Play Billing for optional gifts

Main packages under `app/src/main/java/com/devforgely/beeproductive/`:

- `ui/` screens and view models
- `domain/model/` hive rules, streaks, honey, and the 90-day cycle
- `data/` Room entities, DAO, and repositories

The Room database starts at **version 1**. Schema JSON lives in `app/schemas/`. Destructive fallback is not enabled, so a later schema change needs an explicit `Migration`. If an older install still has a previous database file, clear app data before running this version.

Unit tests:

```bat
gradlew.bat :app:testDebugUnitTest
```
