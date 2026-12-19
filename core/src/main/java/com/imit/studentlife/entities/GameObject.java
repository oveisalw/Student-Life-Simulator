package com.imit.studentlife;

public class GameObject {
    public static final String FOOD = "food";
    public static final String BED = "bed";
    public static final String LIBRARY = "library";
    public static final String DESK = "desk"; // Парта в корпусе
    public static final String CORPUS_1 = "corpus1";
    public static final String CORPUS_2 = "corpus2";
    public static final String SHOP = "shop"; // магазин
    private float x, y;
    private float size = 32f;
    private String type;

    public GameObject(float x, float y, String type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public boolean isPlayerNear(float px, float py) {
        return Math.abs(px - x) < 60f && Math.abs(py - y) < 60f;
    }

    public float distanceTo(float px, float py) {
        return Math.abs(px - x) + Math.abs(py - y);
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getSize() { return size; }
    public String getType() { return type; }
}
