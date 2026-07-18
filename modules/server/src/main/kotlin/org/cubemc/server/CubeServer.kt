package org.cubemc.server

import io.github.oshai.kotlinlogging.*
import lombok.SneakyThrows
import org.cubemc.api.CubeAPI
import org.cubemc.api.server.Server
import org.cubemc.server.console.ConsoleTerminal
import org.cubemc.server.utils.GameLoop
import java.util.concurrent.atomic.AtomicReference

class CubeServer : Server {
    override val logger: KLogger = KotlinLogging.logger {}
    override val startedAt: Long = System.currentTimeMillis()

    private val _state: AtomicReference<Server.State> = AtomicReference(Server.State.STARTING)
    override val state: Server.State get() = _state.get()

    private val console: ConsoleTerminal
    private val gameLoop: GameLoop = GameLoop.Builder.create {
        loopCountPerSec = 20
        onStart(::onServerStart)
        onTick(::onServerTick)
        onStop(::onServerStop)
    }

    init {
        CubeAPI.server = this
        Thread.currentThread().name = "CubeMC"

        this.console = ConsoleTerminal(this)
    }

    @SneakyThrows
    fun start(initialTime: Long) {
        val elapsedSeconds = (initialTime - startedAt) / 1000.0
        this.logger.info { "완료(§a${String.format("%.3f", elapsedSeconds)}s§r)! 도움말을 보려면 §a\"help\"§r 또는 §a\"?\"§r를 입력하세요" }
        this.gameLoop.startLoop()
    }

    override fun shutdown() {
        this._state.compareAndSet(Server.State.RUNNING, Server.State.STOPPING)
    }

    private fun shutdownReally() {
        this.logger.info { "서버 중지 중" }
        this._state.set(Server.State.STOPPED)
    }

    private fun onServerStart() {
        this._state.set(Server.State.RUNNING)
        Thread.ofVirtual().name("Console").start(console::start)
    }

    private fun onServerStop() {
        try {
            shutdownReally()
        } catch (e: Throwable) {
            this.logger.error(e) { "Error while stopping the server" }
        }
    }

    private fun onServerTick(gameLoop: GameLoop) {
        if (!this.isRunning) {
            this.gameLoop.stop()
            return
        }
        try {
            onUpdate(gameLoop.tick)
        } catch (e: Throwable) {
            this.logger.error(e) { "Error while ticking the server" }
        }
    }

    private fun onUpdate(currentTick: Long) {
        // NOOP
    }
}