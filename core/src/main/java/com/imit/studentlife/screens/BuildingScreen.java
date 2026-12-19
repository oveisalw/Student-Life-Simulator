package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class BuildingScreen extends BaseInteriorScreen {
    private final String buildingType;

    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private PlayerAnimator playerAnimator;

    private float playerX = 600f;
    private float playerY = 100f;
    private final float speed = 200f;

    private final float actionX = 600f;
    private final float actionY = 400f;

    public BuildingScreen(StudentLifeGame game, GameModel model, String buildingType) {
        super(game, model);
        this.buildingType = buildingType;
    }

    @Override
    public void show() {
        playerAnimator = new PlayerAnimator();
        shapeRenderer = new ShapeRenderer();
    }

    @Override
    protected void renderInterior(float delta) {
        Gdx.gl.glClearColor(0.12f, 0.12f, 0.16f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        playerAnimator.update(delta);

        if (Gdx.input.isKeyPressed(Input.Keys.W)) playerY += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) playerY -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) playerX -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) playerX += speed * delta;

        playerX = Math.max(0, Math.min(1280 - 96, playerX));
        playerY = Math.max(0, Math.min(720 - 96, playerY));

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (Math.abs(playerX - actionX) < 100f && Math.abs(playerY - actionY) < 100f) {
                handleBuildingAction();
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R) && buildingType.equals(GameObject.SHOP)) {
            handlePartTimeJob();
        }


        shapeRenderer.setProjectionMatrix(game.camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.2f, 0.6f, 0.3f, 1f);
        shapeRenderer.rect(actionX, actionY, 80, 50);
        shapeRenderer.end();

        game.batch.begin();
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, 96, 96);

        game.font.draw(game.batch, getTitle(), 500, 670);
        game.font.draw(game.batch, getActionHint(), actionX - 120, actionY + 80);
        game.font.draw(game.batch, "ESC - выйти на улицу", 20, 40);
        game.batch.end();
    }

    private void handleBuildingAction() {
        Resource r = model.player.getResource();

        switch (buildingType) {
            case GameObject.FOOD:
                if (r.eat(35, 150f)) {
                    model.pushNotification("Вы пообедали в столовой (-150 руб., Сытость +35)");
                } else {
                    model.pushNotification("Не хватает денег на обед! Нужно 150 руб.");
                }
                break;

            case GameObject.SHOP:
                if (r.getMoney() >= 120f) {
                    r.setMoney(r.getMoney() - 120f);
                    r.setSleep(r.getSleep() + 30f);
                    r.setMood(r.getMood() - 10f);
                    model.pushNotification("Куплен энергетик (-120 руб., Сон +30, Настроение -10)");
                } else {
                    model.pushNotification("Не хватает денег на энергетик! Нужно 120 руб.");
                }
                break;

            case GameObject.DESK:
                if (model.schedule.isClassTimeNow(model.gameTime)) {
                    model.schedule.markCurrentClassAttended(model.gameTime);
                    r.study(20f);
                    model.gameTime.addHours(1.5f);
                    model.pushNotification("Вы отсидели пару в Главном корпусе! Знания выросли.");
                } else {
                    r.study(10f);
                    model.gameTime.addHours(1f);
                    model.pushNotification("Вы позанимались в читальном зале ОГУ (+1 час).");
                }
                break;
        }
    }

    private void handlePartTimeJob() {
        Resource r = model.player.getResource();

        if (r.getHunger() <= 25f || r.getSleep() <= 20f) {
            model.pushNotification("Вы слишком устали или голодны для подработки!");
            return;
        }

        r.setHunger(r.getHunger() - 25f);
        r.setSleep(r.getSleep() - 20f);
        r.setMood(r.getMood() - 10f);
        r.setMoney(r.getMoney() + 600f);
        model.gameTime.addHours(3f);

        model.pushNotification("Смена в магазине (+600 руб., +3 часа, Сон -20, Сытость -25");
    }

    private String getTitle() {
        switch (buildingType) {
            case GameObject.FOOD: return "СТОЛОВАЯ ОГУ";
            case GameObject.SHOP: return "ПРОДУКТОВЫЙ МАГАЗИН";
            case GameObject.DESK: return "ГЛАВНЫЙ КОРПУС ОГУ";
            default: return "ПОМЕЩЕНИЕ";
        }
    }

    private String getActionHint() {
        switch (buildingType) {
            case GameObject.FOOD: return "[E] Купить комплексный обед (150 руб.)";
            case GameObject.SHOP: return "[E] Купить энергетик (120 руб.) | [R] Подработать 3 часа (+600 руб.)";
            case GameObject.DESK: return "[E] Посетить лекцию / библиотеку";
            default: return "[E] Взаимодействовать";
        }
    }

    @Override
    public void dispose() {
        if (playerAnimator != null) playerAnimator.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
    }
}
