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
    private PlayerAnimator playerAnimator;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private GameHUD hud;

    public GameRenderer(StudentLifeGame game) {
        this.game = game;
        backgroundTexture = new Texture("game_bg.png");
        playerAnimator = new PlayerAnimator();
        shapeRenderer = new ShapeRenderer();

        // Загрузка шрифта
        FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal("font.ttf"));
        FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
        parameter.size = 24;
        parameter.characters = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюя0123456789:!?., ";
        font = generator.generateFont(parameter);
        hud = new GameHUD(font);
        generator.dispose();
    }

    public void render(GameModel model) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // 1. Отрисовка фона и игрока
        playerAnimator.update(Gdx.graphics.getDeltaTime());

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        game.batch.draw(playerAnimator.getCurrentFrame(), model.player.getX(), model.player.getY(), Player.WIDTH, Player.HEIGHT);
        game.batch.end();


        // 2. Отрисовка квадрата только для Студента Васи
        shapeRenderer.setProjectionMatrix(game.camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (NPC npc : model.npcs) {
            if (!npc.getName().equals("Студент Вася")) continue;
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

        // 4. Отрисовка текста (имя только для Васи и расписание)
        game.batch.begin();

        for (NPC npc : model.npcs) {
            if (!npc.getName().equals("Студент Вася")) continue;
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
        playerAnimator.dispose();
        shapeRenderer.dispose();
        font.dispose();
        hud.dispose();
    }
}
