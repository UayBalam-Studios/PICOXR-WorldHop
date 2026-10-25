package com.uaybalam.globehop.ecs

import com.pico.spatial.core.math.Color4

/** An ARGB color from the visual config as the SDK's Color4 (unlit materials, D-14). */
fun color4(argb: Int): Color4 =
    Color4(
        ((argb shr RED_SHIFT) and CHANNEL) / CHANNEL_MAX,
        ((argb shr GREEN_SHIFT) and CHANNEL) / CHANNEL_MAX,
        (argb and CHANNEL) / CHANNEL_MAX,
        ((argb ushr ALPHA_SHIFT) and CHANNEL) / CHANNEL_MAX,
    )

private const val CHANNEL = 0xFF
private const val CHANNEL_MAX = 255f
private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
