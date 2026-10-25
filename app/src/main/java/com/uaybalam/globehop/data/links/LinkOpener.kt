package com.uaybalam.globehop.data.links

import android.content.Context

/** The result of handing a URL to another app (FR-07): [handler] is the package that took it, when known. */
data class LinkResult(val ok: Boolean, val handler: String?, val reason: String?)

/** Hands flight-result URLs to the browser (FR-07, TECH-05). Debug builds can swap in a fake from Phase 2. */
interface LinkOpener {
    fun open(context: Context, url: String): LinkResult
}
