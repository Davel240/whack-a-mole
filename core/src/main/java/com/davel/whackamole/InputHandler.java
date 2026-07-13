package com.davel.whackamole;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;

public class InputHandler {
    private Viewport viewport;
    private MoleManager moleManager;

    public InputHandler(Viewport viewport, MoleManager moleManager) {
        this.viewport = viewport;
        this.moleManager = moleManager;
    }

    public void handleInput() {
        handleKeyboardInput();
        handleMouseInput();
    }

    private void handleKeyboardInput() {
        for (int i = 0; i < 9; i++) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                moleManager.hitHole(i);
            }
        }
    }

    private void handleMouseInput() {
        if (Gdx.input.justTouched()) {
            Vector3 touchPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            viewport.unproject(touchPos);

            float mouseX = touchPos.x;
            float mouseY = touchPos.y;

            int[] hole = moleManager.getHoles()[moleManager.getCurrentHole()];
            float drawY = moleManager.getDrawY();

            if (mouseX >= hole[0] && mouseX <= hole[0] + hole[2] &&
                mouseY >= drawY && mouseY <= drawY + hole[3]) {
                moleManager.hitHole(moleManager.getCurrentHole());
            }
        }
    }
}
