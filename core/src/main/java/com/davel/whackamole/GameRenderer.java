package com.davel.whackamole;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class GameRenderer {
    private SpriteBatch batch;
    private BitmapFont font;
    private MoleManager moleManager;
    private Texture moleTexture;

    public GameRenderer(SpriteBatch batch, BitmapFont font, MoleManager moleManager) {
        this.batch = batch;
        this.font = font;
        this.moleManager = moleManager;
        this.moleTexture = new Texture("mole.png");
    }

    public void drawMole() {
        moleManager.draw(batch);
    }

    public void drawHoleNumbers() {
        for (int i = 0; i < moleManager.getHoles().length; i++) {
            int[] hole = moleManager.getHoles()[i];
            font.draw(batch, "" + (i + 1), hole[0] + 35, hole[1] - 10);
        }
    }

    public void renderGameOver(int score) {
        for (int i = 0; i < moleManager.getHoles().length; i++) {
            int[] h = moleManager.getHoles()[i];
            batch.draw(moleTexture, h[0], h[1], h[2], h[3]);
        }

        font.draw(batch, "GAME OVER", 240, 320);
        font.draw(batch, "FINAL SCORE: " + score, 210, 280);
        font.draw(batch, "PRESS R TO RESTART", 180, 240);
    }

    public void dispose() {
        moleTexture.dispose();
    }
}
