package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.Player;
import com.imit.studentlife.entities.PlayerAnimator;
import com.imit.studentlife.managers.GameModel;
import com.imit.studentlife.managers.Resource;

public class AuditoriumScreen extends BaseInteriorScreen {
    private String tmxFileName;
    private String teacherName;
    private int corpusNumber;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private PlayerAnimator playerAnimator;
    private ShapeRenderer debugRenderer;
    private boolean showDebugColliders = false;

    private Texture teacherSheet;
    private Animation<TextureRegion> teacherAnimation;
    private float teacherStateTime = 0f;

    // Спавним игрока возле выходной двери (справа у верхней стены, как в магазине)
    private float playerX = 1100f;
    private float playerY = 450f;
    private float playerSize = 128f;

    private float teacherX = 135f;
    private float teacherY = 435f;

    private float deskX = 450f;
    private float deskY = 320f;

    public AuditoriumScreen(StudentLifeGame game, GameModel model, String tmxFileName, int corpusNumber, String teacherName) {
        super(game, model);
        this.tmxFileName = tmxFileName;
        this.corpusNumber = corpusNumber;
        this.teacherName = teacherName;
    }

    @Override
    public void show() {
        map = new TmxMapLoader().load(tmxFileName);
        mapRenderer = new OrthogonalTiledMapRenderer(map, 2f);
        playerAnimator = new PlayerAnimator();
        debugRenderer = new ShapeRenderer();

        String textureFile = (corpusNumber == 1) ? "teacher_1.png" : "teacher_2.png";
        teacherSheet = new Texture(textureFile);

        int frameWidth = teacherSheet.getWidth() / 2;
        int frameHeight = teacherSheet.getHeight();
        TextureRegion[][] split = TextureRegion.split(teacherSheet, frameWidth, frameHeight);
        teacherAnimation = new Animation<>(0.6f, split[0][0], split[0][1]);
        teacherAnimation.setPlayMode(Animation.PlayMode.LOOP);

        setupColliders();
    }

    private void setupColliders() {
        colliders.clear();

        // Верхняя стена
        colliders.add(new Rectangle(0, 518, 1280, 202));

        // Стол преподавателя и сам преподаватель
        colliders.add(new Rectangle(35, 400, 100, 133));
        colliders.add(new Rectangle(140, 450, 48, 72));

        // 12 студенческих парт
        float[] colX = {167f, 422f, 682f, 907f};
        float[] rowY = {295f, 165f, 40f};
        float deskW = 82f;
        float deskH = 74f;

        for (float x : colX) {
            for (float y : rowY) {
                colliders.add(new Rectangle(x, y, deskW, deskH));
            }
        }
    }

    @Override
    protected void renderInterior(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            showDebugColliders = !showDebugColliders;
        }

        playerAnimator.update(delta);
        teacherStateTime += delta;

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

        // 1. Проверяем зоны взаимодействия
        boolean nearExitDoor = isPlayerInZone(playerX, playerY, playerSize, 1040f, 1240f, 440f, 530f);
        boolean nearTeacher = Math.abs(playerX - teacherX) < 110f && Math.abs(playerY - teacherY) < 110f;
        boolean nearDesk = isNearAnyDesk();

        // 2. Обрабатываем нажатие E
        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (nearExitDoor) {
                game.setScreen(new GameScreen(game, model));
                return;
            } else if (nearTeacher) {
                handleTeacherDialogue();
            } else if (nearDesk) {
                Resource r = model.player.getResource();
                if (model.schedule.isClassTimeNow(model.gameTime)) {
                    model.schedule.markCurrentClassAttended(model.gameTime);
                    r.study(2.5f); // Было 6f
                    r.setMood(r.getMood() - 3f);
                    model.gameTime.addHours(1.5f);
                    model.pushNotification("Отсидел пару в корпусе №" + corpusNumber + "! Знания: " + (int) r.getKnowledge());
                } else {
                    r.study(0.8f); // Было 3f
                    model.gameTime.addHours(1f);
                    model.pushNotification("Позанимался в аудитории! Знания: " + (int) r.getKnowledge());
                }
            }
        }

        mapRenderer.setView(game.camera);
        mapRenderer.render();

        game.batch.begin();
        TextureRegion teacherFrame = teacherAnimation.getKeyFrame(teacherStateTime, true);
        game.batch.draw(teacherFrame, teacherX, teacherY, 56, 72);
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, playerSize, playerSize);

        game.font.draw(game.batch, teacherName, teacherX - 30, teacherY + 85);

        // 3. Динамическая подсказка внизу экрана
        String hint;
        if (nearExitDoor) {
            hint = "Нажмите E, чтобы выйти";
        } else if (nearTeacher) {
            hint = "Нажмите E, чтобы поговорить с преподавателем";
        } else if (nearDesk) {
            hint = model.schedule.isClassTimeNow(model.gameTime)
                ? "Нажмите E, чтобы отсидеть пару"
                : "Нажмите E, чтобы позаниматься самостоятельно";
        } else {
            hint = "Корпус № " + corpusNumber + " (подойдите к парте или преподавателю)";
        }
        game.font.draw(game.batch, hint, 20, 40);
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

    private boolean isNearAnyDesk() {
        float footX = playerX + playerSize / 2f;
        float footY = playerY + 8f;

        float[] colX = {167f, 422f, 682f, 907f};
        float[] rowY = {295f, 165f, 40f};
        float deskW = 82f;
        float deskH = 74f;

        for (float x : colX) {
            for (float y : rowY) {
                // Расширяем зону на 35 пикселей вокруг каждой парты
                if (footX >= x - 35f && footX <= x + deskW + 35f &&
                    footY >= y - 35f && footY <= y + deskH + 35f) {
                    return true;
                }
            }
        }
        return false;
    }

    private void handleTeacherDialogue() {
        Resource r = model.player.getResource();
        if (corpusNumber == 1) {
            if (!model.isLabPassed) {
                if (r.getKnowledge() >= 30) {
                    model.isLabPassed = true;
                    r.setMoney(r.getMoney() + 500);
                    model.pushNotification(teacherName + ": Лабораторная зачтена! (+500 руб.)");
                } else {
                    model.pushNotification(teacherName + ": Рано сдавать, нужно минимум 30 знаний.");
                }
            } else {
                model.pushNotification(teacherName + ": Ты уже сдал лабораторную, готовься к экзамену.");
            }
        } else {
            if (!model.isLab2Passed) {
                if (r.getKnowledge() >= 55) {
                    model.isLab2Passed = true;
                    r.setMoney(r.getMoney() + 700);
                    model.pushNotification(teacherName + ": Лаба №2 зачтена! (+700 руб.)");
                } else {
                    model.pushNotification(teacherName + ": Нужно минимум 55 знаний для лабы №2.");
                }
            } else {
                model.pushNotification(teacherName + ": Все лабы сданы, готовься к сессии!");
            }
        }
    }

    @Override
    public void dispose() {
        if (map != null) map.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
        if (playerAnimator != null) playerAnimator.dispose();
        if (teacherSheet != null) teacherSheet.dispose();
        if (debugRenderer != null) debugRenderer.dispose();
    }
}
