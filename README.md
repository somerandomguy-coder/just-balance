# Just Balance

An Android app that does one thing: it reads CommBank alerts and shows one number, what you have left.

![The app in light and dark: one big balance, and the log of alerts under it](docs/images/screen.webp)

*The real screen with made-up amounts.*

> Unofficial personal project. Not affiliated with or endorsed by CommBank.

- **Type your balance once.** After that, alerts move it up and down.
- **Wrong number? Tap it** and type the real one. The difference is logged as a correction.
- **It never guesses.** An alert with unfamiliar wording shows as "Not counted".
- **It can't send your data anywhere.** The app has no internet permission, and it hides account digits and login codes before saving.

## How it works

```mermaid
flowchart TD
    bank([CommBank alert]) --> hide[Hide account digits and codes]
    hide --> log[(Log on your phone)]
    log --> known{Wording it knows?}
    known -- yes --> number([Your balance])
    known -- no --> skip([Not counted])
```

More detail in [docs/diagrams](docs/diagrams/README.md).

## Before you try it

- AI agents wrote the code. I haven't read it in depth yet.
- The number is an estimate. Payments that send no alert, such as some direct debits, need a correction.
- It only knows CommBank's alert wordings.

## Run it

```sh
flutter test
flutter build apk --release
adb install -r build/app/outputs/flutter-apk/app-release.apk
cd android && ./gradlew :app:testDebugUnitTest
```

Run the build once before the Gradle tests: it creates `gradlew`. Then open the app, set your balance and turn on notification access. If Android says the setting is restricted, go to the app's App info, open the ⋮ menu and choose **Allow restricted settings**.

The APK is signed with the debug key of the PC that built it. Installing one signed with a different key means uninstalling first, which **deletes the log**.

## Teach it a new alert

1. Copy the wording of a "Not counted" entry, with a made-up amount.
2. Add a rule to `AlertParser.kt` and a test to `AlertParserTest.kt`. Match the whole sentence.
3. Install again. Old alerts with that wording are counted too, unless you've corrected the balance since.

Never commit real alerts or amounts.

**Built with** Flutter · Kotlin · SQLite

## License

[MIT](LICENSE)
