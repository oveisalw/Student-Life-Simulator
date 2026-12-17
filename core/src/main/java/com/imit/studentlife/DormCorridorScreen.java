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
    private Texture playerTexture;
    private BitmapFont font;

    // Позиция двери в комнату (для проверки, подошел ли игрок)
    private float doorX = 600f;
    private float doorY = 300f;

    // Позиция игрока в коридоре (слева, чуть ниже середины экрана)
    private float playerX = 120f;
    private float playerY = 250f;
    private float speed = 200f;

    public DormCorridorScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("corridor_bg.png");
        playerTexture = new Texture("char_stasy.png");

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

        // 1. Движение игрока (WASD)
        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerY += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerY -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerX -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerX += speed * delta;

        // Ограничение по экрану
        playerX = Math.max(0, Math.min(1280 - Player.WIDTH, playerX));
        playerY = Math.max(0, Math.min(720 - Player.HEIGHT, playerY));

        // 2. Вход в комнату по E (если рядом с дверью)
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (Math.abs(playerX - doorX) < 60f && Math.abs(playerY - doorY) < 60f) {
                game.setScreen(new DormRoomScreen(game, model));
                dispose();
                return;
            }
        }

        // 3. Выход обратно в игру по ESC
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new GameScreen(game, model));
            dispose();
            return;
        }

        // 4. Отрисовка
        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        // Рисуем персонажа (без надписи про дверь)
        game.batch.draw(playerTexture, playerX, playerY, Player.WIDTH, Player.HEIGHT);

        // Подсказка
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
        if (playerTexture != null) playerTexture.dispose();
        if (font != null) font.dispose();
    }
}
