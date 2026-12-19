package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class AuditoriumScreen extends BaseInteriorScreen {
    private String tmxFileName;
    private String teacherName;
    private int corpusNumber;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private PlayerAnimator playerAnimator;
    private BitmapFont font;

    private Texture teacherSheet;
    private Animation<TextureRegion> teacherAnimation;
    private float teacherStateTime = 0f;

    private float playerX = 600f;
    private float playerY = 100f;
    private float speed = 200f;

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

        String textureFile = (corpusNumber == 1) ? "teacher_1.png" : "teacher_2.png";
        teacherSheet = new Texture(textureFile);

        int frameWidth = teacherSheet.getWidth() / 2;
        int frameHeight = teacherSheet.getHeight();
        TextureRegion[][] split = TextureRegion.split(teacherSheet, frameWidth, frameHeight);
        teacherAnimation = new Animation<>(0.6f, split[0][0], split[0][1]);
        teacherAnimation.setPlayMode(Animation.PlayMode.LOOP);
    }

    @Override
    protected void renderInterior(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        playerAnimator.update(delta);
        teacherStateTime += delta;

        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerY += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerY -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerX -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerX += speed * delta;

        playerX = Math.max(0, Math.min(1280 - 96, playerX));
        playerY = Math.max(0, Math.min(720 - 96, playerY));

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (Math.abs(playerX - teacherX) < 90f && Math.abs(playerY - teacherY) < 90f) {
                handleTeacherDialogue();
            } else if (Math.abs(playerX - deskX) < 90f && Math.abs(playerY - deskY) < 90f) {
                Resource r = model.player.getResource();
                if (model.schedule.isClassTimeNow(model.gameTime)) {
                    model.schedule.markCurrentClassAttended(model.gameTime);
                    r.study(20);
                    r.setMood(r.getMood() - 5);
                    model.gameTime.addHours(1.5f);
                    model.pushNotification("Отсидел пару в корпусе №" + corpusNumber + "! Знания: " + (int)r.getKnowledge());
                } else {
                    r.study(10);
                    model.gameTime.addHours(1f);
                    model.pushNotification("Позанимался в аудитории! Знания: " + (int)r.getKnowledge());
                }
            }
        }

        mapRenderer.setView(game.camera);
        mapRenderer.render();

        game.batch.begin();
        TextureRegion teacherFrame = teacherAnimation.getKeyFrame(teacherStateTime, true);
        game.batch.draw(teacherFrame, teacherX, teacherY, 56, 72);
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, 96, 96);

        game.font.draw(game.batch, teacherName, teacherX - 30, teacherY + 85);
        game.font.draw(game.batch, "Корпус № " + corpusNumber + " | E - поговорить / учиться | ESC - выйти на улицу", 20, 40);
        game.batch.end();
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
    }
}
