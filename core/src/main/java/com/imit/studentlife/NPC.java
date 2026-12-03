package com.imit.studentlife;

public class NPC {
    private float x, y;
    private String name;
    private float speed = 50f; // ходят медленнее игрока
    private boolean isMovingRight = true; // направление движения
    private float startX; // запоминаем, откуда начал ходить
    private float range = 100f; // насколько далеко может отойти

    public NPC(float startX, float startY, String name) {
        this.x = startX;
        this.y = startY;
        this.startX = startX;
        this.name = name;
    }

    // логика движения туда-сюда (для студентов)
    public void update(float delta, boolean isStudent) {
        if (isStudent) {
            if (isMovingRight) {
                x += speed * delta;
                if (x > startX + range) isMovingRight = false;
            } else {
                x -= speed * delta;
                if (x < startX) isMovingRight = true;
            }
        }
        // преподаватели просто стоят на месте (isStudent = false)
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public String getName() { return name; }

    // проверка, подошел ли игрок к NPC
    public boolean isPlayerNear(float px, float py) {
        return Math.abs(px - x) < 50f && Math.abs(py - y) < 50f;
    }
}
