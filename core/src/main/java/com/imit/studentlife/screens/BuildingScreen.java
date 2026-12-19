package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.PlayerAnimator;
import com.imit.studentlife.managers.GameModel;
import com.imit.studentlife.managers.Resource;

public class BuildingScreen extends BaseInteriorScreen {
    private final String buildingType;
    private Texture bgTexture;
    private PlayerAnimator playerAnimator;
    private ShapeRenderer debugRenderer;
    private boolean showDebugColliders = false;

    private float playerX = 1070f;
    private float playerY = 300f;
    private float playerSize = 128f;
    private float speed = 200f;

    public BuildingScreen(StudentLifeGame game, GameModel model, String buildingType) {
        super(game, model);
        this.buildingType = buildingType;
    }

    @Override
    public void show() {
        playerAnimator = new PlayerAnimator();
        debugRenderer = new ShapeRenderer();

        String bgFile;
        if ("shop".equals(buildingType)) {
            bgFile = "shop_bg.jpeg";
            playerX = 1070f;
            playerY = 300f;
        } else if ("canteen".equals(buildingType) || "food".equals(buildingType)) {
            bgFile = "canteen_bg.jpeg";
            playerX = 600f;
            playerY = 120f;
        } else {
            bgFile = "osu_main_bg.jpeg";
            playerX = 600f;
            playerY = 120f;
        }
        bgTexture = new Texture(bgFile);

        setupColliders();
    }

    private void setupColliders() {
        colliders.clear();

        if ("shop".equals(buildingType)) {
            // 1. Верхняя стена
            colliders.add(new Rectangle(0, 515, 1280, 205));

            // 1.1 Холодильники, витрина с мороженым и полка с хлебом у верхней стены
            colliders.add(new Rectangle(385, 475, 355, 65));

            // 2. Касса с левой корзинкой + отдельная корзинка правее кассы
            colliders.add(new Rectangle(870, 420, 180, 80));
            colliders.add(new Rectangle(825, 420, 260, 47));

            // 3. Левый верхний стеллаж
            colliders.add(new Rectangle(115, 445, 190, 92));

            // 4. Левый вертикальный стеллаж у края экрана
            colliders.add(new Rectangle(0, 15, 55, 225));

            // 5. Средний левый стеллаж
            colliders.add(new Rectangle(100, 290, 245, 96));

            // 6. Центральный верхний стеллаж
            colliders.add(new Rectangle(450, 300, 245, 92));

            // 7. Центральный средний стеллаж
            colliders.add(new Rectangle(492, 165, 188, 92));

            // 8. Центральный нижний стеллаж + узкая полочка слева от него
            colliders.add(new Rectangle(492, 40, 188, 92));
            colliders.add(new Rectangle(448, 40, 40, 67));

            // 9. Правый средний стеллаж
            colliders.add(new Rectangle(795, 165, 190, 92));

            // 10. Правый нижний стеллаж + корзинка справа от него
            colliders.add(new Rectangle(795, 40, 190, 92));
            colliders.add(new Rectangle(986, 40, 37, 44));

            // 11. Ящики с фруктами и овощами слева снизу
            colliders.add(new Rectangle(160, 165, 130, 60));
            colliders.add(new Rectangle(160, 40, 130, 60));

            // 12. Тележки, нижние урны и верхняя урна у правого края
            colliders.add(new Rectangle(1135, 160, 145, 115));
            colliders.add(new Rectangle(1205, 135, 98, 60));
            colliders.add(new Rectangle(1235, 278, 45, 40));
        } else {
            // Базовая коллизия верхней стены для столовой и главного корпуса
            colliders.add(new Rectangle(0, 518, 1280, 202));
        }
    }




    @Override
    protected void renderInterior(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) {
            showDebugColliders = !showDebugColliders;
        }

        playerAnimator.update(delta);

