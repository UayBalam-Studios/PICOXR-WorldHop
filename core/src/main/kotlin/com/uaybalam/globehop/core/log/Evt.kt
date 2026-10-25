package com.uaybalam.globehop.core.log

/**
 * An acceptance event produced by pure `:core` code. The app logs it through GhLog as `EVT <name> key=value ...`
 * (TECH-02), so reducers stay free of Android logging and tests can check what they emit.
 */
data class Evt(val name: String, val args: List<Pair<String, Any?>>) {
    operator fun get(key: String): Any? = args.firstOrNull { it.first == key }?.second

    fun format(): String = EvtFormat.format(name, *args.toTypedArray())
}

fun evt(name: String, vararg args: Pair<String, Any?>) = Evt(name, args.toList())
