package com.davel.whackamole;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

public class MainGame extends ApplicationAdapter {

    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;
    private Viewport viewport;

    private static final float WORLD_WIDTH = 640;
    private static final float WORLD_HEIGHT = 575;

    private Texture splash;
    private Texture background;

    private AudioManager audioManager;
    private MoleManager moleManager;
    private InputHandler inputHandler;
    private GameRenderer gameRenderer;

    private boolean gameStarted = false;
    private float gameTime = 60;
    private int score;

    // NEW: delay before game over sound
    private float gameOverDelay = -1f;

    @Override
    public void create() {

        batch = new SpriteBatch();
        font = new BitmapFont();

        camera = new OrthographicCamera();

        viewport = new FitViewport(
            WORLD_WIDTH,
            WORLD_HEIGHT,
            camera
        );

        viewport.apply();

        camera.position.set(
            WORLD_WIDTH / 2,
            WORLD_HEIGHT / 2,
            0
        );

        camera.update();

        splash = new Texture("splash.png");
        background = new Texture("background.png");

        audioManager = new AudioManager();
        moleManager = new MoleManager();
        inputHandler = new InputHandler(viewport, moleManager);
        gameRenderer = new GameRenderer(
            batch,
            font,
            moleManager
        );
    }

    @Override
    public void render() {

        float delta = Gdx.graphics.getDeltaTime();

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        // SPLASH SCREEN
        if (!gameStarted) {

            batch.draw(
                splash,
                0,
                0,
                WORLD_WIDTH,
                WORLD_HEIGHT
            );

            font.draw(
                batch,
                "PRESS SPACE TO START",
                210,
                70
            );

            batch.end();

            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {

                gameStarted = true;

                audioManager.startBackgroundMusic();
            }

            return;
        }

        // BACKGROUND
        batch.draw(
            background,
            0,
            0,
            WORLD_WIDTH,
            WORLD_HEIGHT
        );

        font.draw(
            batch,
            "SCORE: " + score,
            20,
            560
        );

        font.draw(
            batch,
            "TIME: " + (int) gameTime,
            500,
            560
        );

        if (!moleManager.isGameOver()) {

            gameTime -= delta;

            if (gameTime <= 0) {

                gameTime = 0;

                triggerGameOver();
            }

            moleManager.update(delta);

            // PLAY HIT SOUND
            if (moleManager.needsHitSound()) {

                audioManager.playHitSound();
            }

            // PROCESS HIT
            if (moleManager.wasHit()) {

                moleManager.resetHit();

                if (moleManager.wasBomb()) {

                    // allow whack sound to play first
                    gameOverDelay = 0.18f;

                } else {

                    score++;
                }
            }

            // HANDLE DELAYED GAME OVER
            if (gameOverDelay > 0) {

                gameOverDelay -= delta;

                if (gameOverDelay <= 0) {

                    triggerGameOver();

                    gameOverDelay = -1f;
                }
            }

            inputHandler.handleInput();
        }

        if (moleManager.isGameOver()) {

            gameRenderer.renderGameOver(score);

            batch.end();

            if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {

                restartGame();
            }

            return;
        }

        gameRenderer.drawMole();

        gameRenderer.drawHoleNumbers();

        batch.end();
    }

    private void triggerGameOver() {

        if (moleManager.isGameOver()) {
            return;
        }

        moleManager.setGameOver(true);

        audioManager.stopBackgroundMusic();

        audioManager.playGameOverMusic();
    }

    private void restartGame() {

        score = 0;

        gameTime = 60;

        gameOverDelay = -1f;

        moleManager.restart();

        audioManager.stopGameOverMusic();

        audioManager.startBackgroundMusic();
    }

    @Override
    public void resize(int width, int height) {

        viewport.update(
            width,
            height,
            true
        );
    }

    @Override
    public void dispose() {

        batch.dispose();

        font.dispose();

        splash.dispose();

        background.dispose();

        audioManager.dispose();

        moleManager.dispose();

        gameRenderer.dispose();
    }
}
