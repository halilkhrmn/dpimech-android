package io.github.halilkhrmn.dpimech.core

import io.github.halilkhrmn.dpimech.core.Automation.ACTION_START
import io.github.halilkhrmn.dpimech.core.Automation.ACTION_STOP
import io.github.halilkhrmn.dpimech.core.Automation.ACTION_TOGGLE
import io.github.halilkhrmn.dpimech.core.Automation.Step
import kotlin.test.Test
import kotlin.test.assertEquals

class AutomationTest {
    private val s = StrategyEntry("s", "-d1")
    private val games = Profile("a", "Games", strategy = s)
    private val video = Profile("b", "Video", strategy = s)
    private val saved = SavedProfiles(listOf(games, video), selectedId = "b")

    private fun decide(action: String?, name: String?, running: String?) = Automation.decide(action, name, saved, running)

    @Test
    fun startUsesTheSelectedProfileOrTheNamedOne() {
        assertEquals(Step.Start(video), decide(ACTION_START, null, null))
        assertEquals(Step.Start(games), decide(ACTION_START, "games", null))
        assertEquals(Step.Start(games), decide(ACTION_START, "a", "b"))
        assertEquals(Step.Nothing, decide(ACTION_START, "Video", "b"))
        assertEquals(Step.UnknownProfile("Music"), decide(ACTION_START, " Music ", null))
    }

    @Test
    fun stopOnlyWhenSomethingRuns() {
        assertEquals(Step.Stop, decide(ACTION_STOP, null, "a"))
        assertEquals(Step.Nothing, decide(ACTION_STOP, "Games", null))
    }

    @Test
    fun toggle() {
        assertEquals(Step.Start(video), decide(ACTION_TOGGLE, null, null))
        assertEquals(Step.Stop, decide(ACTION_TOGGLE, null, "a"))
        assertEquals(Step.Stop, decide(ACTION_TOGGLE, "Games", "a"))
        assertEquals(Step.Start(games), decide(ACTION_TOGGLE, "Games", "b"))
    }

    @Test
    fun otherIntents() {
        assertEquals(Step.UnknownAction, decide("android.intent.action.MAIN", null, null))
        assertEquals(Step.NoProfiles, Automation.decide(ACTION_START, null, SavedProfiles(), null))
    }
}
