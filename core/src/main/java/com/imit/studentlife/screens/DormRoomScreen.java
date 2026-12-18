package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class DormRoomScreen implements Screen {
    private final StudentLifeGame game;
    private GameModel model;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private PlayerAnimator playerAnimator;
    private BitmapFont font;

    private float playerX = 340f;
    private float playerY = 90f;
    private float speed = 200f;

    private float bedX = 760f;
    private float bedY = 130f;

    public DormRoomScreen(StudentLifeGame game, GameModel model) {
        this.game = game;
        this.model = model;
    }

    @Override
    public void show() {
        map = new TmxMapLoader().load("room_bg.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(map, 2f);

        playerAnimator = new PlayerAnimator();

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 32;
        parameter.characters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789:!?.,- ESCesc";
        font = generator.generateFont(parameter);
        generator.dispose();
    }

    @Override
    public void render(float delta) {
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
                System.out.println("Поспал. Сон: " + model.player.getResource().getSleep());
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new DormCorridorScreen(game, model));
            dispose();
            return;
        }

        mapRenderer.setView(game.camera);
        mapRenderer.render();

        game.batch.begin();
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, Player.WIDTH, Player.HEIGHT);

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
        if (map != null) map.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
        if (playerAnimator != null) playerAnimator.dispose();
        if (font != null) font.dispose();
    }
}
