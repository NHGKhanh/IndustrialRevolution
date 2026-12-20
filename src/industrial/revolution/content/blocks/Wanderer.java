package industrial.revolution.content.blocks;
import mindustry.gen.Sounds;
import arc.graphics.Color;
import industrial.revolution.content.IDSounds;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.effect.ExplosionEffect;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.draw.DrawTurret;
import mindustry.world.blocks.defense.turrets.PowerTurret;

public class Wanderer {

    public static PowerTurret wanderer;

    // Lấy vật phẩm đã khai báo bằng HJSON.
    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException("Wanderer cannot find item: " + id);
        }

        return item;
    }

    // Turret riêng để thiết lập Steel trong init().
    public static class WandererTurret extends PowerTurret {

        public WandererTurret(String name) {
            super(name);
        }

        @Override
        public void init() {
            Item steel = getItem("steel");

            requirements(Category.turret, ItemStack.with(
                Items.silicon, 220,
                Items.surgeAlloy, 110,
                steel, 130
            ));

            super.init();
        }
    }

    public static void load() {

        wanderer = new WandererTurret("wanderer") {{
            size = 3;
            health = 1450;
            targetAir = false;
            targetGround = true;
            recoil = 3;
            recoilTime = 20;
            buildTime = 240f;

            // Hiệu ứng nhiệt khi bắn
            drawer = new DrawTurret();
            heatColor = Color.valueOf("FFE66D");

            shootSound = IDSounds.boom;
            shootSoundVolume = 1.5f;
            shake = 2f;
            inaccuracy = 3;
            
            reload = 45;
            rotateSpeed = 6;
            range = 240;

            consumePower(11f);
            coolant = consumeCoolant(0.3f);

            shootType = new BasicBulletType(8, 220) {{
                lifetime = 30f;

                scaledSplashDamage = true;
                splashDamage = 60f;
                splashDamageRadius = 28f;

                
                
                shieldDamageMultiplier = 1.5f;

                frontColor = Color.white;
                trailColor = backColor = lightningColor = Color.valueOf("FFE66D");

                trailWidth = 1.2f;
                trailLength = 16;

                width = 6;
                height = 35;

                hitColor = Pal.lightPyraFlame;

                shootEffect = Fx.shootBigColor;
                smokeEffect = Fx.bigShockwave;
                hitSound = Sounds.explosionTitan;
                hitSoundVolume = 1.5f;

                hitEffect = new ExplosionEffect() {{
                    sparks = 12;
                    sparkLen = 15;
                    sparkStroke = 3;
                    sparkRad = 53;
                    sparkColor = Color.valueOf("FFE66D");

                    smokes = 5;
                    smokeSize = 9;
                    smokeRad = 48;
                    smokeColor = Color.valueOf("FFE66D").cpy().a(0.4f);

                    lifetime = 35;
                    waveRad = 44;
                    waveLife = 25;
                    waveStroke = 3;
                    waveColor = Color.valueOf("FFE66D");
                }};

                despawnEffect = Fx.none;
            }};
        }};
    }
}
