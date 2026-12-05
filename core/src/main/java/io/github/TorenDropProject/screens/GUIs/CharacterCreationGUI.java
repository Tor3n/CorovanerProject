package io.github.TorenDropProject.screens.GUIs;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TiledDrawable;
import com.badlogic.gdx.utils.Align;
import io.github.TorenDropProject.menus.CreationAssets;
import io.github.TorenDropProject.menus.MenuController;
import io.github.TorenDropProject.menus.MenuTheme;
import io.github.TorenDropProject.screens.GUIs.menus.CharacterPortrait;
import io.github.TorenDropProject.screens.GUIs.menus.CreationMountingRim;
import io.github.TorenDropProject.screens.GUIs.menus.MenuPage;
import io.github.TorenDropProject.screens.GUIs.menus.MenuGlyph;

/** Live controls assembled from reusable blank hardware at the concept's proportions. */
public final class CharacterCreationGUI extends MenuPage {
    private static final float SCALE_X = 1920f / 1672f, SCALE_Y = 1080f / 941f;
    private final CharacterPortrait portrait;
    private final CreationAssets kit;
    private final Drawable inputBackground;
    private Label previewName;
    private Group activeLayer, backgroundLayer, hardwareLayer, detailLayer, perimeterLayer;
    private String characterName = "Protagonist";

    public CharacterCreationGUI(MenuController menus, MenuTheme theme, CharacterPortrait portrait) {
        super(menus, theme, "", "");
        this.portrait = portrait;
        kit = theme.creation;
        NinePatchDrawable input = new NinePatchDrawable((NinePatchDrawable)kit.inputWell);
        input.setPadding(0, 12, 0, 12);
        inputBackground = input;
    }

    @Override protected void buildLayout() {
        root.pad(0).center();
        content = new Table();
        content.setName("creation-composition");
        root.add(content).size(1920, 1080);
        build(content);
        root.getStage().setScrollFocus(null);
    }

    @Override protected void build(Table table) {
        backgroundLayer = layer("creation-background");
        hardwareLayer = layer("creation-hardware");
        detailLayer = layer("creation-details");
        perimeterLayer = layer("creation-perimeter");
        activeLayer = backgroundLayer;
        texturedPanel(0, 0, 1672, 941, 1f);
        // Recesses sit behind one shared framework, not individual stacked surrounds.
        texturedPanel(41, 101, 924, 742, .78f);
        texturedPanel(975, 101, 655, 742, .78f);
        CreationMountingRim rim = new CreationMountingRim(kit.innerRim);
        rim.setBounds(0, 0, 1920, 1080);
        content.addActorAfter(backgroundLayer, rim);
        activeLayer = hardwareLayer;

        header();
        categories();
        preview();
        perks();
        pointsAndArtwork();
        description();
        footer();

        activeLayer = perimeterLayer;
        Image outerRim = new Image(kit.outerRim);
        outerRim.setName("creation-outer-rim");
        decor(outerRim, 0, 0, 1672, 941);
        for (int corner = 0; corner < 4; corner++) {
            Image rivet = new Image(kit.cornerRivet);
            rivet.setName("creation-outer-rivet-" + corner);
            decor(rivet, corner % 2 == 0 ? 8 : 1624, corner < 2 ? 8 : 892, 40, 40);
        }
        for (float y : new float[] {124, 329, 756}) hinge(kit.leftHinge, 7, y, 32);
        for (float y : new float[] {140, 363}) hinge(kit.rightHinge, 1621, y, 27);
        for (float y : new float[] {528, 751}) hinge(kit.rightHinge, 1630, y, 34);
        notice = label("", "accent");
    }

    private void hinge(TextureRegion artwork, float x, float y, float width) {
        Image image = new Image(artwork);
        image.setName("creation-hinge-" + (int)x + "-" + (int)y);
        decor(image, x, y, width, width * artwork.getRegionHeight() / artwork.getRegionWidth());
    }

    private Group layer(String name) {
        Group layer = new Group();
        layer.setName(name);
        layer.setSize(1920, 1080);
        layer.setTouchable(Touchable.childrenOnly);
        content.addActor(layer);
        return layer;
    }

