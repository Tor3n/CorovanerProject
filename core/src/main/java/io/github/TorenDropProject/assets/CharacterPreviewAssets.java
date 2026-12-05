package io.github.TorenDropProject.assets;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import io.github.TorenDropProject.characters.CharacterDefinition;
import io.github.TorenDropProject.world.WorldMap;
import io.github.TorenDropProject.world.WorldMapLoader;
import net.mgsx.gltf.loaders.glb.GLBAssetLoader;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

/** The isolated development preview does not require a campaign catalog. */
public final class CharacterPreviewAssets {
    public static final String WORLD_MAP = "maps/mountinPass.world.json";

    private CharacterPreviewAssets() { }

    public static void queue(AssetManager assets) {
        InternalFileHandleResolver resolver = new InternalFileHandleResolver();
        assets.setLoader(TiledMap.class, new TmxMapLoader(resolver));
        assets.setLoader(WorldMap.class, new WorldMapLoader(resolver));
        assets.setLoader(SceneAsset.class, ".glb", new GLBAssetLoader());
        assets.load(CharacterDefinition.PROTAGONIST.modelPath, SceneAsset.class);
        assets.load(WORLD_MAP, WorldMap.class);
    }
}
