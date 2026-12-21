package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.imit.studentlife.StudentLifeGame;

public class MenuScreen implements Screen {
    private final StudentLifeGame game;

    private Texture backgroundTexture;
    private Texture logoTexture;
    private Texture btnNewGameTexture;
    private Texture btnLoadGameTexture;
    private Texture btnSettingsTexture;
    private Texture btnExitTexture;

    private final float LOGO_WIDTH = 600f;
    private final float LOGO_HEIGHT = 200f;

    private final float BTN_WIDTH = 300f;
    private final float BTN_HEIGHT = 50f;
    private final float BTN_SPACING = 20f;

    private Rectangle rectNewGame;
    private Rectangle rectLoadGame;
    private Rectangle rectSettings;
    private Rectangle rectExit;

    private Vector3 touchPoint;

    public MenuScreen(StudentLifeGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        backgroundTexture = new Texture("background.jpg");
        logoTexture = new Texture("logo.png");
        btnNewGameTexture = new Texture("new_game.png");
        btnLoadGameTexture = new Texture("load_game.png");
        btnSettingsTexture = new Texture("settings.png");
        btnExitTexture = new Texture("exit_game.png");

        touchPoint = new Vector3();
        if (game.isMusicEnabled && !game.backgroundMusic.isPlaying()) {
            game.backgroundMusic.play();
        }

        float btnX = (1280f / 2f) - (BTN_WIDTH / 2f);
        float startY = 320f;

        rectNewGame  = new Rectangle(btnX, startY, BTN_WIDTH, BTN_HEIGHT);
        rectLoadGame = new Rectangle(btnX, startY - (BTN_HEIGHT + BTN_SPACING), BTN_WIDTH, BTN_HEIGHT);
        rectSettings = new Rectangle(btnX, startY - (BTN_HEIGHT + BTN_SPACING) * 2, BTN_WIDTH, BTN_HEIGHT);
        rectExit     = new Rectangle(btnX, startY - (BTN_HEIGHT + BTN_SPACING) * 3, BTN_WIDTH, BTN_HEIGHT);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        game.camera.unproject(touchPoint);

        boolean isNewGamePressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectNewGame.contains(touchPoint.x, touchPoint.y);
        boolean isLoadGamePressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectLoadGame.contains(touchPoint.x, touchPoint.y);
        boolean isSettingsPressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectSettings.contains(touchPoint.x, touchPoint.y);
        boolean isExitPressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectExit.contains(touchPoint.x, touchPoint.y);

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (rectNewGame.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new CharacterSelectionScreen(game));
                dispose();
                return;
            } else if (rectLoadGame.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new LoadGameScreen(game));
                dispose();
                return;
            } else if (rectSettings.contains(touchPoint.x, touchPoint.y)) {
                game.setScreen(new SettingsScreen(game));
                dispose();
                return;
            } else if (rectExit.contains(touchPoint.x, touchPoint.y)) {
                Gdx.app.exit();
                return;
            }
        }

        float logoX = (1280f / 2f) - (LOGO_WIDTH / 2f);
        float logoY = 420f;

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        game.batch.draw(logoTexture, logoX, logoY, LOGO_WIDTH, LOGO_HEIGHT);

        drawButton(btnNewGameTexture, rectNewGame, isNewGamePressed);
        drawButton(btnLoadGameTexture, rectLoadGame, isLoadGamePressed);
        drawButton(btnSettingsTexture, rectSettings, isSettingsPressed);
        drawButton(btnExitTexture, rectExit, isExitPressed);
        game.batch.end();
    }

    private void drawButton(Texture texture, Rectangle rect, boolean isPressed) {
        if (isPressed) {
            float pressedWidth = rect.width * 0.9f;
            float pressedHeight = rect.height * 0.9f;
            float pressedX = rect.x + (rect.width - pressedWidth) / 2f;
            float pressedY = rect.y + (rect.height - pressedHeight) / 2f;
            game.batch.draw(texture, pressedX, pressedY, pressedWidth, pressedHeight);
        } else {
            game.batch.draw(texture, rect.x, rect.y, rect.width, rect.height);
        }
    }

    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        if (backgroundTexture != null) backgroundTexture.dispose();
        if (logoTexture != null) logoTexture.dispose();
        if (btnNewGameTexture != null) btnNewGameTexture.dispose();
        if (btnLoadGameTexture != null) btnLoadGameTexture.dispose();
        if (btnSettingsTexture != null) btnSettingsTexture.dispose();
        if (btnExitTexture != null) btnExitTexture.dispose();
    }
}
