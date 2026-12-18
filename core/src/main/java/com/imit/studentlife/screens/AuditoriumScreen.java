package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

public class AuditoriumScreen implements Screen {
    private final StudentLifeGame game;
    private GameModel model;
    private String tmxFileName;
    private String teacherName;
    private int corpusNumber;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private PlayerAnimator playerAnimator;
    private BitmapFont font;

    // Текстура и анимация преподавателя (общая для 1 и 2 корпуса)
    private Texture teacherSheet;
    private Animation<TextureRegion> teacherAnimation;
    private float teacherStateTime = 0f;

    private float playerX = 600f;
    private float playerY = 100f;
    private float speed = 200f;

    // Преподаватель за столом слева
    private float teacherX = 135f;
    private float teacherY = 435f;

    private float deskX = 450f;
    private float deskY = 320f;

    public AuditoriumScreen(StudentLifeGame game, GameModel model, String tmxFileName, int corpusNumber, String teacherName) {
        this.game = game;
        this.model = model;
        this.tmxFileName = tmxFileName;
        this.corpusNumber = corpusNumber;
        this.teacherName = teacherName;
    }

    @Override
    public void show() {
        map = new TmxMapLoader().load(tmxFileName);
        mapRenderer = new OrthogonalTiledMapRenderer(map, 2f);

        playerAnimator = new PlayerAnimator();

        // Выбираем нужную картинку в зависимости от номера корпуса
        String textureFile = (corpusNumber == 1) ? "teacher_1.png" : "teacher_2.png";
        teacherSheet = new Texture(textureFile);

        int frameWidth = teacherSheet.getWidth() / 2;
        int frameHeight = teacherSheet.getHeight();
        TextureRegion[][] split = TextureRegion.split(teacherSheet, frameWidth, frameHeight);
        teacherAnimation = new Animation<>(0.6f, split[0][0], split[0][1]);
        teacherAnimation.setPlayMode(Animation.PlayMode.LOOP);

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 24;
        parameter.characters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789:!?.,- №ESCesc";
        font = generator.generateFont(parameter);
        generator.dispose();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        model.gameTime.update(delta);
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
                    r.study(20);
                    r.setSleep(r.getSleep() - 10);
                    r.setMood(r.getMood() - 5);
                    System.out.println("Отсидел пару в корпусе №" + corpusNumber + "! Знания: " + r.getKnowledge());
                } else {
                    r.study(10);
                    System.out.println("Позанимался в аудитории! Знания: " + r.getKnowledge());
                }
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new GameScreen(game, model));
            dispose();
            return;
        }

        mapRenderer.setView(game.camera);
        mapRenderer.render();

        game.batch.begin();

        // Отрисовка преподавателя
        TextureRegion teacherFrame = teacherAnimation.getKeyFrame(teacherStateTime, true);
        game.batch.draw(teacherFrame, teacherX, teacherY, 56, 72);

        // Отрисовка увеличенного игрока
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, 96, 96);

        font.draw(game.batch, teacherName, teacherX - 30, teacherY + 85);
        font.draw(game.batch, "Корпус № " + corpusNumber + " | E - поговорить / учиться | ESC - выйти на улицу", 20, 40);
        game.batch.end();
    }

    private void handleTeacherDialogue() {
        Resource r = model.player.getResource();
        if (corpusNumber == 1) {
            if (!model.isLabPassed) {
                if (r.getKnowledge() >= 30) {
                    System.out.println(teacherName + ": 'Отлично, знаний хватает! Лабораторная зачтена (+500 руб.).'");
                    model.isLabPassed = true;
                    r.setMoney(r.getMoney() + 500);
                } else {
                    System.out.println(teacherName + ": 'Рано пришел сдавать, нужно минимум 30 знаний.'");
                }
            } else {
                System.out.println(teacherName + ": 'Ты уже сдал лабораторную, готовься к экзамену.'");
            }
        } else {
            System.out.println(teacherName + ": 'Садись за свободную парту и повторяй конспекты!'");
        }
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
        if (teacherSheet != null) teacherSheet.dispose();
        if (font != null) font.dispose();
    }
}
