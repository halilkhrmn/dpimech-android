package io.github.halilkhrmn.dpimech.engine

import io.github.halilkhrmn.dpimech.core.CrashRecord
import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import java.io.File

/**
 * Keeps what explains a crash for the next problem report, on the phone only: the log goes to a
 * file as well, an uncaught exception writes its stack trace, and [BypassVpnService] marks the
 * time it spends turning a profile on (a crash in native code leaves no trace, only that mark).
 * At the next start the previous run's end is put into the log, once.
 */
object CrashRecorder {
    private const val LOG = "log.txt"
    private const val CRASH = "crash.txt"
    private const val STARTING = "starting"
    private const val RUNNING = "running"
    private var dir: File? = null

    /** Call first thing in Application.onCreate. */
    @Synchronized
    fun install(context: Context) {
        if (dir != null) return
        val filesDir = context.filesDir
        dir = filesDir
        val crash = File(filesDir, CRASH)
        val marker = File(filesDir, STARTING)
        val last = EngineLog.attach(File(filesDir, LOG), CrashRecord.PREVIOUS_LINES)
        val trace = runCatching { if (crash.exists()) crash.readLines() else emptyList() }.getOrDefault(emptyList())
        CrashRecord.previousRun(trace, marker.exists(), last).forEach(EngineLog::add)
        crash.delete()
        marker.delete()
        // Android can end the app while the bypass is on (memory, battery saving): say so, since
        // the user only sees that it turned off by itself.
        val running = File(filesDir, RUNNING)
        if (running.exists()) EngineLog.add("the app was ended while the bypass was on${exitReason(context)}")
        running.delete()
        val before = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, e ->
            runCatching { crash.writeText(CrashRecord.trace(e, thread.name).joinToString("\n")) }
            before?.uncaughtException(thread, e)
        }
    }

    /** Around turning a profile on: a run that dies in between is reported at the next start. */
    fun starting(on: Boolean) {
        val marker = File(dir ?: return, STARTING)
        runCatching { if (on) marker.writeText("") else marker.delete() }
    }

    /** While a profile is on, so the next start can tell when Android ended the app meanwhile. */
    fun running(on: Boolean) {
        val marker = File(dir ?: return, RUNNING)
        runCatching { if (on) marker.writeText("") else marker.delete() }
    }

    /** Why Android ended the app the last time, on versions that tell (11+). */
    private fun exitReason(context: Context): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return ""
        return runCatching {
            val info = context.getSystemService(ActivityManager::class.java)
                .getHistoricalProcessExitReasons(context.packageName, 0, 5)
                .firstOrNull { it.processName == context.packageName } ?: return ""
            val reason = when (info.reason) {
                ApplicationExitInfo.REASON_LOW_MEMORY -> "low memory"
                ApplicationExitInfo.REASON_SIGNALED -> "killed, signal ${info.status}"
                ApplicationExitInfo.REASON_USER_REQUESTED -> "stopped by the user or an update"
                ApplicationExitInfo.REASON_CRASH -> "crash"
                ApplicationExitInfo.REASON_CRASH_NATIVE -> "native crash"
                ApplicationExitInfo.REASON_ANR -> "not responding"
                ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "too much battery or CPU use"
                else -> "reason ${info.reason}"
            }
            ": $reason${info.description?.let { " ($it)" }.orEmpty()}"
        }.getOrDefault("")
    }
}
