package PACKAGE_NAME

/**
 * Local credentials for the instrumented tests. `./env_setup.sh` copies this to
 * android/src/androidTest/java/com/courier/app/Env.kt (package com.courier.app).
 * The example app has its own template, app/EnvSample.kt, with no API key.
 * Mirrors courier-ios `EnvSample.swift`.
 */
class Env {
    companion object {
        const val COURIER_USER_ID = "XXXXX"
        const val COURIER_AUTH_KEY = "XXXXX"
        const val COURIER_CLIENT_KEY = "XXXXX"
        const val COURIER_BRAND_ID = "XXXXX"
        const val COURIER_PREFERENCE_TOPIC_ID = "XXXXX"
        const val COURIER_MESSAGE_TEMPLATE_ID = "XXXXX"
        const val FIREBASE_API_KEY = "XXXXXX"
        const val FIREBASE_APP_ID = "XXXXXX"
        const val FIREBASE_PROJECT_ID = "XXXXXX"
        const val FIREBASE_GCM_SENDER_ID = "XXXXXX"
    }
}
