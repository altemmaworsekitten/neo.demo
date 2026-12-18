package ru.practice.coinquest

import com.badlogic.gdx.scenes.scene2d.Actor
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.Table
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener.ChangeEvent

class Hud(private val skin: Skin, private val stage: Stage) : Table() {
    private val health = ProgressBar(0f, 1f, 0.01f, false, skin)
    private val coins = Label("Монеты: 0 / ${Constants.TOTAL_COINS}", skin)
    private val overlay = Table().apply { isVisible = false }
    private val pauseOverlay = Table().apply { isVisible = false }

    var onRestart: () -> Unit = {}
    var onPauseToggle: () -> Unit = {}

    init {
        setFillParent(true)
        top().pad(16f)
        add(health).width(220f).height(18f).left()
        add(coins).expandX().right()
        row()
        val pause = TextButton("Пауза", skin)
        pause.addListener(object : ChangeListener() {
            override fun changed(event: ChangeEvent?, actor: Actor?) = onPauseToggle()
        })
        add(pause).colspan(2).right().padTop(8f)
        stage.addActor(this)
        stage.addActor(overlay)
        stage.addActor(pauseOverlay)
    }

    fun setHealth(current: Int, max: Int) {
        health.value = current.toFloat() / max
    }

    fun setCoins(current: Int, total: Int) {
        coins.setText("Монеты: $current / $total")
    }

    fun showResult(won: Boolean) {
        overlay.clear()
        overlay.setFillParent(true)
        overlay.add(Label(if (won) "Победа!" else "Поражение", skin))
        overlay.row()
        val again = TextButton("Заново", skin)
        again.addListener(object : ChangeListener() {
            override fun changed(event: ChangeEvent?, actor: Actor?) {
                overlay.isVisible = false
                onRestart()
            }
        })
        overlay.add(again).padTop(12f)
        overlay.isVisible = true
    }

    fun showPaused(paused: Boolean) {
        if (!paused) {
            pauseOverlay.isVisible = false
            return
        }
        pauseOverlay.clear()
        pauseOverlay.setFillParent(true)
        pauseOverlay.add(Label("Пауза", skin))
        pauseOverlay.row()
        val resume = TextButton("Продолжить", skin)
        resume.addListener(object : ChangeListener() {
            override fun changed(event: ChangeEvent?, actor: Actor?) {
                pauseOverlay.isVisible = false
                onPauseToggle()
            }
        })
        pauseOverlay.add(resume).padTop(12f)
        pauseOverlay.isVisible = true
    }
}
