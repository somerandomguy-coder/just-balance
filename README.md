# Just Balance

An Android app that does one thing: it reads CommBank alerts, keeps a private log, and shows one number.

> Unofficial personal project. Not affiliated with or endorsed by CommBank.

- You type in your balance once. After that, alerts move it up and down.
- If the number is off, tap it and type the real one. The difference is logged as a correction.
- An alert with unfamiliar wording is shown as "Not counted" and never guessed at.
- The app has no internet permission. Account digits and login codes are hidden before anything is saved.

The number is an estimate: payments that send no alert, such as some direct debits, need a correction.

Diagrams: [docs/diagrams](docs/diagrams/README.md).

## Run it

```sh
flutter test
cd android && ./gradlew :app:testDebugUnitTest
flutter build apk --release
adb install -r build/app/outputs/flutter-apk/app-release.apk
```

Run the build once before the Gradle tests: it creates `gradlew`. Then open the app, set your balance and turn on notification access. If Android says the setting is restricted, go to the app's App info, open the ⋮ menu and choose **Allow restricted settings**.

The APK is signed with the debug key of the PC that built it. Installing one signed with a different key means uninstalling first, which **deletes the log**.

## Teach it a new alert

1. Copy the wording of a "Not counted" entry, with a made-up amount.
2. Add a rule to `AlertParser.kt` and a test to `AlertParserTest.kt`. Match the whole sentence.
3. Install again. Old alerts with that wording are counted too, unless you've corrected the balance since.

Never commit real alerts or amounts.

## License

[MIT](LICENSE)
