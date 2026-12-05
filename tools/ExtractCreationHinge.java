import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Run from the repository root; preserve the reference hinge's original pixels. */
public final class ExtractCreationHinge {
    public static void main(String[] args) throws Exception {
        BufferedImage reference = ImageIO.read(new File(
            "docs/menus/concepts/Char_cheation_screen/character-creation-empty-assembly.png"));
        ImageIO.write(reference.getSubimage(1632, 752, 30, 75), "png",
            new File("assets/ui/Menus/character-creation-hinge.png"));
    }
}
