package com.imit.studentlife;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class StudentLifeGame extends Game {
    public SpriteBatch batch;
    public OrthographicCamera camera;

    public Music backgroundMusic;
    public boolean isMusicEnabled = true;

    @Override
    public void create() {
        batch = new SpriteBatch();

        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1280, 720);

        // загружаем музыку, но не включаем её здесь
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
    }
}
