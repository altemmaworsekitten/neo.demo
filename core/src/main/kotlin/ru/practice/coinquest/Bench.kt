package ru.practice.coinquest

import com.badlogic.gdx.Gdx
import kotlin.math.roundToInt

/**
 * Стресс-замер (лаба 8.4). Включается флагом `--bench` в лаунчере:
 * создаётся уровень с [enemyCount] врагами и [coinCount] монетами, вертикальная
 * синхронизация отключена, чтобы кадр не упирался в 60 FPS.
 *
 * Метрики печатаются в stdout строкой `[bench] …` и снимаются профилировщиком
 * (JFR: `-XX:StartFlightRecording=…`), поэтому в замере и игре один и тот же код.
 */
object Bench {
    var enabled = false
    /** A/B: `--no-cull` отключает отсечение фрустума, чтобы сравнить до/после. */
    var noCull = false
    var enemyCount = 20
    var coinCount = 50
    var seconds = 5f

    private var frames = 0
    private var elapsed = 0f
    private var sum = 0f
    private var max = 0f
    private val samples = FloatArray(65536)
    private var sampleCount = 0
    private var drawn = 0
    private var culled = 0

    fun drawStats(drawn: Int, culled: Int) {
        this.drawn = drawn
        this.culled = culled
    }

    fun frame(delta: Float) {
        if (!enabled) return
        frames++
        elapsed += delta
        sum += delta
        if (delta > max) max = delta
        if (sampleCount < samples.size) {
            samples[sampleCount++] = delta
        }
        if (elapsed >= seconds && frames > 10) {
            report()
            Gdx.app.exit()
        }
    }

    private fun report() {
        val sorted = samples.copyOf(sampleCount).also { it.sort() }
        val avg = sum / frames
        val p95 = sorted[(sampleCount * 0.95f).toInt().coerceAtMost(sampleCount - 1)]
        val runtime = Runtime.getRuntime()
        val heapMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024f * 1024f)
        println(
            "[bench] frames=$frames elapsed=${"%.3f".format(elapsed)}s " +
                "avgFps=${"%.1f".format(frames / elapsed)} " +
                "avgMs=${"%.3f".format(avg * 1000)} " +
                "maxMs=${"%.3f".format(max * 1000)} " +
                "p95Ms=${"%.3f".format(p95 * 1000)} " +
                "heapMb=${heapMb.roundToInt()} " +
                "drawn=$drawn culled=$culled"
        )
    }

    /** Печать в начале прогона: сколько тел в мире и монет на уровне. */
    fun describe(bodies: Int, coins: Int) {
        if (!enabled) return
        println("[bench] enemies=$enemyCount coins=$coins bodies=$bodies")
    }
}
