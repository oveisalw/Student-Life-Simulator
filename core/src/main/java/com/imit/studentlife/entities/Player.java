package com.imit.studentlife.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.imit.studentlife.managers.Resource;

public class Player {
    public static final float WIDTH = 64f;
    public static final float HEIGHT = 64f;
    private static final float OUTDOOR_SPEED = 160f;
    public static final float INDOOR_SPEED = 180f;
    private Resource resource = new Resource();

    private float x, y;
    private float speed = OUTDOOR_SPEED;

    public Player(float startX, float startY) {
        this.x = startX;
        this.y = startY;
    }

    public void update(float delta) {
        resource.update(delta);
        handleInput(delta);
        checkBounds();
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public Resource getResource() { return resource; }

    private void handleInput(float delta) {
        if (Gdx.input.isKeyPressed(Input.Keys.W)) y += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) y -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) x -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) x += speed * delta;
    }

    private void checkBounds() {
        x = Math.max(0, Math.min(1280 - WIDTH, x));
        y = Math.max(0, Math.min(720 - HEIGHT, y));
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }
}
