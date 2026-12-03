package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class GameHUD {
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;

    // Размеры и позиции полосок
    private final float BAR_WIDTH = 150f;
    private final float BAR_HEIGHT = 20f;
    private final float START_X = 20f;
    private final float START_Y = 660f;

    public GameHUD(BitmapFont font) {
        this.font = font;
        this.shapeRenderer = new ShapeRenderer();
    }

    public void render(GameModel model, com.badlogic.gdx.graphics.OrthographicCamera camera) {
        shapeRenderer.setProjectionMatrix(camera.combined);

        // Включаем прозрачность
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        Resource r = model.player.getResource();

        // 1. Сон (Синяя)
        drawBar(START_X, START_Y, r.getSleep(), 0f, 0.5f, 1f);
        // 2. Знания (Коричневая)
        drawBar(START_X, START_Y - 30, r.getKnowledge(), 0.6f, 0.3f, 0f);
        // 3. Сытость (Оранжевая)
        drawBar(START_X, START_Y - 60, r.getHunger(), 1f, 0.5f, 0f);
        // 4. Настроение (Желтое)
        drawBar(START_X, START_Y - 90, r.getMood(), 1f, 1f, 0f);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    public void renderText(SpriteBatch batch, GameModel model) {
        batch.begin();
        Resource r = model.player.getResource();

        // Выводим текст рядом с каждой полоской (целые числа)
        font.draw(batch, "Сон: " + (int)r.getSleep(), START_X + BAR_WIDTH + 10, START_Y + 16);
        font.draw(batch, "Знания: " + (int)r.getKnowledge(), START_X + BAR_WIDTH + 10, START_Y - 14);
        font.draw(batch, "Сытость: " + (int)r.getHunger(), START_X + BAR_WIDTH + 10, START_Y - 44);
        font.draw(batch, "Настроение: " + (int)r.getMood(), START_X + BAR_WIDTH + 10, START_Y - 74);

        // Время и день (справа)
        font.draw(batch, "День: " + model.gameTime.getDay(), 1050, 700);
        font.draw(batch, "Время: " + String.format("%02d:%02d", model.gameTime.getHour(), model.gameTime.getMinute()), 1050, 670);

        // Деньги
        font.draw(batch, "Деньги: " + (int)r.getMoney() + " руб.", 1050, 640);

        batch.end();
    }

    // Метод для рисования одной полоски (фон + заполнение)
    private void drawBar(float x, float y, float value, float red, float green, float blue) {
        // Фон (темно-серый)
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
        shapeRenderer.rect(x, y, BAR_WIDTH, BAR_HEIGHT);

        // Заполнение (цветное)
        float fillWidth = (value / 100f) * BAR_WIDTH;
        shapeRenderer.setColor(red, green, blue, 1f);
        shapeRenderer.rect(x, y, fillWidth, BAR_HEIGHT);
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
