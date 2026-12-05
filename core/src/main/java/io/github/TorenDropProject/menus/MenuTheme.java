package io.github.TorenDropProject.menus;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;

/**
 * Owns skin textures. Fonts are queued and owned by the central AssetManager.
 */
public final class MenuTheme implements Disposable {
    public static final Color INK = Color.valueOf("101715");
    public static final Color PANEL = Color.valueOf("19211d");
    public static final Color AMBER = Color.valueOf("d5a451");
    public static final Color ESPRESSO = Color.valueOf("21160b");
    public static final Color GREEN = Color.valueOf("8eb49a");
    public static final Color LINE = Color.valueOf("455044");
    public final Skin skin = new Skin();
    public final TextureRegion pixel;
    public final CoffeeEnamelAssets components;
    public final TerminalMenuAssets terminal;
    public final CreationAssets creation;
    public final BitmapFont creationBody, creationHeading, creationTitle, creationCounter;
    private final BitmapFont body, mono;

    public MenuTheme(AssetManager assets) {
        body = assets.get(MenuAssets.font("body"), BitmapFont.class);
        mono = assets.get(MenuAssets.font("mono"), BitmapFont.class);
        components = new CoffeeEnamelAssets(assets);
        terminal = new TerminalMenuAssets(assets, components);
        creation = new CreationAssets(assets);
        creationBody = assets.get(MenuAssets.font("creation-body"), BitmapFont.class);
        creationHeading = assets.get(MenuAssets.font("creation-heading"), BitmapFont.class);
        creationTitle = assets.get(MenuAssets.font("creation-title"), BitmapFont.class);
        creationCounter = assets.get(MenuAssets.font("creation-counter"), BitmapFont.class);
        Pixmap image = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        image.setColor(Color.WHITE);
        image.fill();
        Texture texture = new Texture(image);
        image.dispose();
        skin.add("pixel-texture", texture);
        pixel = new TextureRegion(texture);
        skin.add("default", new Label.LabelStyle(body, AMBER));
        skin.add("muted", new Label.LabelStyle(body, AMBER));
        skin.add("mono", new Label.LabelStyle(mono, AMBER));
        skin.add("accent", new Label.LabelStyle(mono, AMBER));
        skin.add("heading", new Label.LabelStyle(assets.get(MenuAssets.font("heading"), BitmapFont.class), AMBER));
        skin.add("title", new Label.LabelStyle(assets.get(MenuAssets.font("title"), BitmapFont.class), AMBER));
        TextButton.TextButtonStyle button = new TextButton.TextButtonStyle(panel(PANEL, LINE),
            panel(Color.valueOf("302b21"), AMBER), panel(Color.valueOf("354334"), AMBER), body);
        button.over = panel(Color.valueOf("2b362b"), AMBER);
        button.focused = button.over;
        button.fontColor = AMBER;
        button.disabled = panel(INK, LINE);
        button.disabledFontColor = Color.valueOf("71766b");
        skin.add("default", button);
        TextButton.TextButtonStyle primary = new TextButton.TextButtonStyle(button);
        primary.up = panel(INK, AMBER);
        skin.add("primary", primary);
        TextField.TextFieldStyle field = new TextField.TextFieldStyle(body, AMBER,
            fill(AMBER), fill(LINE), panel(INK, LINE));
        field.focusedBackground = panel(INK, AMBER);
        field.messageFontColor = AMBER;
        skin.add("default", field);
        ScrollPane.ScrollPaneStyle scroll = new ScrollPane.ScrollPaneStyle();
        scroll.vScroll = fill(INK);
        scroll.vScrollKnob = panel(LINE, LINE);
        skin.add("default", scroll);
        List.ListStyle list = new List.ListStyle(body, AMBER, AMBER, fill(Color.valueOf("2b362b")));
        list.background = panel(INK, LINE);
        skin.add("default", list);
        SelectBox.SelectBoxStyle select = new SelectBox.SelectBoxStyle(body, AMBER, panel(INK, LINE), scroll, list);
        select.backgroundOver = panel(PANEL, AMBER);
        select.backgroundOpen = select.backgroundOver;
        skin.add("default", select);
        skin.add("default", new Window.WindowStyle(assets.get(MenuAssets.font("heading"), BitmapFont.class), AMBER, panel(PANEL, AMBER)));
        skin.get(Window.WindowStyle.class).stageBackground = fill(new Color(0, 0, 0, 0.8f));
    }

    public void apply(GameSettings settings) {
        body.getData().setScale(settings.largerText ? 1.15f : 1f);
        mono.getData().setScale(settings.largerText ? 1.1f : 1f);
        terminal.font.getData().setScale(settings.largerText ? 0.575f : 0.5f);
    }

    public Drawable fill(Color color) {
        return new TextureRegionDrawable(pixel).tint(color);
    }

    public Drawable panel(Color background, Color border) {
        Pixmap image = new Pixmap(12, 12, Pixmap.Format.RGBA8888);
        image.setColor(border);
        image.fill();
        image.setColor(background);
        image.fillRectangle(1, 1, 10, 10);
        Texture texture = new Texture(image);
        image.dispose();
        skin.add("panel-" + skin.getAll(Texture.class).size, texture);
        NinePatchDrawable drawable = new NinePatchDrawable(new NinePatch(texture, 3, 3, 3, 3));
        drawable.setPadding(10, 10, 14, 14);
        return drawable;
    }

    @Override
    public void dispose() {
        skin.dispose();
    }
}
