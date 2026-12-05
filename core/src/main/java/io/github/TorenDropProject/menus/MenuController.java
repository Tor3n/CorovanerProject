package io.github.TorenDropProject.menus;

import io.github.TorenDropProject.assets.FrontierCatalog;
import io.github.TorenDropProject.screens.GameScreen;
import io.github.TorenDropProject.screens.ScreenManager;

/** Injected navigation and session boundary shared by the menu pages and battle HUD. */
public final class MenuController {
    public final ScreenManager screens;
    public final FrontierCatalog catalog;
    public final JourneyStore saves;
    public final GameSettings settings;
    public Journey journey;
    public boolean saveMode;

    /** Menu-only startup: no campaign content or save store is opened. */
    public MenuController(ScreenManager screens, GameSettings settings) {
        this(screens, null, null, settings);
    }

    public MenuController(ScreenManager screens, FrontierCatalog catalog, JourneyStore saves, GameSettings settings) {
        this.screens = screens;
        this.catalog = catalog;
        this.saves = saves;
        this.settings = settings;
    }
    public boolean journeysAvailable() { return catalog != null && saves != null; }
    private void requireJourneyContent() {
        if (!journeysAvailable()) throw new IllegalStateException("Journeys are currently unavailable.");
    }
    private void requireRoute(MenuId id) {
        if (id != MenuId.MAIN && id != MenuId.CREATE && id != MenuId.SETTINGS && id != MenuId.CREDITS) requireJourneyContent();
    }
    public void open(MenuId id) {
        requireRoute(id);
        screens.pushScreen(screens.getGameScreen(id.route));
    }
    public void back() { screens.popScreen(); }
    public void root(MenuId id) {
        requireRoute(id);
        screens.setScreen(screens.getGameScreen(id.route));
    }
    public void begin(CharacterRecord character) {
        requireJourneyContent();
        character.name = character.name.trim();
        character.validate(catalog);
        journey = new Journey(character);
        root(MenuId.TRAVEL);
    }
    public void enterWorld() {
        requireJourneyContent();
        if (journey == null || !catalog.destination(journey.location).hasLocalArea()) return;
        GameScreen battle = screens.getGameScreen("BattleScreen");
        if (battle == null) throw new IllegalStateException("The local area is unavailable.");
        screens.setScreen(battle);
    }
    public void pause() {
        open(MenuId.PAUSE);
    }
    public void slots(boolean saveMode) {
        requireJourneyContent();
        this.saveMode = saveMode;
        open(MenuId.SAVES);
    }
    public void load(int slot) {
        requireJourneyContent();
        Journey restored = saves.load(slot);
        journey = restored;
        root(MenuId.TRAVEL);
    }
    public void save(int slot) {
        requireJourneyContent();
        if (journey == null) throw new IllegalStateException("There is no journey to save.");
        saves.save(slot, journey);
    }
}
