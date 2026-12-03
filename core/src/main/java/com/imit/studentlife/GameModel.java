package com.imit.studentlife;

import com.badlogic.gdx.utils.Array;

public class GameModel {
    public Player player;
    public GameTime gameTime;
    public Array<GameObject> objects;
    public Array<NPC> npcs;
    public Schedule schedule;
    public boolean isLabPassed = false;
    public EventManager eventManager;

    public GameModel() {
        player = new Player(640, 360);
        gameTime = new GameTime();
        schedule = new Schedule();
        objects = new Array<>();
        npcs = new Array<>();
        eventManager = new EventManager();

        objects.add(new GameObject(200, 200, GameObject.FOOD));
        objects.add(new GameObject(800, 400, GameObject.BED));
        objects.add(new GameObject(500, 600, GameObject.LIBRARY));
        objects.add(new GameObject(400, 200, GameObject.DESK));

        npcs.add(new NPC(600, 300, "Преподаватель"));
        npcs.add(new NPC(300, 500, "Студент Вася"));
    }

    // Конструктор для загрузки сохранения
    public GameModel(Player loadedPlayer, GameTime loadedTime) {
        this(); // вызываем базовый конструктор для создания объектов
        this.player = loadedPlayer;
        this.gameTime = loadedTime;
    }

    public void update(float delta) {
        player.update(delta);
        gameTime.update(delta);
        eventManager.update(this);

        for (NPC npc : npcs) {
            npc.update(delta, npc.getName().equals("Студент Вася"));
        }
    }
}
