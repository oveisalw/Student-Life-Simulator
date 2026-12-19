package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;

public abstract class BaseInteriorScreen implements Screen {
    protected final StudentLifeGame game;
    protected final GameModel model;

    public BaseInteriorScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public final void render(float delta) {
        // 1. Обновляем время, потребности и события в одном месте
        model.updateInside(delta);
        if (model.isExpelled) {
            game.setScreen(new EndGameScreen(game, false));
            return;
        }

        // 2. Единая проверка на 30-й день экзамена внутри любого здания
        if (ExamManager.isExamDay(model.gameTime)) {
            boolean passed = ExamManager.takeExam(model);
            game.setScreen(new EndGameScreen(game, passed));
            return;
        }

        // 3. Единая проверка на обморок для всех помещений
        if (model.justFainted) {
            model.justFainted = false;
            game.setScreen(new GameScreen(game, model));
            return;
        }

        // 4. Единый выход по ESC
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            onEscapePressed();
            return;
        }

        // 5. Уникальная логика и отрисовка конкретного помещения
        renderInterior(delta);

        // 6. Единая отрисовка HUD поверх любого помещения
        if (game.hud != null) {
            game.hud.renderAll(game.batch, model, game.camera);
        }
    }

    protected abstract void renderInterior(float delta);

    protected void onEscapePressed() {
        game.setScreen(new GameScreen(game, model));
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
