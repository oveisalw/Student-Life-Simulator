package com.imit.studentlife.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class NPC {
    private float x, y;
    private String name;
    private float speed = 55f;

    // 14 перекрёстков строго по центрам свободных дорожек из актуального GameModel.walls
    private final Vector2[] nodes = {
        new Vector2(374, 52),   // 0: Нижняя дорога (левый перекрёсток, x=360..405)
        new Vector2(630, 52),   // 1: Нижняя дорога (центр, перед магазином)
        new Vector2(888, 52),   // 2: Нижняя дорога (правый перекрёсток, x=877..930)
        new Vector2(374, 228),  // 3: Левая улица (между парком y=220 и общежитием y=240)
        new Vector2(374, 310),  // 4: Левый выход на центральную аллею (x=360..405, y=293..345)
        new Vector2(374, 435),  // 5: Левая улица у ёлок под Корпусом №1 (x=360..390)
        new Vector2(465, 435),  // 6: Поворот слева от фонтана (между x=455 и x=493)
        new Vector2(465, 482),  // 7: Верхняя площадь (между Корпусом №1 и ОГУ)
        new Vector2(630, 482),  // 8: Верхняя площадь (перед входом в ОГУ, ниже y=510)
        new Vector2(792, 482),  // 9: Верхняя площадь (между ОГУ и Корпусом №2)
        new Vector2(792, 435),  // 10: Поворот справа от фонтана (между лавочкой x=792 и ёлками x=835)
        new Vector2(888, 435),  // 11: Правый верхний перекрёсток (ниже ёлок y=457, выше кустов y=428)
        new Vector2(888, 310),  // 12: Правый выход на центральную аллею (x=873..920, y=293..345)
        new Vector2(888, 215),  // 13: Правая улица (ниже кустов столовой y=260, выше парка y=190)
        new Vector2(630, 310)   // 14: Центр горизонтальной аллеи (под фонтаном, y=293..345)
    };

    // Связи между соседними перекрёстками (только прямые отрезки по дорожкам без пересечения walls)
    private final int[][] neighbors = {
        {1, 3},         // из 0 -> в 1 или 3
        {0, 2},         // из 1 -> в 0 или 2
        {1, 13},        // из 2 -> в 1 или 13
        {0, 4},         // из 3 -> в 0 или 4
        {3, 5, 14},     // из 4 -> в 3, 5 или 14 (на центральную аллею)
        {4, 6},         // из 5 -> в 4 или 6
        {5, 7},         // из 6 -> в 5 или 7
        {6, 8},         // из 7 -> в 6 или 8
        {7, 9},         // из 8 -> в 7 или 9
        {8, 10},        // из 9 -> в 8 или 10
        {9, 11},        // из 10 -> в 9 или 11
        {10, 12},       // из 11 -> в 10 или 12
        {11, 13, 14},   // из 12 -> в 11, 13 или 14 (на центральную аллею)
        {2, 12},        // из 13 -> в 2 или 12
        {4, 12}         // из 14 -> в 4 или 12
    };

    private int currentNode = 4;
    private int targetNode = 14;
    private float pauseTimer = 0f;
    private float walkTimer = 4f;

    private int direction = 2; // 0 - вправо, 1 - влево, 2 - вниз, 3 - вверх
    private boolean isMoving = false;

    private Texture sheet;
    private Animation<TextureRegion> walkRight;
    private Animation<TextureRegion> walkLeft;
    private Animation<TextureRegion> walkDown;
    private Animation<TextureRegion> walkUp;
    private TextureRegion idleFrame;
    private float stateTime = 0f;

    public NPC(float x, float y, String name) {
        this.x = nodes[currentNode].x;
        this.y = nodes[currentNode].y;
        this.name = name;

        sheet = new Texture("npc01_spritesheet.png");
        int frameW = sheet.getWidth() / 8;
        int frameH = sheet.getHeight() / 6;
        TextureRegion[][] grid = TextureRegion.split(sheet, frameW, frameH);

        walkRight = new Animation<>(0.12f, grid[0]);
        walkLeft  = new Animation<>(0.12f, grid[1]);
        walkDown  = new Animation<>(0.12f, grid[2]);
        walkUp    = new Animation<>(0.12f, grid[3]);

        walkRight.setPlayMode(Animation.PlayMode.LOOP);
        walkLeft.setPlayMode(Animation.PlayMode.LOOP);
        walkDown.setPlayMode(Animation.PlayMode.LOOP);
        walkUp.setPlayMode(Animation.PlayMode.LOOP);

        idleFrame = grid[4][0];
    }

    public void update(float delta, boolean shouldPatrol) {
        update(delta, shouldPatrol, null);
    }

    public void update(float delta, boolean shouldPatrol, Array<Rectangle> walls) {
        if (!shouldPatrol) {
            isMoving = false;
            return;
        }

        if (pauseTimer > 0f) {
            pauseTimer -= delta;
            isMoving = false;
            return;
        }

        walkTimer -= delta;
        if (walkTimer <= 0f) {
            pauseTimer = MathUtils.random(1.5f, 3.5f);
            walkTimer = MathUtils.random(4.5f, 8.5f);
            isMoving = false;
            return;
        }

        Vector2 target = nodes[targetNode];
        float dx = target.x - x;
        float dy = target.y - y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist < 4f) {
            x = target.x;
            y = target.y;
            int previousNode = currentNode;
            currentNode = targetNode;

            if (MathUtils.randomBoolean(0.45f)) {
                pauseTimer = MathUtils.random(1.5f, 3.0f);
            }

            int[] options = neighbors[currentNode];
            int chosen = options[MathUtils.random(options.length - 1)];
            if (chosen == previousNode && options.length > 1) {
                for (int opt : options) {
                    if (opt != previousNode) {
                        chosen = opt;
                        break;
                    }
                }
            }
            targetNode = chosen;
            isMoving = false;
            return;
        }

        float nextX = x + (dx / dist) * speed * delta;
        float nextY = y + (dy / dist) * speed * delta;

        // Проверка коллизий с walls по хитбоксу ног Васи
        if (walls != null) {
            Rectangle foot = new Rectangle(nextX + 11f, nextY, 16f, 12f);
            for (int i = 0; i < walls.size; i++) {
                if (foot.overlaps(walls.get(i))) {
                    int temp = currentNode;
                    currentNode = targetNode;
                    targetNode = temp;
                    isMoving = false;
                    return;
                }
            }
        }

        x = nextX;
        y = nextY;
        isMoving = true;
        stateTime += delta;

        if (Math.abs(dx) > Math.abs(dy)) {
            direction = (dx > 0) ? 0 : 1;
        } else {
            direction = (dy < 0) ? 2 : 3;
        }
    }
    private int talkCount = 0;
    private int lastNormalIndex = -1;

    // 4 обычные реплики (выбираются случайно)
    private final String[] normalPhrases = {
        "Вася: Привет! Советую поспать, а то вылетишь от недосыпа.",
        "Вася: Говорят, в магазине можно подработать на R, если деньги на нуле.",
        "Вася: Не забывай про лабы в 1-м и 2-м корпусах — без них сессию не закроешь!",
        "Вася: Если совсем голодный — беги в столовку, там обед всего за 150 рублей."
    };

    // 3 раздражённые реплики (после 10 разговоров)
    private final String[] angryPhrases = {
        "[ANGRY]Вася: Ты уже достал меня со своими вопросами, отстань!",
        "[ANGRY]Вася: Серьёзно, тебе больше нечем заняться?! Иди к сессии готовься!",
        "[ANGRY]Вася: Ещё одно слово — и я сам тебя к декану отведу! Отвали!"
    };

    public String getNextPhrase() {
        talkCount++;
        // На 11-й, 12-й и 13-й раз Вася злится (3 злые реплики подряд)
        if (talkCount > 10 && talkCount <= 13) {
            int angryIndex = talkCount - 11;
            if (talkCount == 13) {
                talkCount = 0; // После 3-й злой реплики успокаивается
            }
            return angryPhrases[angryIndex];
        }

        // Случайная обычная реплика без повтора прошлой
        int index = MathUtils.random(normalPhrases.length - 1);
        if (index == lastNormalIndex) {
            index = (index + 1) % normalPhrases.length;
        }
        lastNormalIndex = index;
        return normalPhrases[index];
    }

    public void render(SpriteBatch batch) {
        TextureRegion frame;
        if (!isMoving) {
            frame = idleFrame;
        } else {
            switch (direction) {
                case 0:  frame = walkRight.getKeyFrame(stateTime, true); break;
                case 1:  frame = walkLeft.getKeyFrame(stateTime, true);  break;
                case 3:  frame = walkUp.getKeyFrame(stateTime, true);    break;
                default: frame = walkDown.getKeyFrame(stateTime, true);  break;
            }
        }
        batch.draw(frame, x, y, 28, 44);
    }

    public boolean isPlayerNear(float px, float py) {
        float dx = x - px;
        float dy = y - py;
        return Math.sqrt(dx * dx + dy * dy) < 60f;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public String getName() { return name; }

    public void dispose() {
        if (sheet != null) sheet.dispose();
    }
}
