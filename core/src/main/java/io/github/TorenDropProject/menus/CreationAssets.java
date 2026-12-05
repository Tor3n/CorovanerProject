package io.github.TorenDropProject.menus;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.TextureLoader.TextureParameter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

/** Shared creation hardware; header rivets and vent preserve the selected reference detail. */
public final class CreationAssets {
    public static final String SHEET = MenuAssets.ROOT + "character-creation-components.png";
    public static final String RIM = MenuAssets.ROOT + "03-metal-rim.png";
    public static final String INNER_RIM = MenuAssets.ROOT + "character-creation-inner-rim.png";
    public static final String STEEL = MenuAssets.ROOT + "character-creation-steel.png";
    public static final String HINGE = MenuAssets.ROOT + "character-creation-hinge.png";
    public static final String PAINTING = MenuAssets.ROOT + "character-creation-painting.png";
    public static final String VENT = MenuAssets.ROOT + "character-creation-vent.png";
    public static final String RIVET = MenuAssets.ROOT + "character-creation-rivet.png";
    public static final String CORNER_RIVET = MenuAssets.ROOT + "character-creation-corner-rivet.png";
    private final Texture sheet;
    public final TextureRegion outerRim, steel, painting, innerRim, cornerRivet;
    public final Drawable inputWell, footerButton, scrollTrack;
    public final Drawable enamelHeader, smallHeader, darkTab, enamelTab, darkRow, enamelRow, scrollThumb;
    public final TextureRegion vent, counter, selector, selection, unchecked, checked, hinge, rivet;

    public static void queue(AssetManager assets) {
        TextureParameter parameter = new TextureParameter();
        parameter.genMipMaps = true;
        parameter.minFilter = Texture.TextureFilter.MipMapLinearLinear;
        parameter.magFilter = Texture.TextureFilter.Linear;
        assets.load(SHEET, Texture.class, parameter);
        assets.load(RIM, Texture.class, parameter);
        assets.load(INNER_RIM, Texture.class, parameter);
        assets.load(STEEL, Texture.class, parameter);
        assets.load(HINGE, Texture.class, parameter);
        assets.load(PAINTING, Texture.class, parameter);
        assets.load(VENT, Texture.class, parameter);
        assets.load(RIVET, Texture.class, parameter);
        assets.load(CORNER_RIVET, Texture.class, parameter);
    }

    public CreationAssets(AssetManager assets) {
        sheet = assets.get(SHEET, Texture.class);
        outerRim = new TextureRegion(assets.get(RIM, Texture.class));
        steel = new TextureRegion(assets.get(STEEL, Texture.class));
        painting = new TextureRegion(assets.get(PAINTING, Texture.class));
        innerRim = new TextureRegion(assets.get(INNER_RIM, Texture.class));
        enamelHeader = scaledPatch(435, 676, 690, 80, 18, .65f);
        smallHeader = scaledPatch(22, 676, 394, 80, 18, .65f);
        darkTab = row(26, 897, 389, 86);
        enamelTab = row(442, 898, 391, 86);
        darkRow = scaledPatch(26, 897, 389, 86, 16, .70f);
        enamelRow = scaledPatch(442, 898, 391, 86, 16, .70f);
        footerButton = scaledPatch(546, 791, 268, 75, 30, .72f);
        inputWell = scaledPatch(58, 797, 215, 57, 12, .65f);
        scrollTrack = scaledPatch(1045, 782, 96, 98, 22, .25f);
        scrollThumb = scaledPatch(1164, 781, 98, 99, 20, .30f);
        vent = new TextureRegion(assets.get(VENT, Texture.class));
        rivet = new TextureRegion(assets.get(RIVET, Texture.class));
        cornerRivet = new TextureRegion(assets.get(CORNER_RIVET, Texture.class));
        counter = region(837, 768, 190, 111);
        selector = region(27, 779, 497, 87);
        selection = region(546, 791, 268, 75);
        unchecked = region(1045, 782, 96, 98);
        checked = region(1164, 781, 98, 99);
        hinge = new TextureRegion(assets.get(HINGE, Texture.class));
    }

    private TextureRegion region(int x, int y, int width, int height) {
        return new TextureRegion(sheet, x, y, width, height);
    }

    /** Stretch only horizontally so row grain and enamel retain their vertical proportions. */
    private Drawable row(int x, int y, int width, int height) {
        NinePatchDrawable drawable = new NinePatchDrawable(new NinePatch(region(x, y, width, height), 38, 38, 0, 0));
        drawable.setMinSize(0, 0);
        drawable.setPadding(0, 0, 0, 0);
        return drawable;
    }

    private Drawable scaledPatch(int x, int y, int width, int height, int edge, float scale) {
        NinePatch patch = new NinePatch(region(x, y, width, height), edge, edge, edge, edge);
        patch.scale(scale, scale);
        NinePatchDrawable drawable = new NinePatchDrawable(patch);
        drawable.setMinWidth(0);
        drawable.setMinHeight(0);
        drawable.setPadding(0, 0, 0, 0);
        return drawable;
    }
}
