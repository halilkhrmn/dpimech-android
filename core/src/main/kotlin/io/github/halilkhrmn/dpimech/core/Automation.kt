package io.github.halilkhrmn.dpimech.core

/**
 * Control from other apps (issue #55): Key Mapper, Tasker, MacroDroid… start an activity with one
 * of these actions, optionally naming a profile by id or name. Off unless the user allows it in
 * Settings ([AppSettings.allowAutomation]).
 */
object Automation {
    const val ACTION_START = "io.github.halilkhrmn.dpimech.action.START"
    const val ACTION_STOP = "io.github.halilkhrmn.dpimech.action.STOP"
    const val ACTION_TOGGLE = "io.github.halilkhrmn.dpimech.action.TOGGLE"

    /** Profile id or name (name ignores case); without it the selected profile. */
    const val EXTRA_PROFILE = "profile"

    sealed interface Step {
        data class Start(val profile: Profile) : Step
        data object Stop : Step
        data object Nothing : Step
        data class UnknownProfile(val name: String) : Step
        data object NoProfiles : Step
        data object UnknownAction : Step
    }

    fun findProfile(saved: SavedProfiles, name: String?): Profile? {
        val n = name?.trim().orEmpty()
        if (n.isEmpty()) return saved.selected
        return saved.profiles.find { it.id == n } ?: saved.profiles.find { it.name.equals(n, ignoreCase = true) }
    }

    /**
     * What to do. [runningProfileId] is the profile that is on (or starting), null when off.
     * TOGGLE with a profile turns that profile on when another one (or none) runs.
     */
    fun decide(action: String?, profileName: String?, saved: SavedProfiles, runningProfileId: String?): Step {
        if (action == ACTION_STOP) return if (runningProfileId != null) Step.Stop else Step.Nothing
        if (action != ACTION_START && action != ACTION_TOGGLE) return Step.UnknownAction
        val profile = findProfile(saved, profileName)
            ?: return if (profileName.isNullOrBlank()) Step.NoProfiles else Step.UnknownProfile(profileName.trim())
        val sameRunning = runningProfileId == profile.id
        return when {
            action == ACTION_TOGGLE && runningProfileId != null && (sameRunning || profileName.isNullOrBlank()) -> Step.Stop
            sameRunning -> Step.Nothing
            else -> Step.Start(profile)
        }
    }
}
