package io.github.TorenDropProject.screens.development;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.TorenDropProject.menus.MenuId;
import io.github.TorenDropProject.screens.MenuScreen;
import io.github.TorenDropProject.screens.ScreenManager;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Development overlay over the real screens; never owns or reconstructs game actors. */
public final class MenuPreviewBuilder implements com.badlogic.gdx.utils.Disposable {
    private final ScreenManager screens;
    private final Stage inspector = new Stage(new ScreenViewport());
    private final Skin skin = new Skin();
    private final Table panel = new Table();
    private final Table rows = new Table();
    private final Map<Actor, Boolean> original = new IdentityHashMap<>();
    private final List<Actor> actors = new ArrayList<>();
    private MenuScreen current;
    private boolean visible = true;
    private enum Dock { LEFT, RIGHT, TOP, BOTTOM }
    private Dock dock = Dock.LEFT;
    private final TextButton showInspector;
    private int revealed;
    private final Label status;

    public MenuPreviewBuilder(ScreenManager screens) {
        this.screens = screens;
        BitmapFont font = new BitmapFont();
        skin.add("font", font);
        Pixmap pixel = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixel.setColor(Color.WHITE); pixel.fill();
        skin.add("pixel", new Texture(pixel)); pixel.dispose();
        skin.add("default", new Label.LabelStyle(font, Color.WHITE));
        TextButton.TextButtonStyle button = new TextButton.TextButtonStyle();
        button.font = font;
        button.up = skin.newDrawable("pixel", new Color(.16f, .18f, .21f, 1));
        button.down = skin.newDrawable("pixel", Color.DARK_GRAY);
        button.checked = skin.newDrawable("pixel", new Color(.24f, .38f, .32f, 1));
        skin.add("default", button);
        skin.add("default", new ScrollPane.ScrollPaneStyle());
        panel.setBackground(skin.newDrawable("pixel", new Color(.06f, .07f, .09f, .97f)));
        panel.pad(10).defaults().space(4).fillX();
        panel.setName("preview-inspector");
        Table header = new Table();
        header.add(new Label("Menus preview builder", skin)).expandX().left();
        header.add(button("Hide", () -> setVisible(false))).width(60).height(26);
        panel.add(header).row();
        Table docking = new Table();
        docking.add(new Label("Dock:", skin)).padRight(6);
        for (Dock side : Dock.values()) {
            docking.add(button(side.name(), () -> {
                dock = side;
                layoutInspector();
            })).growX().height(26).pad(2);
        }
        panel.add(docking).row();
        panel.add(new Label("F9: inspector   F12: clean capture", skin)).row();
        Table routes = new Table();
        for (MenuId id : MenuId.values()) if (screens.getGameScreen(id.route) instanceof MenuScreen) {
            routes.add(button(id.name(), () -> screens.setScreen(screens.getGameScreen(id.route)))).growX().pad(2);
        }
        panel.add(routes).row();
        Table actions = new Table();
        actions.add(button("None", () -> reveal(0))).growX();
        actions.add(button("-", () -> reveal(revealed - 1))).width(35);
        actions.add(button("+", () -> reveal(revealed + 1))).width(35);
        actions.add(button("All", () -> reveal(actors.size()))).growX();
        actions.add(button("Reset", this::restore)).growX();
        panel.add(actions).row();
        status = new Label("", skin);
        panel.add(status).row();
        panel.add(new Label("Draw order; off parents hide children.", skin)).row();
        ScrollPane scroll = new ScrollPane(rows, skin);
        scroll.setFadeScrollBars(false);
        scroll.setScrollingDisabled(true, false);
        panel.add(scroll).grow();
        inspector.addActor(panel);
        showInspector = button("Show inspector", () -> setVisible(true));
        showInspector.setName("preview-show");
        showInspector.setVisible(false);
        inspector.addActor(showInspector);
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private TextButton button(String text, Runnable action) {
        TextButton button = new TextButton(text, skin);
        button.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) { action.run(); }
        });
        return button;
    }

    /** Called after the game draw so captures exclude the inspector. */
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) setVisible(!visible);
        MenuScreen screen = screens.getCurrentScreen() instanceof MenuScreen
            ? (MenuScreen)screens.getCurrentScreen() : null;
        if (screen != current) {
            restore(); original.clear(); actors.clear(); current = screen;
        }
        List<Actor> found = new ArrayList<>();
        if (current != null) collect(current.getStage().getRoot(), found);
        if (!found.equals(actors)) {
            actors.clear(); actors.addAll(found);
            for (Actor actor : actors) original.putIfAbsent(actor, actor.isVisible());
            revealed = actors.size();
            rebuild();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.F12)) capture();
        // Screens replace the input processor on navigation; rebind to the active stage.
        if (current != null) {
            Gdx.input.setInputProcessor(new InputMultiplexer(inspector, current.getStage()));
        }
        panel.setVisible(visible);
        inspector.getViewport().apply();
        inspector.act(Math.min(delta, .1f));
        inspector.draw();
    }

    private static void collect(Group group, List<Actor> result) {
        for (Actor actor : group.getChildren()) {
            result.add(actor);
            if (actor instanceof Group) collect((Group)actor, result);
        }
    }

    private void rebuild() {
        rows.clearChildren();
        for (Actor actor : actors) {
            int depth = 0;
            for (Group parent = actor.getParent(); parent != null && parent.getParent() != null; parent = parent.getParent()) depth++;
            String name = actor.getName();
            if (name == null && actor instanceof Label) name = ((Label)actor).getText().toString();
            if (name == null) name = actor.getClass().getSimpleName();
            TextButton toggle = button("", () -> { });
            toggle.setText((actor.isVisible() ? "[on] " : "[off] ") + name);
            toggle.setChecked(actor.isVisible());
            toggle.addListener(new ChangeListener() {
                @Override public void changed(ChangeEvent event, Actor source) {
                    actor.setVisible(toggle.isChecked());
                    String label = toggle.getText().toString();
                    toggle.setText((actor.isVisible() ? "[on] " : "[off] ") + label.substring(label.indexOf(']') + 2));
                    if (!actor.isVisible() && current != null) current.getStage().unfocusAll();
                }
            });
            toggle.getLabel().setEllipsis(true);
            toggle.getLabel().setAlignment(com.badlogic.gdx.utils.Align.left);
            rows.add(toggle).padLeft(Math.min(depth * 10, 80)).height(25).minWidth(0).growX().row();
        }
        status.setText(actors.size() + " elements | reveal " + revealed);
    }

    public void reveal(int count) {
        revealed = Math.max(0, Math.min(count, actors.size()));
        for (int i = 0; i < actors.size(); i++) actors.get(i).setVisible(i < revealed);
        if (current != null) current.getStage().unfocusAll();
        rebuild();
    }

    public void restore() {
        for (Map.Entry<Actor, Boolean> entry : original.entrySet()) entry.getKey().setVisible(entry.getValue());
        revealed = actors.size();
        rebuild();
    }

    public void capture() {
        String directory = System.getProperty("corovaner.menuPreview.output", "../lwjgl3/build/menu-preview");
        String name = (current == null ? "menu" : current.getClass().getSimpleName()) + "-" + System.currentTimeMillis();
        com.badlogic.gdx.files.FileHandle output = Gdx.files.absolute(new java.io.File(directory).getAbsolutePath());
        output.mkdirs();
        Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        try { PixmapIO.writePNG(output.child(name + ".png"), pixels, -1, true); }
        finally { pixels.dispose(); }
        StringBuilder manifest = new StringBuilder();
        for (Actor actor : actors) manifest.append(actor.isVisible()).append('\t').append(actor.getClass().getSimpleName())
            .append('\t').append(actor.getName()).append('\n');
        output.child(name + ".txt").writeString(manifest.toString(), false);
        Gdx.app.log("Menu preview", output.child(name + ".png").path());
    }

    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        inspector.getViewport().update(width, height, true);
        layoutInspector();
    }

    private void setVisible(boolean value) {
        visible = value;
        panel.setVisible(value);
        showInspector.setVisible(!value);
        inspector.unfocusAll();
    }

    private void layoutInspector() {
        float width = inspector.getWidth();
        float height = inspector.getHeight();
        boolean horizontal = dock == Dock.TOP || dock == Dock.BOTTOM;
        float panelWidth = horizontal ? width : Math.min(410, width);
        float panelHeight = horizontal ? Math.min(360, height) : height;
        float x = dock == Dock.RIGHT ? width - panelWidth : 0;
        float y = dock == Dock.TOP ? height - panelHeight : 0;
        panel.setBounds(x, y, panelWidth, panelHeight);
        float tabWidth = Math.min(140, width);
        float tabHeight = Math.min(30, height);
        float tabX = horizontal ? (width - tabWidth) / 2 : dock == Dock.RIGHT ? width - tabWidth : 0;
        float tabY = dock == Dock.BOTTOM ? 0 : height - tabHeight;
        showInspector.setBounds(tabX, tabY, tabWidth, tabHeight);
    }

    @Override public void dispose() { restore(); inspector.dispose(); skin.dispose(); }
}
