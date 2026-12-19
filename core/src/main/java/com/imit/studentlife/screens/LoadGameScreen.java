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
    private boolean hasSave; // проверяем, есть ли файл сохранения

    public LoadGameScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("settings_bg.jpg"); // загружаем фон экрана
        font = new BitmapFont(); // стандартный шрифт (пока английский)
        font.getData().setScale(2.0f); // увеличиваем размер текста

        // проверяем наличие файла сохранения на диске
        hasSave = Gdx.files.local("save.json").exists();
    }

    @Override
    public void render(float delta) {
        // очищаем экран (чёрный цвет)
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // выход обратно в меню по клавише Escape
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        // если есть сохранение и игрок кликнул мышкой — загружаем игру
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT) && hasSave) {
            Player player = new Player(640, 360); // создаём временного игрока
            GameTime gameTime = new GameTime();   // создаём временное время

            // загружаем данные из файла в этих игрока и время
            if (SaveManager.loadGame(player, gameTime)) {
                game.setScreen(new GameScreen(game, player, gameTime)); // переходим в игру
                return;
            }
        }

        // отрисовка фона и текста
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
        // освобождаем память при закрытии экрана
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (font != null) font.dispose();
    }
}
