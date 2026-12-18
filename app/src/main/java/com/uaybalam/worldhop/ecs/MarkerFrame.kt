package com.uaybalam.worldhop.ecs

import com.pico.spatial.core.ecs.Entity

/**
 * Where a level's markers go (SP-06, D42): [parent] is the level's marker root under L0Group, which undoes the level's
 * growth, so markers are built in the globe frame in meters on the level's sphere R_k and turn with the globe.
 */
class MarkerFrame(val parent: Entity, val level: Int)
