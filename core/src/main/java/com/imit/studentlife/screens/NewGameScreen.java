package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.imit.studentlife.StudentLifeGame;

public class NewGameScreen implements Screen {
    private final StudentLifeGame game;

    private Texture backgroundTexture;

    private final float BTN_WIDTH = 420f;
    private final float BTN_HEIGHT = 60f;

    private Rectangle rectSelectChar;
    private Vector3 touchPoint;

    public NewGameScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("newgame_bg.jpg");
        touchPoint = new Vector3();

        float btnX = (1280f / 2f) - (BTN_WIDTH / 2f);
        float btnY = (720f / 2f) - (BTN_HEIGHT / 2f);

        rectSelectChar = new Rectangle(btnX, btnY, BTN_WIDTH, BTN_HEIGHT);
        game.font.getData().setScale(1.5f);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            dispose();
            return;
        }

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
            game.camera.unproject(touchPoint);

            if (rectSelectChar.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new CharacterSelectionScreen(game));
                dispose();
                return;
            }
        }

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        game.font.setColor(Color.YELLOW);
        game.font.draw(game.batch, "ВЫБОР ПЕРСОНАЖА", rectSelectChar.x + 45, rectSelectChar.y + 40);

        game.font.getData().setScale(1f);
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "ESC - вернуться в главное меню", 20, 40);
        game.font.getData().setScale(1.5f);
        game.batch.end();
    }

    @Override
    public void hide() {
        game.font.getData().setScale(1f);
        game.font.setColor(Color.WHITE);
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
    }
}
