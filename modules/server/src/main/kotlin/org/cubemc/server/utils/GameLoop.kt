package org.cubemc.server.utils

import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.locks.LockSupport

class GameLoop(
    private val onStart: () -> Unit = {},
    private val onTick: (GameLoop) -> Unit = {},
    private val onIdle: (() -> Unit)? = null,
    private val onStop: () -> Unit = {},
    val loopCountPerSec: Int = 20,
    currentTick: Long = 0L
) {
    private val running = AtomicBoolean(true)
    val isRunning: Boolean get() = running.get()

    @Volatile
    private var loopThread: Thread? = null

    private val tickSummary = FloatArray(loopCountPerSec) { loopCountPerSec.toFloat() }
    private val msptSummary = FloatArray(loopCountPerSec) { 0f }

    val tickUsage: Float get() = mspt / (1000f / loopCountPerSec)
    val tps: Float get() = tickSummary.sum() / tickSummary.size
    val mspt: Float get() = msptSummary.sum() / msptSummary.size

    var tick: Long = currentTick
        private set

    init {
        require(loopCountPerSec > 0) {
            "Loop count per second must be greater than 0! (loopCountPerSec=$loopCountPerSec)"
        }
    }

    fun wakeup() {
        loopThread?.let { LockSupport.unpark(it) }
    }

    fun startLoop() {
        this.loopThread = Thread.currentThread()
        this.onStart()

        var nanoSleepTime: Long = 0
        val idealNanoSleepPerTick = 1_000_000_000L / loopCountPerSec

        while (isRunning) {
            val startTickTime = System.nanoTime()
            this.onTick(this)
            this.tick++

            val timeTakenToTick = System.nanoTime() - startTickTime
            updateMSPT(timeTakenToTick)
            updateTPS(timeTakenToTick)

            val sumOperateTime = System.nanoTime() - startTickTime
            nanoSleepTime += idealNanoSleepPerTick - sumOperateTime

            while (nanoSleepTime > 0 && isRunning) {
                val sleepStart = System.nanoTime()
                LockSupport.parkNanos(nanoSleepTime)
                if (this.onIdle != null && isRunning) {
                    this.onIdle.invoke()
                }
                nanoSleepTime -= System.nanoTime() - sleepStart
            }
        }
        this.loopThread = null
        onStop()
    }

    private fun updateTPS(timeTakenToTick: Long) {
        val targetFps = loopCountPerSec.toFloat()
        val denominator = if (timeTakenToTick == 0L) 1L else timeTakenToTick

        val currentTps = (1_000_000_000f / denominator).coerceIn(0f, targetFps)
        System.arraycopy(tickSummary, 1, tickSummary, 0, tickSummary.size - 1)
        tickSummary[tickSummary.size - 1] = currentTps
    }

    private fun updateMSPT(timeTakenToTick: Long) {
        System.arraycopy(msptSummary, 1, msptSummary, 0, msptSummary.size - 1)
        msptSummary[msptSummary.size - 1] = timeTakenToTick / 1_000_000f
    }

    fun stop() {
        running.set(false)
        wakeup()
    }

    class Builder {
        private var onStart: () -> Unit = {}
        private var onTick: (GameLoop) -> Unit = {}
        private var onIdle: (() -> Unit)? = null
        private var onStop: () -> Unit = {}

        var loopCountPerSec: Int = 20
        var currentTick: Long = 0L

        fun onStart(block: () -> Unit) {
            this.onStart = block
        }

        fun onTick(block: (GameLoop) -> Unit) {
            this.onTick = block
        }

        fun onIdle(block: () -> Unit) {
            this.onIdle = block
        }

        fun onStop(block: () -> Unit) {
            this.onStop = block
        }

        fun build(): GameLoop {
            require(loopCountPerSec in 1..1024) {
                "Loop count per second must be between 1 and 1024! (loopCountPerSec=$loopCountPerSec)"
            }
            return GameLoop(onStart, onTick, onIdle, onStop, loopCountPerSec, currentTick)
        }

        companion object {
            fun create(block: Builder.() -> Unit): GameLoop {
                return Builder().apply(block).build()
            }
        }
    }
}