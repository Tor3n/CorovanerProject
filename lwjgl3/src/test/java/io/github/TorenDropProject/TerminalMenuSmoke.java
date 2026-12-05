package io.github.TorenDropProject;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.TimeUtils;
import io.github.TorenDropProject.menus.CoffeeEnamelAssets;
import io.github.TorenDropProject.assets.CharacterPreviewAssets;
import io.github.TorenDropProject.assets.FrontierCatalog;
import io.github.TorenDropProject.characters.CharacterDefinition;
import io.github.TorenDropProject.menus.MenuId;
import io.github.TorenDropProject.menus.MenuAssets;
import io.github.TorenDropProject.menus.MenuTheme;
import io.github.TorenDropProject.menus.TerminalMenuAssets;
import io.github.TorenDropProject.screens.GUIs.menus.TerminalButton;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.Configuration;

/** Actual startup, GL rendering and input at several sizes, with isolated preferences. */
public final class TerminalMenuSmoke extends Main {
    private final long started = TimeUtils.nanoTime();
    private int frames;
    private int step;

    private TerminalMenuSmoke() { super(1920, 1080); }

    public static void main(String[] args) throws Exception {
        if (Boolean.getBoolean("terminalSmoke.headless")) {
            // GLFW's null platform uses a real OSMesa context without a display server.
            GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_NULL);
            Configuration.OPENGL_EXPLICIT_INIT.set(true);
            GL.create(GLFW::glfwGetProcAddress);
        }
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Corovaner terminal smoke");
        config.setWindowedMode(1920, 1080);
        config.setInitialVisible(false);
        config.setWindowPosition(0, 0);
        config.disableAudio(true);
        config.useVsync(false);
        config.setForegroundFPS(60);
        config.setPreferencesConfig(java.nio.file.Files.createTempDirectory("corovaner-terminal-").toString(), Files.FileType.Absolute);
        new Lwjgl3Application(new TerminalMenuSmoke(), config);
    }

    @Override public void render() {
        require(TimeUtils.timeSinceNanos(started) < 180_000_000_000L, "Terminal smoke timed out at step " + step);
        super.render();
        if (!postLoadedComplete || ++frames % 30 != 0) return;
        switch (step++) {
            case 0:
                checkComponents();
                require(assetManager.isLoaded(CharacterPreviewAssets.WORLD_MAP), "Basic preview map was not preloaded");
                require(assetManager.isLoaded(CharacterDefinition.PROTAGONIST.modelPath), "Basic character was not preloaded");
                require(!assetManager.isLoaded(FrontierCatalog.PATH), "Removed campaign catalog was loaded");
                require(menus.catalog == null && menus.saves == null, "Menu opened campaign content or saves");
                for (MenuId id : new MenuId[] {MenuId.TRAVEL, MenuId.SAVES}) {
                    require(screenManager.getGameScreen(id.route) == null, "Unavailable journey screen was registered");
                }
                checkUnavailableJourneys();
                clearPointer();
                stage().setKeyboardFocus(null);
                require(litLamps() == 0, "Idle lamps must be unlit");
                checkLampRegions();
                capture("terminal-idle.png");
                pointer("Settings", false);
                stage().setKeyboardFocus(button("Credits"));
                require(litLamps() == 1 && button("Settings").isLampLit(), "Hover must take precedence over another focused button");
                checkLampRegions();
                capture("terminal-1920.png");
                pointer("Credits", true);
                break;
            case 1:
                require(!mainVisible(), "Credits did not open");
                stage().keyDown(Input.Keys.ESCAPE);
                break;
            case 2:
                require(mainVisible(), "Escape did not return to the terminal");
                clearPointer();
                stage().setKeyboardFocus(null);
                stage().keyDown(Input.Keys.TAB);
                require(stage().getKeyboardFocus() == button("Create character"), "Tab must skip disabled Continue");
                require(button("Create character").isLampLit() && litLamps() == 1, "Keyboard focus lamp missing");
                checkLampRegions();
                stage().keyDown(Input.Keys.ENTER);
                break;
            case 3:
                require(stage().getRoot().findActor("creation-composition") != null, "Keyboard Create character did not open");
                menus.back();
                checkUnavailableJourneys();
                pointer("Settings", true);
                break;
            case 4:
                require(!mainVisible(), "Settings did not open");
                menus.settings.largerText = true;
                menus.root(MenuId.MAIN);
                resizeWindow(1280, 720);
                break;
            case 5:
                checkUnavailableJourneys();
                pointer("Settings", false);
                capture("terminal-1280-large-text.png");
                pointer("Settings", true);
                break;
            case 6:
                require(!mainVisible(), "Settings click failed after scaling");
                menus.settings.largerText = false;
                menus.root(MenuId.MAIN);
                break;
            case 7:
                pointer("Quit to desktop", true);
                require(dialog() != null, "Quit must show confirmation");
                break;
            case 8:
                stage().keyDown(Input.Keys.ESCAPE);
                break;
            case 9:
                require(dialog() == null && mainVisible(), "Cancel must restore the menu");
                resizeWindow(2560, 1080);
                break;
            case 10:
                pointer("Settings", false);
                capture("terminal-2560.png");
                require(Math.abs(composition().getX() - 320) < 1, "Expected 320-unit side margins");
                stage().touchDown(100, 500, 0, Input.Buttons.LEFT);
                stage().touchUp(100, 500, 0, Input.Buttons.LEFT);
                require(mainVisible(), "Decorative margin activated a control");
                pointer("Settings", true);
                break;
            case 11:
                require(!mainVisible(), "Ultrawide click coordinates did not reach Settings");
                menus.back();
                resizeWindow(900, 600);
                break;
            case 12:
                checkLayout();
                pointer("Quit to desktop", true);
                require(dialog() != null, "Quit must show confirmation");
                capture("terminal-quit-dialog.png");
                break;
            case 13:
                stage().keyDown(Input.Keys.ESCAPE);
                break;
            case 14:
                require(dialog() == null && mainVisible(), "Quit cancellation failed");
                resizeWindow(2560, 1440);
                break;
            case 15:
                checkLayout();
                resizeWindow(3840, 2160);
                break;
            case 16:
                checkLayout();
                resizeWindow(1920, 1080);
                break;
            case 17:
                checkLayout();
                menus.settings.decorations = false;
                resizeWindow(2560, 1080);
                break;
            case 18:
                checkLayout();
                menus.root(MenuId.SETTINGS);
                menus.root(MenuId.MAIN);
                require(mainVisible(), "Reused terminal did not restore");
                require(assetManager.isLoaded(TerminalMenuAssets.PANEL), "A shared terminal asset was disposed during navigation");
                checkComponents();
                checkLampRegions();
                require(Gdx.gl.glGetError() == GL20.GL_NO_ERROR, "OpenGL error");
                Gdx.files.absolute(output() + "/result.txt").writeString("PASS: real Main startup; 33 shared component sprites; Manrope rendering; amber/espresso styles; idle/disabled lamp-off; hover/focus lamp-on; independent artwork; Create character navigation; disabled Continue/Load; retained basic preview assets; Settings/Credits/Quit; hover/focus precedence; keyboard activation; confirmations/cancel; resize and click mapping at 1920x1080, 1280x720, 2560x1080, 900x600, 2560x1440, 3840x2160; larger text; hidden decorations; shared asset lifetime.\n", false);
                System.out.println("TERMINAL_MENU_SMOKE_PASSED");
                Gdx.app.exit();
                break;
            default: break;
        }
    }

    private void checkUnavailableJourneys() {
        for (String name : new String[] {"Continue journey", "Load journey"}) {
            require(button(name).isDisabled(), name + " must be disabled without campaign data");
            pointer(name, true);
            require(mainVisible() && dialog() == null, "Disabled action navigated: " + name);
            stage().setKeyboardFocus(button(name));
            stage().keyDown(Input.Keys.ENTER);
            stage().keyDown(Input.Keys.SPACE);
            require(mainVisible() && dialog() == null && menus.journey == null, "Keyboard activated disabled action: " + name);
        }
    }

    private Stage stage() { return (Stage)Gdx.input.getInputProcessor(); }
    private Table composition() { return stage().getRoot().findActor("terminal-composition"); }
    private boolean mainVisible() { return composition() != null; }
    private TerminalButton button(String name) {
        TerminalButton button = stage().getRoot().findActor(name);
        require(button != null, "Missing terminal button " + name);
        return button;
    }
    private Dialog dialog() {
        for (Actor actor : stage().getActors()) if (actor instanceof Dialog) return (Dialog)actor;
        return null;
    }
    private int litLamps() {
        int count = 0;
        for (Actor actor : composition().getChildren()) if (actor instanceof TerminalButton
            && ((TerminalButton)actor).isLampLit()) count++;
        return count;
    }
    private void checkComponents() {
        require(assetManager.isLoaded(CoffeeEnamelAssets.ATLAS), "Shared component atlas missing");
        TextureAtlas atlas = assetManager.get(CoffeeEnamelAssets.ATLAS, TextureAtlas.class);
        JsonValue entries = new JsonReader().parse(Gdx.files.internal("ui/Menus/manifest.json")).get("assets");
        require(entries.size == 33 && atlas.getRegions().size == entries.size, "Expected all 33 kit sprites");
        for (JsonValue entry : entries) {
            TextureAtlas.AtlasRegion region = menuTheme.components.region(entry.name);
            int[] size = entry.get("size").asIntArray();
            require(region.getRegionWidth() == size[0] && region.getRegionHeight() == size[1], "Incorrect sprite bounds: " + entry.name);
        }
        require(menuTheme.skin.get(Label.LabelStyle.class).fontColor.equals(MenuTheme.AMBER), "Dark-panel text must be amber");
        require(button("Create character").getStyle().fontColor.equals(MenuTheme.ESPRESSO), "Enamel text must be espresso");
        require(assetManager.getDependencies(MenuAssets.font("body")).contains("ui/Menus/Manrope-Regular.ttf.gen", false)
            && assetManager.getDependencies(MenuAssets.font("terminal-button")).contains("ui/Menus/Manrope-SemiBold.ttf.gen", false),
            "Menu fonts must be generated from the bundled Manrope sources");
    }
    private void checkLampRegions() {
        for (Actor actor : composition().getChildren()) if (actor instanceof TerminalButton) {
            TerminalButton button = (TerminalButton)actor;
            require(button.getLampRegion() == (button.isLampLit() ? menuTheme.terminal.lampOn : menuTheme.terminal.lampOff),
                "Incorrect lamp sprite for " + button.getText());
            require(!button.isDisabled() || !button.isLampLit(), "Disabled lamp lit up");
        }
    }
    private void clearPointer() {
        stage().mouseMoved(Gdx.graphics.getWidth() - 50, Gdx.graphics.getHeight() - 50);
        stage().act(0);
    }
    private void pointer(String name, boolean click) {
        TerminalButton button = button(name);
        composition().validate();
        Vector2 p = button.localToStageCoordinates(new Vector2(button.getWidth() / 2, button.getHeight() / 2));
        stage().stageToScreenCoordinates(p);
        Stage target = stage();
        target.mouseMoved(Math.round(p.x), Math.round(p.y));
        target.act(0);
        if (click) {
            target.touchDown(Math.round(p.x), Math.round(p.y), 0, Input.Buttons.LEFT);
            target.touchUp(Math.round(p.x), Math.round(p.y), 0, Input.Buttons.LEFT);
        }
    }
    private void checkLayout() {
        Table composition = composition();
        require(composition != null, "Terminal is not visible");
        composition.validate();
        require(composition.getWidth() == 1920 && composition.getHeight() == 1080, "Composition was stretched");
        Vector2 origin = composition.localToStageCoordinates(new Vector2());
        require(Math.abs(origin.x * 2 + 1920 - stage().getWidth()) < 2, "Horizontal centering failed");
        require(Math.abs(origin.y * 2 + 1080 - stage().getHeight()) < 2, "Vertical centering failed");
        int count = 0;
        for (Actor actor : composition.getChildren()) if (actor instanceof TerminalButton) {
            TerminalButton button = (TerminalButton)actor;
            button.validate();
            require(button.getLabel().getPrefWidth() <= button.getLabel().getWidth() + 1, "Clipped label: " + button.getText());
            Vector2 p = button.localToStageCoordinates(new Vector2(240, 50));
            if (dialog() == null) {
                Actor hit = stage().hit(p.x, p.y, true);
                require(hit != null && (hit == button || hit.isDescendantOf(button)), "Painting intercepted input for " + button.getText());
            }
            count++;
        }
        require(count == 6, "Expected six menu actions");
    }
    private void resizeWindow(int width, int height) {
        require(Gdx.graphics.setWindowedMode(width, height), "Resize failed");
    }
    private void capture(String file) {
        checkLayout();
        stage().getViewport().apply();
        stage().draw();
        Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        try { PixmapIO.writePNG(Gdx.files.absolute(output() + "/" + file), pixels, -1, true); }
        finally { pixels.dispose(); }
    }
    private static String output() { return System.getProperty("terminalSmoke.output"); }
    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
