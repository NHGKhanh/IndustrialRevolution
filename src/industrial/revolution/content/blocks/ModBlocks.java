package industrial.revolution.content.blocks;

import arc.Events;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.SectorPresets;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.game.Objectives.SectorComplete;
import mindustry.type.ItemStack;

public class ModBlocks {

    public static UraniumReactor uraniumReactor;
    public static LiquidMassDriver liquidMassDriver;

    public static void load() {
        uraniumReactor = new UraniumReactor("uranium-reactor");
        liquidMassDriver = new LiquidMassDriver("liquid-mass-driver");

        // ===== DÁN ĐOẠN RESEARCH VÀO ĐÂY (cuối hàm load) =====
        Events.on(ContentInitEvent.class, e -> {
            TechNode parent = Blocks.pulseConduit.techNode;
            if (parent == null) {
                Log.warn("LiquidMassDriver: không tìm thấy nút Pulse Conduit trong cây công nghệ");
                return;
            }

            ItemStack[] cost = Blocks.massDriver.techNode != null
                    ? Blocks.massDriver.techNode.requirements
                    : Blocks.massDriver.researchRequirements();

            TechNode node = TechTree.node(
                    liquidMassDriver,
                    cost,
                    Seq.with(new SectorComplete(SectorPresets.tarFields)),
                    () -> {
                    });
            node.parent = parent;
            parent.children.add(node);
        });
        // =====================================================
        Events.on(ContentInitEvent.class, e -> {
            TechNode parent = Blocks.impactReactor.techNode;
            if (parent == null) {
                Log.warn("UraniumReactor: không tìm thấy nút Impact Reactor trong cây công nghệ");
                return;
            }

            // chi phí nghiên cứu của Impact Reactor
            ItemStack[] base = parent.requirements != null
                    ? parent.requirements
                    : Blocks.impactReactor.researchRequirements();

            // nhân đôi từng loại vật phẩm
            ItemStack[] cost = new ItemStack[base.length];
            for (int i = 0; i < base.length; i++) {
                cost[i] = new ItemStack(base[i].item, base[i].amount * 2);
            }

            TechNode node = TechTree.node(uraniumReactor, cost, () -> {
            });
            node.parent = parent;
            parent.children.add(node);
        });
        Events.on(ContentInitEvent.class, e -> {
            TechNode parent = Blocks.scatter.techNode;
            if (parent == null) {
                Log.warn("Mauser: không tìm thấy nút Scatter trong cây công nghệ");
                return;
            }

            ItemStack[] cost = ItemStack.with(
                    Vars.content.item("industrial-revolution-iron"), 300,
                    Items.lead, 300,
                    Items.copper, 300);

            TechNode node = TechTree.node(Mauser.mauser, cost, () -> {
            });
            node.parent = parent;
            parent.children.add(node);
        });
        Events.on(ContentInitEvent.class, e -> {
            TechNode parent = Blocks.lancer.techNode;

            if (parent == null) {
                Log.warn("Wanderer: không tìm thấy nút Lancer trong cây công nghệ");
                return;
            }

            ItemStack[] base = parent.requirements != null
                    ? parent.requirements
                    : Blocks.lancer.researchRequirements();

            ItemStack[] cost = new ItemStack[base.length];

            for (int i = 0; i < base.length; i++) {
                cost[i] = new ItemStack(
                        base[i].item,
                        base[i].amount * 2);
            }

            TechNode node = TechTree.node(Wanderer.wanderer, cost, () -> {
            });
            node.parent = parent;
            parent.children.add(node);
        });
        //=============================================================
        
    }
}