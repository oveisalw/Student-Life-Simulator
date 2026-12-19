package com.imit.studentlife.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.NPC;
import com.imit.studentlife.entities.Player;
import com.imit.studentlife.entities.PlayerAnimator;
import com.imit.studentlife.managers.GameModel;

public class GameRenderer {
    private StudentLifeGame game;
    private Texture backgroundTexture;
    private PlayerAnimator playerAnimator;
    private ShapeRenderer shapeRenderer;

    public GameRenderer(StudentLifeGame game) {
        this.game = game;
        backgroundTexture = new Texture("game_bg.png");
        playerAnimator = new PlayerAnimator();
        shapeRenderer = new ShapeRenderer();
    }

    public void render(GameModel model) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        playerAnimator.update(Gdx.graphics.getDeltaTime());

        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, 1280, 720);
        game.batch.draw(playerAnimator.getCurrentFrame(), model.player.getX(), model.player.getY(), Player.WIDTH, Player.HEIGHT);
        game.batch.end();

        shapeRenderer.setProjectionMatrix(game.camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (NPC npc : model.npcs) {
            if (!npc.getName().equals("Студент Вася")) continue;
            shapeRenderer.setColor(0f, 1f, 0f, 1f);
            shapeRenderer.rect(npc.getX(), npc.getY(), 32, 32);
        }

        shapeRenderer.end();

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

        game.batch.begin();

        for (NPC npc : model.npcs) {
            if (!npc.getName().equals("Студент Вася")) continue;
            game.font.draw(game.batch, npc.getName(), npc.getX(), npc.getY() + 40);
        }

        game.font.draw(game.batch, model.schedule.getCurrentClassName(model.gameTime), 20, 50);

        game.batch.end();

        game.hud.renderAll(game.batch, model, game.camera);
    }

    public void dispose() {
        backgroundTexture.dispose();
        playerAnimator.dispose();
        shapeRenderer.dispose();
    }
}
