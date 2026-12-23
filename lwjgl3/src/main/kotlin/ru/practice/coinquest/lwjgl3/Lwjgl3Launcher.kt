@file:JvmName("Lwjgl3Launcher")

package ru.practice.coinquest.lwjgl3

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils
import ru.practice.coinquest.Bench
import org.lwjgl.glfw.GLFW
import ru.practice.coinquest.CoinQuest

/** Значение флага `--name value` или null. */
private fun arg(args: Array<String>, name: String): String? {
    val index = args.indexOf(name)
    return if (index >= 0 && index + 1 < args.size) args[index + 1] else null
}

/** Launches the desktop (LWJGL3) application. */
fun main(args: Array<String>) {
    Bench.enabled = args.contains("--bench")
    Bench.noCull = args.contains("--no-cull")
    if (Bench.enabled) {
        Bench.enemyCount = arg(args, "--enemies")?.toIntOrNull() ?: Bench.enemyCount
        Bench.coinCount = arg(args, "--coins")?.toIntOrNull() ?: Bench.coinCount
        Bench.seconds = arg(args, "--seconds")?.toFloatOrNull() ?: Bench.seconds
    }
    // Prefer X11 when on Linux and there is a display: LWJGL's Wayland path
    // needs a working libdecor/GTK plugin, which is not always present.
    if (UIUtils.isLinux && !System.getenv("DISPLAY").isNullOrEmpty()) {
        GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11)
    }
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("CoinQuest")
        setWindowedMode(1280, 720)
        useVsync(!Bench.enabled)
        setForegroundFPS(if (Bench.enabled) 0 else 60)
        setIdleFPS(if (Bench.enabled) 0 else 5)
        setResizable(true)
        // В замере окно не нужно: кадр рисуется в невидимом контексте.
        setInitialVisible(!Bench.enabled)
    }
    Lwjgl3Application(CoinQuest(), config)
}
