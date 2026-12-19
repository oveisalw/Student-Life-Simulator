package com.imit.studentlife;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class StudentLifeGame extends Game {
    public SpriteBatch batch;
    public OrthographicCamera camera;
    public BitmapFont font;
    public GameHUD hud;

    public Music backgroundMusic;
    public boolean isMusicEnabled = true;

    @Override
    public void create() {
        batch = new SpriteBatch();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1280, 720);

        // Генерируем единый шрифт с черной обводкой
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 24;
        parameter.color = Color.WHITE;
        parameter.borderWidth = 2f;          // Толщина обводки (2 пикселя)
        parameter.borderColor = Color.BLACK; // Цвет обводки (черный)
        parameter.characters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюяABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789:!?.,-()+= №/";
        font = generator.generateFont(parameter);
        generator.dispose();

        // Передаем готовый шрифт с обводкой в HUD
        hud = new GameHUD(font);

        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("menu_music.mp3"));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.5f);

        this.setScreen(new com.imit.studentlife.LoadingScreen(this));
    }

    @Override
    public void render() {
        if (camera != null) {
            camera.update();
            batch.setProjectionMatrix(camera.combined);
        }
        super.render();
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (backgroundMusic != null) backgroundMusic.dispose();
        if (hud != null) hud.dispose();
        if (font != null) font.dispose(); // Очищаем общий шрифт при выходе
    }
}

