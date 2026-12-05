import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Extract reference hardware without regenerating or changing its painted detail. */
public final class ExtractCreationHardware {
    public static void main(String[] args) throws Exception {
        BufferedImage reference = ImageIO.read(new File(
            "docs/menus/concepts/Char_cheation_screen/character-creation-empty-assembly.png"));
        ImageIO.write(reference.getSubimage(978, 305, 278, 150), "png",
            new File("assets/ui/Menus/character-creation-vent.png"));
        // Keep the circular fastener; exclude the surrounding enamel from the sprite.
        BufferedImage rivet = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double distance = Math.hypot(x - 7.5, y - 7.5);
                int alpha = (int)(255 * Math.max(0, Math.min(1, 8 - distance)));
                rivet.setRGB(x, y, (alpha << 24) | (reference.getRGB(70 + x, 31 + y) & 0xffffff));
            }
        }
        ImageIO.write(rivet, "png", new File("assets/ui/Menus/character-creation-rivet.png"));
        // The outer corners use larger steel fasteners, distinct from the enamel rivets.
        BufferedImage cornerRivet = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 40; y++) {
            for (int x = 0; x < 40; x++) {
                double distance = Math.hypot(x - 19.5, y - 19.5);
                int alpha = (int)(255 * Math.max(0, Math.min(1, 20 - distance)));
                cornerRivet.setRGB(x, y, (alpha << 24) | (reference.getRGB(8 + x, 8 + y) & 0xffffff));
            }
        }
        ImageIO.write(cornerRivet, "png",
            new File("assets/ui/Menus/character-creation-corner-rivet.png"));
    }
}
