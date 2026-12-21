package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.imit.studentlife.StudentLifeGame;

public class LoadingScreen implements Screen {
    private final StudentLifeGame game;

    private Texture loadingBgTexture;
    private BitmapFont font;

    private float totalTimer = 0f;
    private final float LOADING_DURATION = 5f;

    private float dotTimer = 0f;
    private int dotCount = 0;
    private String dots = "";

    public LoadingScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        loadingBgTexture = new Texture("loading_bg.png");
        font = new BitmapFont();
        font.getData().setScale(2.5f);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        dotTimer += delta;
        if (dotTimer >= 0.5f) {
            dotTimer = 0f;
            dotCount++;
            if (dotCount > 3) dotCount = 0;

            switch (dotCount) {
                case 1:  dots = ".";   break;
                case 2:  dots = "..";  break;
                case 3:  dots = "..."; break;
                default: dots = "";    break;
            }
        }

        game.batch.begin();
        game.batch.draw(loadingBgTexture, 0, 0, 1280, 720);
        font.draw(game.batch, "LOADING" + dots, 950, 80);
        game.batch.end();

        totalTimer += delta;
        if (totalTimer >= LOADING_DURATION) {
            game.setScreen(new MenuScreen(game));
            dispose();
        }
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (loadingBgTexture != null) loadingBgTexture.dispose();
        if (font != null) font.dispose();
    }
}
