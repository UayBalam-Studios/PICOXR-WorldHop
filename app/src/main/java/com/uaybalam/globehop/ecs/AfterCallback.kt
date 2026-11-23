package com.uaybalam.globehop.ecs

import android.os.Handler
import android.os.Looper

/**
 * Runs work on the main thread after the SDK event callback in progress returns (D50 C3). The SDK delivers its ECS
 * events (AudioEvents, AnimationEvents) on the main thread through an async task, and some calls wait on the SDK's own
 * thread: `AudioPlayerController.close()` inside `AudioEvents.PlaybackCompleted` deadlocked the main thread (an ANR on
 * the headset, its stack in `CompanionAudio.onCompleted` → `close` → `runBlocking`). So anything that plays, stops or
 * closes a resource in answer to such an event goes through here.
 */
object AfterCallback {
    private val handler = Handler(Looper.getMainLooper())

    fun post(block: () -> Unit) {
        handler.post(block)
    }
}
