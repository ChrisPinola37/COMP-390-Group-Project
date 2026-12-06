package io.github.group_project.gameplay;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

import java.util.Random;

public class WetGround implements Disposable {

    public static WetGround instance;

    private static final int TILE = 64;
    private static final int RIPPLE_FRAMES = 6;
    private static final int RIPPLE_SIZE = 13;
    private static final float RIPPLE_FRAME_TIME = 0.11f;
    private static final float RIPPLE_MIN_DELAY = 1.5f;
    private static final float RIPPLE_MAX_DELAY = 5.5f;
    private static final int AREA_PER_PUDDLE = 4000;

    private static final int FOOT_RIPPLE_MAX_FRAME = 4;
    private static final float FOOT_RIPPLE_ALPHA = 0.45f;

    private final int scale;
    private final float worldW, worldH;
    private final Random rng;

    private final Texture groundTex;
    private final Texture rippleSheet;
    private final TextureRegion[] rippleFrames = new TextureRegion[RIPPLE_FRAMES];
    private final Array<Puddle> puddles = new Array<>();
    private final Array<Ripple> ripples = new Array<>();
    private float time;

    private static class Puddle {
        float x, y;
        int w, h;
        Texture water, glint;
        float glintPhase, glintSpeed;
        float nextRipple;
        Array<int[]> spawnPoints = new Array<>();
    }

    private static class Ripple {
        float x, y; 
        int maxFrame;
        float maxAlpha;
        float age;
    }

    public WetGround(float worldWidth, float worldHeight, int pixelScale, long seed) {
        instance = this;
        this.worldW = worldWidth;
        this.worldH = worldHeight;
        this.scale = pixelScale;
        this.rng = new Random(seed);

        groundTex = makeGround();
        groundTex.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        rippleSheet = makeRippleSheet();
        for (int i = 0; i < RIPPLE_FRAMES; i++) {
            rippleFrames[i] = new TextureRegion(rippleSheet, i * RIPPLE_SIZE, 0, RIPPLE_SIZE, RIPPLE_SIZE);
        }

        int artW = (int) (worldW / scale), artH = (int) (worldH / scale);
        int count = Math.max(1, (artW * artH) / AREA_PER_PUDDLE);
        for (int i = 0; i < count; i++) {
            puddles.add(makePuddle(artW, artH));
        }
    }

    public void spawnFootRipple(float worldX, float worldY) {
        int half = RIPPLE_SIZE / 2;
        // snap to the art-pixel grid so the ring stays crisp
        float cx = MathUtils.floor(worldX / scale) * scale;
        float cy = MathUtils.floor(worldY / scale) * scale;
        Ripple r = new Ripple();
        r.x = cx - half * scale;
        r.y = cy - half * scale;
        r.maxFrame = FOOT_RIPPLE_MAX_FRAME;
        r.maxAlpha = FOOT_RIPPLE_ALPHA;
        ripples.add(r);
    }


    public void update(float delta) {
        time += delta;

        int half = RIPPLE_SIZE / 2;
        for (Puddle p : puddles) {
            if (p.spawnPoints.size == 0) continue;
            p.nextRipple -= delta;
            if (p.nextRipple <= 0) {
                p.nextRipple = randRange(RIPPLE_MIN_DELAY, RIPPLE_MAX_DELAY);
                int[] sp = p.spawnPoints.get(rng.nextInt(p.spawnPoints.size));
                Ripple r = new Ripple();
                r.x = p.x + (sp[0] - half) * scale;
                r.y = p.y + (p.h - 1 - sp[1] - half) * scale;
                r.maxFrame = Math.min(RIPPLE_FRAMES - 1, sp[2]);
                r.maxAlpha = 0.75f;
                ripples.add(r);
            }
        }

        for (int i = ripples.size - 1; i >= 0; i--) {
            Ripple r = ripples.get(i);
            r.age += delta;
            if (r.age >= (r.maxFrame + 1) * RIPPLE_FRAME_TIME) ripples.removeIndex(i);
        }
    }

