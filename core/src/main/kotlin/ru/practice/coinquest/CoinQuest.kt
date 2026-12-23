package ru.practice.coinquest

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter
import com.badlogic.gdx.InputMultiplexer
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.physics.box2d.Box2D
import com.badlogic.gdx.scenes.scene2d.Stage
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ScreenViewport

class CoinQuest : ApplicationAdapter() {
    private lateinit var batch: SpriteBatch
    private lateinit var camera: OrthographicCamera
    private lateinit var assets: Assets
    private lateinit var level: Level
    private lateinit var stage: Stage
    private lateinit var hud: Hud

    private val move = Vector2()
    private var jumpRequested = false
    private var paused = false

    override fun create() {
        batch = SpriteBatch()
        camera = OrthographicCamera().apply {
            setToOrtho(false, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT)
            position.set(Constants.WORLD_WIDTH / 2f, Constants.WORLD_HEIGHT / 2f, 0f)
            update()
        }
        assets = Assets().apply { load() }
        stage = Stage(ScreenViewport())
        Box2D.init()
        level = if (Bench.enabled) {
            Level(assets.atlas, camera, Bench.enemyCount, Bench.coinCount, !Bench.noCull)
        } else {
            Level(assets.atlas, camera)
        }
        Bench.describe(level.world.bodyCount, level.totalCoins)
        hud = Hud(assets.skin, stage).apply {
            setHealth(level.health, Constants.MAX_HEALTH)
            setCoins(0, level.totalCoins)
            onRestart = { restartLevel() }
            onPauseToggle = { setPaused(!paused) }
        }
        bindLevel()
        Gdx.input.inputProcessor = InputMultiplexer(stage, input)
    }

    private fun bindLevel() {
        level.onStatsChanged = {
            hud.setHealth(level.health, Constants.MAX_HEALTH)
            hud.setCoins(level.totalCoins - level.coinsLeft, level.totalCoins)
            if (level.state != GameState.Playing) {
                hud.showResult(level.state == GameState.Won)
            }
        }
    }

    private fun setPaused(value: Boolean) {
        paused = value
        hud.showPaused(value)
    }

    private val input = object : InputAdapter() {
        override fun keyDown(keycode: Int): Boolean {
            if (keycode == Input.Keys.ESCAPE) {
                setPaused(!paused)
                return true
            }
            if (keycode == Input.Keys.SPACE) {
                jumpRequested = true
                return true
            }
            return false
        }
    }

    override fun render() {
        val delta = Gdx.graphics.deltaTime.coerceAtMost(0.05f)
        Bench.frame(delta)
        if (!paused && level.state == GameState.Playing) {
            readMovement()
            level.player.update(delta, move, jumpRequested)
            jumpRequested = false
            level.update(delta)
        }
        ScreenUtils.clear(0.07f, 0.09f, 0.13f, 1f)
        camera.update()
        batch.projectionMatrix = camera.combined
        batch.begin()
        level.draw(batch)
        batch.end()
        Bench.drawStats(level.drawnSprites, level.culledSprites)
        stage.act(delta)
        stage.draw()
    }

    private fun readMovement() {
        move.set(0f, 0f)
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) move.x -= 1f
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) move.x += 1f
        if (move.len2() > 1f) move.nor()
    }

    private fun restartLevel() {
        level.dispose()
        level = if (Bench.enabled) {
            Level(assets.atlas, camera, Bench.enemyCount, Bench.coinCount, !Bench.noCull)
        } else {
            Level(assets.atlas, camera)
        }
        bindLevel()
        hud.setHealth(level.health, Constants.MAX_HEALTH)
        hud.setCoins(0, level.totalCoins)
        paused = false
        jumpRequested = false
        hud.showPaused(false)
    }

    override fun resize(width: Int, height: Int) {
        stage.viewport.update(width, height, true)
    }

    override fun dispose() {
        level.dispose()
        stage.dispose()
        assets.dispose()
        batch.dispose()
    }
}
