package com.imit.studentlife.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.imit.studentlife.StudentLifeGame;
import com.imit.studentlife.entities.Player;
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

    // Флаг открытого меню в столовой
    private boolean isCanteenMenuOpen = false;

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
            playerX = 1120f;
            playerY = 475f;
        }
        bgTexture = new Texture(bgFile);

        setupColliders();
    }

    private void setupColliders() {
        colliders.clear();

        if ("shop".equals(buildingType)) {
            colliders.add(new Rectangle(0, 515, 1280, 205));
            colliders.add(new Rectangle(385, 480, 355, 65));
            colliders.add(new Rectangle(870, 420, 180, 80));
            colliders.add(new Rectangle(825, 415, 270, 52));
            colliders.add(new Rectangle(115, 445, 190, 92));
            colliders.add(new Rectangle(0, 15, 55, 225));
            colliders.add(new Rectangle(100, 290, 245, 96));
            colliders.add(new Rectangle(450, 300, 245, 92));
            colliders.add(new Rectangle(492, 165, 188, 92));
            colliders.add(new Rectangle(492, 40, 188, 92));
            colliders.add(new Rectangle(448, 40, 40, 72));
            colliders.add(new Rectangle(795, 165, 190, 92));
            colliders.add(new Rectangle(795, 40, 190, 92));
            colliders.add(new Rectangle(986, 40, 40, 48));
            colliders.add(new Rectangle(160, 165, 130, 60));
            colliders.add(new Rectangle(160, 40, 130, 60));
            colliders.add(new Rectangle(1135, 160, 145, 115));
            colliders.add(new Rectangle(1210, 132, 98, 60));
            colliders.add(new Rectangle(1235, 278, 45, 55));

        } else if ("canteen".equals(buildingType) || "food".equals(buildingType)) {
            colliders.add(new Rectangle(0, 505, 1280, 215));
            colliders.add(new Rectangle(58, 415, 840, 95));
            colliders.add(new Rectangle(0, 77, 45, 165));
            colliders.add(new Rectangle(0, 15, 290, 62));
            colliders.add(new Rectangle(126, 275, 153, 85));
            colliders.add(new Rectangle(382, 275, 153, 85));
            colliders.add(new Rectangle(612, 275, 180, 85));
            colliders.add(new Rectangle(870, 275, 150, 85));
            colliders.add(new Rectangle(126, 149, 148, 85));
            colliders.add(new Rectangle(382, 149, 148, 85));
            colliders.add(new Rectangle(612, 149, 180, 85));
            colliders.add(new Rectangle(900, 149, 85, 85));
            colliders.add(new Rectangle(126, 22, 148, 75));
            colliders.add(new Rectangle(382, 22, 148, 88));
            colliders.add(new Rectangle(612, 22, 180, 88));
            colliders.add(new Rectangle(870, 22, 145, 88));
            colliders.add(new Rectangle(1092, 248, 102, 114));
            colliders.add(new Rectangle(1202, 248, 78, 54));
            colliders.add(new Rectangle(1215, 35, 65, 85));

        } else {
            colliders.add(new Rectangle(0, 515, 1280, 205));
            colliders.add(new Rectangle(32, 482, 362, 55));
            colliders.add(new Rectangle(410, 482, 190, 55));
            colliders.add(new Rectangle(632, 482, 178, 55));
            colliders.add(new Rectangle(815, 410, 215, 110));
            colliders.add(new Rectangle(1015, 412, 90, 75));
            colliders.add(new Rectangle(95, 330, 195, 115));
            colliders.add(new Rectangle(355, 330, 190, 115));
            colliders.add(new Rectangle(95, 197, 195, 115));
            colliders.add(new Rectangle(355, 197, 190, 115));
            colliders.add(new Rectangle(1085, 225, 195, 140));
            colliders.add(new Rectangle(48, 12, 210, 125));
            colliders.add(new Rectangle(635, 200, 135, 92));
            colliders.add(new Rectangle(862, 200, 135, 92));
            colliders.add(new Rectangle(378, 35, 160, 92));
            colliders.add(new Rectangle(635, 35, 135, 92));
            colliders.add(new Rectangle(862, 35, 135, 92));
            colliders.add(new Rectangle(1085, 35, 135, 92));
        }
    }

    // Определяем, у какого прилавка в магазине стоит игрок
    private boolean isNearExitDoor() {
        return isPlayerInZone(playerX, playerY, playerSize, 1040f, 1240f, 440f, 530f);
    }


    private String getShopZone() {
        if (isPlayerInZone(playerX, playerY, playerSize, 355f, 525f, 435f, 505f)) {
            return "fridge";  // Два холодильника сверху (энергетик)
        }
        if (isPlayerInZone(playerX, playerY, playerSize, 635f, 765f, 435f, 505f)) {
            return "bread";   // Стеллаж с хлебом под надписью ПРОДУКТЫ (булочка)
        }
        if (isPlayerInZone(playerX, playerY, playerSize, 815f, 1065f, 365f, 445f)) {
            return "cashier"; // Стойка кассы под надписью КАССА (батончик)
        }
        if (isPlayerInZone(playerX, playerY, playerSize, 445f, 700f, 255f, 415f)) {
            return "shelf";   // Центральный стеллаж (сэндвич)
        }
        return "none";
    }


    // Проверяем, стоит ли игрок у кассы/раздачи в столовой
    private boolean isNearCanteenCounter() {
        float cx = playerX + playerSize / 2f;
        float cy = playerY + 16f;
        return cx >= 50f && cx <= 920f && cy >= 340f;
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
        if (Gdx.input.isKeyPressed(Input.Keys.W)) dy += Player.INDOOR_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) dy -= Player.INDOOR_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) dx -= Player.INDOOR_SPEED * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) dx += Player.INDOOR_SPEED * delta;

        float[] pos = {playerX, playerY};
        movePlayerWithCollisions(dx, dy, playerSize, playerSize, pos);
        playerX = Math.max(0, Math.min(1280 - playerSize, pos[0]));
        playerY = Math.max(0, Math.min(720 - playerSize, pos[1]));

        // Если отошли от кассы в столовой — закрываем меню автоматически
        if (isCanteenMenuOpen && !isNearCanteenCounter()) {
            isCanteenMenuOpen = false;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.E)) {
            if (isNearExitDoor()) {
                isCanteenMenuOpen = false;
                game.setScreen(new GameScreen(game, model));
                return;
            }
            handleBuildingAction();
        }

        // Выбор блюда цифрами 1..7, когда открыто меню столовой
        if (isCanteenMenuOpen) {
            handleCanteenMenuInput();
        }

        // Подработка в магазине на клавишу R
        if ("shop".equals(buildingType) && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            Resource r = model.player.getResource();
            int hour = model.gameTime.getHour();

            if (hour < 8 || hour >= 22) {
                model.pushNotification("Смена закончена! Магазин закрывается на ночь (работает до 22:00).");
            } else if (r.getHunger() <= 15f || r.getSleep() <= 20f) {
                model.pushNotification("Слишком устал или голоден для работы!");
            } else {
                r.setMoney(r.getMoney() + 600);
                r.setSleep(Math.max(0, r.getSleep() - 20));
                r.setHunger(Math.max(0, r.getHunger() - 15));
                r.setMood(Math.max(0, r.getMood() - 10));
                model.gameTime.addHours(3f);
                model.pushNotification("Отработал смену в магазине! +600 руб. (+3ч, Настроение -10)");
            }
        }

        game.batch.setProjectionMatrix(game.camera.combined);
        game.batch.begin();
        game.batch.draw(bgTexture, 0, 0, 1280, 720);
        game.batch.draw(playerAnimator.getCurrentFrame(), playerX, playerY, playerSize, playerSize);
        game.font.draw(game.batch, getHintText(), 20, 40);
        game.batch.end();

        // Отрисовка всплывающего окна меню в столовой
        if (isCanteenMenuOpen) {
            renderCanteenMenu();
        }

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
            String zone = getShopZone();
            switch (zone) {case "fridge":
                return "Холодильник | [E] Купить энергетик (120 руб.: Сон +10, Настроение +15) | [R] Подработка";
                case "bread":
                    return "Полка с хлебом | [E] Купить булочку (50 руб.: Сытость +10, Настроение +5) | [R] Подработка";
                case "cashier":
                    return "Касса | [E] Купить шоколадный батончик (80 руб.: Сытость +5, Настроение +15) | [R] Подработка";
                case "shelf":
                    return "Стеллаж | [E] Купить сэндвич (110 руб.: Сытость +20, Настроение +10) | [R] Подработка";
                default:
                    return "Магазин (подойдите к холодильнику, полке с хлебом, стеллажу или кассе) | [R] Подработка (+600 руб.)";
            }
        } else if ("canteen".equals(buildingType) || "food".equals(buildingType)) {
            if (isNearCanteenCounter()) {
                return isCanteenMenuOpen
                    ? "Столовая | Нажмите [1-7] для выбора блюда | [E] Закрыть меню"
                    : "Касса столовой | [E] Открыть меню обедов";
            }
            return "Столовая (подойдите к линии раздачи / кассе)";
        } else {
            return "Главный корпус | [E] Учиться / сходить на лекцию";
        }
    }
    private void handleBuildingAction() {
        Resource r = model.player.getResource();
        if ("shop".equals(buildingType)) {
            String zone = getShopZone();
            switch (zone) {
                case "fridge":
                    buyShopItem(r, "энергетик", 120f, 0f, 10f, 15f);
                    break;
                case "bread":
                    buyShopItem(r, "булочку", 50f, 10f, 0f, 5f);
                    break;
                case "cashier":
                    buyShopItem(r, "шоколадный батончик", 80f, 5f, 0f, 15f);
                    break;
                case "shelf":
                    buyShopItem(r, "сэндвич", 110f, 20f, 0f, 10f);
                    break;
                default:
                    model.pushNotification("Подойдите к холодильнику, полке с хлебом, стеллажу или кассе!");
                    break;
            }
        } else if ("canteen".equals(buildingType) || "food".equals(buildingType)) {
            if (isNearCanteenCounter()) {
                isCanteenMenuOpen = !isCanteenMenuOpen;
            } else {
                model.pushNotification("Подойдите ближе к раздаче и кассе!");
            }
        } else {
            if (model.schedule.isClassTimeNow(model.gameTime)) {
                model.schedule.markCurrentClassAttended(model.gameTime);
                r.study(2.5f); // Было 6f
                r.setMood(r.getMood() - 3f);
                model.gameTime.addHours(1.5f);
                model.pushNotification("Сходил на лекцию в главном корпусе! Знания: " + (int) r.getKnowledge());
            } else {
                r.study(0.8f); // Было 3f
                model.gameTime.addHours(1f);
                model.pushNotification("Позанимался в читальном зале! Знания: " + (int) r.getKnowledge());
            }
        }
    }
    private void buyShopItem(Resource r, String itemName, float cost, float hungerAdd, float sleepAdd, float moodAdd) {
        if (r.getMoney() < cost) {
            model.pushNotification("Не хватает денег на " + itemName + " (нужно " + (int) cost + " руб.)!");
            return;
        }
        r.setMoney(r.getMoney() - cost);
        if (hungerAdd > 0) r.setHunger(r.getHunger() + hungerAdd);
        if (sleepAdd > 0) r.setSleep(r.getSleep() + sleepAdd);
        if (moodAdd > 0) r.setMood(r.getMood() + moodAdd);
        model.pushNotification("Купил " + itemName + " (-" + (int) cost + " руб.)!");
    }
    private void handleCanteenMenuInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) {
            buyCanteenMeal("Комплексный обед \"Сытый студент\"", 250f, 70f, 30f, 0.5f);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) {
            buyCanteenMeal("Комплексный обед \"Быстрый перекус\"", 120f, 40f, 5f, 0.5f);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) {
            buyCanteenMeal("Комплексный обед \"Легкий обед\"", 100f, 30f, 10f, 0.5f);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) {
            buyCanteenMeal("Только первое (суп)", 50f, 10f, 5f, 0.25f);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) {
            buyCanteenMeal("Только второе", 70f, 15f, 10f, 0.25f);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) {
            buyCanteenMeal("Горячий шоколад", 50f, 1f, 10f, 0.1f);
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_7)) {
            buyCanteenMeal("Сладкая булочка", 40f, 5f, 10f, 0.1f);
        }
    }
    private void buyCanteenMeal(String mealName, float cost, float hungerAdd, float moodAdd, float hoursSpent) {
        Resource r = model.player.getResource();
        if (r.getMoney() < cost) {
            model.pushNotification("Не хватает денег! Нужно " + (int) cost + " руб.");
            return;
        }
        r.setMoney(r.getMoney() - cost);
        r.setHunger(r.getHunger() + hungerAdd);
        r.setMood(r.getMood() + moodAdd);
        model.gameTime.addHours(hoursSpent);

        isCanteenMenuOpen = false;
        model.pushNotification("Вы купили: " + mealName + " (-" + (int) cost + " руб., Сытость +" + (int) hungerAdd + ")");
    }
    private void renderCanteenMenu() {
// Полупрозрачная темная подложка снизу экрана
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        debugRenderer.setProjectionMatrix(game.camera.combined);
        debugRenderer.begin(ShapeRenderer.ShapeType.Filled);
        debugRenderer.setColor(0.08f, 0.08f, 0.12f, 0.88f);
        debugRenderer.rect(40, 75, 1200, 275);
        debugRenderer.end();
// Рамка вокруг окна меню
        debugRenderer.begin(ShapeRenderer.ShapeType.Line);
        debugRenderer.setColor(Color.GOLD);
        debugRenderer.rect(40, 75, 1200, 275);
        debugRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
// Текст меню (масштаб 0.85, чтобы длинные названия с составом аккуратно помещались в строку)
        game.batch.begin();
        game.font.getData().setScale(0.85f);
        game.font.setColor(Color.GOLD);
        game.font.draw(game.batch, "МЕНЮ СТОЛОВОЙ ОГУ (нажмите цифру 1-7 для покупки):", 60, 335);
        game.font.setColor(Color.WHITE);
        game.font.draw(game.batch, "(1) Комплексный обед \"Сытый студент\" (пюре, котлета по-киевски, компот, салат, хлеб) - 250 руб. (+70 сытость, +30 настр.)", 60, 300);
        game.font.draw(game.batch, "(2) Комплексный обед \"Быстрый перекус\" (2 бутерброда, сосиска в тесте, кофе 3в1) - 120 руб. (+40 сытость, +5 настр.)", 60, 268);
        game.font.draw(game.batch, "(3) Комплексный обед \"Легкий обед\" (куриный суп, винегрет, чай с лимоном, конфета) - 100 руб. (+30 сытость, +10 настр.)", 60, 236);
        game.font.draw(game.batch, "(4) Только первое (любой суп) - 50 руб. (+10 сытость, +5 настр.)", 60, 204);
        game.font.draw(game.batch, "(5) Только второе (гречка с котлетой / пюре с рыбой / макароны с сосиской) - 70 руб. (+15 сытость, +10 настр.)", 60, 172);
        game.font.draw(game.batch, "(6) Горячий шоколад - 50 руб. (+1 сытость, +10 настр.)", 60, 140);
        game.font.draw(game.batch, "(7) Сладкая булочка - 40 руб. (+5 сытость, +10 настр.)", 60, 108);
        game.font.getData().setScale(1f); // Обязательно возвращаем стандартный масштаб шрифта!
        game.batch.end();
    }
    @Override
    public void dispose() {
        if (bgTexture != null) bgTexture.dispose();
        if (playerAnimator != null) playerAnimator.dispose();
        if (debugRenderer != null) debugRenderer.dispose();
    }
}
