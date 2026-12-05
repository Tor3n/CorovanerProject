package io.github.TorenDropProject.screens.GUIs.menus;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.graphics.g3d.model.NodePart;
import com.badlogic.gdx.graphics.g3d.shaders.DefaultShader;
import com.badlogic.gdx.graphics.g3d.utils.AnimationController;
import com.badlogic.gdx.graphics.g3d.utils.DefaultShaderProvider;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.Disposable;
import io.github.TorenDropProject.characters.CharacterDefinition;
import io.github.TorenDropProject.characters.CharacterFactory;
import io.github.TorenDropProject.entities.components.ModelComponent;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

/** Isolated UI portrait; owns its render target, never the shared character Model. */
public final class CharacterPortrait extends Actor implements Disposable {
    private final FrameBuffer target = new FrameBuffer(Pixmap.Format.RGBA8888, 600, 1024, true);
    private final TextureRegion image;
    private final ModelBatch renderer;
    private final OrthographicCamera camera = new OrthographicCamera(2.5f * 600 / 1024, 2.5f);
    private final Environment environment = new Environment();
    private final ModelInstance model;

    public CharacterPortrait(SceneAsset asset) {
        setName("creation-protagonist");
        setTouchable(Touchable.disabled);
        DefaultShader.Config config = new DefaultShader.Config();
        config.numBones = 32;
        renderer = new ModelBatch(new DefaultShaderProvider(config));
        model = new CharacterFactory(CharacterDefinition.PROTAGONIST, asset)
            .create(0, 0, 0, false).getComponent(ModelComponent.class).instance;
        AnimationController animation = new AnimationController(model);
        animation.setAnimation("neutral_idle", -1);
        animation.update(0);
        hideEquipment(model.getNode("Equipment_Rifle", true));
        camera.position.set(0.65f, 1.18f, 5f);
        camera.lookAt(0, 1.05f, 0);
        camera.near = 0.1f;
        camera.far = 15;
        camera.update();
        environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.36f, 0.37f, 0.39f, 1));
        environment.add(new DirectionalLight().set(0.88f, 0.81f, 0.69f, -0.6f, -0.7f, -1f));
        environment.add(new DirectionalLight().set(0.27f, 0.32f, 0.38f, 0.8f, -0.2f, 0.4f));
        target.getColorBufferTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        image = new TextureRegion(target.getColorBufferTexture());
        image.flip(false, true);
    }

    private static void hideEquipment(Node node) {
        if (node == null) return;
        for (NodePart part : node.parts) part.enabled = false;
        for (Node child : node.getChildren()) hideEquipment(child);
    }

    /** Render before the screen-space stage; its viewport is reapplied by MenuScreen. */
    public void renderPortrait() {
        target.begin();
        Gdx.gl.glDepthMask(true);
        Gdx.gl.glClearColor(0, 0, 0, 0);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        renderer.begin(camera);
        renderer.render(model, environment);
        renderer.end();
        target.end();
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
    }

    @Override public void draw(Batch batch, float parentAlpha) {
        batch.setColor(1, 1, 1, parentAlpha * getColor().a);
        batch.draw(image, getX(), getY(), getWidth(), getHeight());
        batch.setColor(Color.WHITE);
    }

    @Override public void dispose() {
        renderer.dispose();
        target.dispose();
    }
}
