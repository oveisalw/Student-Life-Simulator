package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.Input;

public class GameScreen implements  Screen {
    private final StudentLifeGame game;
    private Player player;
    private Texture backgroundTexture;
    private ShapeRenderer shapeRenderer;
//    private float printTimer = 0;  TEST

    public GameScreen(StudentLifeGame game) {this. game = game;}

    @Override
    public void show() {
        backgroundTexture = new Texture("game_bg.jpg");
        player = new Player(640, 360);
        shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MenuScreen(game));
            return;
        }

        player.update(delta);

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        game.batch.end();

        shapeRenderer.setProjectionMatrix(game.camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1, 0, 0, 1);
        shapeRenderer.rect(player.getX(), player.getY(), 32, 32);
        shapeRenderer.end();

//        printTimer += delta;             TEST
//        if (printTimer >= 1f) {
//            printTimer = 0;
//            Resource res = player.getResource();
//            System.out.println("Сытость: " + res.getHunger());
//            System.out.println("Сон: " + res.getSleep());
//            System.out.println("Настроение: " + res.getMood());
//        }
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
    }

}
