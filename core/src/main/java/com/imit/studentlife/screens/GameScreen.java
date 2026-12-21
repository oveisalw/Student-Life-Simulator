package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.GameObject;
import com.imit.studentlife.entities.NPC;
import com.imit.studentlife.entities.Player;
import com.imit.studentlife.graphics.GameRenderer;
import com.imit.studentlife.managers.ExamManager;
import com.imit.studentlife.managers.GameModel;
import com.imit.studentlife.managers.GameTime;
import com.imit.studentlife.managers.Resource;
import com.imit.studentlife.managers.SaveManager;

public class GameScreen implements Screen {
    private final StudentLifeGame game;
    private GameModel model;
    private GameRenderer renderer;
    private ShapeRenderer debugRenderer;
    private boolean showDebugColliders = false;

    public GameScreen(StudentLifeGame game) {
        this.game = game;
        this.model = new GameModel();
    }

    public GameScreen(StudentLifeGame game, Player loadedPlayer, GameTime loadedTime) {
        this.game = game;
        this.model = new GameModel(loadedPlayer, loadedTime);
    }

    public GameScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public void show() {
        renderer = new GameRenderer(game);
        debugRenderer = new ShapeRenderer();
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            showDebugColliders = !showDebugColliders;
        }

        handleInput();
        if (game.getScreen() != this) return;


        if (!model.isExitConfirmOpen) {
            model.update(delta);

            if (model.justFainted) {
                model.justFainted = false;
                game.setScreen(new DormRoomScreen(game, model, 65f, 210f));
                return;
            }

            if (model.isExpelled) {
                game.setScreen(new EndGameScreen(game, false, model.expulsionReason));
                return;
            }

            if (ExamManager.isExamDay(model.gameTime)) {
                boolean passed = ExamManager.takeExam(model);
                game.setScreen(new EndGameScreen(game, passed, model.expulsionReason));
                return;
            }
        }

        renderer.render(model);

        if (showDebugColliders) {
            debugRenderer.setProjectionMatrix(game.camera.combined);
            debugRenderer.begin(ShapeRenderer.ShapeType.Line);

            debugRenderer.setColor(Color.RED);
            for (Rectangle wall : model.walls) {
                debugRenderer.rect(wall.x, wall.y, wall.width, wall.height);
            }

            debugRenderer.setColor(Color.GREEN);
            Rectangle foot = model.getPlayerHitbox(model.player.getX(), model.player.getY());
            debugRenderer.rect(foot.x, foot.y, foot.width, foot.height);

            debugRenderer.end();
        }
    }

    private void handleInput() {

        if (model.isExitConfirmOpen) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.Y) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                model.isExitConfirmOpen = false;
                game.setScreen(new MenuScreen(game));
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.N) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                model.isExitConfirmOpen = false;
            }
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            model.isExitConfirmOpen = true;
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F5)) {
            SaveManager.saveGame(model);
            model.pushNotification("Игра сохранена!");
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            if (SaveManager.loadGame(model)) {
                model.pushNotification("Сохранение загружено!");
            }
        }


        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            NPC nearNpc = null;
            for (NPC npc : model.npcs) {
                if (npc.isPlayerNear(model.player.getX(), model.player.getY())) {
                    nearNpc = npc;
                    break;
                }
            }

            if (nearNpc != null) {
                handleDialogue(nearNpc);
            } else {
                GameObject nearestObj = findNearestObject();
                if (nearestObj != null) {
                    interact(nearestObj);
                }
            }
        }
    }

    private void handleDialogue(NPC npc) {
        if (npc.getName().equals("Преподаватель")) {
            Resource r = model.player.getResource();
            if (!model.isLabPassed) {
                if (r.getKnowledge() >= 30) {
                    model.isLabPassed = true;
                    r.setMoney(r.getMoney() + 500);
                    model.pushNotification("Преподаватель: Лаба зачтена! (+500 руб.)");
                } else {
                    model.pushNotification("Преподаватель: Иди поучись (нужно 30 знаний).");
                }
            } else {
                model.pushNotification("Преподаватель: Ты уже сдал лабу, свободен.");
            }
        } else {
            model.pushNotification(npc.getNextPhrase());
        }
    }



    private void interact(GameObject obj) {
        int hour = model.gameTime.getHour();

        switch (obj.getType()) {
            case GameObject.CORPUS_1:
                if (hour < 8 || hour >= 20) {
                    model.pushNotification("Корпус №1 закрыт на ночь (работает с 08:00 до 20:00)!");
                    return;
                }
                game.setScreen(new AuditoriumScreen(game, model, "auditorium.tmx", 1, "Доцент Иванова Е.В."));
                break;

            case GameObject.CORPUS_2:
                if (hour < 8 || hour >= 20) {
                    model.pushNotification("Корпус №2 закрыт на ночь (работает с 08:00 до 20:00)!");
                    return;
                }
                game.setScreen(new AuditoriumScreen(game, model, "auditorium.tmx", 2, "Профессор Петров А.С."));
                break;

            case GameObject.DESK:
                if (hour < 8 || hour >= 20) {
                    model.pushNotification("Главный корпус ОГУ закрыт на ночь (работает с 08:00 до 20:00)!");
                    return;
                }
                game.setScreen(new BuildingScreen(game, model, obj.getType()));
                break;

            case GameObject.FOOD:
                if (hour < 8 || hour >= 19) {
                    model.pushNotification("Столовая закрыта (работает с 08:00 до 19:00)!");
                    return;
                }
                game.setScreen(new BuildingScreen(game, model, obj.getType()));
                break;

            case GameObject.SHOP:
                if (hour < 8 || hour >= 22) {
                    model.pushNotification("Магазин закрыт (работает с 08:00 до 22:00)!");
                    return;
                }
                game.setScreen(new BuildingScreen(game, model, obj.getType()));
                break;

            case GameObject.BED:
                game.setScreen(new DormCorridorScreen(game, model));
                break;
        }
    }

    private GameObject findNearestObject() {
        GameObject nearest = null;
        float minDistance = Float.MAX_VALUE;
        for (GameObject obj : model.objects) {
            if (obj.isPlayerNear(model.player.getX(), model.player.getY())) {
                float d = obj.distanceTo(model.player.getX(), model.player.getY());
                if (d < minDistance) {
                    minDistance = d;
                    nearest = obj;
                }
            }
        }
        return nearest;
    }

    @Override
    public void dispose() {
        if (renderer != null) renderer.dispose();
        if (debugRenderer != null) debugRenderer.dispose();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
