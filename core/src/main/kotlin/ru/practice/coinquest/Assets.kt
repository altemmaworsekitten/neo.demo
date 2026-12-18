package ru.practice.coinquest

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.assets.AssetManager
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.TextureAtlas
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter
import com.badlogic.gdx.scenes.scene2d.ui.Label
import com.badlogic.gdx.scenes.scene2d.ui.Skin
import com.badlogic.gdx.scenes.scene2d.ui.TextButton
import com.badlogic.gdx.utils.Disposable

class Assets : Disposable {
    private val manager = AssetManager()
    private var font: BitmapFont? = null

    val atlas: TextureAtlas
        get() = manager.get("images/game.atlas", TextureAtlas::class.java)

    val skin: Skin
        get() = manager.get("ui/uiskin.json", Skin::class.java)

    fun load() {
        manager.load("images/game.atlas", TextureAtlas::class.java)
        manager.load("ui/uiskin.json", Skin::class.java)
        manager.finishLoading()
        // default.fnt содержит только ASCII, поэтому генерируем шрифт с кириллицей из TTF.
        val generator = FreeTypeFontGenerator(Gdx.files.internal("fonts/NotoSans-Regular.ttf"))
        val params = FreeTypeFontParameter().apply {
            size = 24
            characters = FreeTypeFontGenerator.DEFAULT_CHARS + CYRILLIC
        }
        val generated = generator.generateFont(params)
        generator.dispose()
        font = generated
        skin.get("default", Label.LabelStyle::class.java).font = generated
        skin.get("default", TextButton.TextButtonStyle::class.java).font = generated
    }

    override fun dispose() {
        font?.dispose()
        manager.dispose()
    }

    private companion object {
        const val CYRILLIC = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя"
    }
}
