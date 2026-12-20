
package industrial.revolution.content.blocks;

import arc.Events;
import arc.graphics.Color;
import arc.math.Interp;
import arc.util.Log;

import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.entities.effect.ParticleEffect;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.Category;
import mindustry.world.Block;

import java.util.Arrays;

public class IronDome {

    public static Block ironDome;

    // =================================
    // LẤY ITEM
    // =================================

    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                    "Iron Dome cannot find item: " + id);
        }

        return item;
    }

    // =================================
    // LOAD
    // =================================

    public static void load() {

        ironDome = new CustomForceProjector("iron-dome") {

            {
                // =================================
                // THÔNG SỐ CƠ BẢN
                // =================================

                health = 13500;
                armor = 8;
                size = 5;
                buildTime = 720f;

                itemCapacity = 21;
                liquidCapacity = 80;

                // =================================
                // KHIÊN
                // =================================

                shieldHealth = 25000f;
                radius = 360f;

                phaseRadiusBoost = 0f;
                phaseShieldBoost = 15000f;

                // =================================
                // TIÊU THỤ
                // =================================

                consumePower(30f);

                itemConsumer = consumeItem(Items.phaseFabric, 5).boost();

                cooldownNormal = 8f;
                cooldownLiquid = 2.5f;
                cooldownBrokenBase = 5f;
                coolantConsumption = 0.5f;

                // =================================
                // HIỆU ỨNG HẤP THỤ
                // =================================

                absorbEffect = new ParticleEffect() {
                    {
                        particles = 1;
                        length = baseLength = 0;

                        sizeFrom = 5f;
                        lifetime = 180f;

                        sizeInterp = Interp.pow3In;

                        colorFrom = Color.valueOf("2CCDB1");
                        colorTo = Color.valueOf("C4FFDE00");
                    }
                };
            }

            // =================================
            // CHI PHÍ XÂY DỰNG
            // =================================

            @Override
            public void init() {

                Item titanferro = getItem("titanferro");

                requirements(Category.effect, ItemStack.with(
                        Items.silicon, 250,
                        titanferro, 500,
                        Items.surgeAlloy, 300,
                        Items.phaseFabric, 150));

                super.init();
            }
        };

        // =================================
        // RESEARCH: SAU FORCE PROJECTOR
        // =================================

        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = Blocks.forceProjector.techNode;

            if (parent == null) {
                Log.warn("Iron Dome: Force Projector tech node not found.");
                return;
            }

            ItemStack[] cost = Arrays.stream(
                    Blocks.forceProjector.techNode.requirements)
                    .map(stack -> new ItemStack(
                            stack.item,
                            stack.amount * 3))
                    .toArray(ItemStack[]::new);

            // BỔ SUNG CHI PHÍ NGHIÊN CỨU
            cost = Arrays.copyOf(cost, cost.length + 2);

            cost[cost.length - 2] = new ItemStack(
                    getItem("titanferro"), 9000);

            cost[cost.length - 1] = new ItemStack(
                    Items.surgeAlloy, 4500);

            TechNode node = TechTree.node(ironDome, cost, () -> {
            });

            node.parent = parent;
            parent.children.add(node);
        });
    }
}
