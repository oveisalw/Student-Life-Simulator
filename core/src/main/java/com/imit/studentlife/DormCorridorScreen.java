package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class DormCorridorScreen implements Screen {
    private final StudentLifeGame game;
    private GameModel model;

    private Texture backgroundTexture;
    private Texture playerTexture; // 👈 Добавили текстуру игрока
    private BitmapFont font;

    private float doorX = 600f;
    private float doorY = 300f;

    private float playerX = 300f;
    private float playerY = 300f;

    public DormCorridorScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("corridor_bg.jpg");
        playerTexture = new Texture("char_stasy.png"); // 👈 Загружаем спрайт игрока

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 32;
        parameter.characters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789:!?., ESCesc";
        font = generator.generateFont(parameter);
        generator.dispose();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Управление игроком
        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerY += 200f * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerY -= 200f * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerX -= 200f * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerX += 200f * delta;

        // Вход в комнату
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (Math.abs(playerX - doorX) < 60f && Math.abs(playerY - doorY) < 60f) {
                game.setScreen(new DormRoomScreen(game, model));
                dispose();
                return;
            }
        }

        // Выход в игру
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new GameScreen(game, model));
            dispose();
            return;
        }

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        // Дверь (текст)
        font.draw(game.batch, "Дверь в комнату", doorX - 100, doorY + 100);

        // 👇 Рисуем персонажа вместо текста
        game.batch.draw(playerTexture, playerX, playerY, Player.WIDTH, Player.HEIGHT);

        font.draw(game.batch, "ESC - выйти в игру", 20, 50);

        game.batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (playerTexture != null) playerTexture.dispose(); // 👈 Освобождаем память
        if (font != null) font.dispose();
    }
}
