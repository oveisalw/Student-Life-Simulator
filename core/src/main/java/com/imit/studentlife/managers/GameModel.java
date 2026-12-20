package com.imit.studentlife.managers;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.imit.studentlife.entities.GameObject;
import com.imit.studentlife.entities.NPC;
import com.imit.studentlife.entities.Player;

public class GameModel {
    public Player player;
    public GameTime gameTime;
    public Array<GameObject> objects;
    public Array<NPC> npcs;
    public Array<Rectangle> walls;
    public Schedule schedule;
    public boolean isLabPassed = false;
    public EventManager eventManager;
    public String expulsionReason = "";

    public static final int MAX_MISSED_CLASSES = 15;
    public static final int MAX_FAINTS = 4;
    public int missedClasses = 0;
    public int faintCount = 0;
    public boolean isLab2Passed = false;
    public boolean isExpelled = false;

    public String lastNotification = "";
    public float notificationTimer = 0f;
    public boolean justFainted = false;

    public boolean isExitConfirmOpen = false;


    public GameModel() {
        player = new Player(640, 50);
        gameTime = new GameTime();
        schedule = new Schedule();
        objects = new Array<>();
        npcs = new Array<>();
        walls = new Array<>();
        eventManager = new EventManager();

        objects.add(new GameObject(1030, 260, GameObject.FOOD));
        objects.add(new GameObject(230, 250, GameObject.BED));
        objects.add(new GameObject(635, 485, GameObject.DESK));
        objects.add(new GameObject(340, 515, GameObject.CORPUS_1));
        objects.add(new GameObject(965, 515, GameObject.CORPUS_2));
        objects.add(new GameObject(630, 160, GameObject.SHOP));

        // === КОЛЛИЗИИ ЗДАНИЙ (ПО РАЗМЕРУ КОРПУСОВ) ===
        walls.add(new Rectangle(512, 510, 256, 155));    // ОГУ (главный корпус)
        walls.add(new Rectangle(265, 515, 195, 135));    // Корпус №1
        walls.add(new Rectangle(820, 515, 215, 135));    // Корпус №2
        walls.add(new Rectangle(132, 275, 185, 185));    // Общежитие
        walls.add(new Rectangle(955, 260, 195, 145));    // Столовая (с верандой)
        walls.add(new Rectangle(532, 138, 216, 95));     // Магазин

        addYardColliders();

        npcs.add(new NPC(325, 310, "Студент Вася"));
    }

    private void addYardColliders() {
        // === 1. ВНЕШНИЕ ГРАНИЦЫ И ЛЕС ПО КРАЯМ ===
        walls.add(new Rectangle(0, 665, 1280, 55));      // Верхняя полоса леса
        walls.add(new Rectangle(0, 0, 1280, 30));        // Нижняя полоса леса
        walls.add(new Rectangle(0, 38, 40, 627));        // Левый крайний ряд ёлок
        walls.add(new Rectangle(1240, 38, 40, 627));     // Правый крайний ряд ёлок

        // === 2. ЛЕВЫЙ КВАРТАЛ (ВОКРУГ ОБЩЕЖИТИЯ) ===
        walls.add(new Rectangle(88, 458, 225, 68));      // Ёлки над общежитием
        walls.add(new Rectangle(88, 240, 42, 218));      // Левая полоса ёлок у общежития
        walls.add(new Rectangle(318, 240, 42, 185));     // Правая полоса ёлок у общежития
        walls.add(new Rectangle(88, 90, 272, 130));      // Левый нижний парк с остановкой

        // === 3. ВЕРХНИЙ ЦЕНТР (ОКОЛО КОРПУСОВ И ОГУ) ===
        walls.add(new Rectangle(462, 515, 48, 130));     // Ёлки между Корпусом №1 и ОГУ
        walls.add(new Rectangle(770, 515, 48, 130));     // Ёлки между ОГУ и Корпусом №2
        walls.add(new Rectangle(390, 457, 65, 55));      // Квадрат с ёлками ниже Корпуса №1
        walls.add(new Rectangle(835, 457, 92, 55));      // Прямоугольник с ёлками ниже Корпуса №2
        walls.add(new Rectangle(1035, 457, 82, 55));     // Прямоугольник с ёлками правее Корпуса №2

        // === 4. ПЛОЩАДЬ С ФОНТАНОМ ===
        walls.add(new Rectangle(610, 395, 74, 52));      // Центральный фонтан
        walls.add(new Rectangle(493, 415, 67, 52));      // Левая лавочка с кустами у фонтана
        walls.add(new Rectangle(725, 415, 67, 52));      // Правая лавочка с кустами у фонтана

        // === 5. ЦЕНТРАЛЬНЫЕ АЛЛЕИ И СКВЕР ВОКРУГ МАГАЗИНА ===
        walls.add(new Rectangle(405, 345, 195, 30));     // Верхняя левая полоса кустов
        walls.add(new Rectangle(678, 345, 195, 30));     // Верхняя правая полоса кустов
        walls.add(new Rectangle(830, 360, 43, 50));      // Выступ ёлок справа сверху (Г-образный угол)
        walls.add(new Rectangle(405, 360, 43, 50));

        walls.add(new Rectangle(405, 248, 195, 45));     // Нижняя левая полоса кустов (над магазином)
        walls.add(new Rectangle(678, 248, 195, 45));     // Нижняя правая полоса кустов (над магазином)

        walls.add(new Rectangle(405, 90, 85, 165));      // Левая полоса деревьев сбоку от магазина
        walls.add(new Rectangle(810, 90, 67, 165));      // Правая полоса деревьев сбоку от магазина
        walls.add(new Rectangle(405, 90, 150, 25));      // Нижняя левая полоса кустов под магазином
        walls.add(new Rectangle(730, 90, 148, 25));      // Нижняя правая полоса кустов под магазином

        // === 6. ПРАВЫЙ КВАРТАЛ (ВОКРУГ СТОЛОВОЙ) ===
        walls.add(new Rectangle(920, 402, 268, 26));     // Полоса кустов над столовой
        walls.add(new Rectangle(920, 260, 35, 142));     // Левая полоса деревьев сбоку от столовой
        walls.add(new Rectangle(1150, 185, 38, 217));    // Правая полоса деревьев сбоку от столовой
        walls.add(new Rectangle(930, 90, 258, 100));     // Правый нижний парк под столовой
    }

