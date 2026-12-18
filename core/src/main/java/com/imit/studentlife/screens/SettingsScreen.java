package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class SettingsScreen implements Screen {
    private final StudentLifeGame game;

    private Texture backgroundTexture;
    private Texture btnMusicOnTexture;
    private Texture btnMusicOffTexture;

    // МЕНЯЕМ ЗДЕСЬ: Делаем кнопку квадратной (100х100 пикселей)
    // Ваша картинка 512х512 плавно сожмется и не потеряет пропорции
    private final float BTN_SIZE = 100f;
    private Rectangle rectMusicBtn;

    private Vector3 touchPoint;

    public SettingsScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("settings_bg.jpg");
        btnMusicOnTexture = new Texture("music_on.png");
        btnMusicOffTexture = new Texture("music_off.png");

        touchPoint = new Vector3();

        // Центрируем квадратную кнопку ровно по центру экрана 1280х720
        float btnX = (1280f / 2f) - (BTN_SIZE / 2f);
        float btnY = (720f / 2f) - (BTN_SIZE / 2f);
        rectMusicBtn = new Rectangle(btnX, btnY, BTN_SIZE, BTN_SIZE);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        game.camera.unproject(touchPoint);

        // Отслеживаем зажатие мыши
        boolean isPressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectMusicBtn.contains(touchPoint.x, touchPoint.y);

        // Логика клика
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (rectMusicBtn.contains(touchPoint.x, touchPoint.y)) {
                game.isMusicEnabled = !game.isMusicEnabled;

                if (game.isMusicEnabled) {
                    game.backgroundMusic.play();
                } else {
                    game.backgroundMusic.pause();
                }
            }
        }

        // Возврат в меню по кнопке ESCAPE
        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            dispose();
        }

        // --- Отрисовка ---
        game.batch.begin();

        // Рисуем фон
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        Texture currentBtnTexture = game.isMusicEnabled ? btnMusicOnTexture : btnMusicOffTexture;

        // Рисуем квадратную кнопку с эффектом сжатия
        if (isPressed) {
            // При нажатии пропорционально уменьшаем её до 90 пикселей
            float pSize = BTN_SIZE * 0.9f;
            float pX = rectMusicBtn.x + (BTN_SIZE - pSize) / 2f;
            float pY = rectMusicBtn.y + (BTN_SIZE - pSize) / 2f;
            game.batch.draw(currentBtnTexture, pX, pY, pSize, pSize);
        } else {
            // Обычное состояние — 100х100 пикселей
            game.batch.draw(currentBtnTexture, rectMusicBtn.x, rectMusicBtn.y, BTN_SIZE, BTN_SIZE);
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
        if (btnMusicOnTexture != null) btnMusicOnTexture.dispose();
        if (btnMusicOffTexture != null) btnMusicOffTexture.dispose();
    }
}
