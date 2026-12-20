package com.imit.studentlife.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.NPC;
import com.imit.studentlife.entities.Player;
import com.imit.studentlife.entities.PlayerAnimator;
import com.imit.studentlife.managers.GameModel;
import com.badlogic.gdx.graphics.Color;
import com.imit.studentlife.entities.GameObject;

public class GameRenderer {
    private StudentLifeGame game;
    private Texture backgroundTexture;
    private PlayerAnimator playerAnimator;
    private ShapeRenderer shapeRenderer;

    public GameRenderer(StudentLifeGame game) {
        this.game = game;
        backgroundTexture = new Texture("game_bg.png");
        playerAnimator = new PlayerAnimator();
        shapeRenderer = new ShapeRenderer();
    }

    public void render(GameModel model) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        playerAnimator.update(Gdx.graphics.getDeltaTime());

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        game.batch.draw(playerAnimator.getCurrentFrame(), model.player.getX(), model.player.getY(), Player.WIDTH, Player.HEIGHT);
        game.batch.end();

        shapeRenderer.setProjectionMatrix(game.camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (NPC npc : model.npcs) {
            if (!npc.getName().equals("Студент Вася")) continue;
            shapeRenderer.setColor(0f, 1f, 0f, 1f);
            shapeRenderer.rect(npc.getX(), npc.getY(), 32, 32);
        }

        shapeRenderer.end();

        int hour = model.gameTime.getHour();
        if (hour >= 20 || hour < 6) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0f, 0f, 0f, 0.6f);
            shapeRenderer.rect(0, 0, 1280, 720);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        game.batch.begin();

        for (NPC npc : model.npcs) {
            if (!npc.getName().equals("Студент Вася")) continue;
            game.font.draw(game.batch, npc.getName(), npc.getX(), npc.getY() + 40);
        }

        String streetHint = "";
        for (NPC npc : model.npcs) {
            if (npc.isPlayerNear(model.player.getX(), model.player.getY())) {
                streetHint = "Нажмите E, чтобы поговорить (" + npc.getName() + ")";
                break;
            }
        }

        if (streetHint.isEmpty()) {
            for (GameObject obj : model.objects) {
                if (obj.isPlayerNear(model.player.getX(), model.player.getY())) {
                    streetHint = getBuildingEntranceHint(obj.getType());
                    break;
                }
            }
        }

        if (!streetHint.isEmpty()) {
            game.font.draw(game.batch, streetHint, 20, 40);
        }
        game.batch.end();

        game.hud.renderAll(game.batch, model, game.camera);

        if (model.isExitConfirmOpen) {
            renderExitConfirmDialog();
        }
    }

    private String getBuildingEntranceHint(String type) {
        switch (type) {
            case GameObject.BED:      return "Общежитие | Нажмите E, чтобы войти";
            case GameObject.FOOD:     return "Столовая (08:00 - 19:00) | Нажмите E, чтобы войти";
            case GameObject.SHOP:     return "Магазин (08:00 - 22:00) | Нажмите E, чтобы войти";
            case GameObject.DESK:     return "Главный корпус ОГУ (08:00 - 20:00) | Нажмите E, чтобы войти";
            case GameObject.CORPUS_1: return "Корпус №1 (08:00 - 20:00) | Нажмите E, чтобы войти";
            case GameObject.CORPUS_2: return "Корпус №2 (08:00 - 20:00) | Нажмите E, чтобы войти";
            default:                  return "Нажмите E, чтобы войти";
        }
    }


    private void renderExitConfirmDialog() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(game.camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Затемняем весь экран на фоне
        shapeRenderer.setColor(0f, 0f, 0f, 0.65f);
        shapeRenderer.rect(0, 0, 1280, 720);

        // Плашка диалогового окна по центру
        shapeRenderer.setColor(0.1f, 0.1f, 0.15f, 0.95f);
        shapeRenderer.rect(240, 260, 800, 200);
        shapeRenderer.end();

        // Красная/золотая рамка
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.SCARLET);
        shapeRenderer.rect(240, 260, 800, 200);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        game.batch.begin();
        game.font.setColor(Color.YELLOW);
        game.font.draw(game.batch, "Вы уверены, что хотите выйти в меню?", 380, 415);

        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "Несохраненный прогресс будет утерян! (F5 - сохранить)", 295, 365);

        game.font.setColor(Color.GREEN);
        game.font.draw(game.batch, "[Y / Enter] Да, выйти", 340, 300);

        game.font.setColor(Color.LIGHT_GRAY);
        game.font.draw(game.batch, "[N / ESC] Отмена", 710, 300);

        game.font.setColor(Color.WHITE);
        game.batch.end();
    }

    public void dispose() {
        backgroundTexture.dispose();
        playerAnimator.dispose();
        shapeRenderer.dispose();
    }
}
