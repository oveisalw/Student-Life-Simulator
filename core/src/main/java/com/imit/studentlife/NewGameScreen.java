package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class NewGameScreen implements Screen {
    private final StudentLifeGame game;

    private Texture backgroundTexture;
    private BitmapFont font;

    // Размеры кнопок-заглушек
    private final float BTN_WIDTH = 400f;
    private final float BTN_HEIGHT = 50f;
    private final float BTN_SPACING = 25f;

    // Области клика для трех новых кнопок
    private Rectangle rectStartNewGame;
    private Rectangle rectNoName1;
    private Rectangle rectNoName2;

    private Vector3 touchPoint;

    public NewGameScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("newgame_bg.jpg");
        font = new BitmapFont();
        font.getData().setScale(1.8f); // Настраиваем размер шрифта
        touchPoint = new Vector3();

        // Центрируем кнопки по X: (1280 / 2) - (400 / 2) = 440
        float btnX = (1280f / 2f) - (BTN_WIDTH / 2f);

        // Позиция первой кнопки по высоте Y
        float startY = 380f;

        // Рассчитываем прямоугольники для кнопок
        rectStartNewGame = new Rectangle(btnX, startY, BTN_WIDTH, BTN_HEIGHT);
        rectNoName1    = new Rectangle(btnX, startY - (BTN_HEIGHT + BTN_SPACING), BTN_WIDTH, BTN_HEIGHT);
        rectNoName2    = new Rectangle(btnX, startY - (BTN_HEIGHT + BTN_SPACING) * 2, BTN_WIDTH, BTN_HEIGHT);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Кнопка ESCAPE возвращает игрока обратно в главное меню
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        // Логика опроса мыши (клики по заглушкам)
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            game.camera.unproject(touchPoint);

            if (rectStartNewGame.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new GameScreen(game));
                return;
            }
            else if (rectNoName1.contains(touchPoint.x, touchPoint.y)) {
                System.out.println("-> Клик: КНОПКА БЕЗ НАЗВАНИЯ 1");
            }
            else if (rectNoName2.contains(touchPoint.x, touchPoint.y)) {
                System.out.println("-> Клик: КНОПКА БЕЗ НАЗВАНИЯ 2");
            }
        }

        // --- Отрисовка ---
        game.batch.begin();

        // Рисуем задний фон
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        // Рисуем три текстовые надписи кнопок
        // Смещение по осям подобрано, чтобы текст был визуально по центру областей клика
        font.draw(game.batch, "START NEW GAME", rectStartNewGame.x + 80, rectStartNewGame.y + 32);
        font.draw(game.batch, "NO NAME", rectNoName1.x + 70, rectNoName1.y + 32);
        font.draw(game.batch, "NO NAME", rectNoName2.x + 70, rectNoName2.y + 32);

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
