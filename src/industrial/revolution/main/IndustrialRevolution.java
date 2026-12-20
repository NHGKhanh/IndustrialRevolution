package industrial.revolution.main;

import mindustry.mod.Mod;
import industrial.revolution.content.ModContent;
import industrial.revolution.content.OreGeneration;

public class IndustrialRevolution extends Mod {

    @Override
    public void loadContent() {
        ModContent.load();
        OreGeneration.load();
    }
}