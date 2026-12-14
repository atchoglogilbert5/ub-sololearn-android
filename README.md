# UB Sololearn for Android

Native Android MVP for Universität Bielefeld Informatik. The first two Library Management features cover Haskell type aliases and algebraic data types. The app has Home, Work, Learn, Practice, and Settings tabs.

## Build

Use PowerShell 7, a JDK, Android SDK Platform 35, and Android SDK Build Tools 35.0.1. The minimum Android version is 8.0 (API 26).

    ./build.ps1 -PlatformJar path/to/android.jar -BuildTools path/to/build-tools -OutputApk UB-Sololearn.apk -KeyStore path/to/local-keystore.jks -ClientId YOUR_PUBLIC_GITHUB_OAUTH_CLIENT_ID

Use a GitHub OAuth app with Device Flow enabled. The public Client ID can be passed at build time or entered during setup. Keep the signing key outside Git and reuse it for upgrades. The build refuses to generate a replacement signing key. Provide the original keystore for updates, or create one permanent key for a new installation.

Sign in to GitHub in Settings and start Library Management in Learn to create its private practice repository. Passing solutions are committed to that repository as Haskell files. Gmail authorization is not configured in this MVP. Profile photos and manually recorded applications are saved on the device.

## Study progress backup

Version 0.4.4 creates `ub-sololearn-progress` as a private repository in the signed-in GitHub account. On sign-in, app resume, step completion, or manual sync in Settings, it merges completed learning steps and project-start state into `progress.json`. Existing local progress is retained. Use the same GitHub account on another device to restore progress. Credentials and application checkboxes are not uploaded. Version 0.4.5 also backs up the selected, resized JPEG to `profile-photo.jpg` in the same private repository. The repository must remain private and have the description `UB Sololearn private study progress.`. Coding solutions continue to use their separate repository.

## Permanent APK signing and GitHub connection

The GitHub Actions workflow requires repository secret `UB_KEYSTORE_BASE64` (the permanent keystore encoded as Base64). Set `UB_KEYSTORE_PASSWORD` if the key does not use the legacy local password. The keystore alias is `ub-sololearn`; its key and store passwords must match. Never commit the keystore or its Base64 value to this public repository. Retain a secure backup and reuse exactly the same signing key for future updates.

Optionally set the public repository Actions variable `UB_OAUTH_CLIENT_ID` to your own OAuth app's Client ID with Device Flow enabled. This removes the need to manually enter the ID on a fresh install. OAuth access tokens remain encrypted locally in Android Keystore and are not uploaded to the progress repository. Installing an update over the existing installation with the same signing key preserves app data and sign-in; a full uninstall clears the local connection. Reconnect to restore previously synchronized study progress.

## Profile photo backup (0.4.5)

Sync from Settings or sign in to back up your selected profile picture (JPEG, up to 512 pixels per side). The same account restores the cloud picture on a fresh install. Newly selected local photos replace the cloud copy; otherwise the cloud copy is restored if different. Previous versions may remain in private Git history. Do not make the progress repository public.

Version 0.4.6 updates Home to an open house outline and replaces the Profile navigation tab with a Settings gear. Existing photo, metrics, and account controls remain available in Settings.

## Typography (0.4.10)

Oxanium is used for headings and controls, JetBrains Mono for body text and code. Both fonts are bundled for offline use under the SIL Open Font License 1.1; license notices are in `res/raw`. System font fallbacks remain available.

## Settings (0.4.14)

Connections opens GitHub and Gmail controls. Display offers Follow phone, Light, or Dark appearance, saved locally; the existing dark appearance remains the default. APK downloads remain at the bottom of Settings. Gmail authorization is not implemented.
