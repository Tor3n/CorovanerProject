package io.github.TorenDropProject.assets;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.XmlReader;
import io.github.TorenDropProject.characters.CharacterDefinition;
import org.junit.Test;
import java.io.File;
import static org.junit.Assert.*;

public class CharacterPreviewAssetsTest {
    @Test public void retainedPreviewHasAllMapAndTextureSourcesWithoutCampaignCatalog() {
        FileHandle assets = new FileHandle(new File("../assets").exists() ? "../assets" : "assets");
        assertFalse(assets.child(FrontierCatalog.PATH).exists());
        assertTrue(assets.child(CharacterDefinition.PROTAGONIST.modelPath).exists());
        FileHandle descriptor = assets.child(CharacterPreviewAssets.WORLD_MAP);
        assertTrue(descriptor.exists());
        FileHandle map = descriptor.parent().child(new JsonReader().parse(descriptor).getString("map"));
        assertTrue(map.exists());
        XmlReader reader = new XmlReader();
        XmlReader.Element tiledMap = reader.parse(map);
        assertTrue(tiledMap.getChildrenByName("tileset").size > 0);
        for (XmlReader.Element tileset : tiledMap.getChildrenByName("tileset")) {
            FileHandle source = map.parent().child(tileset.getAttribute("source"));
            assertTrue(source.path(), source.exists());
            for (XmlReader.Element image : reader.parse(source).getChildrenByNameRecursively("image")) {
                FileHandle texture = source.parent().child(image.getAttribute("source"));
                assertTrue(texture.path(), texture.exists());
            }
        }
    }
}
