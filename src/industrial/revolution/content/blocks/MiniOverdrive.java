
package industrial.revolution.content.blocks;

import arc.Events;
import arc.util.Log;

import mindustry.content.Blocks;

import mindustry.content.TechTree.TechNode;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.type.ItemStack;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.blocks.defense.OverdriveProjector;

import java.util.Arrays;

public class MiniOverdrive {

    public static Block miniOverdrive;

    // Nhân chi phí với 0.75, làm tròn xuống
    private static ItemStack[] scaleCost(ItemStack[] original) {
        return Arrays.stream(original)
            .map(stack -> new ItemStack(
                stack.item,
                (int)(stack.amount * 0.75f)
            ))
            .filter(stack -> stack.amount > 0)
            .toArray(ItemStack[]::new);
    }

    public static void load() {

        miniOverdrive = new OverdriveProjector("mini-overdrive") {{
            health = 250;
            size = 1;
            buildTime = 60f;

            range = 48f;
            speedBoost = 1.3f;

            hasBoost = false;
            hasItems = false;

            consumePower(2f);

            // Chi phí xây dựng bằng 75% Overdrive Projector
            requirements(
                Category.effect,
                scaleCost(Blocks.overdriveProjector.requirements)
            );
        }};

        // Nghiên cứu sau Overdrive Projector
        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = Blocks.overdriveProjector.techNode;

            if (parent == null) {
                Log.warn("Mini Overdrive: Overdrive Projector tech node not found.");
                return;
            }

            // Chi phí nghiên cứu bằng 75% Overdrive Projector
            ItemStack[] researchCost = scaleCost(parent.requirements);

            new TechNode(parent, miniOverdrive, researchCost);
        });
    }
}
