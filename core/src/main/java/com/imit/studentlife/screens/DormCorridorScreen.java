package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.Player;
import com.imit.studentlife.entities.PlayerAnimator;
import com.imit.studentlife.managers.GameModel;

public class DormCorridorScreen extends BaseInteriorScreen {
    private Texture backgroundTexture;
    private PlayerAnimator playerAnimator;

    private float doorX = 600f;
    private float doorY = 300f;

    private float playerX = 120f;
    private float playerY = 250f;
    private float speed = 200f;

    public DormCorridorScreen(StudentLifeGame game, GameModel model) {
        super(game, model);
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("corridor_bg.png");
        playerAnimator = new PlayerAnimator();
    }

    @Override
    protected void renderInterior(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerY += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerY -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerX -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerX += speed * delta;

        playerX = Math.max(0, Math.min(1280 - Player.WIDTH, playerX));
        playerY = Math.max(0, Math.min(720 - Player.HEIGHT, playerY));

        playerAnimator.update(delta);

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (Math.abs(playerX - doorX) < 60f && Math.abs(playerY - doorY) < 60f) {
                game.setScreen(new DormRoomScreen(game, model));
                return;
            }
        }

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        game.font.draw(game.batch, "Дверь в комнату", doorX - 100, doorY + 100);
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, Player.WIDTH, Player.HEIGHT);
        game.font.draw(game.batch, "ESC - выйти на улицу", 20, 50);
        game.batch.end();
    }

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (playerAnimator != null) playerAnimator.dispose();
    }
}
