package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class DormScreen implements Screen {
    private final StudentLifeGame game;
    private Texture backgroundTexture;
    private BitmapFont font;
    private GameModel model; // чтобы вернуться с теми же данными

    public DormScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("dorm_bg.jpg"); // картинка комнаты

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

        // Выход по Escape — возвращаемся в игру
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new GameScreen(game, model));
            dispose();
            return;
        }

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        font.draw(game.batch, "Общежитие", 500, 650);
        font.draw(game.batch, "Нажмите ESC, чтобы выйти", 400, 100);
        game.batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (font != null) font.dispose();
    }
}
