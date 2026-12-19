package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class GameHUD {
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private boolean ownsFont = false; // Флаг, чтобы не удалить чужой шрифт

    private final float BAR_WIDTH = 150f;
    private final float BAR_HEIGHT = 20f;
    private final float START_X = 20f;
    private final float START_Y = 660f;

    // Новый конструктор — сам загружает шрифт (удобно для всех экранов)
    public GameHUD() {
        this.shapeRenderer = new ShapeRenderer();
        this.ownsFont = true;

        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 24;
        parameter.characters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789:!?.,-()+= №";
        this.font = generator.generateFont(parameter);
        generator.dispose();
    }

    // Старый конструктор оставляем для совместимости с GameRenderer
    public GameHUD(BitmapFont font) {
        this.font = font;
        this.shapeRenderer = new ShapeRenderer();
        this.ownsFont = false;
    }

    // Единый удобный метод: рисует и полоски, и весь текст, и уведомления
    public void renderAll(SpriteBatch batch, GameModel model, OrthographicCamera camera) {
        render(model, camera);
        renderText(batch, model);
    }

    public void render(GameModel model, OrthographicCamera camera) {
        shapeRenderer.setProjectionMatrix(camera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        Resource r = model.player.getResource();
        drawBar(START_X, START_Y, r.getSleep(), 0f, 0.5f, 1f);
        drawBar(START_X, START_Y - 30, r.getKnowledge(), 0.6f, 0.3f, 0f);
        drawBar(START_X, START_Y - 60, r.getHunger(), 1f, 0.5f, 0f);
        drawBar(START_X, START_Y - 90, r.getMood(), 1f, 1f, 0f);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void renderText(SpriteBatch batch, GameModel model) {
        batch.begin();
        Resource r = model.player.getResource();

        font.setColor(Color.WHITE);
        font.draw(batch, "Сон: " + (int)r.getSleep(), START_X + BAR_WIDTH + 10, START_Y + 16);
        font.draw(batch, "Знания: " + (int)r.getKnowledge(), START_X + BAR_WIDTH + 10, START_Y - 14);
        font.draw(batch, "Сытость: " + (int)r.getHunger(), START_X + BAR_WIDTH + 10, START_Y - 44);
        font.draw(batch, "Настроение: " + (int)r.getMood(), START_X + BAR_WIDTH + 10, START_Y - 74);

        font.draw(batch, "День: " + model.gameTime.getDay(), 1050, 700);
        font.draw(batch, "Время: " + String.format("%02d:%02d", model.gameTime.getHour(), model.gameTime.getMinute()), 1050, 670);
        font.draw(batch, "Деньги: " + (int)r.getMoney() + " руб.", 1050, 640);
        
        font.draw(batch, "Пропуски: " + model.missedClasses + "/" + GameModel.MAX_MISSED_CLASSES, 1050, 610);


        // Отрисовка всплывающих уведомлений из модели (по центру сверху)
        if (model.lastNotification != null && !model.lastNotification.isEmpty()) {
            font.setColor(Color.YELLOW);
            font.draw(batch, model.lastNotification, 320, 700);
            font.setColor(Color.WHITE);
        }

        batch.end();
    }

    private void drawBar(float x, float y, float value, float red, float green, float blue) {
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
        shapeRenderer.rect(x, y, BAR_WIDTH, BAR_HEIGHT);

        float fillWidth = (value / 100f) * BAR_WIDTH;
        shapeRenderer.setColor(red, green, blue, 1f);
        shapeRenderer.rect(x, y, fillWidth, BAR_HEIGHT);
    }

    public void dispose() {
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (ownsFont && font != null) font.dispose();
    }
}
