package industrial.revolution.content;

import arc.audio.Sound;
import mindustry.Vars;

public class IDSounds {
    public static Sound boom;
    public static Sound explosionbig;
    public static Sound flying;
    public static Sound hugeExplosion;
    public static Sound laser;
    public static Sound missileX;
    public static Sound release;
    public static Sound mauser;
    public static Sound puma;
    public static Sound bmpt;
    public static Sound kortik;
    public static Sound zu232;
    public static Sound stryker;
    public static Sound ac13025mm;
    public static Sound ak130;
    public static Sound ak176;
    public static Sound bmpt2;
    public static Sound btr80;
    public static Sound oerlikon;
    public static Sound ataka;
    public static Sound atakaHit;
    public static Sound a2s38;
    public static Sound a57mm;

    public static void load() {
        boom = Vars.tree.loadSound("boom");
        explosionbig = Vars.tree.loadSound("explosionbig");
        flying = Vars.tree.loadSound("flying");
        hugeExplosion = Vars.tree.loadSound("hugeExplosion");
        laser = Vars.tree.loadSound("laser");
        missileX = Vars.tree.loadSound("missileX");
        release = Vars.tree.loadSound("release");
        mauser = Vars.tree.loadSound("mauser");
        puma = Vars.tree.loadSound("puma");
        bmpt = Vars.tree.loadSound("bmpt");
        kortik = Vars.tree.loadSound("kortik");
        zu232 = Vars.tree.loadSound("zu232");
        stryker = Vars.tree.loadSound("stryker"); // 0.4/s
        ac13025mm = Vars.tree.loadSound("ac13025mm"); // 3.25/s
        ak130 = Vars.tree.loadSound("ak130"); // 1.3333/s
        ak176 = Vars.tree.loadSound("ak176"); // 3.33/s volume 1.5
        bmpt2 = Vars.tree.loadSound("bmpt2"); // 10/s 
        btr80 = Vars.tree.loadSound("btr80"); // 6.6666/s
        ataka = Vars.tree.loadSound("ataka"); 
        oerlikon = Vars.tree.loadSound("oerlikon"); 
        atakaHit = Vars.tree.loadSound("atakaHit");
        a2s38 = Vars.tree.loadSound("a2s38");
        a57mm = Vars.tree.loadSound("a57mm");
    }
}