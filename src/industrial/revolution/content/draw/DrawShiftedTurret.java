package industrial.revolution.content.draw;

import arc.math.Mathf;

import mindustry.gen.Building;
import mindustry.world.blocks.defense.turrets.Turret.TurretBuild;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawMulti;

/**
 * The turret rotates around the CENTER of the base (the block center, as usual), but the
 * turret sprite is pushed forward along the barrel direction by 'offset'.
 *
 * Use it when your turret image has its own rotation point BELOW the image center:
 * pushing the image forward by 'offset' puts that point exactly on the base center.
 *
 * Java:  drawer = new DrawShiftedTurret(4f, new DrawTurret());
 * HJSON: drawer: {
 *            type: industrial.revolution.content.draw.DrawShiftedTurret
 *            offset: 4
 *            drawers: [ DrawTurret ]
 *        }
 */
public class DrawShiftedTurret extends DrawMulti {

    /**
     * Distance (world units, 8 = one tile) the turret sprite is pushed forward.
     * In pixels (32 px per tile): offset = pixels / 4.
     */
    public float offset = 0f;

    /** Needed by HJSON. */
    public DrawShiftedTurret() {
    }

    /** For Java. */
    public DrawShiftedTurret(float offset, DrawBlock... drawers) {
        super(drawers);
        this.offset = offset;
    }

    @Override
    public void draw(Building build) {
        if (!(build instanceof TurretBuild tb) || offset == 0f) {
            super.draw(build);
            return;
        }

        // Forward direction of the barrel
        float ox = Mathf.cosDeg(tb.rotation) * offset;
        float oy = Mathf.sinDeg(tb.rotation) * offset;

        // DrawTurret draws every rotating sprite at (x + recoilOffset), so shift recoilOffset
        // while drawing. The static base is drawn at (x, y) and is not affected.
        tb.recoilOffset.add(ox, oy);
        try {
            super.draw(build);
        } finally {
            tb.recoilOffset.sub(ox, oy);
        }
    }
}
