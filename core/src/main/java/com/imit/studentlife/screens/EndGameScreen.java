package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;

public class EndGameScreen implements Screen {
    private final StudentLifeGame game;
    private boolean isWin;

    public EndGameScreen(StudentLifeGame game, boolean isWin) {
        this.game = game;
        this.isWin = isWin;
    }

    @Override
    public void show() {
        // Увеличиваем общий шрифт в 2 раза (с 24 до 48), так как это финальный экран
        game.font.getData().setScale(2f);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        game.batch.begin();
        if (isWin) {
            game.font.setColor(0, 1, 0, 1);
            game.font.draw(game.batch, "СЕССИЯ СДАНА!", 300, 400);
            game.font.setColor(1, 1, 1, 1);
            game.font.draw(game.batch, "Вы перешли на следующий курс", 250, 300);
        } else {
            game.font.setColor(1, 0, 0, 1);
            game.font.draw(game.batch, "ОТЧИСЛЕНИЕ...", 350, 400);
            game.font.setColor(1, 1, 1, 1);
            game.font.draw(game.batch, "Вы не сдали сессию", 350, 300);
        }
        game.font.draw(game.batch, "Нажмите ESC для выхода в меню", 250, 150);
        game.batch.end();
    }

    @Override
    public void hide() {
        // Обязательно возвращаем стандартный размер и белый цвет шрифта при уходе с экрана
        game.font.getData().setScale(1f);
        game.font.setColor(1, 1, 1, 1);
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void dispose() {}
}
