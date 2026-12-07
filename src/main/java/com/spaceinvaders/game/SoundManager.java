
package com.spaceinvaders.game;

import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.audio.Music;

public class SoundManager {

    private Music backgroundMusic;
    private Music startingMusic;

    public SoundManager() {
        startingMusic = FXGL.getAssetLoader()
                .loadMusic("game_loop.wav");

        backgroundMusic = FXGL.getAssetLoader()
                .loadMusic("starting_screen_sound.wav");

        startingMusic.getAudio().setVolume(0.75);
        backgroundMusic.getAudio().setVolume(0.25);
        FXGL.getSettings().globalSoundVolumeProperty().set(0.25);
    }

    public void playBackgroundMusic() {

        FXGL.getAudioPlayer().pauseMusic(startingMusic);

        FXGL.getAudioPlayer().loopMusic(backgroundMusic);
    }

    public void playStartingScreenSound() {

        FXGL.getAudioPlayer().pauseMusic(backgroundMusic);

        FXGL.getAudioPlayer().loopMusic(startingMusic);
    }

    public void stopMusic() {
        FXGL.getAudioPlayer().pauseMusic(backgroundMusic);
        FXGL.getAudioPlayer().pauseMusic(startingMusic);
    }

    public void playEnemyCollision() {
        FXGL.play("enemy_hit.wav");
    }

    public void playGameOver() {
        FXGL.play("game_over.wav");
    }

    public void playStartButton() {
        FXGL.play("game_start.wav");
    }

    public void playPlayerCollision() {
        FXGL.play("enemy_hit_by_player.wav");
    }
}

