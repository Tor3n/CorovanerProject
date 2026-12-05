package io.github.TorenDropProject.screens.GUIs.menus;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;

/** The corrected 1672 x 941 assembly, scaled as one continuous surface to the menu canvas. */
public final class CreationMountingRim extends Image {
    public CreationMountingRim(TextureRegion artwork) {
        super(artwork);
        setName("creation-mounting-rim");
        setTouchable(Touchable.disabled);
        setSize(1920, 1080);
    }
}
