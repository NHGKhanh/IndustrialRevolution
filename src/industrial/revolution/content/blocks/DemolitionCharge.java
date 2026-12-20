
package industrial.revolution.content.blocks;

import arc.Events;
import arc.graphics.Color;
import arc.math.geom.Geometry;
import arc.util.Log;
import arc.util.Time;

import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.gen.Building;
import mindustry.gen.Call;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.ui.Fonts;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.BuildVisibility;

public class DemolitionCharge {

    public static DemolitionChargeBlock demolitionCharge;

    private static final float timerBreak = 180f;
    private static final int maxsize = 1;

    // =================================
    // LẤY ITEM HJSON
    // =================================

    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                "Demolition Charge cannot find item: " + id
            );
        }

        return item;
    }

    // =================================
    // BLOCK RIÊNG
    // =================================

    public static class DemolitionChargeBlock extends Block {

        public DemolitionChargeBlock(String name) {
            super(name);

            size = 1;
            category = Category.effect;

            buildVisibility = BuildVisibility.shown;
            rotate = true;
            drawArrow = false;

            update = true;
            solid = true;
            destructible = true;
            rebuildable = false;

            buildTime = 0.25f * 60f;

            buildType = DemolitionChargeBuild::new;
        }

        // =================================
        // CHI PHÍ XÂY DỰNG
        // =================================

        @Override
        public void init() {

            Item clusterExplosive = getItem("cluster-explosive");

            requirements(Category.effect, ItemStack.with(
                clusterExplosive, 2
            ));

            super.init();
        }

        // =================================
        // VẼ PHẠM VI ĐẶT
        // =================================

        @Override
        public void drawPlace(int x, int y, int rotation, boolean valid) {
            super.drawPlace(x, y, rotation, valid);

            float wx = x * Vars.tilesize + offset;
            float wy = y * Vars.tilesize + offset;

            float len = Vars.tilesize * maxsize;

            arc.util.Tmp.r1.setCentered(
                wx, wy, maxsize * Vars.tilesize
            );

            arc.util.Tmp.r1.x += Geometry.d4x[rotation] * len;
            arc.util.Tmp.r1.y += Geometry.d4y[rotation] * len;

            Drawf.dashRect(
                valid ? Pal.accent : Pal.remove,
                arc.util.Tmp.r1
            );
        }

        // =================================
        // BUILD
        // =================================

        public class DemolitionChargeBuild extends Building {

            private float timer = 0f;

            @Override
            public void updateTile() {
                bk();
            }

            private void bk() {
                Tile tile = Vars.world.tile(
                    tileX() + Geometry.d4x[rotation],
                    tileY() + Geometry.d4y[rotation]
                );

                if (tile != null
                    && tile.block() != null
                    && tile.build == null
                    && tile.block().solid
                    && !tile.block().breakable
                    && tile.block().size <= maxsize) {

                    timer += Time.delta;

                    if (timer >= timerBreak) {
                        Call.removeTile(tile);
                        kill();
                    }
                }
            }

            @Override
            public void draw() {
                super.draw();

                int seconds = (int)Math.ceil(
                    (timerBreak - timer) / 60f
                );

                String text = "|" + seconds + "|";

                Fonts.def.draw(
                    text,
                    x,
                    y,
                    Color.red,
                    0.35f,
                    true,
                    arc.util.Align.center
                );
            }
        }
    }

    // =================================
    // LOAD
    // =================================

    public static void load() {

        demolitionCharge = new DemolitionChargeBlock(
            "demolition-charge"
        );

        // =================================
        // RESEARCH: SAU ILLUMINATOR
        // =================================

        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = Blocks.illuminator.techNode;

            if (parent == null) {
                Log.warn(
                    "Demolition Charge: Illuminator tech node not found."
                );
                return;
            }

            ItemStack[] researchCost = ItemStack.with(
                Items.surgeAlloy, 500,
                Items.phaseFabric, 500
            );

            TechNode node = TechTree.node(
                demolitionCharge,
                researchCost,
                () -> {}
            );

            node.parent = parent;
            parent.children.add(node);
        });
    }
}
