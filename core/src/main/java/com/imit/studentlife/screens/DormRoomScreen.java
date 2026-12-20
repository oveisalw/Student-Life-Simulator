package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.PlayerAnimator;
import com.imit.studentlife.managers.GameModel;
import com.imit.studentlife.managers.Resource;

public class DormRoomScreen extends BaseInteriorScreen {
    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private PlayerAnimator playerAnimator;
    private ShapeRenderer debugRenderer;
    private boolean showDebugColliders = false;

    private float playerX = 605f;
    private float playerY = 60f;
    private float playerSize = 105f;
    private float speed = 100f;

    public DormRoomScreen(StudentLifeGame game, GameModel model) {
        super(game, model);
    }

    @Override
    public void show() {
        map = new TmxMapLoader().load("room_bg.tmx");
        mapRenderer = new OrthogonalTiledMapRenderer(map, 2f);
        playerAnimator = new PlayerAnimator();
        debugRenderer = new ShapeRenderer();

        setupColliders();
    }

    private void setupColliders() {
        colliders.clear();

        // ==========================================
        // БЛОК 1: СТЕНЫ
        // ==========================================

        // --- 1.1 ЛЕВАЯ ПОЛОВИНА (стены) ---
        colliders.add(new Rectangle(290, 685, 278, 35));     // Верхняя стена левой кухни
        colliders.add(new Rectangle(320, 515, 6, 170));      // Вертикальная стена в левой кухне
        colliders.add(new Rectangle(568, 645, 6, 75));       // Левый верхний косяк коридора
        colliders.add(new Rectangle(568, 325, 6, 240));      // Левая стена коридора (верхняя секция)
        colliders.add(new Rectangle(568, 148, 6, 200));      // Левая стена коридора (нижняя секция)
        colliders.add(new Rectangle(0, 325, 330, 6));        // Левая средняя перегородка (левая часть)
        colliders.add(new Rectangle(415, 325, 153, 6));      // Левая средняя перегородка (над санузлом)
        colliders.add(new Rectangle(0, 153, 568, 6));        // Нижняя стена левой спальни и санузла
        colliders.add(new Rectangle(320, 230, 6, 95));       // Перегородка у ТВ в левой спальне
        colliders.add(new Rectangle(408, 148, 6, 95));       // Левая стенка левого санузла (нижняя часть)

        // --- 1.2 ПРАВАЯ ПОЛОВИНА (стены) ---
        colliders.add(new Rectangle(712, 685, 278, 35));     // Верхняя стена правой кухни
        colliders.add(new Rectangle(712, 645, 6, 75));       // Правый верхний косяк коридора
        colliders.add(new Rectangle(707, 325, 6, 400));      // Правая стена коридора (верхняя секция)
        colliders.add(new Rectangle(707, 153, 6, 200));      // Правая стена коридора (нижняя секция)
        colliders.add(new Rectangle(712, 322, 320, 6));      // Правая средняя перегородка (над столом)
        colliders.add(new Rectangle(1113, 322, 320, 6));      // Правая средняя перегородка (над кроватью и санузлом)
        colliders.add(new Rectangle(712, 153, 323, 6));      // Нижняя стена правой спальни и санузла (левая)
        colliders.add(new Rectangle(1113, 153, 330, 6));      // Нижняя стена правой спальни и санузла (правая)
        colliders.add(new Rectangle(1113, 255, 6, 70));      // Левая стенка правого санузла (верхняя часть)
        colliders.add(new Rectangle(1113, 153, 6, 44));      // Левая стенка правого санузла (нижняя часть)
        colliders.add(new Rectangle(1026, 255, 6, 70));
        colliders.add(new Rectangle(1026, 153, 6, 44));

        // ==========================================
        // БЛОК 2: МЕБЕЛЬ
        // ==========================================

        // --- 2.1 ЛЕВАЯ ПОЛОВИНА (мебель) ---
        colliders.add(new Rectangle(0, 650, 290, 70));       // Левый кухонный гарнитур (верх)
        colliders.add(new Rectangle(0, 420, 95, 90));       // Левый кухонный стол со стульями
        colliders.add(new Rectangle(0, 232, 60, 82));        // Кровать
        colliders.add(new Rectangle(72, 265, 48, 45));       // Прикроватный столик
        colliders.add(new Rectangle(148, 255, 105, 58));     // Диван
        colliders.add(new Rectangle(268, 258, 48, 55));      // Тумбочка / ТВ
        colliders.add(new Rectangle(0, 164, 158, 46));       // Цветок, пуфики и столик снизу
        colliders.add(new Rectangle(490, 252, 70, 55));      // Ванна (левый санузел)
        colliders.add(new Rectangle(422, 156, 35, 58));      // Унитаз (левый санузел)

        // --- 2.2 ПРАВАЯ ПОЛОВИНА (мебель) ---
        colliders.add(new Rectangle(712, 600, 68, 85));      // Холодильник у правой стены коридора
        colliders.add(new Rectangle(990, 650, 290, 70));     // Правый кухонный гарнитур (верх)
        colliders.add(new Rectangle(990, 460, 135, 80));    // Правый кухонный стол со стульями
        colliders.add(new Rectangle(738, 255, 138, 58));     // Комод, стул и столик
        colliders.add(new Rectangle(935, 252, 88, 60));     // Кровать
        colliders.add(new Rectangle(718, 164, 165, 50));     // Диван и столик снизу
        colliders.add(new Rectangle(1142, 258, 135, 55));    // Унитаз и раковина (правый санузел)
        colliders.add(new Rectangle(1188, 164, 88, 52));     // Ванна (правый санузел)
    }