    public void draw(SpriteBatch batch) {
        int srcW = (int) Math.ceil(worldW / scale), srcH = (int) Math.ceil(worldH / scale);
        batch.draw(groundTex, 0, 0, srcW * scale, srcH * scale, 0, 0, srcW, srcH, false, false);

        for (Puddle p : puddles) {
            batch.draw(p.water, p.x, p.y, p.w * scale, p.h * scale);
            float a = 0.35f + 0.35f * MathUtils.sin(time * p.glintSpeed + p.glintPhase);
            batch.setColor(1f, 1f, 1f, a);
            batch.draw(p.glint, p.x, p.y, p.w * scale, p.h * scale);
            batch.setColor(Color.WHITE);
        }

        for (Ripple r : ripples) {
            int frame = Math.min((int) (r.age / RIPPLE_FRAME_TIME), r.maxFrame);
            float alpha = r.maxAlpha * (1f - frame / (float) (r.maxFrame + 1));
            batch.setColor(0.75f, 0.85f, 1f, alpha);
            batch.draw(rippleFrames[frame], r.x, r.y, RIPPLE_SIZE * scale, RIPPLE_SIZE * scale);
        }
        batch.setColor(Color.WHITE);
    }

    //generation

    private Texture makeGround() {
        Pixmap pm = new Pixmap(TILE, TILE, Pixmap.Format.RGBA8888);

        int patchCount = 7;
        float[][] patches = new float[patchCount][3];
        for (float[] pt : patches) {
            pt[0] = rng.nextFloat() * TILE;
            pt[1] = rng.nextFloat() * TILE;
            pt[2] = 5 + rng.nextFloat() * 10;
        }

        for (int y = 0; y < TILE; y++) {
            for (int x = 0; x < TILE; x++) {
                float shade = 0;
                for (float[] pt : patches) {
                    float dx = wrapDist(x - pt[0]), dy = wrapDist(y - pt[1]);
                    if (dx * dx + dy * dy < pt[2] * pt[2]) shade -= 0.022f;
                }
                float n = (rng.nextFloat() - 0.5f) * 0.03f;
                float r = 0.15f + shade + n, g = 0.16f + shade + n, b = 0.20f + shade + n;
                if (rng.nextFloat() < 0.012f) { r += 0.07f; g += 0.08f; b += 0.10f; }
                pm.drawPixel(x, y, Color.rgba8888(clamp(r), clamp(g), clamp(b), 1f));
            }
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    private Puddle makePuddle(int artW, int artH) {
        Puddle p = new Puddle();
        p.w = 14 + rng.nextInt(22);
        p.h = 8 + rng.nextInt(14);
        int w = p.w, h = p.h;

        boolean[][] in = new boolean[w][h];
        int blobs = 2 + rng.nextInt(3);
        for (int b = 0; b < blobs; b++) {
            float cx = w * (0.3f + 0.4f * rng.nextFloat());
            float cy = h * (0.3f + 0.4f * rng.nextFloat());
            float rx = w * (0.22f + 0.2f * rng.nextFloat());
            float ry = h * (0.22f + 0.2f * rng.nextFloat());
            for (int x = 0; x < w; x++) {
                for (int y = 0; y < h; y++) {
                    float dx = (x + 0.5f - cx) / rx, dy = (y + 0.5f - cy) / ry;
                    if (dx * dx + dy * dy <= 1f) in[x][y] = true;
                }
            }
        }

        boolean[][] water = new boolean[w][h];
        for (int x = 0; x < w; x++)
            for (int y = 0; y < h; y++)
                water[x][y] = in[x][y] && get(in, x - 1, y) && get(in, x + 1, y)
                        && get(in, x, y - 1) && get(in, x, y + 1);

        Pixmap waterPm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        Pixmap glintPm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        waterPm.setBlending(Pixmap.Blending.None);
        glintPm.setBlending(Pixmap.Blending.None);
        waterPm.setColor(0, 0, 0, 0);
        waterPm.fill();
        glintPm.setColor(0, 0, 0, 0);
        glintPm.fill();

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (!in[x][y]) continue;
                if (!water[x][y]) {
                    waterPm.drawPixel(x, y, Color.rgba8888(0.10f, 0.11f, 0.14f, 1f));
                } else {
                    int band = Math.min(2, (int) (3f * y / h));
                    float[][] bands = {
                            {0.27f, 0.33f, 0.43f},
                            {0.22f, 0.27f, 0.36f},
                            {0.18f, 0.22f, 0.30f}};
                    float[] c = bands[band];
                    waterPm.drawPixel(x, y, Color.rgba8888(c[0], c[1], c[2], 0.92f));
                }
            }
        }

        for (int attempt = 0, made = 0; attempt < 40 && made < 2; attempt++) {
            int gx = 1 + rng.nextInt(Math.max(1, w - 2));
            int gy = 1 + rng.nextInt(Math.max(1, h / 2));
            int len = made == 0 ? 2 + rng.nextInt(3) : 1;
            boolean ok = true;
            for (int i = 0; i < len; i++) ok &= get(water, gx + i, gy);
            if (!ok) continue;
            for (int i = 0; i < len; i++) glintPm.drawPixel(gx + i, gy, Color.rgba8888(0.85f, 0.92f, 1f, 1f));
            made++;
        }

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (!water[x][y]) continue;
                int room = room(water, x, y);
                if (room >= 2) p.spawnPoints.add(new int[]{x, y, room});
            }
        }

        p.water = new Texture(waterPm);
        p.glint = new Texture(glintPm);
        waterPm.dispose();
        glintPm.dispose();

        p.x = scale * rng.nextInt(Math.max(1, artW - w));
        p.y = scale * rng.nextInt(Math.max(1, artH - h));
        p.glintPhase = rng.nextFloat() * MathUtils.PI2;
        p.glintSpeed = 0.8f + rng.nextFloat() * 1.2f;
        p.nextRipple = rng.nextFloat() * RIPPLE_MAX_DELAY;
        return p;
    }

    private Texture makeRippleSheet() {
        Pixmap pm = new Pixmap(RIPPLE_SIZE * RIPPLE_FRAMES, RIPPLE_SIZE, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        pm.setColor(0, 0, 0, 0);
        pm.fill();
        pm.setColor(1, 1, 1, 1);
        int c = RIPPLE_SIZE / 2;
        for (int i = 0; i < RIPPLE_FRAMES; i++) {
            int cx = i * RIPPLE_SIZE + c;
            if (i == 0) pm.drawPixel(cx, c);
            else pm.drawCircle(cx, c, i);
        }
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    //helpers

    private int room(boolean[][] water, int x, int y) {
        int k = 0;
        while (k < RIPPLE_FRAMES) {
            int n = k + 1;
            for (int i = -n; i <= n; i++) {
                if (!get(water, x + i, y - n) || !get(water, x + i, y + n)
                        || !get(water, x - n, y + i) || !get(water, x + n, y + i)) {
                    return k;
                }
            }
            k = n;
        }
        return k;
    }

    private static boolean get(boolean[][] a, int x, int y) {
        return x >= 0 && y >= 0 && x < a.length && y < a[0].length && a[x][y];
    }

    private static float wrapDist(float d) {
        d = Math.abs(d);
        return Math.min(d, TILE - d);
    }

    private static float clamp(float v) {
        return MathUtils.clamp(v, 0f, 1f);
    }

    private float randRange(float min, float max) {
        return min + rng.nextFloat() * (max - min);
    }

    @Override
    public void dispose() {
        groundTex.dispose();
        rippleSheet.dispose();
        for (Puddle p : puddles) {
            p.water.dispose();
            p.glint.dispose();
        }
    }
}