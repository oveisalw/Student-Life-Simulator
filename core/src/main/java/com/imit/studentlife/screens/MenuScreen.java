package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class MenuScreen implements Screen {
    private final StudentLifeGame game;

    // Текстуры элементов интерфейса
    private Texture backgroundTexture; // 1. Текстура для заднего фона
    private Texture logoTexture;
    private Texture btnNewGameTexture;
    private Texture btnLoadGameTexture;
    private Texture btnSettingsTexture;
    private Texture btnExitTexture;

    // Фиксированные размеры логотипа
    private final float LOGO_WIDTH = 600f;
    private final float LOGO_HEIGHT = 200f;

    // Стандартные размеры для всех кнопок
    private final float BTN_WIDTH = 300f;
    private final float BTN_HEIGHT = 50f;
    private final float BTN_SPACING = 20f;

    // Области клика для кнопок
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
        // 2. Загружаем фоновую картинку из папки assets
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

        // Расчет позиций кнопок
        float btnX = (1280f / 2f) - (BTN_WIDTH / 2f);
        float startY = 320f;

        rectNewGame  = new Rectangle(btnX, startY, BTN_WIDTH, BTN_HEIGHT);
        rectLoadGame = new Rectangle(btnX, startY - (BTN_HEIGHT + BTN_SPACING), BTN_WIDTH, BTN_HEIGHT);
        rectSettings = new Rectangle(btnX, startY - (BTN_HEIGHT + BTN_SPACING) * 2, BTN_WIDTH, BTN_HEIGHT);
        rectExit     = new Rectangle(btnX, startY - (BTN_HEIGHT + BTN_SPACING) * 3, BTN_WIDTH, BTN_HEIGHT);
    }

    @Override
    public void render(float delta) {
        // Очищаем экран стандартным черным цветом (теперь зеленый цвет нам не нужен)
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Обновляем координаты мыши
        touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        game.camera.unproject(touchPoint);

        // Проверяем, какие кнопки зажаты мышкой
        boolean isNewGamePressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectNewGame.contains(touchPoint.x, touchPoint.y);
        boolean isLoadGamePressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectLoadGame.contains(touchPoint.x, touchPoint.y);
        boolean isSettingsPressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectSettings.contains(touchPoint.x, touchPoint.y);
        boolean isExitPressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT) && rectExit.contains(touchPoint.x, touchPoint.y);

        // --- ЛОГИКА ОТПУСКАНИЯ КЛИКА ---
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (rectNewGame.contains(touchPoint.x, touchPoint.y)) {
                System.out.println("-> Нажата кнопка: НОВАЯ ИГРА");
                game.setScreen(new NewGameScreen(game));
                dispose(); // Освобождаем ресурсы меню
            }
            else if (rectLoadGame.contains(touchPoint.x, touchPoint.y)) {
                System.out.println("-> Нажата кнопка: ЗАГРУЗИТЬ ИГРУ");
                game.setScreen(new LoadGameScreen(game));
                dispose(); // Освобождаем ресурсы меню
            }
            else if (rectSettings.contains(touchPoint.x, touchPoint.y)) {
                System.out.println("-> Нажата кнопка: НАСТРОЙКИ");
                game.setScreen(new SettingsScreen(game));
                dispose(); // Удаляем меню из памяти, чтобы не тратить ресурсы
            }
            else if (rectExit.contains(touchPoint.x, touchPoint.y)) {
                System.out.println("-> Нажата кнопка: ВЫХОД");
                Gdx.app.exit();
            }
        }

        // --- ОТРИСОВКА ИНТЕРФЕЙСА ---
        float logoX = (1280f / 2f) - (LOGO_WIDTH / 2f);
        float logoY = 420f;

        game.batch.begin();

        // 3. Рисуем фон ПЕРВЫМ, чтобы он растянулся на весь экран 1280х720 и ушёл назад
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);

        // Рисуем логотип игры поверх фона
        game.batch.draw(logoTexture, logoX, logoY, LOGO_WIDTH, LOGO_HEIGHT);

        // Рисуем кнопки поверх фона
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
        // 4. Обязательно освобождаем память от фона вместе с остальными ресурсами
        if (backgroundTexture != null) backgroundTexture.dispose();

        if (logoTexture != null) logoTexture.dispose();
        if (btnNewGameTexture != null) btnNewGameTexture.dispose();
        if (btnLoadGameTexture != null) btnLoadGameTexture.dispose();
        if (btnSettingsTexture != null) btnSettingsTexture.dispose();
        if (btnExitTexture != null) btnExitTexture.dispose();
    }
}
