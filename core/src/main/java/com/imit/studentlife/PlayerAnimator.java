package com.imit.studentlife;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

public class PlayerAnimator {
    private Texture idleSheet;
    private Texture walkSheet;

    // 5 строк спрайтшита: 0 - вниз, 1 - диаг. вниз, 2 - вбок, 3 - диаг. вверх, 4 - вверх (спина)
    private Animation<TextureRegion>[] walkAnimations;
    private Animation<TextureRegion>[] idleAnimations;

    private int direction = 0;
    private boolean facingLeft = false;
    private float stateTime = 0f;
    private boolean isMoving = false;

    @SuppressWarnings("unchecked")
    public PlayerAnimator() {
        idleSheet = new Texture("player_idle.png");
        walkSheet = new Texture("player_walk.png");

        TextureRegion[][] idleSplit = TextureRegion.split(idleSheet, 48, 48);
        TextureRegion[][] walkSplit = TextureRegion.split(walkSheet, 48, 48);

        idleAnimations = new Animation[5];
        walkAnimations = new Animation[5];

        for (int dir = 0; dir < 5; dir++) {
            Array<TextureRegion> idleFrames = new Array<>();
            Array<TextureRegion> walkFrames = new Array<>();

            for (int col = 0; col < 4; col++) {
                idleFrames.add(idleSplit[dir][col]);
                walkFrames.add(walkSplit[dir][col]);
            }

            idleAnimations[dir] = new Animation<>(0.18f, idleFrames, Animation.PlayMode.LOOP);
            walkAnimations[dir] = new Animation<>(0.12f, walkFrames, Animation.PlayMode.LOOP);
        }
    }

    public void update(float delta) {
        stateTime += delta;
        isMoving = false;

        boolean up = Gdx.input.isKeyPressed(Input.Keys.W);
        boolean down = Gdx.input.isKeyPressed(Input.Keys.S);
        boolean left = Gdx.input.isKeyPressed(Input.Keys.A);
        boolean right = Gdx.input.isKeyPressed(Input.Keys.D);

        if (up || down || left || right) {
            isMoving = true;

            if (down && right) {
                direction = 1; facingLeft = false;
            } else if (down && left) {
                direction = 1; facingLeft = true;
            } else if (up && right) {
                direction = 3; facingLeft = false;
            } else if (up && left) {
                direction = 3; facingLeft = true;
            } else if (down) {
                direction = 0; facingLeft = false;
            } else if (up) {
                direction = 4; facingLeft = false; // Спина (5-я строка)
            } else if (right) {
                direction = 2; facingLeft = false; // Профиль вправо (3-я строка)
            } else if (left) {
                direction = 2; facingLeft = true;  // Профиль влево (отражение 3-й строки)
            }
        }
    }

    public TextureRegion getCurrentFrame() {
        TextureRegion frame = isMoving
            ? walkAnimations[direction].getKeyFrame(stateTime, true)
            : idleAnimations[direction].getKeyFrame(stateTime, true);

        if (facingLeft && !frame.isFlipX()) {
            frame.flip(true, false);
        } else if (!facingLeft && frame.isFlipX()) {
            frame.flip(true, false);
        }

        return frame;
    }

    public void dispose() {
        if (idleSheet != null) idleSheet.dispose();
        if (walkSheet != null) walkSheet.dispose();
    }
}
