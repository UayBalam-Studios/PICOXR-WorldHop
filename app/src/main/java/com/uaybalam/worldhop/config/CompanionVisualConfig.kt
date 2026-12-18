package com.uaybalam.worldhop.config

/** Chupi's look in the app (D50). Colors are ARGB. */
object CompanionVisualConfig {
    /**
     * The faint ring round Chupi that the system's look-at highlight lights up (the human's choice, 2026-11-23). That
     * highlight has no strength setting (`HoverEffectComponent` takes nothing, knowledge base and `javap`), and on the
     * whole bird it read too strong, so only this ring carries it: white, barely there until you look at Chupi.
     */
    const val HALO = 0xFFFFFFFF.toInt()
    const val HALO_OPACITY = 0.10f
}
