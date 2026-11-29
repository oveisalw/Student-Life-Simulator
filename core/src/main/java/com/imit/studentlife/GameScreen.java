package com.imit.studentlife;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

public class GameScreen implements Screen {
    private final StudentLifeGame game;
    private Player player;
    private Texture backgroundTexture;
    private Texture playerTexture; // Текстура персонажа вместо квадрата
    private Array<GameObject> objects = new Array<>();
    private ShapeRenderer shapeRenderer = new ShapeRenderer();
    private GameTime gameTime = new GameTime();
    private Schedule schedule;
    private BitmapFont font; // Добавь в поля класса


    // 1. Для новой игры (как было раньше)
    public GameScreen(StudentLifeGame game) {
        this.game = game;
    }

    // 2. Для загрузки сохранения
    public GameScreen(StudentLifeGame game, Player loadedPlayer, GameTime loadedTime) {
        this.game = game;
        this.player = loadedPlayer;
        this.gameTime = loadedTime;
    }

    @Override
    public void show() {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 24; // Размер шрифта в пикселях
        parameter.characters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789:!?., ";
        font = generator.generateFont(parameter);
        generator.dispose();
        backgroundTexture = new Texture("game_bg.jpg");
        playerTexture = new Texture("char_stasy.png"); // если у тебя тут текстура
        schedule = new Schedule();
        shapeRenderer = new ShapeRenderer();

        // Создаем игрока и время ТОЛЬКО если они не были переданы
        if (player == null) {
            player = new Player(640, 360);
        }
        if (gameTime == null) {
            gameTime = new GameTime();
        }

        // Объекты
        objects.add(new GameObject(200, 200, GameObject.FOOD));
        objects.add(new GameObject(800, 400, GameObject.BED));
        objects.add(new GameObject(500, 600, GameObject.LIBRARY));
        objects.add(new GameObject(400, 200, GameObject.DESK));
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        // Обновляем логику движения игрока
        player.update(delta);

        gameTime.update(delta);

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

        // Сохранить (F5)
        if (Gdx.input.isKeyJustPressed(Input.Keys.F5)) {
            SaveManager.saveGame(player, gameTime); // Убедись, что gameTime создан в GameScreen!
        }

        // Загрузить (F9)
        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            if (SaveManager.loadGame(player, gameTime)) {
                System.out.println("Игра загружена!");
            } else {
                System.out.println("Сохранение не найдено!");
            }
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
                case GameObject.DESK: shapeRenderer.setColor(1f, 0f, 0f, 1f); break; // Коричневый
                default:        shapeRenderer.setColor(0.5f, 0.5f, 0.5f, 1f);
            }
            shapeRenderer.rect(obj.getX(), obj.getY(), obj.getSize(), obj.getSize());
        }
        shapeRenderer.end();
        // --- Логика дня и ночи ---
        int hour = gameTime.getHour();
        float darkness = 0f; // 0 - день, 1 - ночь

        if (hour >= 20 || hour < 6) {
            darkness = 0.6f; // 60% затемнение
        }

        if (darkness > 0) {
            // 👇 ВКЛЮЧАЕМ ПРОЗРАЧНОСТЬ 👇
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            shapeRenderer.setProjectionMatrix(game.camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0f, 0f, 0f, darkness);
            shapeRenderer.rect(0, 0, 1280, 720);
            shapeRenderer.end();

            // 👇 ВЫКЛЮЧАЕМ ПРОЗРАЧНОСТЬ (чтобы не ломать другие объекты) 👇
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        game.batch.begin();
        font.draw(game.batch, "Время: " + gameTime.getHour() + ":" + String.format("%02d", gameTime.getMinute()), 20, 700);
        font.draw(game.batch, schedule.getCurrentClassName(gameTime), 20, 670);
        game.batch.end();

        if (ExamManager.isExamDay(gameTime)) {
            // Проводим экзамен
            boolean passed = ExamManager.takeExam(player);

            // Переключаем экран на Победу или Поражение
            game.setScreen(new EndGameScreen(game, passed));
            return; // Важно! Выходим из render, чтобы не рисовать игру дальше
        }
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
                // Библиотека работает всегда (самообразование)
                r.study(10);
                System.out.println("Поучился в библиотеке. Знания: " + r.getKnowledge());
                break;
            case GameObject.DESK:
                // Парта работает только во время пар
                if (schedule.isClassTimeNow(gameTime)) {
                    r.study(20); // На паре знания растут быстрее
                    r.setSleep(r.getSleep() - 10); // Но тратится сон
                    r.setMood(r.getMood() - 5); // И настроение (скучно)
                    System.out.println("Отсидел пару! Знания: " + r.getKnowledge());
                } else {
                    System.out.println("Сейчас нет пар. Зачем сидеть за партой?");
                }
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
