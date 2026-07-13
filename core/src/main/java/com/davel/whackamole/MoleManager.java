package com.davel.whackamole;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class MoleManager {

    private Texture mole;
    private Texture bomb;
    private Texture hit;
    private Texture hammer;

    private int[][] holes;
    private int currentHole;
    private int lastHole = -1;

    private boolean bombMole;
    private boolean showHit;
    private boolean gameOver;

    private float moleTimer;
    private float moleDuration = 2.8f;
    private float hitTimer;

    private float moleOffsetY;
    private boolean movingUp;
    private boolean peeking;
    private float animationTime;

    private static final float MAX_HIDDEN = -80f;

    private boolean wasHitFlag = false;
    private boolean needsHitSound = false;

    public MoleManager() {

        mole = new Texture("mole.png");
        bomb = new Texture("bomb.png");
        hit = new Texture("hit.png");
        hammer = new Texture("hammer.png");

        mole.setFilter(Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear);

        bomb.setFilter(Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear);

        hit.setFilter(Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear);

        hammer.setFilter(Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear);

        holes = new int[][]{

            {114, 313, 83, 95},
            {285, 313, 83, 95},
            {460, 313, 83, 95},

            {87, 215, 95, 110},
            {277, 215, 95, 110},
            {465, 215, 95, 110},

            {75, 95, 100, 130},
            {272, 95, 100, 130},
            {468, 95, 100, 130}
        };

        spawnMole();
    }

    private void spawnMole() {

        do {
            currentHole =
                (int) (Math.random() * holes.length);
        }
        while (currentHole == lastHole);

        lastHole = currentHole;

        bombMole =
            (int) (Math.random() * 4) == 0;

        showHit = false;

        moleTimer = 0;
        hitTimer = 0;

        moleOffsetY = MAX_HIDDEN;

        movingUp = true;
        peeking = false;
        animationTime = 0;

        wasHitFlag = false;
        needsHitSound = false;
    }

    public void update(float delta) {

        if (gameOver) {
            return;
        }

        moleTimer += delta;

        updateAnimation(delta);

        if (moleTimer >= moleDuration
            && !showHit) {

            spawnMole();

            moleDuration -= 0.015f;

            if (moleDuration < 0.6f) {
                moleDuration = 0.6f;
            }
        }

        if (showHit) {

            hitTimer += delta;

            peeking = false;

            if (hitTimer >= 0.45f) {

                showHit = false;

                spawnMole();
            }
        }
    }

    private void updateAnimation(float delta) {

        animationTime += delta;

        float riseSpeed = 220f;
        float dropSpeed = 260f;

        if (movingUp) {

            moleOffsetY += riseSpeed * delta;

            if (moleOffsetY >= 0f) {

                moleOffsetY = 0f;

                movingUp = false;
                peeking = true;

                animationTime = 0;
            }
        }

        else if (peeking) {

            if (animationTime
                >= moleDuration * 0.45f) {

                peeking = false;
            }
        }

        else {

            moleOffsetY -= dropSpeed * delta;

            if (moleOffsetY <= MAX_HIDDEN) {

                moleOffsetY = MAX_HIDDEN;
            }
        }
    }

    public void hitHole(int index) {

        if (currentHole == index
            && peeking
            && !showHit
            && !gameOver) {

            needsHitSound = true;

            if (bombMole) {

                // IMPORTANT FIX:
                // DO NOT SET GAME OVER HERE

                wasHitFlag = true;

            } else {

                showHit = true;

                hitTimer = 0;
                moleTimer = 0;

                wasHitFlag = true;
            }
        }
    }

    public boolean needsHitSound() {

        if (needsHitSound) {

            needsHitSound = false;

            return true;
        }

        return false;
    }

    public void draw(SpriteBatch batch) {

        if (gameOver) {
            return;
        }

        int[] hole = holes[currentHole];

        float progress =
            (moleOffsetY - MAX_HIDDEN)
                / (0f - MAX_HIDDEN);

        progress =
            Math.max(0f,
                Math.min(1f, progress));

        float drawY =
            hole[1] + moleOffsetY;

        batch.setColor(
            1,
            1,
            1,
            progress
        );

        if (showHit) {

            batch.draw(
                hit,
                hole[0],
                drawY,
                hole[2],
                hole[3]
            );

            batch.draw(
                hammer,
                hole[0] + 5,
                drawY + 25,
                110,
                110
            );

        } else {

            batch.draw(
                bombMole ? bomb : mole,
                hole[0],
                drawY,
                hole[2],
                hole[3]
            );
        }

        batch.setColor(
            1,
            1,
            1,
            1
        );
    }

    public int[][] getHoles() {
        return holes;
    }

    public int getCurrentHole() {
        return currentHole;
    }

    public float getDrawY() {
        return holes[currentHole][1]
            + moleOffsetY;
    }

    public boolean isPeeking() {
        return peeking;
    }

    public boolean isShowHit() {
        return showHit;
    }

    public boolean wasHit() {
        return wasHitFlag;
    }

    public void resetHit() {
        wasHitFlag = false;
    }

    public boolean wasBomb() {
        return bombMole;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public void restart() {

        gameOver = false;

        moleDuration = 2.8f;

        spawnMole();
    }

    public void dispose() {

        mole.dispose();
        bomb.dispose();
        hit.dispose();
        hammer.dispose();
    }
}
