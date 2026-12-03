package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class GameRenderer {
    private StudentLifeGame game;
    private Texture backgroundTexture;
    private Texture playerTexture;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private GameHUD hud;

    public GameRenderer(StudentLifeGame game) {
        this.game = game;
        backgroundTexture = new Texture("game_bg.jpg");
        playerTexture = new Texture("char_stasy.png");
        shapeRenderer = new ShapeRenderer();

        // Загрузка шрифта
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 24;
        // Исправлена строка с русскими буквами
        parameter.characters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789:!?., ";
        font = generator.generateFont(parameter);
        hud = new GameHUD(font);
        generator.dispose();
    }

    public void render(GameModel model) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 1. Отрисовка фона и игрока
        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        game.batch.draw(playerTexture, model.player.getX(), model.player.getY(), Player.WIDTH, Player.HEIGHT);
        game.batch.end();

        // 2. Отрисовка объектов (квадратов)
        shapeRenderer.setProjectionMatrix(game.camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (GameObject obj : model.objects) {
            switch (obj.getType()) {
                case GameObject.FOOD:    shapeRenderer.setColor(1f, 0.5f, 1f, 1f); break;
                case GameObject.BED:     shapeRenderer.setColor(0.5f, 0f, 1f, 1f); break;
                case GameObject.LIBRARY: shapeRenderer.setColor(1f, 1f, 0f, 1f); break;
                case GameObject.DESK:    shapeRenderer.setColor(1f, 0f, 0f, 1f); break;
                default:                 shapeRenderer.setColor(0.5f, 0.5f, 0.5f, 1f);
            }
            shapeRenderer.rect(obj.getX(), obj.getY(), obj.getSize(), obj.getSize());
        }

        // Отрисовка NPC (зеленые квадраты)
        for (NPC npc : model.npcs) {
            shapeRenderer.setColor(0f, 1f, 0f, 1f);
            shapeRenderer.rect(npc.getX(), npc.getY(), 32, 32);
        }

        shapeRenderer.end();

        // 3. Ночь (затемнение поверх всего)
        int hour = model.gameTime.getHour();
        if (hour >= 20 || hour < 6) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0f, 0f, 0f, 0.6f);
            shapeRenderer.rect(0, 0, 1280, 720);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        // 4. Отрисовка текста (подписи, имена, расписание)
        // ВАЖНО: это должно быть ДО вызова HUD, чтобы HUD был поверх ночи
        game.batch.begin();

        // Подписи объектов
        for (GameObject obj : model.objects) {
            String label = "";
            switch (obj.getType()) {
                case GameObject.FOOD:    label = "Столовая"; break;
                case GameObject.BED:     label = "Кровать"; break;
                case GameObject.LIBRARY: label = "Библиотека"; break;
                case GameObject.DESK:    label = "Парта"; break;
            }
            font.draw(game.batch, label, obj.getX() - 10, obj.getY() + 45);
        }

        // Имена NPC
        for (NPC npc : model.npcs) {
            font.draw(game.batch, npc.getName(), npc.getX(), npc.getY() + 40);
        }

        // Расписание в левом нижнем углу
        font.draw(game.batch, model.schedule.getCurrentClassName(model.gameTime), 20, 50);

        game.batch.end();

        // 5. Отрисовка HUD (полоски и время) - поверх всего
        hud.render(model, game.camera);
        hud.renderText(game.batch, model);
    }

    public void dispose() {
        backgroundTexture.dispose();
        playerTexture.dispose();
        shapeRenderer.dispose();
        font.dispose();
        hud.dispose();
    }
}
