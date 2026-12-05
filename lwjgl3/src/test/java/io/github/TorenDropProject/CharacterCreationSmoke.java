package io.github.TorenDropProject;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.model.NodePart;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.TimeUtils;
import io.github.TorenDropProject.characters.CharacterDefinition;
import io.github.TorenDropProject.menus.MenuId;
import io.github.TorenDropProject.screens.GUIs.menus.CharacterPortrait;
import net.mgsx.gltf.scene3d.scene.SceneAsset;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/** Real UI input, neutral portrait ownership, live text and reference-size captures. */
public final class CharacterCreationSmoke extends Main {
    private final long started = TimeUtils.nanoTime();
    private int frames, step;

    private CharacterCreationSmoke() { super(1920, 1080); }

    public static void main(String[] args) throws Exception {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Character creation smoke");
        config.setWindowedMode(1920, 1080);
        config.setInitialVisible(false);
        config.disableAudio(true);
        config.useVsync(false);
        config.setForegroundFPS(60);
        config.setPreferencesConfig(java.nio.file.Files.createTempDirectory("corovaner-creation-").toString(), Files.FileType.Absolute);
        new Lwjgl3Application(new CharacterCreationSmoke(), config);
    }

    @Override public void render() {
        require(TimeUtils.timeSinceNanos(started) < 120_000_000_000L, "Creation smoke timed out");
        super.render();
        if (!postLoadedComplete || ++frames % 20 != 0) return;
        switch (step++) {
            case 0:
                click("Create character");
                break;
            case 1:
                capture("creation-1920.png");
                captureLayers();
                checkLayout();
                checkPortrait();
                checkStubButtons();
                TextField name = stage().getRoot().findActor("Character name");
                name.setText("A test traveler");
                require(name.getText().equals("A test traveler"), "Name field is not live text");
                click("Back");
                require(stage().getRoot().findActor("terminal-composition") != null, "Back did not return to the menu");
                click("Create character");
                Gdx.graphics.setWindowedMode(1280, 720);
                break;
            case 2:
                checkLayout();
                capture("creation-1280.png");
                require(((TextField)stage().getRoot().findActor("Character name")).getText().equals("A test traveler"), "Name was lost on reuse");
                stage().keyDown(Input.Keys.ESCAPE);
                break;
            case 3:
                require(stage().getRoot().findActor("terminal-composition") != null, "Escape did not return to the menu");
                menus.open(MenuId.CREATE);
                Gdx.graphics.setWindowedMode(2560, 1080);
                break;
            case 4:
                checkLayout();
                capture("creation-2560.png");
                require(assetManager.isLoaded(CharacterDefinition.PROTAGONIST.modelPath), "Portrait disposed shared model");
                require(menus.journey == null, "Mockup started a journey");
                require(Gdx.gl.glGetError() == GL20.GL_NO_ERROR, "OpenGL state leaked");
                Gdx.files.absolute(output() + "/result.txt").writeString("PASS\n", false);
                System.out.println("CHARACTER_CREATION_SMOKE_PASSED");
                Gdx.app.exit();
                break;
            default: break;
        }
    }