        float dx = 0f;
        float dy = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) dy += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) dy -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) dx -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) dx += speed * delta;

        float[] pos = {playerX, playerY};
        movePlayerWithCollisions(dx, dy, playerSize, playerSize, pos);
        playerX = Math.max(0, Math.min(1280 - playerSize, pos[0]));
        playerY = Math.max(0, Math.min(720 - playerSize, pos[1]));

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            handleBuildingAction();
        }

        if ("shop".equals(buildingType) && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            Resource r = model.player.getResource();
            r.setMoney(r.getMoney() + 600);
            r.setSleep(Math.max(0, r.getSleep() - 20));
            r.setHunger(Math.max(0, r.getHunger() - 15));
            model.gameTime.addHours(3f);
            model.pushNotification("Отработал смену в магазине! +600 руб. (+3ч)");
        }

        game.batch.setProjectionMatrix(game.camera.combined);
        game.batch.begin();

        game.batch.draw(bgTexture, 0, 0, 1280, 720);
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, playerSize, playerSize);
        game.font.draw(game.batch, getHintText(), 20, 40);

        game.batch.end();

        if (showDebugColliders) {
            debugRenderer.setProjectionMatrix(game.camera.combined);
            debugRenderer.begin(ShapeRenderer.ShapeType.Line);

            debugRenderer.setColor(Color.RED);
            for (Rectangle rect : colliders) {
                debugRenderer.rect(rect.x, rect.y, rect.width, rect.height);
            }

            debugRenderer.setColor(Color.GREEN);
            Rectangle footRect = getPlayerFootRect(playerX, playerY, playerSize, playerSize);
            debugRenderer.rect(footRect.x, footRect.y, footRect.width, footRect.height);

            debugRenderer.end();
        }
    }

    private String getHintText() {
        if ("shop".equals(buildingType)) {
            return "Магазин | E - купить энергетик (120 руб.) | R - подработка (+600 руб., 3ч) | ESC - выйти";
        } else if ("canteen".equals(buildingType) || "food".equals(buildingType)) {
            return "Столовая | E - пообедать (150 руб.) | ESC - выйти";
        } else {
            return "Главный корпус | E - учиться / сходить на лекцию | ESC - выйти";
        }
    }

    private void handleBuildingAction() {
        Resource r = model.player.getResource();
        if ("shop".equals(buildingType)) {
            if (r.getMoney() >= 120) {
                r.setMoney(r.getMoney() - 120);
                r.setSleep(Math.min(100, r.getSleep() + 25));
                r.setMood(Math.min(100, r.getMood() + 5));
                model.pushNotification("Выпил энергетик! Бодрость +25 (-120 руб.)");
            } else {
                model.pushNotification("Не хватает денег на энергетик (нужно 120 руб.)");
            }
        } else if ("canteen".equals(buildingType) || "food".equals(buildingType)) {
            if (r.getMoney() >= 150) {
                r.setMoney(r.getMoney() - 150);
                r.setHunger(Math.min(100, r.getHunger() + 45));
                r.setMood(Math.min(100, r.getMood() + 10));
                model.gameTime.addHours(0.5f);
                model.pushNotification("Вкусно пообедал! Сытость +45 (-150 руб.)");
            } else {
                model.pushNotification("Не хватает денег на обед (нужно 150 руб.)");
            }
        } else {
            if (model.schedule.isClassTimeNow(model.gameTime)) {
                model.schedule.markCurrentClassAttended(model.gameTime);
                r.study(20);
                model.gameTime.addHours(1.5f);
                model.pushNotification("Сходил на лекцию в главном корпусе! Знания: " + (int) r.getKnowledge());
            } else {
                r.study(12);
                model.gameTime.addHours(1f);
                model.pushNotification("Позанимался в читальном зале! Знания: " + (int) r.getKnowledge());
            }
        }
    }

    @Override
    public void dispose() {
        if (bgTexture != null) bgTexture.dispose();
        if (playerAnimator != null) playerAnimator.dispose();
        if (debugRenderer != null) debugRenderer.dispose();
    }
}
