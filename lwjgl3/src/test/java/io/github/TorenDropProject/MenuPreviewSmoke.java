package io.github.TorenDropProject;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.TorenDropProject.menus.MenuId;
import io.github.TorenDropProject.screens.MenuScreen;
import io.github.TorenDropProject.screens.development.MenuPreviewBuilder;

/** Exercises real startup assets, navigation, visibility restoration and clean captures. */
public final class MenuPreviewSmoke extends Main {
    private MenuPreviewBuilder preview;
    private int step;
    private final long started = System.nanoTime();

    private MenuPreviewSmoke() { super(1280, 720); }

    public static void main(String[] args) throws Exception {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setWindowedMode(1280, 720);
        config.setInitialVisible(false);
        config.disableAudio(true);
        config.setPreferencesConfig(java.nio.file.Files.createTempDirectory("menu-preview-smoke").toString(),
            com.badlogic.gdx.Files.FileType.Absolute);
        new Lwjgl3Application(new MenuPreviewSmoke(), config);
    }

    @Override public void render() {
        if (System.nanoTime() - started > 120_000_000_000L) throw new IllegalStateException("Preview startup timed out");
        super.render();
        if (!postLoadedComplete) return;
        if (preview == null) preview = new MenuPreviewBuilder(screenManager);
        preview.render(0);
        require(Gdx.input.getInputProcessor() instanceof InputMultiplexer, "Missing inspector input");
        MenuId[] routes = {MenuId.MAIN, MenuId.CREATE, MenuId.SETTINGS, MenuId.CREDITS};
        if (step < routes.length * 3) {
            int phase = step % 3;
            if (phase == 0) {
                menus.root(routes[step / 3]);
            } else if (phase == 1) {
                com.badlogic.gdx.scenes.scene2d.Stage inspector = (com.badlogic.gdx.scenes.scene2d.Stage)
                    ((InputMultiplexer)Gdx.input.getInputProcessor()).getProcessors().first();
                com.badlogic.gdx.scenes.scene2d.ui.TextButton toggle = findToggle(inspector.getRoot());
                require(toggle != null, "Missing element toggle");
                Actor first = ((MenuScreen)screenManager.getCurrentScreen()).getStage().getActors().first();
                toggle.setChecked(false);
                require(!first.isVisible(), "Element toggle did not hide its actor");
                toggle.setChecked(true);
                require(first.isVisible(), "Element toggle did not restore its actor");
                if (step / 3 == 1) {
                    com.badlogic.gdx.graphics.Pixmap pixels = com.badlogic.gdx.graphics.Pixmap.createFromFrameBuffer(
                        0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
                    try {
                        com.badlogic.gdx.graphics.PixmapIO.writePNG(Gdx.files.absolute(System.getProperty(
                            "corovaner.menuPreview.output") + "/inspector.png"), pixels, -1, true);
                    } finally { pixels.dispose(); }
                }
                String side = new String[] {"LEFT", "RIGHT", "TOP", "BOTTOM"}[step / 3];
                click(inspector, side);
                Actor panel = inspector.getRoot().findActor("preview-inspector");
                if (side.equals("RIGHT")) require(panel.getX() + panel.getWidth() == inspector.getWidth(), "Right dock detached");
                if (side.equals("TOP")) require(panel.getY() + panel.getHeight() == inspector.getHeight(), "Top dock detached");
                if (side.equals("BOTTOM")) require(panel.getY() == 0, "Bottom dock detached");
                if (side.equals("LEFT")) require(panel.getX() == 0, "Left dock detached");
                click(inspector, "Hide");
                require(!panel.isVisible(), "Hide button did not collapse inspector");
                Actor show = inspector.getRoot().findActor("preview-show");
                require(show.isVisible(), "No way to reopen collapsed inspector");
                click(inspector, "Show inspector");
                require(panel.isVisible() && !show.isVisible(), "Show button did not reopen inspector");
                preview.reveal(0);
                for (Actor actor : ((MenuScreen)screenManager.getCurrentScreen()).getStage().getActors()) {
                    require(!actor.isVisible(), "None left a layer visible");
                }
                preview.restore();
            } else {
                // The previous frame restored visibility; this frame contains the clean game render.
                super.render();
                preview.capture();
            }
            step++;
        } else {
            require(menus.journey == null, "Preview created a journey");
            System.out.println("MENU_PREVIEW_SMOKE_PASSED");
            Gdx.app.exit();
        }
    }

    @Override public void dispose() {
        if (preview != null) preview.dispose();
        super.dispose();
    }

    private static void click(com.badlogic.gdx.scenes.scene2d.Stage stage, String text) {
        stage.act(0);
        stage.draw();
        Actor actor = findButton(stage.getRoot(), text);
        require(actor != null, "Missing button " + text);
        com.badlogic.gdx.math.Vector2 point = actor.localToStageCoordinates(
            new com.badlogic.gdx.math.Vector2(actor.getWidth() / 2, actor.getHeight() / 2));
        stage.stageToScreenCoordinates(point);
        stage.touchDown(Math.round(point.x), Math.round(point.y), 0, 0);
        stage.touchUp(Math.round(point.x), Math.round(point.y), 0, 0);
    }

    private static Actor findButton(com.badlogic.gdx.scenes.scene2d.Group group, String text) {
        for (Actor actor : group.getChildren()) {
            if (actor instanceof com.badlogic.gdx.scenes.scene2d.ui.TextButton
                && ((com.badlogic.gdx.scenes.scene2d.ui.TextButton)actor).getText().toString().equals(text)) return actor;
            if (actor instanceof com.badlogic.gdx.scenes.scene2d.Group) {
                Actor found = findButton((com.badlogic.gdx.scenes.scene2d.Group)actor, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static com.badlogic.gdx.scenes.scene2d.ui.TextButton findToggle(com.badlogic.gdx.scenes.scene2d.Group group) {
        for (Actor actor : group.getChildren()) {
            if (actor instanceof com.badlogic.gdx.scenes.scene2d.ui.TextButton
                && ((com.badlogic.gdx.scenes.scene2d.ui.TextButton)actor).getText().toString().startsWith("[on]")) {
                return (com.badlogic.gdx.scenes.scene2d.ui.TextButton)actor;
            }
            if (actor instanceof com.badlogic.gdx.scenes.scene2d.Group) {
                com.badlogic.gdx.scenes.scene2d.ui.TextButton found = findToggle((com.badlogic.gdx.scenes.scene2d.Group)actor);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void require(boolean value, String message) {
        if (!value) throw new IllegalStateException(message);
    }
}
