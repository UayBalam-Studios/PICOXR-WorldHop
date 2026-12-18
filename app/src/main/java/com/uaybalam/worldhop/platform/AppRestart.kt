package com.uaybalam.worldhop.platform

import android.app.LocaleManager
import android.content.Intent
import android.content.res.Configuration
import android.os.LocaleList
import android.os.Process
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.core.config.L10nConfig
import com.uaybalam.worldhop.core.l10n.LanguageChoice
import com.uaybalam.worldhop.core.l10n.UiLanguage
import com.uaybalam.worldhop.log.GhLog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * A language change restarts World Hop (D59), so nothing built in the old language survives: the globe's labels, the
 * guide's text, the planner's lines, the search index. In one go:
 * 1. the globe closes, and the app's other windows and the room go with it (D41);
 * 2. the stores write what's pending (trip.json's 500 ms wait, saved trips, recents, plans), for at most
 *    RESTART_FLUSH_TIMEOUT_MS;
 * 3. the app's locales are set (Settings → Language) and RestartActivity starts in its own process; there it ends this
 *    process, waits until it's gone and opens the launch window, which so starts in a fresh process.
 *
 * Android keeps the choice (LocaleManager.applicationLocales), so nothing of it is in the app's files. A change of the
 * headset's language or region while World Hop runs restarts it too ([onConfigurationChanged]). Main thread.
 */
class AppRestart(private val container: AppContainer) {
    private var restarting = false

    /** Settings → Language's current choice, from the app's own locale list. */
    fun choice(): LanguageChoice = LanguageChoice.of(appLocales())

    /** The headset's languages, as tags, for `dump_state`. */
    fun systemLocales(): List<String> =
        localeManager()?.systemLocales?.toLanguageTags()?.split(',')?.filter { it.isNotBlank() }.orEmpty()

    fun appLocales(): List<String> =
        localeManager()?.applicationLocales?.toLanguageTags()?.split(',')?.filter { it.isNotBlank() }.orEmpty()

    /** [choice] from Settings → Language (or DBG `language`): its locales, then the restart. Nothing when it's the current one. */
    fun choose(choice: LanguageChoice, source: String) {
        val from = choice()
        if (choice == from || restarting) {
            GhLog.evt("language_set", "from" to from.code, "to" to choice.code, "source" to source, "result" to "unchanged")
            return
        }
        val tags = choice.tags(container.locale.region)
        GhLog.evt("language_set", "from" to from.code, "to" to choice.code, "tags" to tags.joinToString(",").ifEmpty { "-" }, "source" to source)
        restart(REASON_LANGUAGE) { localeManager()?.applicationLocales = LocaleList.forLanguageTags(tags.joinToString(",")) }
    }

    /**
     * The process's configuration changed: a new headset language or region (or a choice made on the system's App
     * languages page) restarts World Hop when it changes what it shows or how it formats.
     */
    fun onConfigurationChanged(config: Configuration) {
        if (restarting) return
        val app = container.app
        val ui = UiLanguage.of(app.createConfigurationContext(config).getString(R.string.ui_language)) ?: UiLanguage.EN
        val now = AppLocale(ui, AppLocale.systemRegion(app) ?: container.locale.region)
        if (now == container.locale) return
        GhLog.evt("app_locale_changed", "ui" to now.ui.code, "region" to (now.region ?: "-"), "was_ui" to container.locale.ui.code)
        restart(REASON_SYSTEM) {}
    }

    private fun restart(reason: String, setLocales: () -> Unit) {
        restarting = true
        GhLog.evt("app_restart", "reason" to reason, "step" to "close")
        container.containers.closeGlobe(REASON_RESTART)
        container.mainScope.launch {
            delay(L10nConfig.RESTART_CLOSE_WAIT_MS)
            val flushed = withTimeoutOrNull(L10nConfig.RESTART_FLUSH_TIMEOUT_MS) { container.flushStores() } != null
            GhLog.evt("app_restart", "reason" to reason, "step" to "relaunch", "flushed" to flushed)
            // One main-thread step: nothing runs between the new locales and the end of this process.
            setLocales()
            val app = container.app
            app.startActivity(
                Intent(app, RestartActivity::class.java)
                    .putExtra(RestartActivity.EXTRA_PID, Process.myPid())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION),
            )
            // RestartActivity ends this process once it runs: PICO removes an app's windows when its main process dies,
            // so dying first would take RestartActivity's with it. Should it never run, this process ends anyway.
            delay(L10nConfig.RESTART_DEATH_WAIT_MS + L10nConfig.RESTART_HELPER_WAIT_MS)
            GhLog.evt("app_restart", "reason" to reason, "step" to "helper_missing")
            Process.killProcess(Process.myPid())
        }
    }

    private fun localeManager(): LocaleManager? = container.app.getSystemService(LocaleManager::class.java)

    companion object {
        const val REASON_LANGUAGE = "language"
        const val REASON_SYSTEM = "system"
        const val REASON_RESTART = "restart"
    }
}
