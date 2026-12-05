package io.github.TorenDropProject;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import net.mgsx.gltf.scene3d.scene.SceneAsset;
import io.github.TorenDropProject.assets.CharacterPreviewAssets;
import io.github.TorenDropProject.characters.CharacterDefinition;
import io.github.TorenDropProject.characters.CharacterFactory;
import io.github.TorenDropProject.world.WorldSceneFactory;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.TorenDropProject.assets.SplashScreenAssetLoader;
import io.github.TorenDropProject.screens.development.CharacterPreviewScreen;
import io.github.TorenDropProject.screens.ScreenManager;
import io.github.TorenDropProject.menus.*;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main implements ApplicationListener {

    private int screenW;
    private int screenH;

    public static int worldWidth;
    public static int worldHeight;
    public AssetManager assetManager;
    SpriteBatch spriteBatch;
    boolean assetsLoaded = false;
    boolean postLoadedComplete = false;
    SplashScreenAssetLoader splashPseudoScreen;
    ScreenManager screenManager;
    Pixmap arrowPixmap;
    Cursor arrowCursor;
    MenuTheme menuTheme;
    MenuController menus;
    private io.github.TorenDropProject.screens.development.MenuPreviewBuilder menuPreview;
    private final boolean characterPreview = Boolean.getBoolean("corovaner.characterPreview");

    public Main(int w, int h){
        screenW = w;
        screenH = h;
    }

    @Override
    public void create() {

        worldWidth=32;
        worldHeight=20;

        assetManager = new AssetManager();
        splashPseudoScreen = new SplashScreenAssetLoader(assetManager).loadAssets();

        screenManager = new ScreenManager();
        spriteBatch = new SpriteBatch();
    }

    private boolean postloaded(){
        createCursors();

        if (characterPreview) {
            CharacterDefinition definition = CharacterDefinition.PROTAGONIST;
            CharacterFactory factory = new CharacterFactory(definition, assetManager.get(definition.modelPath, SceneAsset.class));
            WorldSceneFactory scenes = new WorldSceneFactory(assetManager, factory);
            CharacterPreviewScreen preview = new CharacterPreviewScreen(scenes.create(CharacterPreviewAssets.WORLD_MAP, false));
            screenManager.addGameScreen("CharacterPreview", preview);
            screenManager.setScreen(preview);
            return true;
        }

        menuTheme = new MenuTheme(assetManager);
        GameSettings settings = new GameSettings(Gdx.app.getPreferences("corovaner.settings"));
        menus = new MenuController(screenManager, settings);
        settings.apply(settings.fullscreen, settings.vsync, settings.largerText, settings.decorations);
        MenuRegistry.register(menus, menuTheme, assetManager.get(CharacterDefinition.PROTAGONIST.modelPath, SceneAsset.class));
        menus.root(MenuId.MAIN);
        if (Boolean.getBoolean("corovaner.menuPreview")) {
            menuPreview = new io.github.TorenDropProject.screens.development.MenuPreviewBuilder(screenManager);
        }

        return true;
    }

    @Override
    public void resize(int width, int height) {
        screenManager.resize(width, height);
        if (menuPreview != null) menuPreview.resize(width, height);
    }

    @Override
    public void render() {
        preload();
        if(postLoadedComplete){
            screenManager.render(Gdx.graphics.getDeltaTime());
            if (menuPreview != null) menuPreview.render(Gdx.graphics.getDeltaTime());
        }
    }

    private void preload() {
        if (assetsLoaded){
            ScreenUtils.clear(Color.BLACK);
            if(!postLoadedComplete){
                postLoadedComplete = postloaded();
            }
        } else {
            assetsLoaded = splashPseudoScreen.preloaded(spriteBatch);
        }
    }

    @Override
    public void pause() {
        screenManager.pause();
    }

    @Override
    public void resume() {
        screenManager.resume();
    }

    @Override
    public void dispose() {
        if (menuPreview != null) menuPreview.dispose();
        screenManager.dispose();
        if (arrowCursor != null) {
            arrowCursor.dispose();
        }
        spriteBatch.dispose();
        if (menuTheme != null) menuTheme.dispose();
        assetManager.dispose();
    }


    private void createCursors() {
        arrowPixmap = assetManager.get(MenuAssets.CURSOR, Pixmap.class);
        arrowCursor = Gdx.graphics.newCursor(arrowPixmap, 0, 0);
        Gdx.graphics.setCursor(arrowCursor);
    }
}
