package com.imit.studentlife;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;

public class GameModel {
    public Player player;
    public GameTime gameTime;
    public Array<GameObject> objects;
    public Array<NPC> npcs;
    public Array<Rectangle> walls; // <-- Вот этот список мы добавляем сами
    public Schedule schedule;
    public boolean isLabPassed = false;
    public EventManager eventManager;

    public GameModel() {
        player = new Player(640, 50);
        gameTime = new GameTime();
        schedule = new Schedule();
        objects = new Array<>();
        npcs = new Array<>();
        walls = new Array<>(); // <-- Инициализируем список стен
        eventManager = new EventManager();

        // Кликабельные двери зданий
        objects.add(new GameObject(1030, 260, GameObject.FOOD));      // Столовая
        objects.add(new GameObject(230, 250, GameObject.BED));        // Общежитие
        objects.add(new GameObject(635, 485, GameObject.DESK));       // Главный корпус ОГУ
        objects.add(new GameObject(340, 515, GameObject.CORPUS_1));   // Вход в Корпус № 1
        objects.add(new GameObject(965, 515, GameObject.CORPUS_2));   // Вход в Корпус № 2



        //стены
        //столовка
        walls.add(new Rectangle(960, 320, 190, 90));
        //общага
        walls.add(new Rectangle(150, 320, 155, 130));
        //ОГУ
        walls.add(new Rectangle(540, 560, 205, 80));
        //копрус 2
        walls.add(new Rectangle(870, 560, 200, 80));
        //корпус 1
        walls.add(new Rectangle(275, 560, 130, 80));
        //магазин
        walls.add(new Rectangle(545, 190, 175, 28));


        //npcs.add(new NPC(340, 495, "Преподаватель"));
        npcs.add(new NPC(325, 310, "Студент Вася"));
    }

    // Конструктор для загрузки сохранения
    public GameModel(Player loadedPlayer, GameTime loadedTime) {
        this();
        this.player = loadedPlayer;
        this.gameTime = loadedTime;
    }

    public void update(float delta) {
        float oldX = player.getX();
        float oldY = player.getY();

        player.update(delta);

        float newX = player.getX();
        float newY = player.getY();

        // 1. Сначала проверяем движение ТОЛЬКО по оси X (влево-вправо)
        Rectangle rectX = new Rectangle(newX, oldY, Player.WIDTH, Player.HEIGHT);
        for (Rectangle wall : walls) {
            if (rectX.overlaps(wall)) {
                newX = oldX; // Уперлись по X — отменяем только сдвиг по X
                break;
            }
        }

        // 2. Затем проверяем движение ТОЛЬКО по оси Y (вверх-вниз) с уже проверенным X
        Rectangle rectY = new Rectangle(newX, newY, Player.WIDTH, Player.HEIGHT);
        for (Rectangle wall : walls) {
            if (rectY.overlaps(wall)) {
                newY = oldY; // Уперлись по Y — отменяем только сдвиг по Y
                break;
            }
        }

        // Применяем итоговую позицию (персонаж будет скользить вдоль стены)
        player.setPosition(newX, newY);

        gameTime.update(delta);
        eventManager.update(this);

        for (NPC npc : npcs) {
            npc.update(delta, npc.getName().equals("Студент Вася"));
        }
    }
}
