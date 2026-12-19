package com.courier.example

import com.google.gson.Gson
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

/**
 * Gets a Courier JWT for the example's sign in.
 *
 * The app never holds a Courier API key. It asks a backend for a token, the way a production app
 * would. For local development, run `scripts/dev_token_server.py` with your key in its environment;
 * the default token URL points at it. In your own app, point this at your backend, which should
 * authenticate the request and only mint a token for the user who is signed in.
 */
internal class ExampleServer {

    data class Response(val token: String?)

    /** The token server answered, but not with a 2xx. */
    class TokenServerException(message: String) : IOException(message)

    companion object {
        // 10.0.2.2 is the emulator's alias for the computer running it. A physical device needs
        // the computer's address instead.
        const val DEFAULT_TOKEN_URL = "http://10.0.2.2:8080/token"
    }

    /**
     * [restUrl] is the REST URL the app signs in with. The token server refuses it when it mints
     * for a different environment, such as US tokens for an EU sign in.
     */
    internal suspend fun fetchJWT(tokenUrl: String, userId: String, restUrl: String): String {

        val json = JSONObject(mapOf("user_id" to userId, "rest_url" to restUrl)).toString()

        val request = Request.Builder()
            .url(tokenUrl)
            .post(json.toRequestBody("application/json".toMediaType()))
            .build()

        val res = try {
            OkHttpClient().newCall(request).dispatch<Response>()
        } catch (e: TokenServerException) {
            throw e
        } catch (e: IOException) {
            throw IOException("Couldn't reach the token server at $tokenUrl. Is scripts/dev_token_server.py running? ${e.message}", e)
        }
        return res.token ?: throw IOException("The token server at $tokenUrl returned no token")

    }

    private suspend inline fun <reified T> Call.dispatch() = suspendCoroutine<T> { continuation ->

        enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                continuation.resumeWithException(e)
            }

            override fun onResponse(call: Call, response: okhttp3.Response) {

                val body = response.body?.string()

                if (!response.isSuccessful) {
                    continuation.resumeWithException(TokenServerException("The token server at ${call.request().url} returned ${response.code}: $body"))
                    return
                }

                try {
                    continuation.resume(Gson().fromJson(body, T::class.java))
                } catch (e: Exception) {
                    continuation.resumeWithException(e)
                }

            }

        })

    }

}
