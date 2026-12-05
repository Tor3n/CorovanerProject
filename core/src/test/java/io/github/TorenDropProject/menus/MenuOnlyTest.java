package io.github.TorenDropProject.menus;

import io.github.TorenDropProject.screens.ScreenManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class MenuOnlyTest {
    @Test public void absentCampaignBlocksJourneyActionsBeforeTheyMutateState() {
        MenuController menus = new MenuController(new ScreenManager(), null);
        assertFalse(menus.journeysAvailable());
        for (MenuId id : MenuId.values()) {
            if (id == MenuId.MAIN || id == MenuId.CREATE || id == MenuId.SETTINGS || id == MenuId.CREDITS) continue;
            assertThrows(IllegalStateException.class, () -> menus.open(id));
            assertThrows(IllegalStateException.class, () -> menus.root(id));
        }
        CharacterRecord character = new CharacterRecord();
        character.name = " Test ";
        assertThrows(IllegalStateException.class, () -> menus.begin(character));
        assertThrows(IllegalStateException.class, () -> menus.slots(true));
        assertThrows(IllegalStateException.class, () -> menus.load(1));
        assertThrows(IllegalStateException.class, () -> menus.save(1));
        assertThrows(IllegalStateException.class, () -> menus.enterWorld());
        assertEquals(" Test ", character.name);
        assertNull(menus.journey);
        assertFalse(menus.saveMode);
    }
}