    public GameModel(Player loadedPlayer, GameTime loadedTime) {
        this();
        this.player = loadedPlayer;
        this.gameTime = loadedTime;
    }

    public Rectangle getPlayerHitbox(float x, float y) {
        float footW = 18f;
        float footH = 14f;
        float footX = x + (Player.WIDTH - footW) / 2f;
        return new Rectangle(footX, y, footW, footH);
    }

    public void pushNotification(String text) {
        this.lastNotification = text;
        this.notificationTimer = 5f;
        System.out.println("[СОБЫТИЕ]: " + text);
    }

    public void update(float delta) {
        this.justFainted = false;

        float oldX = player.getX();
        float oldY = player.getY();

        player.update(delta);

        float newX = player.getX();
        float newY = player.getY();

        Rectangle rectX = getPlayerHitbox(newX, oldY);
        for (Rectangle wall : walls) {
            if (rectX.overlaps(wall)) {
                newX = oldX;
                break;
            }
        }

        Rectangle rectY = getPlayerHitbox(newX, newY);
        for (Rectangle wall : walls) {
            if (rectY.overlaps(wall)) {
                newY = oldY;
                break;
            }
        }

        player.setPosition(newX, newY);

        for (NPC npc : npcs) {
            npc.update(delta, npc.getName().equals("Студент Вася"));
        }

        updateEnvironment(delta);
    }

    public void updateInside(float delta) {
        player.getResource().update(delta);
        updateEnvironment(delta);
    }

    private void updateEnvironment(float delta) {
        gameTime.update(delta);
        eventManager.update(this);
        schedule.update(this);

        if (notificationTimer > 0) {
            notificationTimer -= delta;
            if (notificationTimer <= 0) {
                lastNotification = "";
            }
        }

        checkPlayerCondition();
    }

    private void checkPlayerCondition() {
        Resource r = player.getResource();
        if (r.isStarving() || r.isExhausted()) {
            String reason = r.isStarving() ? "голода" : "недосыпа";
            faintCount++;

            if (faintCount >= MAX_FAINTS) {
                isExpelled = true;
                expulsionReason = "Причина: критическое истощение (4 обморока за семестр)";
                return;
            }

            r.recoverFromFaint();
            gameTime.addHours(8f);
            player.setPosition(230f, 250f);

            this.justFainted = true;
            pushNotification("Вы упали в обморок от " + reason + "! Прошло 8 часов, знания -10.");
        }

        if (missedClasses >= MAX_MISSED_CLASSES) {
            isExpelled = true;
            expulsionReason = "Причина: систематические прогулы (" + missedClasses + " пропусков)";
        }
    }
}
