@file:JvmName("Lwjgl3Launcher")

package ru.practice.coinquest.lwjgl3

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils
import org.lwjgl.glfw.GLFW
import ru.practice.coinquest.CoinQuest

/** Launches the desktop (LWJGL3) application. */
fun main() {
    // Prefer X11 when on Linux and there is a display: LWJGL's Wayland path
    // needs a working libdecor/GTK plugin, which is not always present.
    if (UIUtils.isLinux && !System.getenv("DISPLAY").isNullOrEmpty()) {
        GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11)
    }
    val config = Lwjgl3ApplicationConfiguration().apply {
        setTitle("CoinQuest")
        setWindowedMode(1280, 720)
        useVsync(true)
        setForegroundFPS(60)
        setResizable(true)
    }
    Lwjgl3Application(CoinQuest(), config)
}
