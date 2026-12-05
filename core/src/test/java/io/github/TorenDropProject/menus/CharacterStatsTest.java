package io.github.TorenDropProject.menus;

import io.github.TorenDropProject.assets.FrontierCatalog;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterStatsTest {
    private FrontierCatalog catalog() {
        return TestCatalog.create();
    }
    @Test public void matchingBackgroundAndCallingTrainOnlyOnce() {
        CharacterRecord c = new CharacterRecord(); c.standardArray();
        c.origin = "vault"; c.archetype = "tinker";
        assertTrue(CharacterStats.trained(c, catalog(), CharacterStats.Skill.TECHNOLOGY));
        assertEquals(2, CharacterStats.skillBonus(c, catalog(), CharacterStats.Skill.TECHNOLOGY));
        assertEquals(-1, CharacterStats.skillBonus(c, catalog(), CharacterStats.Skill.PERSUASION));
    }
    @Test public void trainingUsesTheGoverningAbilityAndProficiency() {
        CharacterRecord c = new CharacterRecord(); c.standardArray();
        assertEquals(4, CharacterStats.skillBonus(c, catalog(), CharacterStats.Skill.SURVIVAL));
        assertEquals(4, CharacterStats.skillBonus(c, catalog(), CharacterStats.Skill.PERCEPTION));
        assertEquals(1, CharacterStats.skillBonus(c, catalog(), CharacterStats.Skill.ATHLETICS));
    }
}
