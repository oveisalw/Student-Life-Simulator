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
            playerX = 1075f;
            playerY = 445f;
        } else if ("canteen".equals(buildingType) || "food".equals(buildingType)) {
            bgFile = "canteen_bg.jpeg";
            playerX = 1120f;
            playerY = 475f;
        } else {
            bgFile = "osu_main_bg.jpeg";
            playerX = 1120;
            playerY = 475;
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
            colliders.add(new Rectangle(385, 480, 355, 65));

            // 2. Касса с левой корзинкой + отдельная корзинка правее кассы
            colliders.add(new Rectangle(870, 420, 180, 80));
            colliders.add(new Rectangle(825, 415, 270, 52));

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
            colliders.add(new Rectangle(448, 40, 40, 72));

            // 9. Правый средний стеллаж
            colliders.add(new Rectangle(795, 165, 190, 92));

            // 10. Правый нижний стеллаж + корзинка справа от него
            colliders.add(new Rectangle(795, 40, 190, 92));
            colliders.add(new Rectangle(986, 40, 40, 48));

            // 11. Ящики с фруктами и овощами слева снизу
            colliders.add(new Rectangle(160, 165, 130, 60));
            colliders.add(new Rectangle(160, 40, 130, 60));

            // 12. Тележки, нижние урны и верхняя урна у правого края
            colliders.add(new Rectangle(1135, 160, 145, 115));
            colliders.add(new Rectangle(1210, 132, 98, 60));
            colliders.add(new Rectangle(1235, 278, 45, 55));

        } else if ("canteen".equals(buildingType) || "food".equals(buildingType)) {
            // 1. Верхняя стена (окна, входная дверь)
            colliders.add(new Rectangle(0, 505, 1280, 215));

            // 2. Линия раздачи еды и касса
            colliders.add(new Rectangle(58, 415, 840, 95));

            // 3. Левый угол: кулер, тумба с микроволновкой и нижняя стойка с соусами
            colliders.add(new Rectangle(0, 77, 45, 165));
            colliders.add(new Rectangle(0, 15, 290, 62));

            // 4. Верхний ряд столов (слева направо)
            colliders.add(new Rectangle(126, 275, 153, 85)); // 1-й столбец (верх)
            colliders.add(new Rectangle(382, 275, 153, 85)); // 2-й столбец (верх)
            colliders.add(new Rectangle(612, 275, 180, 85)); // 3-й столбец (верх, широкий)
            colliders.add(new Rectangle(870, 275, 150, 85)); // 4-й столбец (верх, со стульями)

            // 5. Средний ряд столов (слева направо)
            colliders.add(new Rectangle(126, 149, 148, 85)); // 1-й столбец (середина)
            colliders.add(new Rectangle(382, 149, 148, 85)); // 2-й столбец (середина)
            colliders.add(new Rectangle(612, 149, 180, 85)); // 3-й столбец (середина, широкий)
            colliders.add(new Rectangle(900, 149, 85, 85)); // 4-й столбец (середина, со стульями)

            // 6. Нижний ряд столов (слева направо)
            colliders.add(new Rectangle(126, 22, 148, 75));  // 1-й столбец (низ)
            colliders.add(new Rectangle(382, 22, 148, 88));  // 2-й столбец (низ)
            colliders.add(new Rectangle(612, 22, 180, 88));  // 3-й столбец (низ, широкий)
            colliders.add(new Rectangle(870, 22, 145, 88));  // 4-й столбец (низ, со стульями)

            // 7. Стеллаж "Приём посуды / подносы" и две урны справа
            colliders.add(new Rectangle(1092, 248, 102, 114));
            colliders.add(new Rectangle(1202, 248, 78, 54));

            // 8. Ведро со шваброй в правом нижнем углу
            colliders.add(new Rectangle(1215, 35, 65, 85));

        } else {
        // Библиотека / Главный корпус (osu_main_bg.jpeg)
        // 1. Верхняя стена (окна, дверь) — оставлена как есть
        colliders.add(new Rectangle(0, 515, 1280, 205));

        // 2. Верхний ряд шкафов у стены (3 отдельных блока по контурам)
        colliders.add(new Rectangle(32, 482, 362, 55));   // Левые шкафы + "Газеты/журналы"
        colliders.add(new Rectangle(410, 482, 190, 55));  // "Выдача книг"
        colliders.add(new Rectangle(632, 482, 178, 55));  // "Новинки" + картотека

        // 3. Стойка библиотекаря и тележка с книгами справа сверху
        colliders.add(new Rectangle(815, 410, 215, 110)); // Стойка библиотекаря
        colliders.add(new Rectangle(1015, 412, 90, 75));  // Тележка с книгами

        // 4. Книжные стеллажи в левой части зала
        colliders.add(new Rectangle(95, 330, 195, 115));  // "Художественная"
        colliders.add(new Rectangle(355, 330, 190, 115)); // "Научная"
        colliders.add(new Rectangle(95, 197, 195, 115));  // "История"
        colliders.add(new Rectangle(355, 197, 190, 115)); // "Словари"

        // 5. Книжные стеллажи у правого края экрана
        colliders.add(new Rectangle(1085, 225, 195, 140)); // Верхний правый стеллаж

        // 6. Левый нижний угол: шкафчик, кресло, столик и цветок
        colliders.add(new Rectangle(48, 12, 210, 125));   // Кресло, столик и растение

        // 7. Читальные столы со стульями (6 столов по отдельности)
        colliders.add(new Rectangle(635, 200, 135, 92));  // Верхний левый читальный стол
        colliders.add(new Rectangle(862, 200, 135, 92));  // Верхний правый читальный стол
        colliders.add(new Rectangle(378, 35, 160, 92));   // Нижний левый читальный стол
        colliders.add(new Rectangle(635, 35, 135, 92));   // Нижний центральный читальный стол
        colliders.add(new Rectangle(862, 35, 135, 92));   // Нижний правый читальный стол
        colliders.add(new Rectangle(1085, 35, 135, 92));  // Крайний нижний правый стол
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
