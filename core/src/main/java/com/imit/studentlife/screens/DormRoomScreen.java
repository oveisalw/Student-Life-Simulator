package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.Player;
import com.imit.studentlife.entities.PlayerAnimator;
import com.imit.studentlife.managers.GameModel;

public class DormRoomScreen extends BaseInteriorScreen {
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private PlayerAnimator playerAnimator;

    private float playerX = 340f;
    private float playerY = 90f;
    private float speed = 200f;

    private float bedX = 760f;
    private float bedY = 130f;

    public DormRoomScreen(StudentLifeGame game, GameModel model) {
        super(game, model);
    }

    @Override
    public void show() {
        map = new TmxMapLoader().load("room_bg.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(map, 2f);
        playerAnimator = new PlayerAnimator();
    }

    @Override
    protected void renderInterior(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        playerAnimator.update(delta);

        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerY += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerY -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerX -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerX += speed * delta;

        playerX = Math.max(0, Math.min(1280 - Player.WIDTH, playerX));
        playerY = Math.max(0, Math.min(720 - Player.HEIGHT, playerY));

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (Math.abs(playerX - bedX) < 80f && Math.abs(playerY - bedY) < 80f) {
                model.player.getResource().rest(8);
                model.gameTime.addHours(8f);
                model.pushNotification("Вы поспали 8 часов. Сон восстановлен!");
            }
        }

        mapRenderer.setView(game.camera);
        mapRenderer.render();

        game.batch.begin();
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, Player.WIDTH, Player.HEIGHT);
        game.font.draw(game.batch, "E - поспать (рядом с кроватью)", 20, 50);
        game.font.draw(game.batch, "ESC - выйти в коридор", 20, 20);
        game.batch.end();
    }

    @Override
    protected void onEscapePressed() {
        game.setScreen(new DormCorridorScreen(game, model));
    }

    @Override
    public void dispose() {
        if (map != null) map.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
        if (playerAnimator != null) playerAnimator.dispose();
    }
}
