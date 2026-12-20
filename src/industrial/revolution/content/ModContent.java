package industrial.revolution.content;
import industrial.revolution.content.blocks.Mauser;
import industrial.revolution.content.blocks.ModBlocks;
import industrial.revolution.content.blocks.Minigun;
import industrial.revolution.content.blocks.Wanderer;
import industrial.revolution.content.blocks.Puma;
import industrial.revolution.content.blocks.TestGun;
import industrial.revolution.content.blocks.ZU232;
import industrial.revolution.content.blocks.Oerlikon;
import industrial.revolution.content.blocks.Bmpt;
import industrial.revolution.content.blocks.Stryker;
import industrial.revolution.content.blocks.Kortik;
import industrial.revolution.content.blocks.AK130;
import industrial.revolution.content.blocks.IronDome;
import industrial.revolution.content.blocks.MiniOverdrive;
import industrial.revolution.content.blocks.DemolitionCharge;
public class ModContent {

    public static void load() {
        IDSounds.load();

        IRStatusEffects.load();
        ModBlocks.load();
        Minigun.load();
        Wanderer.load();
        TestGun.load();
        Mauser.load();
        Puma.load();
        ZU232.load();
        Oerlikon.load();
        Bmpt.load();
        Stryker.load();
        Kortik.load();
        AK130.load();
        IronDome.load();
        MiniOverdrive.load();
        DemolitionCharge.load();
    }
}