package io.github.TorenDropProject.screens.GUIs.menus;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;

/** Resolution-independent symbols supplementing the existing UI atlas. */
public final class MenuGlyph extends Actor {
    public enum Kind { COMPASS, SHIELD, SPEECH, GEAR, BACKPACK, MEDICAL, SEARCH, ROTATE_LEFT, ROTATE_RIGHT, UP, DOWN, SHADOW }
    private final TextureRegion pixel;
    private final Kind kind;
    private final float[] vertices = new float[20];

    public MenuGlyph(TextureRegion pixel, Kind kind) {
        this.pixel = pixel;
        this.kind = kind;
        setTouchable(Touchable.disabled);
    }

    @Override public void draw(Batch batch, float parentAlpha) {
        float previous = batch.getPackedColor();
        batch.setColor(getColor().r, getColor().g, getColor().b, getColor().a * parentAlpha);
        switch (kind) {
            case COMPASS:
                ellipse(batch, .5f, .5f, .32f, .32f);
                for (int i = 0; i < 4; i++) {
                    float a = i * 90;
                    float tx = .5f + .48f * MathUtils.cosDeg(a);
                    float ty = .5f + .48f * MathUtils.sinDeg(a);
                    float bx = .5f + .09f * MathUtils.cosDeg(a + 90);
                    float by = .5f + .09f * MathUtils.sinDeg(a + 90);
                    triangle(batch, tx, ty, bx, by, .5f, .5f);
                    line(batch, tx, ty, 1 - bx, 1 - by);
                }
                break;
            case SHIELD:
                path(batch, .5f,.94f, .87f,.79f, .81f,.44f, .67f,.23f, .5f,.08f,
                    .33f,.23f, .19f,.44f, .13f,.79f, .5f,.94f);
                path(batch, .5f,.81f, .74f,.71f, .69f,.45f, .5f,.23f, .31f,.45f, .26f,.71f, .5f,.81f);
                break;
            case SPEECH:
                ellipse(batch, .51f, .57f, .39f, .29f);
                path(batch, .21f,.36f, .12f,.10f, .46f,.28f);
                break;
            case GEAR:
                ellipse(batch, .5f, .5f, .29f, .29f);
                ellipse(batch, .5f, .5f, .13f, .13f);
                for (int i = 0; i < 8; i++) {
                    float a = i * 45;
                    line(batch, .5f + .28f * MathUtils.cosDeg(a), .5f + .28f * MathUtils.sinDeg(a),
                        .5f + .41f * MathUtils.cosDeg(a), .5f + .41f * MathUtils.sinDeg(a));
                }
                break;
            case BACKPACK:
                path(batch, .20f,.10f, .20f,.75f, .80f,.75f, .80f,.10f, .20f,.10f);
                path(batch, .37f,.75f, .37f,.92f, .63f,.92f, .63f,.75f);
                path(batch, .23f,.72f, .28f,.49f, .72f,.49f, .77f,.72f);
                path(batch, .33f,.16f, .33f,.37f, .67f,.37f, .67f,.16f);
                line(batch, .5f,.58f, .5f,.42f);
                break;
            case MEDICAL:
                ellipse(batch, .5f, .5f, .39f, .39f);
                rect(batch, .43f,.23f,.14f,.54f);
                rect(batch, .23f,.43f,.54f,.14f);
                break;
            case SEARCH:
                ellipse(batch, .42f,.60f,.28f,.28f);
                line(batch,.62f,.39f,.9f,.10f);
                break;
            case ROTATE_LEFT:
            case ROTATE_RIGHT:
                for (int i = 0; i < 28; i++) {
                    float a = 35 + i * 250f / 28, b = 35 + (i + 1) * 250f / 28;
                    float sign = kind == Kind.ROTATE_LEFT ? 1 : -1;
                    line(batch,.5f + sign * .4f * MathUtils.cosDeg(a), .53f + .32f * MathUtils.sinDeg(a),
                        .5f + sign * .4f * MathUtils.cosDeg(b), .53f + .32f * MathUtils.sinDeg(b));
                }
                if (kind == Kind.ROTATE_LEFT) triangle(batch,.55f,.07f,.83f,.23f,.55f,.36f);
                else triangle(batch,.45f,.07f,.17f,.23f,.45f,.36f);
                break;
            case UP: triangle(batch,.08f,.12f,.92f,.12f,.5f,.9f); break;
            case DOWN: triangle(batch,.08f,.88f,.92f,.88f,.5f,.1f); break;
            case SHADOW:
                // Nested translucent ellipses give a soft contact shadow without another texture.
                for (int ring = 10; ring > 0; ring--) {
                    float radius = ring / 10f;
                    batch.setColor(0, 0, 0, getColor().a * parentAlpha * .08f);
                    for (int i = 0; i < 48; i++) {
                        float a = i * MathUtils.PI2 / 48, b = (i + 1) * MathUtils.PI2 / 48;
                        triangle(batch,.5f,.5f,.5f+.5f*radius*MathUtils.cos(a),.5f+.5f*radius*MathUtils.sin(a),
                            .5f+.5f*radius*MathUtils.cos(b),.5f+.5f*radius*MathUtils.sin(b));
                    }
                }
                break;
            default: break;
        }
        batch.setPackedColor(previous);
    }

    private void rect(Batch batch, float x, float y, float width, float height) {
        batch.draw(pixel, getX() + x * getWidth(), getY() + y * getHeight(), width * getWidth(), height * getHeight());
    }

    private void triangle(Batch batch, float ax, float ay, float bx, float by, float cx, float cy) {
        float color = batch.getPackedColor(), u = pixel.getU(), v = pixel.getV();
        vertex(0, ax, ay, color, u, v);
        vertex(5, bx, by, color, u, v);
        vertex(10, cx, cy, color, u, v);
        vertex(15, cx, cy, color, u, v);
        batch.draw(pixel.getTexture(), vertices, 0, vertices.length);
    }

    private void vertex(int offset, float x, float y, float color, float u, float v) {
        vertices[offset] = getX() + x * getWidth();
        vertices[offset + 1] = getY() + y * getHeight();
        vertices[offset + 2] = color;
        vertices[offset + 3] = u;
        vertices[offset + 4] = v;
    }

    private void ellipse(Batch batch, float x, float y, float rx, float ry) {
        for (int i = 0; i < 48; i++) {
            float a = i * MathUtils.PI2 / 48, b = (i + 1) * MathUtils.PI2 / 48;
            line(batch, x + rx * MathUtils.cos(a), y + ry * MathUtils.sin(a),
                x + rx * MathUtils.cos(b), y + ry * MathUtils.sin(b));
        }
    }

    private void path(Batch batch, float... points) {
        for (int i = 2; i < points.length; i += 2) line(batch, points[i - 2], points[i - 1], points[i], points[i + 1]);
    }

    private void line(Batch batch, float x1, float y1, float x2, float y2) {
        float dx = (x2 - x1) * getWidth(), dy = (y2 - y1) * getHeight();
        float thickness = Math.min(getWidth(), getHeight()) * .045f;
        batch.draw(pixel, getX() + x1 * getWidth(), getY() + y1 * getHeight() - thickness / 2, 0, thickness / 2,
            (float)Math.sqrt(dx * dx + dy * dy), thickness, 1, 1, MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees);
    }
}