    private void texturedPanel(float x, float y, float width, float height, float brightness) {
        Image fill = new Image(new TiledDrawable(kit.steel));
        fill.setColor(brightness, brightness, brightness, 1);
        decor(fill, x, y, width, height);
    }

    private void header() {
        enamelHeader("title", kit.enamelHeader, 61, 27, 457, 65);
        Label title = text("Create character", theme.creationTitle, MenuTheme.ESPRESSO, 80, 33, 418, 50, Align.center);
        title.setFontScale(.86f);
        text("Name", theme.creationHeading, MenuTheme.AMBER, 548, 39, 78, 40, Align.left);
        TextField.TextFieldStyle style = new TextField.TextFieldStyle(theme.skin.get(TextField.TextFieldStyle.class));
        style.font = theme.creationHeading;
        style.background = inputBackground;
        style.focusedBackground = style.background;
        TextField name = new TextField(characterName, style);
        name.setName("Character name");
        name.setMaxLength(24);
        name.setProgrammaticChangeEvents(true);
        name.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                characterName = name.getText();
                if (previewName != null) previewName.setText(characterName.isEmpty() ? "Protagonist" : characterName);
            }
        });
        at(name, 633, 32, 373, 53);
        text("Sex", theme.creationHeading, MenuTheme.AMBER, 1038, 39, 60, 40, Align.left);
        decor(new Image(kit.selector), 1094, 32, 280, 54);
        decor(new Image(kit.selection), 1236, 36, 131, 46);
        button("Female", "Female", theme.fill(Color.CLEAR), false, 1098, 36, 134, 46, null);
        button("Male", "Male", theme.fill(Color.CLEAR), true, 1234, 36, 134, 46, null);
    }

    private void categories() {
        String[] categories = {"Stats", "Perks", "Skills", "Ancestry"};
        // Inside edges of the mounting frame, in concept coordinates.
        float left = 37, top = 102, width = 928, height = 113;
        float gap = 4;
        float buttonWidth = (width - gap * (categories.length + 1)) / categories.length;
        float buttonHeight = (height - gap * 3) / 2;
        for (int i = 0; i < categories.length; i++) {
            float x = left + gap + i * (buttonWidth + gap);
            button(categories[i], categories[i], i == 1 ? kit.enamelTab : kit.darkTab, i == 1,
                x, top + gap, buttonWidth, buttonHeight, null);
            button("Reserved category " + (i + 1), "", kit.darkTab, false,
                x, top + buttonHeight + gap * 2, buttonWidth, buttonHeight, null);
        }
    }

    private void preview() {
        enamelHeader("portrait", kit.smallHeader, 39, 226, 318, 50);
        previewName = text(characterName.isEmpty() ? "Protagonist" : characterName, theme.creationHeading, MenuTheme.ESPRESSO,
            66, 232, 267, 38, Align.center);
        previewName.setEllipsis(true);
        MenuGlyph shadow = new MenuGlyph(theme.pixel, MenuGlyph.Kind.SHADOW);
        shadow.setColor(0, 0, 0, .38f);
        detail(shadow, 110, 745, 178, 24);
        detail(portrait, 57, 300, 286, 489);
        button("Rotate left", "", theme.fill(Color.CLEAR), false, 57, 790, 40, 39, null);
        glyph(MenuGlyph.Kind.ROTATE_LEFT, MenuTheme.AMBER, 61, 793, 32, 29);
        text("Drag to rotate", theme.creationBody, MenuTheme.AMBER, 100, 791, 198, 36, Align.center);
        button("Rotate right", "", theme.fill(Color.CLEAR), false, 300, 790, 40, 39, null);
        glyph(MenuGlyph.Kind.ROTATE_RIGHT, MenuTheme.AMBER, 304, 793, 32, 29);
    }

    private void perks() {
        enamelHeader("perks", kit.enamelHeader, 371, 226, 592, 59);
        text("Perks", theme.creationHeading, MenuTheme.ESPRESSO, 403, 238, 100, 36, Align.left);
        text("Choose 00", theme.creationBody, MenuTheme.ESPRESSO, 501, 240, 166, 32, Align.left);
        String[] names = {"Pathfinder", "Steady hands", "Hardy", "Silver tongue", "Scavenger", "Field medic"};
        String[] descriptions = {"Read routes and trail signs.", "Work calmly under pressure.", "Endure the long road.",
            "Find the right words.", "Spot what others leave behind.", "Keep companions on their feet."};
        MenuGlyph.Kind[] icons = {MenuGlyph.Kind.COMPASS, MenuGlyph.Kind.GEAR, MenuGlyph.Kind.SHIELD,
            MenuGlyph.Kind.SPEECH, MenuGlyph.Kind.BACKPACK, MenuGlyph.Kind.MEDICAL};
        activeLayer = detailLayer;
        for (int i = 0; i < names.length; i++) {
            float y = 298 + i * 84;
            boolean highlighted = i == 0;
            button("Perk " + names[i], "", highlighted ? kit.enamelRow : kit.darkRow, highlighted,
                381, y, 543, 81, null);
            Color ink = highlighted ? MenuTheme.ESPRESSO : MenuTheme.AMBER;
            Actor icon = new MenuGlyph(theme.pixel, icons[i]);
            icon.setColor(ink);
            decor(icon, 406, y + 17, 48, 48);
            text(names[i], theme.creationHeading, ink, 490, y + 9, 355, 31, Align.left);
            text(descriptions[i], theme.creationBody, ink, 490, y + 44, 355, 27, Align.left);
            button("Checkbox " + names[i], "", new TextureRegionDrawable(kit.unchecked), false,
                866, y + 22, 34, 34, null);
        }
        text("00 of 00 perks selected", theme.creationBody, MenuTheme.AMBER, 389, 802, 470, 25, Align.left);
        activeLayer = hardwareLayer;
        scrollControls("Perks", 930, 300, 539);
    }

    private void pointsAndArtwork() {
        points("Skill points", 137);
        points("Perk points", 211);
        Image vent = new Image(kit.vent);
        vent.setName("creation-vent");
        decor(vent, 979, 305, 279, 150);
        // Supporting travel illustration; not a gameplay-map reference.
        // Crop vertically to fill the opening without distorting the painting.
        int height = Math.round(kit.painting.getRegionWidth() * 338f / 350f);
        TextureRegion artwork = new TextureRegion(kit.painting, 0,
            (kit.painting.getRegionHeight() - height) / 2, kit.painting.getRegionWidth(), height);
        Image painting = new Image(artwork);
        painting.setName("creation-painting");
        detail(painting, 1273, 110, 350, 338);
    }

    private void points(String title, float y) {
        surface(inputBackground, 993, y, 139, 66);
        text(title, theme.creationBody, MenuTheme.AMBER, 1007, y + 17, 127, 35, Align.left);
        decor(new Image(kit.counter), 1137, y - 1, 102, 68);
        text("0", theme.creationCounter, MenuTheme.AMBER, 1149, y + 7, 34, 50, Align.center);
        text("0", theme.creationCounter, MenuTheme.AMBER, 1192, y + 7, 34, 50, Align.center);
    }

    private void description() {
        Actor emblem = new MenuGlyph(theme.pixel, MenuGlyph.Kind.COMPASS);
        emblem.setColor(MenuTheme.AMBER);
        detail(emblem, 1018, 517, 66, 66);
        text("Pathfinder", theme.creationTitle, MenuTheme.AMBER, 1110, 523, 448, 58, Align.left);
        Label description = text("You learned to read a road before trusting it. A broken verge, a missing milestone, "
            + "a line of stones turned against the wind: each can reveal what passed through and what is still waiting ahead.",
            theme.creationBody, MenuTheme.AMBER, 1005, 601, 566, 94, Align.topLeft);
        description.setWrap(true);
        Image line = new Image(theme.fill(MenuTheme.AMBER));
        line.setColor(1, 1, 1, 0.35f);
        detail(line, 1006, 699, 570, 1);
        text("Effects", theme.creationHeading, MenuTheme.AMBER, 1006, 708, 540, 33, Align.left);
        text("Travel speed on rough ground       +00%", theme.creationBody, MenuTheme.AMBER,
            1006, 744, 570, 28, Align.left);
        text("Nearby trail clues                           00", theme.creationBody, MenuTheme.AMBER,
            1006, 775, 570, 28, Align.left);
        scrollControls("Description", 1596, 497, 332);
    }

    private void footer() {
        button("Back", "Back", kit.footerButton, true, 57, 858, 239, 58, () -> menus.back());
        button("Reset", "Reset", kit.footerButton, true, 727, 858, 224, 58, null);
        button("Begin journey", "Begin journey", kit.footerButton, true, 1372, 858, 248, 58, null)
            .padLeft(45 * SCALE_X).padRight(18 * SCALE_X);
        decor(new Image(theme.components.region("lamp-off")), 1377, 864, 43, 43);
    }

    private void glyph(MenuGlyph.Kind kind, Color color, float x, float y, float width, float height) {
        MenuGlyph glyph = new MenuGlyph(theme.pixel, kind);
        glyph.setColor(color);
        decor(glyph, x, y, width, height);
    }

    private void scrollControls(String name, float x, float y, float height) {
        button(name + " scroll up", "", kit.scrollTrack, false, x, y, 25, 29, null);
        glyph(MenuGlyph.Kind.UP, MenuTheme.AMBER, x + 5, y + 8, 15, 13);
        surface(kit.scrollTrack, x + 2, y + 33, 21, height - 66);
        button(name + " scrollbar", "", kit.scrollThumb, true,
            x + 3, y + 38, 19, (height - 76) * .60f, null);
        button(name + " scroll down", "", kit.scrollTrack, false, x, y + height - 29, 25, 29, null);
        glyph(MenuGlyph.Kind.DOWN, MenuTheme.AMBER, x + 5, y + height - 21, 15, 13);
    }

    private void enamelHeader(String name, Drawable face, float x, float y, float width, float height) {
        surface(face, x, y, width, height);
        for (int corner = 0; corner < 4; corner++) {
            Image rivet = new Image(kit.rivet);
            rivet.setName("creation-header-rivet-" + name + "-" + corner);
            float rx = x + (corner % 2 == 0 ? 7 : width - 21);
            float ry = y + (corner < 2 ? 5 : height - 19);
            decor(rivet, rx, ry, 14, 14);
        }
    }

    private void surface(Drawable drawable, float x, float y, float width, float height) {
        decor(new Image(drawable), x, y, width, height);
    }

    private TextButton button(String name, String caption, Drawable face, boolean enamel,
                              float x, float y, float width, float height, Runnable navigation) {
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = theme.creationHeading;
        style.fontColor = enamel ? MenuTheme.ESPRESSO : MenuTheme.AMBER;
        style.up = face;
        style.over = tint(face, Color.valueOf("ffe8c4"));
        style.focused = style.over;
        style.down = tint(face, Color.valueOf("c0b5a3"));
        style.overFontColor = enamel ? MenuTheme.ESPRESSO : Color.valueOf("f4cc85");
        style.focusedFontColor = style.overFontColor;
        style.pressedOffsetY = -1;
        TextButton button = new TextButton(caption, style);
        button.setName(name);
        button.setProgrammaticChangeEvents(false);
        button.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                System.out.println("developing");
                if (navigation != null) navigation.run();
            }
        });
        at(button, x, y, width, height);
        return button;
    }

    private Drawable tint(Drawable face, Color color) {
        if (face instanceof NinePatchDrawable) return ((NinePatchDrawable)face).tint(color);
        if (face instanceof TextureRegionDrawable) return ((TextureRegionDrawable)face).tint(color);
        return face;
    }

    private Label text(String value, BitmapFont font, Color color, float x, float y,
                       float width, float height, int alignment) {
        Label label = new Label(value, new Label.LabelStyle(font, color));
        label.setAlignment(alignment);
        label.setName("creation-label-" + value);
        detail(label, x, y, width, height);
        return label;
    }

    private void detail(Actor actor, float x, float y, float width, float height) {
        Group previous = activeLayer;
        activeLayer = detailLayer;
        decor(actor, x, y, width, height);
        activeLayer = previous;
    }

    private void decor(Actor actor, float x, float y, float width, float height) {
        actor.setTouchable(Touchable.disabled);
        at(actor, x, y, width, height);
    }

    private void at(Actor actor, float x, float y, float width, float height) {
        actor.setBounds(x * SCALE_X, (941 - y - height) * SCALE_Y, width * SCALE_X, height * SCALE_Y);
        activeLayer.addActor(actor);
    }
}
