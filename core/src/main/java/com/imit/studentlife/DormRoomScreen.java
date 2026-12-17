package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class DormRoomScreen implements Screen {
    private final StudentLifeGame game;
    private GameModel model;

    private Texture backgroundTexture;
    private Texture playerTexture;
    private BitmapFont font;

    // Позиция игрока в комнате
    private float playerX = 600f;
    private float playerY = 200f;
    private float speed = 200f;

    // Позиция кровати в комнате
    private float bedX = 900f;
    private float bedY = 200f;
    private final float BED_SIZE = 100f; // размер кровати (для проверки близости)

    public DormRoomScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("room_bg.jpg");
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

        // Ограничение по экрану (чтобы не ушел за края)
        playerX = Math.max(0, Math.min(1280 - Player.WIDTH, playerX));
        playerY = Math.max(0, Math.min(720 - Player.HEIGHT, playerY));

        // 2. Взаимодействие с кроватью
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            // Проверяем расстояние до кровати
            if (Math.abs(playerX - bedX) < 80f && Math.abs(playerY - bedY) < 80f) {
                // Восстанавливаем сон
                model.player.getResource().rest(8);
                System.out.println("Поспал. Сон: " + model.player.getResource().getSleep());
                // ❌ Убрали переход в коридор, остаёмся в комнате
            }
        }

        // Выход обратно в коридор по ESC
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new DormCorridorScreen(game, model));
            dispose();
            return;
        }

        // 3. Отрисовка
        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        // Рисуем кровать (пока просто текст, потом друг заменит на спрайт)
        font.draw(game.batch, "Кровать", bedX, bedY + 40);

        // Рисуем персонажа
        game.batch.draw(playerTexture, playerX, playerY, Player.WIDTH, Player.HEIGHT);

        // Подсказка
        font.draw(game.batch, "E - поспать (рядом с кроватью)", 20, 50);
        font.draw(game.batch, "ESC - выйти в коридор", 20, 20);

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
