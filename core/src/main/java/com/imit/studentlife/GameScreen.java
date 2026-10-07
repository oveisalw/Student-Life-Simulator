package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;

public class GameScreen implements Screen {
    private final StudentLifeGame game;
    private Player player;
    private Texture backgroundTexture;
    private Texture playerTexture; // Текстура персонажа вместо квадрата

    public GameScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("game_bg.jpg");
        // Загружаем картинку персонажа (например, можете использовать тот же первый кадр или любую другую текстуру)
        playerTexture = new Texture("char_stasy.png");

        player = new Player(640, 360);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            dispose();
            return;
        }

        // Обновляем логику движения игрока
        player.update(delta);

        // Очищаем экран
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Отрисовка через SpriteBatch
        game.batch.begin();
        // 1. Рисуем фон
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        // 2. Рисуем картинку персонажа по координатам игрока (размер зададим, например, 60x100 пикселей или под ваш размер)
        game.batch.draw(playerTexture, player.getX(), player.getY(), 60f, 100f);

        game.batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (playerTexture != null) playerTexture.dispose(); // Не забываем выгружать текстуру игрока
    }
}
