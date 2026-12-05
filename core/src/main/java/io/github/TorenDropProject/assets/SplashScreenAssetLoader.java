package io.github.TorenDropProject.assets;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.TorenDropProject.Main;
import io.github.TorenDropProject.menus.MenuAssets;

public class SplashScreenAssetLoader {

    private final AssetManager assetManager;

    public SplashScreenAssetLoader(AssetManager assetManager) {
        this.assetManager = assetManager;
    }

    public SplashScreenAssetLoader loadAssets() {
        MenuAssets.queue(assetManager);
        CharacterPreviewAssets.queue(assetManager);
        return this;
    }

    public boolean preloaded(SpriteBatch spriteBatch) {
        if (assetManager.isLoaded(MenuAssets.SPLASH)) {
            Texture texture = assetManager.get(MenuAssets.SPLASH, Texture.class);
            spriteBatch.begin();
            spriteBatch.draw(texture, 0, 0, Main.worldWidth, Main.worldHeight);
            spriteBatch.end();
        }

        if (assetManager.update(5)) {
            System.out.println("*****************All your caravans are belongs to us now (loaded)*****************");
            assetManager.unload(MenuAssets.SPLASH);
            return true;
        }

        return false;
    }
}