    @Override
    protected void renderInterior(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            showDebugColliders = !showDebugColliders;
        }

        playerAnimator.update(delta);

        float dx = 0f;
        float dy = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) dy += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) dy -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) dx -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) dx += speed * delta;

        float[] pos = {playerX, playerY};
        movePlayerWithCollisions(dx, dy, playerSize, playerSize, pos);
        playerX = Math.max(0, Math.min(1280 - playerSize, pos[0]));
        playerY = Math.max(0, Math.min(720 - playerSize, pos[1]));

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            boolean nearLeftBed = Math.abs(playerX - 35f) < 120f && Math.abs(playerY - 230f) < 120f;
            boolean nearRightBed = Math.abs(playerX - 950f) < 120f && Math.abs(playerY - 250f) < 120f;

            if (nearLeftBed || nearRightBed) {
                Resource r = model.player.getResource();
                r.setSleep(100);
                r.setHunger(Math.max(0, r.getHunger() - 15));
                model.gameTime.addHours(8f);
                model.pushNotification("Выспался в общаге! Бодрость: 100 (+8ч)");
            } else {
                model.pushNotification("Подойдите ближе к кровати, чтобы лечь спать.");
            }
        }

        mapRenderer.setView(game.camera);
        mapRenderer.render();

        game.batch.setProjectionMatrix(game.camera.combined);
        game.batch.begin();
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, playerSize, playerSize);
        game.font.draw(game.batch, "E - поспать (рядом с кроватью)", 20, 65);
        game.font.draw(game.batch, "ESC - выйти в коридор", 20, 40);
        game.batch.end();

        if (showDebugColliders) {
            debugRenderer.setProjectionMatrix(game.camera.combined);
            debugRenderer.begin(ShapeRenderer.ShapeType.Line);

            debugRenderer.setColor(Color.RED);
            for (Rectangle rect : colliders) {
                debugRenderer.rect(rect.x, rect.y, rect.width, rect.height);
            }

            debugRenderer.setColor(Color.GREEN);
            Rectangle footRect = getPlayerFootRect(playerX, playerY, playerSize, playerSize);
            debugRenderer.rect(footRect.x, footRect.y, footRect.width, footRect.height);

            debugRenderer.end();
        }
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
        if (debugRenderer != null) debugRenderer.dispose();
    }
}
