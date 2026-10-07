package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayList;
import java.util.List;

public class CharacterSelectionScreen implements Screen {
    private final StudentLifeGame game;

    private Texture backgroundTexture;
    private Texture arrowRightTexture;
    private BitmapFont font;

    // Текстуры для первого персонажа
    private Texture frame1Texture;
    private Texture frame2Texture;
    private Texture frame3Texture;
    private TextureRegion firstFrame;
    private Animation<TextureRegion> char1Animation;
    private float stateTime = 0f;

    // Списки для остальных персонажей (2, 3, 4)
    private List<Texture> staticCharacterTextures;
    private int currentCharacterIndex = 0;
    private final int TOTAL_CHARACTERS = 4;

    // Размеры и позиция персонажа
    private final float CHAR_WIDTH = 300f;
    private final float CHAR_HEIGHT = 500f;
    private float charX, charY;
    private Rectangle rectCharacter; // Область клика по персонажу для старта игры

    // Кнопка листания
    private final float ARROW_SIZE = 100f;
    private Rectangle rectArrowRight;
    private Vector3 touchPoint;
    private boolean isArrowPressed = false;

    public CharacterSelectionScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("newgame_bg.jpg");
        arrowRightTexture = new Texture("arrow_right.png");

        font = new BitmapFont();
        font.getData().setScale(2f);

        // 1. Загружаем 3 кадра для первого персонажа
        frame1Texture = new Texture("char_1_frame1.png");
        frame2Texture = new Texture("char_1_frame2.png");
        frame3Texture = new Texture("char_1_frame3.png");

        firstFrame = new TextureRegion(frame1Texture);

        TextureRegion[] loopFrames = new TextureRegion[] {
            new TextureRegion(frame2Texture),
            new TextureRegion(frame3Texture)
        };

        char1Animation = new Animation<>(0.6f, loopFrames);
        char1Animation.setPlayMode(Animation.PlayMode.LOOP);

        // 2. Загружаем текстуры для остальных персонажей (2, 3, 4)
        staticCharacterTextures = new ArrayList<>();
        staticCharacterTextures.add(new Texture("char_2.png"));
        staticCharacterTextures.add(new Texture("char_3.png"));
        staticCharacterTextures.add(new Texture("char_4.png"));

        touchPoint = new Vector3();

        // Позиция персонажа по центру
        charX = (1280f / 2f) - (CHAR_WIDTH / 2f);
        charY = (720f / 2f) - (CHAR_HEIGHT / 2f) - 50f;

        // Прямоугольник для клика по персонажу (чтобы начать игру)
        rectCharacter = new Rectangle(charX, charY, CHAR_WIDTH, CHAR_HEIGHT);

        // Позиция кнопки справа
        float arrowX = 1280f - ARROW_SIZE - 50f;
        float arrowY = (720f / 2f) - (ARROW_SIZE / 2f);
        rectArrowRight = new Rectangle(arrowX, arrowY, ARROW_SIZE, ARROW_SIZE);
    }

    @Override
    public void render(float delta) {
        stateTime += delta;

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new NewGameScreen(game));
            dispose();
            return;
        }

        touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        game.camera.unproject(touchPoint);

        boolean isLeftPressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        isArrowPressed = isLeftPressed && rectArrowRight.contains(touchPoint.x, touchPoint.y);

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            // 1. Проверяем клик по стрелке (листание персонажей)
            if (rectArrowRight.contains(touchPoint.x, touchPoint.y)) {
                currentCharacterIndex++;
                if (currentCharacterIndex >= TOTAL_CHARACTERS) {
                    currentCharacterIndex = 0;
                }
                if (currentCharacterIndex == 0) {
                    stateTime = 0f;
                }
                System.out.println("-> Выбран персонаж индекс: " + currentCharacterIndex);
            }
            // 2. Проверяем клик по самому персонажу (старт игры)
            else if (rectCharacter.contains(touchPoint.x, touchPoint.y)) {
                System.out.println("-> Персонаж выбран! Запуск игры (GameScreen)...");
                game.setScreen(new GameScreen(game));
                dispose();
                return;
            }
        }

        // --- Отрисовка ---
        game.batch.begin();

        // 1. Фон
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        // 2. Отображение персонажа
        if (currentCharacterIndex == 0) {
            TextureRegion currentFrame;
            if (stateTime < 0.6f) {
                currentFrame = firstFrame;
            } else {
                currentFrame = char1Animation.getKeyFrame(stateTime - 0.6f, true);
            }
            game.batch.draw(currentFrame, charX, charY, CHAR_WIDTH, CHAR_HEIGHT);
        } else {
            Texture staticTex = staticCharacterTextures.get(currentCharacterIndex - 1);
            game.batch.draw(staticTex, charX, charY, CHAR_WIDTH, CHAR_HEIGHT);
        }

        // 3. Текст с именем
        String charName = "STUDENT " + (currentCharacterIndex + 1);
        font.draw(game.batch, charName, charX + 50f, charY + CHAR_HEIGHT + 40f);

        // 4. Кнопка "Вправо"
        if (isArrowPressed) {
            float pSize = ARROW_SIZE * 0.9f;
            float pX = rectArrowRight.x + (ARROW_SIZE - pSize) / 2f;
            float pY = rectArrowRight.y + (ARROW_SIZE - pSize) / 2f;
            game.batch.draw(arrowRightTexture, pX, pY, pSize, pSize);
        } else {
            game.batch.draw(arrowRightTexture, rectArrowRight.x, rectArrowRight.y, ARROW_SIZE, ARROW_SIZE);
        }

        game.batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (arrowRightTexture != null) arrowRightTexture.dispose();
        if (font != null) font.dispose();

        if (frame1Texture != null) frame1Texture.dispose();
        if (frame2Texture != null) frame2Texture.dispose();
        if (frame3Texture != null) frame3Texture.dispose();

        for (Texture texture : staticCharacterTextures) {
            texture.dispose();
        }
    }
}
