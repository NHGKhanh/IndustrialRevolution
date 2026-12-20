package industrial.revolution.content.draw;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Tmp;

import mindustry.entities.part.DrawPart;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.blocks.defense.turrets.Turret.TurretBuild;
import mindustry.world.draw.DrawTurret;

/**
 * Turret drawer with this order: bottom -> liquid -> body (no drop shadow).
 * Sprite names (block name = "my-turret"):
 *   my-turret-bottom.png : bottom (static)
 *   my-turret-liquid.png : liquid (draw it WHITE, the game tints it with the liquid color)
 *   my-turret.png        : body (leave transparent windows where the liquid shows)
 */
public class DrawTurretLiquidUnder extends DrawTurret {

    /**
     * Multiplies the liquid opacity. 1 = opacity equals how full the tank is.
     * Use a higher value (e.g. 4) so the liquid color is strong even when the tank is only partly full.
     */
    public float liquidBoost = 1f;

    /** Debug: draw the liquid ABOVE the body. If the liquid then looks right, the body is covering it. */
    public boolean liquidOnTop = false;

    @Override
    public void load(Block block) {
        super.load(block);

        // Use "<name>-bottom" as the base layer when it exists
        TextureRegion bottom = Core.atlas.find(block.name + "-bottom");
        if (bottom.found()) {
            base = bottom;
        }
    }

    /** Same as DrawTurret.draw but WITHOUT the drop shadow. */
    @Override
    public void draw(Building build) {
        Turret turret = (Turret) build.block;
        TurretBuild tb = (TurretBuild) build;

        Draw.rect(base, build.x, build.y);
        Draw.color();

        Draw.z(turretLayer);

        drawTurret(turret, tb);
        drawHeat(turret, tb);

        if (parts.size > 0) {
            if (outline.found()) {
                // draw outline under everything when parts are involved
                Draw.z(turretLayer - 0.01f);
                Draw.rect(outline, build.x + tb.recoilOffset.x, build.y + tb.recoilOffset.y, tb.drawrot());
                Draw.z(turretLayer);
            }

            float progress = tb.progress();

            var params = DrawPart.params.set(build.warmup(), 1f - progress, 1f - progress, tb.heat, tb.curRecoil,
                    tb.charge, tb.x + tb.recoilOffset.x, tb.y + tb.recoilOffset.y, tb.rotation);

            for (var part : parts) {
                params.setRecoil(part.recoilIndex >= 0 && tb.curRecoils != null ? tb.curRecoils[part.recoilIndex]
                        : tb.curRecoil);
                part.draw(params);
            }
        }

        if (ammoParts.size > 0 && tb.getAmmoContent() != null) {
            float progress = tb.progress();
            var params = DrawPart.params.set(build.warmup(), 1f - progress, 1f - progress, tb.heat, tb.curRecoil,
                    tb.charge, tb.x + tb.recoilOffset.x, tb.y + tb.recoilOffset.y, tb.rotation);

            var ammo = ammoParts.get(tb.getAmmoContent());
            if (ammo != null) {
                for (var part : ammo) {
                    params.setRecoil(part.recoilIndex >= 0 && tb.curRecoils != null ? tb.curRecoils[part.recoilIndex]
                            : tb.curRecoil);
                    part.draw(params);
                }
            }
        }
    }

    @Override
    public void drawTurret(Turret block, TurretBuild build) {
        float dx = build.x + build.recoilOffset.x;
        float dy = build.y + build.recoilOffset.y;

        // 1) Liquid first (under the body); color follows the liquid inside
        if (!liquidOnTop) {
            drawLiquidLayer(block, build, dx, dy);
        }

        // 2) Body on top of the liquid
        if (block.region.found()) {
            Draw.rect(block.region, dx, dy, build.drawrot());
        }

        // (debug) liquid above the body
        if (liquidOnTop) {
            drawLiquidLayer(block, build, dx, dy);
        }

        // 3) Optional top layer
        if (top.found()) {
            Draw.rect(top, dx, dy, build.drawrot());
        }
    }

    private void drawLiquidLayer(Turret block, TurretBuild build, float dx, float dy) {
        if (liquid.found() && build.liquids.current() != null) {
            Liquid toDraw = liquidDraw == null ? build.liquids.current() : liquidDraw;
            Drawf.liquid(liquid, dx, dy,
                    Mathf.clamp(build.liquids.get(toDraw) / block.liquidCapacity * liquidBoost),
                    toDraw.color.write(Tmp.c1).a(1f),
                    build.drawrot());
        }
    }
}