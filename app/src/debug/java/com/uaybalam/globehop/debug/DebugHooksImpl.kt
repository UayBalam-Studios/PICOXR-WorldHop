package com.uaybalam.globehop.debug

import android.app.Application
import android.os.StrictMode
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pico.spatial.core.ecs.HoverEffectComponent
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.platform.resize.ContainerResizeType
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.log.LatLonValue
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.debug.probes.BlendProbe
import com.uaybalam.globehop.debug.probes.FromFieldPopup
import com.uaybalam.globehop.debug.probes.ProbeState
import com.uaybalam.globehop.debug.probes.SearchProbeButtons
import com.uaybalam.globehop.debug.probes.TapProbe
import com.uaybalam.globehop.debug.probes.ToolbarProbeButtons
import com.uaybalam.globehop.debug.probes.runBrowserProbe
import com.uaybalam.globehop.ecs.GestureSink
import com.uaybalam.globehop.ecs.GlobeHandle
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.AppRoot
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.DebugCommand
import com.uaybalam.globehop.platform.DebugHooks
import kotlinx.coroutines.launch

/**
 * Debug builds: StrictMode (TECH-09), the DBG command handler (§5.7 Phase 1 rows) and the Phase 1 probes
 * (TapProbe, the 2D probes, BlendProbe, hover, the WebView window).
 */
class DebugHooksImpl(private val app: Application) : DebugHooks {
    private val settings = DebugSettings(app)
    private val probes = ProbeState()
    private val tapProbe = TapProbe()
    private val blendProbe = BlendProbe(app.getString(R.string.probe_blend_label))
    private lateinit var container: AppContainer
    private var globe: GlobeHandle? = null
    private var hoverOn = false

    override val gestureSink: GestureSink get() = tapProbe

    override fun install(container: AppContainer) {
        this.container = container
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().penaltyLog().build())
        StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectLeakedClosableObjects().penaltyLog().build())
        GhLog.evt("debug_probe_results", "count" to settings.probeResults().size)
        container.mainScope.launch { container.debugCommands.collect(::handle) }
    }

    override fun declareContainers(scope: SpatialAppScope) =
        with(scope) {
            WindowContainer(
                id = ContainerIds.WEBPROBE,
                form = Form.Planar,
                defaultSize = WindowContainerSize(width = WEBPROBE_WIDTH, height = WEBPROBE_HEIGHT),
                resizeType = ContainerResizeType.ContentSize,
            ) {
                AppRoot(container) {
                    WebProbeWindow(
                        modifier =
                            Modifier.windowConstraints(
                                minWidth = WEBPROBE_WIDTH,
                                maxWidth = WEBPROBE_WIDTH,
                                minHeight = WEBPROBE_HEIGHT,
                                maxHeight = WEBPROBE_HEIGHT,
                            )
                    )
                }
            }
        }

    override fun onGlobeAssembled(globe: GlobeHandle) {
        this.globe = globe
        tapProbe.attach(globe)
        if (hoverOn) setHover(true)
    }

    override fun onGlobeDisposed() {
        blendProbe.remove()
        tapProbe.detach()
        globe = null
    }

    @Composable
    override fun SearchProbes() {
        SearchProbeButtons(
            state = probes,
            onBrowser = { context -> runBrowserProbe(context, container.linkOpener) },
            onWebView = container.containers::openWebProbe,
        )
    }

    @Composable
    override fun FromFieldProbe() = FromFieldPopup(probes)

    @Composable
    override fun ToolbarProbes() {
        ToolbarProbeButtons(onBlend = { blendProbe.toggle(globe) }, onHover = { setHover(!hoverOn) })
    }

    private fun handle(command: DebugCommand) {
        val c = container
        val arg = command.arg?.trim()
        when (command.cmd) {
            "open_globe" -> c.containers.openGlobe(reason = "debug")
            "close_globe" -> c.containers.closeGlobe(reason = "debug")
            "open_settings" -> c.containers.openSettings()
            "close_settings" -> c.containers.closeSettings()
            "focus" -> parseLatLon(arg)?.let { c.globeSession.setFocus(it, reason = "debug") } ?: ignored(command)
            "frame_probe" -> c.globeSession.setFrameProbe(arg == ON)
            "probe_browser" -> runBrowserProbe(c.containers.context(), c.linkOpener)
            "probe_webview" -> c.containers.openWebProbe()
            "probe_dates" -> probes.dates.value = true
            "probe_popup" -> probes.popup.value = true
            "probe_blend" -> blendProbe.toggle(globe)
            "probe_hover" -> setHover(arg == ON)
            "probe_result" -> recordProbeResult(arg) ?: ignored(command)
            "dump_state" -> dumpState()
            else -> ignored(command)
        }
    }

    private fun setHover(on: Boolean) {
        hoverOn = on
        val group = globe?.l0Group ?: return
        if (on) {
            group.components.set(HoverEffectComponent())
        } else {
            group.components.remove(HoverEffectComponent::class.java)
        }
        GhLog.evt("probe_hover", "on" to on)
    }

    /** `probe_result "key=value"`: a human probe answer, kept in `globehop_debug`. */
    private fun recordProbeResult(arg: String?): Unit? {
        val parts = arg?.split('=', limit = 2)?.takeIf { it.size == 2 && it[0].isNotBlank() } ?: return null
        settings.putProbeResult(parts[0].trim(), parts[1].trim())
        GhLog.evt("probe_result", "key" to parts[0].trim(), "value" to parts[1].trim())
        return Unit
    }

    /** `state …` (§5.7); fields that arrive in later phases read `-`. */
    private fun dumpState() {
        val s = container.globeSession.state.value
        GhLog.evt(
            "state",
            "from" to null,
            "to" to null,
            "active" to null,
            "trip" to null,
            "pax" to null,
            "dep" to null,
            "ret" to null,
            "status" to "probe_build",
            "globe_open" to s.open,
            "level" to s.level,
            "lat" to LatLonValue(s.focus.lat),
            "lon" to LatLonValue(s.focus.lon),
            "anim" to false,
            "transitioning" to false,
            "spin" to false,
            "route" to false,
            "candidates" to null,
            "toolbar_mode" to GlobeConfig.TOOLBAR_MODE,
            "suggest_mode" to null,
            "frame_probe" to s.frameProbe,
            "hover" to hoverOn,
            "blend" to blendProbe.isOn,
        )
    }

    private fun ignored(command: DebugCommand) = GhLog.evt("debug_cmd_ignored", "cmd" to command.cmd, "arg" to command.arg)

    private fun parseLatLon(arg: String?): LatLon? {
        val parts = arg?.split(' ', ',')?.filter { it.isNotBlank() } ?: return null
        val lat = parts.getOrNull(0)?.toDoubleOrNull() ?: return null
        val lon = parts.getOrNull(1)?.toDoubleOrNull() ?: return null
        return LatLon(lat, lon)
    }

    private companion object {
        const val ON = "on"
    }
}
