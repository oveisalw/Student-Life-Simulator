package com.imit.studentlife;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

public class GameScreen implements Screen {
    private final StudentLifeGame game;
    private Player player;
    private Texture backgroundTexture;
    private Texture playerTexture; // Текстура персонажа вместо квадрата
    private Array<GameObject> objects = new Array<>();
    private ShapeRenderer shapeRenderer = new ShapeRenderer();

    public GameScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("game_bg.jpg");
        // Загружаем картинку персонажа (например, можете использовать тот же первый кадр или любую другую текстуру)
        playerTexture = new Texture("char_stasy.png");

        player = new Player(640, 360);

        objects.add(new GameObject(200, 200, GameObject.FOOD));
        objects.add(new GameObject(800, 400, GameObject.BED));
        objects.add(new GameObject(500, 600, GameObject.LIBRARY));
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        // Обновляем логику движения игрока
        player.update(delta);

        // Взаимодействие (E)
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            GameObject nearest = findNearestObject();
            if (nearest != null) {
                interact(nearest);
            }
        }

        // Показать ресурсы. Временный код
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            Resource r = player.getResource();
            System.out.println("=== Ресурсы ===");
            System.out.println("Сытость: " + r.getHunger());
            System.out.println("Сон: " + r.getSleep());
            System.out.println("Знания: " + r.getKnowledge());
            System.out.println("Настроение: " + r.getMood());
            System.out.println("Деньги: " + r.getMoney());
            System.out.println();
        }

        // Очищаем экран
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Отрисовка через SpriteBatch
        game.batch.begin();
        // 1. Рисуем фон
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        // 2. Рисуем картинку персонажа по координатам игрока
        game.batch.draw(playerTexture, player.getX(), player.getY(), Player.WIDTH, Player.HEIGHT);
        game.batch.end();

        shapeRenderer.setProjectionMatrix(game.camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (GameObject obj : objects) {
            switch (obj.getType()) {
                case GameObject.FOOD:    shapeRenderer.setColor(1f, 0.5f, 1f, 1f); break;
                case GameObject.BED:     shapeRenderer.setColor(0.5f, 0f, 1f, 1f); break;
                case GameObject.LIBRARY: shapeRenderer.setColor(1f, 1f, 0f, 1f); break;
                default:        shapeRenderer.setColor(0.5f, 0.5f, 0.5f, 1f);
            }
            shapeRenderer.rect(obj.getX(), obj.getY(), obj.getSize(), obj.getSize());
        }
        shapeRenderer.end();
    }

    private void interact(GameObject obj) {
        Resource r = player.getResource();
        switch(obj.getType()) {
            case GameObject.FOOD:
                r.eat(30);
                System.out.println("Поел. Сытость: " + r.getHunger());
                break;
            case GameObject.BED:
                r.rest(8);
                System.out.println("Поспал. Сон: " + r.getSleep());
                break;
            case GameObject.LIBRARY:
                r.study(10);
                System.out.println("Поучился. Знания: " + r.getKnowledge());
                break;
        }
    }

    private GameObject findNearestObject() {
        GameObject nearest = null;
        float minDistance = Float.MAX_VALUE;

        for (GameObject obj : objects) {
            if (obj.isPlayerNear(player.getX(), player.getY())) {
                float d = obj.distanceTo(player.getX(), player.getY());
                if (d < minDistance) {
                    minDistance = d;
                    nearest = obj;
                }
            }
        }
        return nearest;
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (playerTexture != null) playerTexture.dispose(); // Не забываем выгружать текстуру игрока
    }

    public ShapeRenderer getShapeRenderer() {
        return shapeRenderer;
    }

    public void setShapeRenderer(ShapeRenderer shapeRenderer) {
        this.shapeRenderer = shapeRenderer;
    }
}
