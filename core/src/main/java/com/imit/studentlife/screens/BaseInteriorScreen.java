package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.math.Rectangle;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.managers.ExamManager;
import com.imit.studentlife.managers.GameModel;
import com.imit.studentlife.managers.SaveManager;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseInteriorScreen implements Screen {
    protected final StudentLifeGame game;
    protected final GameModel model;

    protected final List<Rectangle> colliders = new ArrayList<>();
    private final Rectangle footRect = new Rectangle();

    public BaseInteriorScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public final void render(float delta) {
        model.updateInside(delta);

        if (model.isExpelled) {
            game.setScreen(new EndGameScreen(game, false, model.expulsionReason));
            return;
        }

        if (ExamManager.isExamDay(model.gameTime)) {
            boolean passed = ExamManager.takeExam(model);
            game.setScreen(new EndGameScreen(game, passed, model.expulsionReason));
            return;
        }

        if (model.justFainted) {
            model.justFainted = false;
            game.setScreen(new DormRoomScreen(game, model, 65f, 210f));
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F5)) {
            SaveManager.saveGame(model);
            model.pushNotification("Игра сохранена!");
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            if (SaveManager.loadGame(model)) {
                model.pushNotification("Сохранение загружено!");
                game.setScreen(new GameScreen(game, model));
                return;
            }
        }

        renderInterior(delta);

        if (game.hud != null) {
            game.hud.renderAll(game.batch, model, game.camera);
        }
    }

    protected abstract void renderInterior(float delta);

    protected boolean isPlayerInZone(float playerX, float playerY, float playerSize, float minX, float maxX, float minY, float maxY) {
        float footX = playerX + playerSize / 2f;
        float footY = playerY + 8f;
        return footX >= minX && footX <= maxX && footY >= minY && footY <= maxY;
    }

    protected boolean hitsCollider(Rectangle rect) {
        for (int i = 0; i < colliders.size(); i++) {
            if (rect.overlaps(colliders.get(i))) {
                return true;
            }
        }
        return false;
    }

    protected Rectangle getPlayerFootRect(float x, float y, float playerW, float playerH) {
        float footW = playerW * 0.27f;
        float footH = 16f;
        float footOffsetX = (playerW - footW) / 2f;
        return new Rectangle(x + footOffsetX, y, footW, footH);
    }

    protected void movePlayerWithCollisions(float dx, float dy, float playerW, float playerH, float[] pos) {
        float footW = playerW * 0.27f;
        float footH = 16f;
        float footOffsetX = (playerW - footW) / 2f;

        float nextX = pos[0] + dx;
        footRect.set(nextX + footOffsetX, pos[1], footW, footH);
        if (!hitsCollider(footRect)) {
            pos[0] = nextX;
        }

        float nextY = pos[1] + dy;
        footRect.set(pos[0] + footOffsetX, nextY, footW, footH);
        if (!hitsCollider(footRect)) {
            pos[1] = nextY;
        }
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
