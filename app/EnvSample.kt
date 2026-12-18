package com.courier.example

/**
 * Local values for the example app. `./env_setup.sh` copies this to
 * app/src/main/java/com/courier/example/Env.kt, which is gitignored.
 *
 * There is no Courier API key here on purpose. The app gets sign-in tokens from a backend
 * (scripts/dev_token_server.py for local development), so no key ships inside the app. The
 * instrumented tests' Env.kt, from the root EnvSample.kt, is separate.
 */
class Env {
    companion object {
        const val COURIER_BRAND_ID = "XXXXX"
    }
}
