package com.courier.example

import android.os.Bundle
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.courier.android.Courier
import com.courier.android.activity.CourierActivity
import com.courier.android.models.CourierInboxListener
import com.courier.android.models.CourierTrackingEvent
import com.courier.android.modules.addInboxListener
import com.courier.android.modules.signIn
import com.courier.android.modules.tenantId
import com.courier.android.modules.userId
import com.courier.example.databinding.ActivityMainBinding
import com.courier.example.fragments.AuthFragment
import com.courier.example.fragments.InboxFragment
import com.courier.example.fragments.PreferencesFragment
import com.courier.example.fragments.PushFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch


class MainActivity : CourierActivity() {

    private lateinit var inboxListener: CourierInboxListener

    private val authFragment by lazy { AuthFragment() }
    private val inboxFragment by lazy { InboxFragment() }
    private val sendFragment by lazy { PushFragment() }
    private val preferenceFragment by lazy { PreferencesFragment() }

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setup()
    }

    private suspend fun authenticate() {
        try {
            Courier.shared.userId?.let { userId ->
                val prefs = AuthPreferences(this@MainActivity)
                val apiUrls = prefs.getApiUrls()

                val jwt = ExampleServer().fetchJWT(
                    tokenUrl = prefs.tokenUrl ?: ExampleServer.DEFAULT_TOKEN_URL,
                    userId = userId,
                    restUrl = apiUrls.rest
                )

                val tenantId = Courier.shared.tenantId

                Courier.shared.signIn(
                    userId = userId,
                    tenantId = tenantId,
                    accessToken = jwt,
                    apiUrls = apiUrls
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // The token server can be down, reply with an error or have a bad URL saved. Show the
            // error and keep the app open so the Token URL can be fixed on the Auth tab.
            Log.e("MainActivity", "Sign in on launch failed", e)
            if (!isFinishing && !isDestroyed) {
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle("Couldn't sign in")
                    .setMessage(e.toString())
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    private fun setup() {

        binding = ActivityMainBinding.inflate(layoutInflater).apply {
            setContentView(root)
        }

        setCurrentFragment(authFragment)

        binding.bottomNavigationView.setOnItemSelectedListener {
            return@setOnItemSelectedListener when (it.itemId) {
                R.id.auth -> setCurrentFragment(authFragment)
                R.id.inbox -> setCurrentFragment(inboxFragment)
                R.id.send -> setCurrentFragment(sendFragment)
                R.id.preferences -> setCurrentFragment(preferenceFragment)
                else -> false
            }
        }

        // Authenticate the user
        lifecycleScope.launch {

            authenticate()

            inboxListener = Courier.shared.addInboxListener(
                onUnreadCountChanged = { count ->
                    setBadge(count)
                }
            )

        }

    }

    fun setCurrentFragment(fragment: Fragment, addToBackStack: Boolean = false): Boolean {
        supportFragmentManager.beginTransaction().let {
            it.replace(R.id.fragmentContainer, fragment)
            if (addToBackStack) {
                it.addToBackStack(null)
            }
            return@let it.commit()
        }
        return true
    }

    private fun setBadge(value: Int) {
        val badge = binding.bottomNavigationView.getOrCreateBadge(R.id.inbox)
        badge.backgroundColor = ContextCompat.getColor(this, R.color.blue_700)
        badge.badgeTextColor = ContextCompat.getColor(this, R.color.white)
        badge.maxCharacterCount = 3
        badge.verticalOffset = 2
        badge.isVisible = value > 0
        badge.number = value
    }

    override fun onDestroy() {
        super.onDestroy()
        // Not set yet if the activity is destroyed while sign-in is still running.
        if (::inboxListener.isInitialized) {
            inboxListener.remove()
        }
    }

    override fun onPushNotificationClicked(pushNotification: Map<String, String>) {
        showPushNotificationPopup(
            context = this,
            title = "Message clicked",
            code = pushNotification.toJsonString(),
        )
    }

    override fun onPushNotificationDelivered(pushNotification: Map<String, String>) {
        showPushNotificationPopup(
            context = this,
            title = "Message delivered",
            code = pushNotification.toJsonString(),
        )
    }

}