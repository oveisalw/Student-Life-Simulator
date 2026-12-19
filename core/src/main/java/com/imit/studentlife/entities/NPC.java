package com.imit.studentlife.entities;

public class NPC {
    private float x, y;
    private String name;
    private float speed = 50f;
    private boolean isMovingRight = true;
    private float startX;
    private float range = 100f;

    public NPC(float startX, float startY, String name) {
        this.x = startX;
        this.y = startY;
        this.startX = startX;
        this.name = name;
    }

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
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public String getName() { return name; }

    public boolean isPlayerNear(float px, float py) {
        return Math.abs(px - x) < 50f && Math.abs(py - y) < 50f;
    }
}
