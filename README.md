# BELC Fitness (Android)

Local-first fitness, nutrition, hydration, habit and wellness app. Dark "liquid glass" UI.
**Roman Urdu + simple English guide.** / *Yeh guide beginners ke liye hai.*

> ⚠️ **Honest status / Sahi halat:** Is project ka APK abhi tak kisi machine par build **verify nahi hua**.
> Code audit aur fixes kiye gaye hain, lekin Gradle build/tests sirf GitHub Actions mein chalne hain.
> Pehli baar workflow chalane par agar red error aaye, to us ka pehla error share karein.

---

## 1. App kya hai? / What it does

- **Home:** daily dashboard, quick add (water, weight, sleep), streaks.
- **Fitness:** workouts, exercise library, workout builder, steps/activity, weight & body measurements.
- **Nutrition:** hydration tracker, meal logging, local food catalog (values are *estimates*).
- **Journal / Habits / Planner:** mood journal, habits, tasks, goals.
- **Profile:** safe calculators (BMI note, BMR/TDEE estimates), analytics, achievements, JSON/CSV export, delete-all-data.
- **Sab data phone mein hi rehta hai** (Room database). Koi account ya internet zaroori nahi.

📸 *Screenshots: placeholder — apni real screenshots yahan add karein (`docs/screenshots/`). Maine koi fake screenshot nahi banayi.*

## 2. Stack / Requirements

| Cheez | Value (project files se) |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3 |
| Database | Room (SQLite) + DataStore |
| Package / App ID | `com.example` (namespace), `com.aistudio.belcfitness.kxzmqp` (applicationId, AI Studio ne diya — Play Store se pehle apna ID rakhein) |
| minSdk / targetSdk / compileSdk | 24 / 36 / 36 |
| Android Gradle Plugin / Kotlin / Gradle | 9.1.1 / 2.4.21 / 9.3.1 |
| Java | 17 (CI mein) |

## 3. Local run (Android Studio)

1. Android Studio kholein → **Open** → project folder chunein.
2. Agar `gradlew` na ho (is ZIP mein nahi tha), Android Studio Gradle 9.3.1 khud download karta hai; ya terminal mein `gradle wrapper --gradle-version 9.3.1` chalayein.
3. Project root mein `debug.keystore` chahiye (build file isay use karti hai). Banane ke liye:
   ```
   keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
   ```
   (Yeh `.gitignore` mein hai, GitHub par upload nahi hota.)
4. Emulator ya phone select karke **Run** dabayein.

`.env` is app ke liye zaroori **nahi** hai. Agar kabhi API key use karein, `.env` banayein (`.env.example` dekhein) aur use kabhi GitHub par na dalein.

## 4. Tests

```
./gradlew :app:testDebugUnitTest
```
Is mein `FitnessCalculationEngineTest`, naya `CsvUtilsTest`, aur Robolectric example hain. `androidTest` (device par) alag hai: `./gradlew :app:connectedDebugAndroidTest`.

## 5. GitHub par upload

1. github.com par naya repository banayein (**Private** behtar hai).
2. Poora project upload karein (`.github/workflows/android-apk.yml` shamil honi chahiye, `.github` folder hidden hota hai — Git/GitHub Desktop use karein ya "Add file → Upload files" mein folder drag karein).
3. Branch ka naam `main` ya `master` rakhein.

Workflow file: `.github/workflows/android-apk.yml`
Triggers: push/PR (main, master) aur manual **Run workflow**.

## 6. Cloud APK download steps

1. Repository → **Actions** tab.
2. **Android APK Build** workflow chunein → **Run workflow** (ya latest run kholein).
3. Green ✅ hone tak intezar karein.
4. Run kholein → neeche **Artifacts** → `belc-fitness-debug-apk` download karein (ZIP).
5. ZIP **extract** karein → `app-debug.apk`.

## 7. Phone mein install

