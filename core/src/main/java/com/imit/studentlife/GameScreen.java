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

        model.update(delta);

        // Проверка экзамена
        if (ExamManager.isExamDay(model.gameTime)) {
            boolean passed = ExamManager.takeExam(model.player);
            dispose();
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
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            SaveManager.loadGame(model.player, model.gameTime);
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            // Логика взаимодействия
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
                if (nearestObj != null) interact(nearestObj);
            }
        }
    }

    private void handleDialogue(NPC npc) {
        if (npc.getName().equals("Преподаватель")) {
            Resource r = model.player.getResource();
            if (!model.isLabPassed) {
                if (r.getKnowledge() >= 30) {
                    System.out.println("Преподаватель: 'О, у тебя уже есть знания! Лаба зачтена.'");
                    model.isLabPassed = true;
                    r.setMoney(r.getMoney() + 500);
                } else {
                    System.out.println("Преподаватель: 'Ты слишком глуп для сдачи. Иди поучись (нужно 30 знаний).'");
                }
            } else {
                System.out.println("Преподаватель: 'Ты уже сдал лабу, свободен.'");
            }
        } else {
            System.out.println("Студент Вася: 'Привет! Советую поспать, а то вылетишь.'");
        }
    }

    private void interact(GameObject obj) {
        Resource r = model.player.getResource();
        switch(obj.getType()) {
            case GameObject.CORPUS_1:
                game.setScreen(new AuditoriumScreen(game, model, "auditorium.tmx", 1, "Преподаватель Иванов И.И."));
                return;
            case GameObject.CORPUS_2:
                game.setScreen(new AuditoriumScreen(game, model, "auditorium.tmx", 2, "Доцент Петрова А.С."));
                return;
            case GameObject.FOOD:
                r.eat(30);
                System.out.println("Поел. Сытость: " + r.getHunger());
                break;
            case GameObject.BED:
                game.setScreen(new DormCorridorScreen(game, model));
                return;
            case GameObject.LIBRARY:
                r.study(10);
                System.out.println("Поучился. Знания: " + r.getKnowledge());
                break;
            case GameObject.DESK:
                if (model.schedule.isClassTimeNow(model.gameTime)) {
                    r.study(20);
                    r.setSleep(r.getSleep() - 10);
                    r.setMood(r.getMood() - 5);
                    System.out.println("Отсидел пару! Знания: " + r.getKnowledge());
                } else {
                    System.out.println("Сейчас нет пар.");
                }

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
        renderer.dispose();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
}
