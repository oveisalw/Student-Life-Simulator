package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;

public class EndGameScreen implements Screen {
    private final StudentLifeGame game;
    private boolean isWin;
    private BitmapFont font;

    public EndGameScreen(StudentLifeGame game, boolean isWin) {
        this.game = game;
        this.isWin = isWin;
    }

    @Override
    public void show() {
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 48;
        parameter.characters = "АБВГЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789:!?., ESCesc";
        font = generator.generateFont(parameter);
        generator.dispose();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            dispose();
            return;
        }

        game.batch.begin();
        if (isWin) {
            font.setColor(0, 1, 0, 1); // зеленый
            font.draw(game.batch, "СЕССИЯ СДАНА!", 300, 400);
            font.setColor(1, 1, 1, 1);
            font.draw(game.batch, "Вы перешли на следующий курс", 250, 300);
        } else {
            font.setColor(1, 0, 0, 1); // красный
            font.draw(game.batch, "ОТЧИСЛЕНИЕ...", 350, 400);
            font.setColor(1, 1, 1, 1);
            font.draw(game.batch, "Вы не сдали сессию", 350, 300);
        }
        font.draw(game.batch, "Нажмите ESC для выхода в меню", 250, 150);
        game.batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { if (font != null) font.dispose(); }
}
