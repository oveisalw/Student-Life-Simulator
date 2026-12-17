package com.imit.studentlife;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class Player {
    public static final float WIDTH = 60f;
    public static final float HEIGHT = 100f;
    private float x, y;
    private float speed = 150f;
    private Resource resource = new Resource();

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
        x = Math.max(0, Math.min(1280 - WIDTH, x)); // для персонажа 60 * 100
        y = Math.max(0, Math.min(720 - HEIGHT, y));  // для персонажа 60 * 100
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }
}

