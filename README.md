# UB Sololearn for Android

Native Android MVP for Universität Bielefeld Informatik. The first two Library Management features cover Haskell type aliases and algebraic data types. The app has Home, Money, Learn, Practice, and Profile tabs.

## Build

Use PowerShell 7, a JDK, Android SDK Platform 35, and Android SDK Build Tools 35.0.1. The minimum Android version is 8.0 (API 26).

    ./build.ps1 -PlatformJar path/to/android.jar -BuildTools path/to/build-tools -OutputApk UB-Sololearn.apk -KeyStore path/to/local-keystore.jks -ClientId YOUR_PUBLIC_GITHUB_OAUTH_CLIENT_ID

Use a GitHub OAuth app with Device Flow enabled. The public Client ID can be passed at build time or entered during setup. Keep the signing key outside Git and reuse it for upgrades. The build script uses a local MVP signing key when none exists at the supplied path.

Sign in to GitHub in Profile and start Library Management in Learn to create its private practice repository. Passing solutions are committed to that repository as Haskell files. Gmail authorization is not configured in this MVP. Profile photos and manually recorded applications are saved on the device.
