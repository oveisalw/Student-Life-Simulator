package com.imit.studentlife;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

public class Player {
    private float x, y;
    private float speed = 150f;

    public Player(float startX, float startY) {
        this.x = startX;
        this.y = startY;
    }

    public void update(float delta) {
        if (Gdx.input.isKeyPressed(Input.Keys.W)) y += speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) y -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.A)) x -= speed * delta;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) x += speed * delta;
    }
    public float getX() { return x; }
    public float getY() { return y; }

}

