package com.uaybalam.worldhop.core.keys

/** The services a key is for (D60): SerpApi for fares and Things to do, Anthropic for Plan my trip. [code] is logged. */
enum class ApiKind(val code: String) {
    SERPAPI("serpapi"),
    ANTHROPIC("anthropic"),
    ;

    companion object {
        fun fromCode(code: String): ApiKind? = entries.firstOrNull { it.code == code }
    }
}
