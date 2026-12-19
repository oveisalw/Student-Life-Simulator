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

    public static final int MAX_MISSED_CLASSES = 15;
    public static final int MAX_FAINTS = 4;
    public int missedClasses = 0;
    public int faintCount = 0;
    public boolean isLab2Passed = false;
    public boolean isExpelled = false;

    public String lastNotification = "";
    public float notificationTimer = 0f;
    public boolean justFainted = false;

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

        walls.add(new Rectangle(960, 320, 190, 90));
        walls.add(new Rectangle(150, 320, 155, 130));
        walls.add(new Rectangle(540, 560, 205, 80));
        walls.add(new Rectangle(870, 560, 200, 80));
        walls.add(new Rectangle(275, 560, 130, 80));
        walls.add(new Rectangle(545, 190, 175, 28));

        npcs.add(new NPC(325, 310, "Студент Вася"));
    }

    public GameModel(Player loadedPlayer, GameTime loadedTime) {
        this();
        this.player = loadedPlayer;
        this.gameTime = loadedTime;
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

        Rectangle rectX = new Rectangle(newX, oldY, Player.WIDTH, Player.HEIGHT);
        for (Rectangle wall : walls) {
            if (rectX.overlaps(wall)) {
                newX = oldX;
                break;
            }
        }

        Rectangle rectY = new Rectangle(newX, newY, Player.WIDTH, Player.HEIGHT);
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
        }
    }
}
