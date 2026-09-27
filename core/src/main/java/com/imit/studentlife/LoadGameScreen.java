package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public class LoadGameScreen implements Screen {
    private final StudentLifeGame game;

    private Texture backgroundTexture;
    private BitmapFont font;           // Шрифт

    public LoadGameScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("settings_bg.jpg");

        font = new BitmapFont();
        font.getData().setScale(2.5f); // текст загрузки
    }

    @Override
    public void render(float delta) {
        // Очищаем экран
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // escape - назад
        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            dispose(); // Очищаем память экрана сохранений
        }

        game.batch.begin();

        // 1. фон (1280х720)
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        // заглушка
        font.draw(game.batch, "SAVE LIST IS EMPTY", 400, 370);

        game.batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (font != null) font.dispose();
    }
}
