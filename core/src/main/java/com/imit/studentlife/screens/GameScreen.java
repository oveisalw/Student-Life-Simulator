package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;

public class GameScreen implements Screen {
    private final StudentLifeGame game;
    private GameModel model;
    private GameRenderer renderer;

    // Конструктор для новой игры
    public GameScreen(StudentLifeGame game) {
        this.game = game;
        this.model = new GameModel();
    }

    // Конструктор для загрузки
    public GameScreen(StudentLifeGame game, Player loadedPlayer, GameTime loadedTime) {
        this.game = game;
        this.model = new GameModel(loadedPlayer, loadedTime);
    }

    // Конструктор при возврате из помещений
    public GameScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public void show() {
        renderer = new GameRenderer(game);
    }

    @Override
    public void render(float delta) {
        handleInput();
        // Если в handleInput() произошла смена экрана — прерываем текущий кадр
        if (game.getScreen() != this) return;

        model.update(delta);
        if (model.isExpelled) {
            game.setScreen(new EndGameScreen(game, false));
            return;
        }

        // Проверка наступления 30-го дня (экзамена)
        if (ExamManager.isExamDay(model.gameTime)) {
            boolean passed = ExamManager.takeExam(model);
            game.setScreen(new EndGameScreen(game, passed));
            return;
        }

        renderer.render(model);
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F5)) {
            SaveManager.saveGame(model.player, model.gameTime);
            model.pushNotification("Игра сохранена!");
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            if (SaveManager.loadGame(model.player, model.gameTime)) {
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
            model.pushNotification("Студент Вася: Привет! Советую поспать, а то вылетишь.");
        }
    }

    private void interact(GameObject obj) {
        switch (obj.getType()) {
            case GameObject.CORPUS_1:
                game.setScreen(new AuditoriumScreen(game, model, "auditorium.tmx", 1, "Доцент Иванова Е.В."));
                break;
            case GameObject.CORPUS_2:
                game.setScreen(new AuditoriumScreen(game, model, "auditorium.tmx", 2, "Профессор Петров А.С."));
                break;
            case GameObject.BED:
                game.setScreen(new DormCorridorScreen(game, model));
                break;
            case GameObject.FOOD:
            case GameObject.SHOP:
            case GameObject.DESK:
                game.setScreen(new BuildingScreen(game, model, obj.getType()));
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
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