1. APK phone mein bhejein (USB, Drive, WhatsApp "document", etc.).
2. APK kholein. Android poochay to **"Install unknown apps"** us app ke liye allow karein jis se APK khol rahe hain (Files, Chrome…).
3. Install ke baad yeh permission wapas **band** kar dein (security ke liye).
4. Yeh **debug APK** hai: testing ke liye, Play Store release nahi.

## 8. Update ke baad dobara build

Code change → push → Actions mein nayi run → naya artifact. **Zaroori:** har nayi APK par pehle wali app **uninstall** karni pad sakti hai agar signing key badal jaye (error: *App not installed*). Workflow debug key cache karta hai, lekin GitHub cache purani hone par delete kar sakta hai. (Uninstall se app ka local data delete ho jata hai — pehle Profile → Export JSON karein.)

## 9. Troubleshooting

- **Workflow nazar nahi aata:** `.github/workflows/android-apk.yml` repo mein hai? Branch `main`/`master` hai?
- **Build fail:** failed run kholein, pehla **red** section copy karke share karein.
- **Java/Gradle/SDK mismatch:** workflow Java 17 + Gradle 9.3.1 use karta hai; versions `gradle/libs.versions.toml` mein hain. Bina wajah ke versions na badlein.
- **`gradlew` missing:** workflow khud wrapper bana leta hai. Local mein: `gradle wrapper --gradle-version 9.3.1`.
- **Artifact missing:** build step fail hua ho ga; Artifacts sirf success ke baad aate hain. Retention 14 din.
- **Install blocked:** section 7 dekhein.
- **App crash/storage:** Android Studio **Logcat** dekhein. Export ke liye app cache folder use hota hai.

## 10. GitHub free limits

GitHub Actions ki free minutes/storage ki limits hoti hain aur **badal sakti hain**. Private repos par quota zyada jaldi khatam ho sakta hai. "Unlimited free" ka wada nahi.

## 11. Privacy / Security

- Kabhi API keys, passwords, `.env`, `*.jks`/`*.keystore`, `google-services.json` GitHub par upload na karein.
- `.gitignore` in cheezon ko rokta hai, phir bhi upload se pehle check karein.
- Frontend/APK mein rakhi har key public samjhein.
- App ka data sirf device par hai; export file aap khud share karte hain.

## 12. Changelog (is audit mein)

- **CI:** GitHub Actions workflow add (debug APK + alag unit-test job); wrapper missing ho to generate; debug keystore CI mein banta hai (pehle CI debug build is wajah se fail hoti).
- **Export:** JSON ab measurements, activity, habits, completions, tasks, goals bhi shamil karta hai (pehle "complete" likha tha magar adhoora tha).
- **CSV:** commas/quotes/newlines aur formula-injection (`= + - @`) se safe (`csvField`), naya unit test.
- **Data delete:** "Delete All Local Data" ab ek database transaction mein hota hai (aadha delete nahi hoga).
- **UI honesty:** export message ab "Exported cleanly" nahi kehta (share sheet khulne ka matlab save hona nahi); reminder switches ab saaf batate hain ke sirf preference save hoti hai.
- `.gitignore` mazboot (secrets, keystores, APK/AAB).

### Known limitations / Baqi masail

- **Reminders kaam nahi karte:** Water/Workout reminder toggles sirf preference save karte hain; koi scheduled notification nahi bhejta. Real reminders ke liye WorkManager/AlarmManager chahiye (alag feature, abhi nahi kiya).
- Build/test locally ya CI mein abhi chala kar verify **nahi** hue (is environment mein Android SDK aur internet nahi tha).
- `compileSdk 36.1` / AGP 9.1.1 / Kotlin 2.4.21 jaise versions maine nahi badle aur verify bhi nahi kiye.
- Habit "reminder time" field sirf label hai.
- `androidTest` device par chalana parta hai.
- Koi release/signed build configure nahi (sirf debug).
- `data_extraction_rules.xml` / `backup_rules.xml` sample hain; `allowBackup=false` hai.
