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
    private BitmapFont font;

    // Проверяем, есть ли файл сохранения
    private boolean hasSave;

    public LoadGameScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("settings_bg.jpg"); // или твой фон
        font = new BitmapFont();
        font.getData().setScale(2.0f);

        // Проверяем наличие файла
        hasSave = Gdx.files.local("save.json").exists();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Выход по Escape
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        // Обработка клика (загрузка)
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && hasSave) {
            Player player = new Player(640, 360);
            GameTime gameTime = new GameTime();

            if (SaveManager.loadGame(player, gameTime)) {
                // Передаем загруженные данные в GameScreen
                game.setScreen(new GameScreen(game, player, gameTime));
                return;
            }
        }

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        if (hasSave) {
            font.draw(game.batch, "SAVE FOUND. CLICK TO LOAD.", 350, 400);
        } else {
            font.draw(game.batch, "SAVE LIST IS EMPTY", 450, 400);
        }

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
