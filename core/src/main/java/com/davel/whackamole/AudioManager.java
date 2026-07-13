package com.davel.whackamole;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class AudioManager {
    private Music backgroundMusic;
    private Music gameOverMusic;
    private Sound hitSound;

    public AudioManager() {
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal("background.mp3"));
        gameOverMusic = Gdx.audio.newMusic(Gdx.files.internal("gameover.mp3"));
        hitSound = Gdx.audio.newSound(Gdx.files.internal("hit.mp3"));

        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.45f);

        gameOverMusic.setLooping(false);
        gameOverMusic.setVolume(0.7f);
    }

    public void startBackgroundMusic() {
        if (!backgroundMusic.isPlaying()) {
            backgroundMusic.play();
        }
    }

    public void stopBackgroundMusic() {
        backgroundMusic.stop();
    }

    public void playGameOverMusic() {
        gameOverMusic.stop();
        gameOverMusic.play();
    }

    public void stopGameOverMusic() {
        gameOverMusic.stop();
    }

    public void playHitSound() {
        hitSound.play(1.0f);
    }

    public void dispose() {
        backgroundMusic.dispose();
        gameOverMusic.dispose();
        hitSound.dispose();
    }
}
