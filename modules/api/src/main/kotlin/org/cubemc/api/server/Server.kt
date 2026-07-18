package org.cubemc.api.server

import io.github.oshai.kotlinlogging.KLogger

interface Server {
    val logger: KLogger

    val startedAt: Long

    val state: State
    val isRunning: Boolean get() = state == State.RUNNING

    fun shutdown()

    enum class State {
        STARTING,
        RUNNING,
        STOPPING,
        STOPPED
    }
}