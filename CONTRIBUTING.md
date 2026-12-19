# Courier Android Contribution Guide

## Getting Started

1. Clone the repo and open `courier-android` with Android Studio
2. Open terminal navigate to root directory run 

```bash 
sh env_setup.sh
```

This creates two gitignored files:
	- `app/src/main/java/com/courier/example/Env.kt` for the example app, from `app/EnvSample.kt`. It only needs a brand ID, and only for the styled screens. It has no API key on purpose
	- `android/src/androidTest/java/com/courier/app/Env.kt` (package `com.courier.app`) for the instrumented tests, from `EnvSample.kt`. Fill in your Courier values here ([Courier API Keys](https://app.courier.com/settings/api-keys))

3. Add a `google-services.json` at `app/google-services.json` (gitignored). The example applies the Google Services plugin, so it doesn't build without one. Use the file from your own Firebase project with an Android app for `com.courier.example_app` ([Firebase setup](https://firebase.google.com/docs/android/setup#console)). If you aren't testing push notifications, a placeholder works: copy the one the `Example app build` job writes in `.github/workflows/ci.yml`

From here, you are all set to start working on the package! 🙌

### Signing in to the example app

The example never holds a Courier API key. It gets a JWT from a backend, the way your app should ([how Courier JWTs work](https://www.courier.com/docs/reference/auth/issue-token/)). For local development, run the token server in this repo with your key in its environment:

```bash
COURIER_API_KEY=<your key> python3 scripts/dev_token_server.py
```

Then set a user ID on the example's Auth screen and save. The default token URL, `http://10.0.2.2:8080/token`, reaches the server from the emulator. On a physical device, start the server with `HOST=0.0.0.0 ALLOWED_HOSTS=<your computer's address>`, set the Token URL to your computer's address, and allow that host in `app/src/main/res/xml/network_security_config.xml`. The server mints a token for any user ID it's sent, so only run it on your own machine or a network you trust. For an EU workspace (or any environment other than US production), also set `COURIER_API_URL` to the REST URL the app uses, such as `https://api.eu.courier.com`. The app sends its REST URL with each token request, and the server refuses a mismatch with a message saying so. The server only answers JSON requests addressed to localhost, 127.0.0.1, 10.0.2.2 or `ALLOWED_HOSTS`. `python3 scripts/dev_token_server_smoke.py` checks it against a mock, with no real key.

## Testing, Debugging & Release

While developing, you can run the project from Android Studio to test your changes. To see any changes you make in your library code will be reflected in the example app everytime you rebuild the app.

To make package changes:
1. Edit code inside of the `android` directory

To test the package changes in the example app:
1. Run `app`

To run automated tests:
1. JVM unit tests: `./gradlew :android:testDebugUnitTest` (sources under `android/src/test/`)
2. Instrumentation tests: run on a device/emulator — `./gradlew :android:connectedDebugAndroidTest` (sources under `android/src/androidTest/`). Requires `Env.kt` under `android/src/androidTest/java/com/courier/app/` (package `com.courier.app`), which `env_setup.sh` creates.

To release a new build of the SDK:
1. Change the `VERSION` in `android/src/main/java/com/courier/android/Courier.kt` to the SDK value you'd like to use
2. Use the scripts under `scripts/` (`update_version.sh`, then `git_release.sh`) from root
	- Required access to create builds in Github with Github CLI
	- Release are distributed via Jitpack.io. You can check on the progress of the release [here](https://jitpack.io/#trycourier/courier-android)
