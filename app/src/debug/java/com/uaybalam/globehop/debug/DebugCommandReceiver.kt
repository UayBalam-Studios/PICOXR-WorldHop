package com.uaybalam.globehop.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.DebugCommand
import com.uaybalam.globehop.platform.GlobeHopApp

/** Parses `--es cmd <cmd> [--es arg <value>]` and forwards it to `AppContainer.debugCommands` (TECH-03). */
class DebugCommandReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val cmd = intent.getStringExtra(EXTRA_CMD) ?: return
        // D60: a key only through DebugCommandProvider, from the shell; its argument is never logged here.
        if (cmd == DebugCommandProvider.CMD_API_KEY) return GhLog.evt("debug_cmd_refused", "cmd" to cmd, "reason" to "provider_only")
        val arg = intent.getStringExtra(EXTRA_ARG)
        GhLog.evt("debug_cmd", "cmd" to cmd, "arg" to arg)
        val app = context.applicationContext as? GlobeHopApp ?: return
        app.container.debugCommands.tryEmit(DebugCommand(cmd, arg))
    }

    private companion object {
        const val EXTRA_CMD = "cmd"
        const val EXTRA_ARG = "arg"
    }
}
