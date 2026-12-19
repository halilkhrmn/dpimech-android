package io.github.halilkhrmn.dpimech.automation

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import io.github.halilkhrmn.dpimech.DpimechApp
import io.github.halilkhrmn.dpimech.R
import io.github.halilkhrmn.dpimech.core.Automation
import io.github.halilkhrmn.dpimech.core.Automation.Step
import io.github.halilkhrmn.dpimech.engine.BypassVpnService
import io.github.halilkhrmn.dpimech.engine.EngineLog
import io.github.halilkhrmn.dpimech.engine.EngineState
import io.github.halilkhrmn.dpimech.engine.VpnPermission
import io.github.halilkhrmn.dpimech.ui.MainActivity

/**
 * Invisible: lets Key Mapper, Tasker and similar apps turn the bypass on, off or toggle it
 * ([Automation] actions, issue #55). An activity, not a broadcast receiver: Android 12+ does not
 * let a background broadcast start the VPN's foreground service, an activity start may. Does
 * nothing unless the user allowed it in Settings.
 */
class AutomationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as DpimechApp
        val action = intent.action
        val name = intent.getStringExtra(Automation.EXTRA_PROFILE)
        val from = referrer?.host ?: "?"
        if (!app.settings.settings.value.allowAutomation) {
            EngineLog.add("automation: $action from $from ignored (off in Settings)")
            toast(getString(R.string.automation_off))
            finish()
            return
        }
        val running = when (val s = EngineState.flow.value) {
            is EngineState.Running -> s.profileId
            is EngineState.Starting -> s.profileId
            else -> null
        }
        when (val step = Automation.decide(action, name, app.profiles.saved.value, running)) {
            is Step.Start -> {
                val profile = step.profile
                if (!profile.proxy && VpnPermission.ask(this, "automation") != null) {
                    // No VPN permission yet: the main screen asks for it, then turns the profile on.
                    startActivity(
                        Intent(this, MainActivity::class.java)
                            .putExtra(MainActivity.EXTRA_START_PROFILE, profile.id)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                } else {
                    EngineLog.add("automation: turning on \"${profile.name}\" ($from)")
                    app.profiles.select(profile.id)
                    app.startBypass(this, profile)
                }
            }
            Step.Stop -> {
                EngineLog.add("automation: turning off ($from)")
                BypassVpnService.stop(this)
            }
            Step.Nothing -> Unit
            is Step.UnknownProfile -> {
                EngineLog.add("automation: no profile \"${step.name}\"")
                toast(getString(R.string.automation_no_profile, step.name))
            }
            Step.NoProfiles -> toast(getString(R.string.automation_no_profiles))
            Step.UnknownAction -> EngineLog.add("automation: unknown action $action")
        }
        finish()
    }

    private fun toast(text: String) = Toast.makeText(applicationContext, text, Toast.LENGTH_LONG).show()
}
