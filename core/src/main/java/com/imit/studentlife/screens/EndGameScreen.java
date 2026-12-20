package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.imit.studentlife.StudentLifeGame;

public class EndGameScreen implements Screen {
    private final StudentLifeGame game;
    private final boolean isWin;
    private final String reason;

    public EndGameScreen(StudentLifeGame game, boolean isWin) {
        this(game, isWin, "");
    }

    public EndGameScreen(StudentLifeGame game, boolean isWin, String reason) {
        this.game = game;
        this.isWin = isWin;
        this.reason = reason;
    }

    @Override
    public void show() {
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
            game.font.draw(game.batch, "СЕССИЯ СДАНА!", 300, 440);
            game.font.setColor(1, 1, 1, 1);
            game.font.draw(game.batch, "Вы перешли на следующий курс", 250, 340);
        } else {
            game.font.setColor(1, 0, 0, 1);
            game.font.draw(game.batch, "ОТЧИСЛЕНИЕ...", 350, 440);
            game.font.setColor(1, 1, 1, 1);
            game.font.draw(game.batch, "Вы не сдали сессию", 350, 340);

            // Выводим конкретную причину отчисления стандартным размером шрифта
            if (reason != null && !reason.isEmpty()) {
                game.font.getData().setScale(1f);
                game.font.setColor(1, 0.8f, 0.2f, 1); // Желто-золотой акцент
                game.font.draw(game.batch, reason, 300, 260);
                game.font.getData().setScale(2f);
                game.font.setColor(1, 1, 1, 1);
            }
        }
        game.font.draw(game.batch, "Нажмите ESC для выхода в меню", 250, 150);
        game.batch.end();
    }

    @Override
    public void hide() {
        game.font.getData().setScale(1f);
        game.font.setColor(1, 1, 1, 1);
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void dispose() {}
}
