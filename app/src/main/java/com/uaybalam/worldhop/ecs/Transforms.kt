package com.uaybalam.worldhop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent

/**
 * The TransformComponent every Entity is created with. Setting a new one replaces it, but the SDK's Scene Inspector
 * logs each replacement at error level ("component TransformComponent already exists"), so GlobeHop updates this
 * one in place, as the 6.1 knowledge base's "Mounting components" page recommends. Main thread.
 */
val Entity.transform: TransformComponent
    get() = components[TransformComponent::class.java] ?: TransformComponent().also { components.set(it) }
