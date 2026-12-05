package io.github.TorenDropProject.screens;

import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.TorenDropProject.menus.MenuController;
import io.github.TorenDropProject.menus.MenuTheme;
import io.github.TorenDropProject.menus.TerminalMenuAssets;
import io.github.TorenDropProject.screens.GUIs.CharacterCreationGUI;
import io.github.TorenDropProject.screens.GUIs.menus.CharacterPortrait;
import io.github.TorenDropProject.screens.GUIs.menus.TerminalBackdrop;
import net.mgsx.gltf.scene3d.scene.SceneAsset;

/** Reusable illustrated creation mockup, independent of campaign data and rules. */
public final class CharacterCreationScreen extends MenuScreen {
    private final CharacterPortrait portrait;

    public CharacterCreationScreen(MenuController menus, MenuTheme theme, SceneAsset protagonist) {
        this(menus, theme, new CharacterPortrait(protagonist));
    }

    private CharacterCreationScreen(MenuController menus, MenuTheme theme, CharacterPortrait portrait) {
        super(new CharacterCreationGUI(menus, theme, portrait), theme, menus.settings,
            new ExtendViewport(TerminalMenuAssets.WIDTH, TerminalMenuAssets.HEIGHT),
            new TerminalBackdrop(theme, menus.settings));
        this.portrait = portrait;
    }

    @Override public void render(float delta) {
        portrait.renderPortrait();
        super.render(delta);
    }

    @Override public void dispose() {
        super.dispose();
        portrait.dispose();
    }
}
