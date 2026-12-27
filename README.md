# deletestupid

Android application that watches selected package-installer screens and makes a best-effort attempt to cancel installation when the exact configured package name is visible.

- Application ID: `com.delete.stupid`
- Minimum Android: 8.0 (API 26)
- Compile / target SDK: 35
- Language: Kotlin
- No root, ADB, server, or Device Owner enrollment required.

## What it does

1. Lets the user configure one exact Android package name.
2. Provides a shortcut to Android Accessibility settings.
3. Observes known Android package-installer interfaces while the Accessibility service is enabled.
4. If the exact package name is exposed in the installer's accessibility tree, it tries to click a visible Cancel button. If no such button is exposed, it tries the system Back action.
5. Shows the service state in the app.

## Important Android limitations

This is **not a guaranteed installation blocker**. Android does not expose a public API that lets an ordinary third-party application veto another application's installation. Installer screens may hide the package name, use a different installer package, or ignore accessibility actions. In those cases this app cannot stop installation.

Accessibility access is powerful. Enable it only if you understand and accept that the service reads visible text in supported installer windows. The service does not collect or transmit data.

The app does not silently uninstall applications, does not claim to be Device Owner, and does not request Device Admin privileges. If an app is already installed, remove it through Android's normal Settings interface.

## Build

GitHub Actions builds debug and release APKs on every push to `main`.

1. Open the repository's **Actions** tab.
2. Open the latest successful **Android build** run.
3. Download `deletestupid-debug-apk` or `deletestupid-release-apk` under **Artifacts**.

The release artifact is currently signed with the standard debug key for test installation. Do not distribute it as a production release. Configure a private signing key before publishing.

## License

GNU General Public License v3.0. See [LICENSE](LICENSE).
