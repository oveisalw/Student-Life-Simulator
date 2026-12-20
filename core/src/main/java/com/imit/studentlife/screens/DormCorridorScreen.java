package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.Player;
import com.imit.studentlife.entities.PlayerAnimator;
import com.imit.studentlife.managers.GameModel;

public class DormCorridorScreen extends BaseInteriorScreen {
    private Texture bgTexture;
    private PlayerAnimator playerAnimator;
    private ShapeRenderer debugRenderer;
    private boolean showDebugColliders = false;

    private float playerX = 120f;
    private float playerY = 210f;
    private float playerSize = 160f;

    private final float doorX = 630f;
    private final float doorY = 340f;

    public DormCorridorScreen(StudentLifeGame game, GameModel model) {
        super(game, model);
    }

    public DormCorridorScreen(StudentLifeGame game, GameModel model, float spawnX, float spawnY) {
        super(game, model);
        this.playerX = spawnX;
        this.playerY = spawnY;
    }

    @Override
    public void show() {
        bgTexture = new Texture("corridor_bg.png");
        playerAnimator = new PlayerAnimator();
        debugRenderer = new ShapeRenderer();

        setupColliders();
    }

    private void setupColliders() {
        colliders.clear();

        // 1. Верхняя стена (по границе плитки пола)
        colliders.add(new Rectangle(0, 375, 1280, 375));

        // 2. Левые шкафчики у стены
        colliders.add(new Rectangle(0, 350, 135, 65));

        // 3. Левая скамейка
        colliders.add(new Rectangle(175, 350, 165, 55));

        // 4. Левый цветок в горшке
        colliders.add(new Rectangle(448, 355, 64, 60));

        // 5. Правый цветок в горшке
        colliders.add(new Rectangle(935, 355, 64, 60));

        // 6. Правая скамейка
        colliders.add(new Rectangle(1032, 350, 135, 55));

        // 7. Правая мусорка и кулер с водой
        colliders.add(new Rectangle(1190, 350, 90, 65));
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
        if (Gdx.input.isKeyPressed(Input.Keys.W)) dy += Player.INDOOR_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) dy -= Player.INDOOR_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) dx -= Player.INDOOR_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) dx += Player.INDOOR_SPEED * delta;

        float[] pos = {playerX, playerY};
        movePlayerWithCollisions(dx, dy, playerSize, playerSize, pos);
        playerX = Math.max(0, Math.min(1280 - playerSize, pos[0]));
        playerY = Math.max(0, Math.min(720 - playerSize, pos[1]));

        // 1. Зона двери в комнату (по центру сверху)
        boolean nearRoomDoor = isPlayerInZone(playerX, playerY, playerSize, 550f, 730f, 300f, 400f);
        // 2. Зона выхода на улицу (слева в коридоре)
        boolean nearExitDoor = isPlayerInZone(playerX, playerY, playerSize, 0f, 150f, 0f, 360f);

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (nearRoomDoor) {
                game.setScreen(new DormRoomScreen(game, model));
                return;
            } else if (nearExitDoor) {
                game.setScreen(new GameScreen(game, model));
                return;
            }
        }

        game.batch.setProjectionMatrix(game.camera.combined);
        game.batch.begin();
        game.batch.draw(bgTexture, 0, 0, 1280, 720);
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, playerSize, playerSize);

        if (nearRoomDoor) {
            game.font.draw(game.batch, "Нажмите E, чтобы войти в комнату", 20, 40);
        } else if (nearExitDoor) {
            game.font.draw(game.batch, "Нажмите E, чтобы выйти", 20, 40);
        }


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
    public void dispose() {
        if (bgTexture != null) bgTexture.dispose();
        if (playerAnimator != null) playerAnimator.dispose();
        if (debugRenderer != null) debugRenderer.dispose();
    }
}
