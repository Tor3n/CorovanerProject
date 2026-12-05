package io.github.TorenDropProject.screens.GUIs.menus;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;

/** The original inner-rim PNG, fitted to live controls by mapping its panel boundaries. */
public final class CreationMountingRim extends Group {
    // Source landmarks are the actual rail centerlines in the 1671 x 941 concept.
    // Every source pixel is retained; these cuts only reposition/stretch the bitmap in the UI.
    private static final int[] SOURCE_X = {0, 50, 282, 371, 511, 734, 958, 1228, 1622, 1671};
    private static final float[] TARGET_X = {0, 36, 269.5f, 364, 503, 736.5f, 970, 1256, 1635, 1672};
    private static final int[] SOURCE_Y = {0, 36, 98, 162, 226, 280, 294, 456, 834, 900, 941};
    private static final float[] TARGET_Y = {0, 33, 96, 158, 222, 280, 288, 460, 848, 905, 941};

    public CreationMountingRim(TextureRegion artwork) {
        setName("creation-mounting-rim");
        setTouchable(Touchable.disabled);
        setSize(1920, 1080);
        float sx = 1920f / 1672, sy = 1080f / 941;
        for (int row = 0; row < SOURCE_Y.length - 1; row++) {
            for (int column = 0; column < SOURCE_X.length - 1; column++) {
                TextureRegion slice = new TextureRegion(artwork, SOURCE_X[column], SOURCE_Y[row],
                    SOURCE_X[column + 1] - SOURCE_X[column], SOURCE_Y[row + 1] - SOURCE_Y[row]);
                Image image = new Image(slice);
                image.setName("creation-rim-artwork-" + row + "-" + column);
                image.setTouchable(Touchable.disabled);
                image.setBounds(TARGET_X[column] * sx, (941 - TARGET_Y[row + 1]) * sy,
                    (TARGET_X[column + 1] - TARGET_X[column]) * sx,
                    (TARGET_Y[row + 1] - TARGET_Y[row]) * sy);
                addActor(image);
            }
        }
    }
}