    private void checkPortrait() {
        CharacterPortrait portrait = stage().getRoot().findActor("creation-protagonist");
        require(portrait != null, "Missing protagonist portrait");
        try {
            java.lang.reflect.Field field = CharacterPortrait.class.getDeclaredField("model");
            field.setAccessible(true);
            ModelInstance instance = (ModelInstance)field.get(portrait);
            SceneAsset shared = assetManager.get(CharacterDefinition.PROTAGONIST.modelPath, SceneAsset.class);
            require(instance.model == shared.scene.model, "Portrait does not reuse the protagonist model");
            for (NodePart part : instance.getNode("Equipment_Rifle", true).parts) require(!part.enabled, "Portrait is armed");
            for (NodePart part : shared.scene.model.getNode("Equipment_Rifle", true).parts) require(part.enabled, "Portrait mutated shared equipment");
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    private void checkStubButtons() {
        Table composition = stage().getRoot().findActor("creation-composition");
        ByteArrayOutputStream messages = new ByteArrayOutputStream();
        PrintStream previous = System.out;
        int count = 0;
        try (PrintStream capture = new PrintStream(messages)) {
            System.setOut(capture);
            for (Actor actor : descendants(composition)) if (actor instanceof Button && !"Back".equals(actor.getName())) {
                click(actor.getName());
                count++;
            }
        } finally { System.setOut(previous); }
        String[] lines = messages.toString().trim().split("\\R");
        require(lines.length == count && count >= 25, "Not every reusable control printed developing: " + count + "/" + messages);
        for (String line : lines) require(line.equals("developing"), "Unexpected action output");
        require(menus.journey == null, "Stub action created a campaign");
    }

    private void checkLayout() {
        Table composition = stage().getRoot().findActor("creation-composition");
        require(composition != null, "Creation screen missing");
        composition.validate();
        require(composition.getWidth() == 1920 && composition.getHeight() == 1080, "Reference canvas distorted");
        Vector2 origin = composition.localToStageCoordinates(new Vector2());
        require(Math.abs(origin.x * 2 + 1920 - stage().getWidth()) < 2, "Creation is not centered");
        for (Actor actor : descendants(composition)) {
            Vector2 position = actor.localToAscendantCoordinates(composition, new Vector2());
            require(position.x >= -1 && position.y >= -1 && position.x + actor.getWidth() <= 1921
                && position.y + actor.getHeight() <= 1081, "Actor outside composition: " + actor.getName());
            if (actor instanceof Label) {
                Label label = (Label)actor;
                label.validate();
                require(label.getGlyphLayout().height <= label.getHeight() + 2, "Text too tall: " + label.getText());
            }
        }
    }

    private Array<Actor> descendants(Group group) {
        Array<Actor> actors = new Array<>();
        for (Actor child : group.getChildren()) {
            actors.add(child);
            if (child instanceof Group) actors.addAll(descendants((Group)child));
        }
        return actors;
    }

    /** Review actual draw order, first the structure and then its blank reusable controls. */
    private void captureLayers() {
        Group details = stage().getRoot().findActor("creation-details");
        Group hardware = stage().getRoot().findActor("creation-hardware");
        details.setVisible(false);
        hardware.setVisible(false);
        stage().draw();
        capture("layers-01-structure.png");
        hardware.setVisible(true);
        java.util.Map<TextField, String> fields = new java.util.HashMap<>();
        java.util.Map<TextField, String> hints = new java.util.HashMap<>();
        for (Actor actor : descendants(hardware)) {
            if (actor instanceof TextButton) ((TextButton)actor).getLabel().setVisible(false);
            if (actor instanceof TextField) {
                TextField field = (TextField)actor;
                fields.put(field, field.getText());
                hints.put(field, field.getMessageText());
                field.setText("");
                field.setMessageText("");
            }
        }
        stage().draw();
        capture("layers-02-hardware.png");
        for (Actor actor : descendants(hardware)) {
            if (actor instanceof TextButton) ((TextButton)actor).getLabel().setVisible(true);
        }
        for (TextField field : fields.keySet()) {
            field.setText(fields.get(field));
            field.setMessageText(hints.get(field));
        }
        details.setVisible(true);
        stage().draw();
    }

    private Stage stage() { return (Stage)Gdx.input.getInputProcessor(); }
    private void click(String name) {
        Actor actor = stage().getRoot().findActor(name);
        require(actor instanceof Button, "Missing button " + name);
        Vector2 point = actor.localToStageCoordinates(new Vector2(actor.getWidth() / 2, actor.getHeight() / 2));
        stage().stageToScreenCoordinates(point);
        Stage target = stage();
        target.mouseMoved(Math.round(point.x), Math.round(point.y));
        target.act(0);
        target.touchDown(Math.round(point.x), Math.round(point.y), 0, Input.Buttons.LEFT);
        target.touchUp(Math.round(point.x), Math.round(point.y), 0, Input.Buttons.LEFT);
    }

    private void capture(String filename) {
        Pixmap pixels = Pixmap.createFromFrameBuffer(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
        try { PixmapIO.writePNG(Gdx.files.absolute(output() + "/" + filename), pixels, -1, true); }
        finally { pixels.dispose(); }
    }
    private static String output() { return System.getProperty("creationSmoke.output"); }
    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
