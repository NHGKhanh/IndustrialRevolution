package industrial.revolution.content.blocks;

import arc.graphics.Color;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.entities.Mover;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.draw.DrawTurret;
import mindustry.gen.Sounds;
import industrial.revolution.content.IDSounds;

public class Mauser {

    public static ItemTurret mauser;

    // Lấy vật phẩm HJSON sau khi content đã được nạp.
    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                    "Mauser cannot find item: " + id);
        }

        return item;
    }

    public static class MauserTurret extends ItemTurret {

        public MauserTurret(String name) {
            super(name);

            buildType = MauserBuild::new;
        }

        @Override
        public void init() {

            Item steel = getItem("steel");

            Item standardAmmo = getItem("standard-ammo");
            Item heAmmo = getItem("he-ammo");
            Item apcrAmmo = getItem("apcr-ammo");

            // Chi phí xây dựng
            requirements(Category.turret, ItemStack.with(
                    Items.copper, 25,
                    Items.silicon,50,
                    Items.lead, 25,
                    steel, 25));

            // --------------------------------
            // STANDARD AMMO
            // --------------------------------

            BasicBulletType standard = new BasicBulletType(15f, 7f) {
                {
                    lifetime = 240f/speed;

                    width = 3f;
                    height = 6f;

                    ammoMultiplier = 6f;

                    frontColor = Color.valueOf("47ff8c");
                    backColor = Color.valueOf("b0ffce");
                    hitColor = backColor;

                    
                    
                    hitEffect = Fx.hitBulletColor;
                    

                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // --------------------------------
            // HE AMMO
            // --------------------------------

            BasicBulletType he = new BasicBulletType(15f, 4f) {
                {
                    lifetime = 240f/speed;

                    width = 3f;
                    height = 6f;

                    ammoMultiplier = 6f;

                    splashDamage = 6.5f;
                    splashDamageRadius = 16f;

                    fragBullets = 3;
                    fragBullet = new BasicBulletType(3f, 3f) {
                        {
                            lifetime = 12f;
                            width = 4f;
                            height = 5f;
                        }
                    };

                    frontColor = Color.valueOf("ff3e00");
                    backColor = Color.valueOf("ff906d");
                    hitColor = backColor;

                    
                    

                    hitSound = Sounds.explosionDull;
                    hitSoundVolume = 1f;

                    hitEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // --------------------------------
            // APCR AMMO
            // --------------------------------

            BasicBulletType apcr = new BasicBulletType(15f, 12f) {
                {
                    // Tầm cơ bản 240 + 32 đơn vị (4 tiles)
                    rangeChange = 4f * 8f;
                    lifetime = (240f + rangeChange) / 15f;

                    width = 2.5f;
                    height = 8f;

                    ammoMultiplier = 6f;

                    pierce = true;
                    pierceCap = 4;

                    frontColor = Color.valueOf("60b5ff");
                    backColor = Color.valueOf("8bc9ff");
                    hitColor = backColor;

                    
                    

                    armorMultiplier = 1f;
                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // Đăng ký ba loại đạn
            ammo(
                    standardAmmo, standard,
                    heAmmo, he,
                    apcrAmmo, apcr);

            super.init();
        }

        // Tùy chỉnh vị trí nhả vỏ đạn.
        public class MauserBuild extends ItemTurretBuild {

            @Override
            protected void bullet(
                    BulletType type,
                    float xOffset,
                    float yOffset,
                    float angleOffset,
                    Mover mover) {
                boolean canEject = !dead && (consumeAmmoOnce || hasAmmo());

                super.bullet(
                        type,
                        xOffset,
                        yOffset,
                        angleOffset,
                        mover);

                if (canEject) {

                    // Vị trí thoát vỏ: tâm súng
                    float ejectX = x;
                    float ejectY = y;

                    Fx.casing1.at(ejectX, ejectY, rotation);
                }
            }
        }
    }

    public static void load() {

        mauser = new MauserTurret("mauser") {
            {

                // Kích thước và độ bền
                size = 2;
                health = 800;

                // Thời gian xây: 1,5 giây = 90 ticks
                buildTime = 90f;

                // Hiển thị
                requirements(Category.turret, ItemStack.with(
                        Items.copper, 25,
                        Items.silicon, 50,
                        Items.titanium, 25,
                        Items.lead, 25));

                // Hai sprite: mauser và mauser-base
                drawer = new DrawTurret();

                // Tầm bắn và vận hành
                range = 240f;
                consumeAmmoOnce = false;
                outlineIcon = false;
                maxAmmo = 90;
                rotateSpeed = 7f;
                inaccuracy = 2f;
                shootCone = 45f;
                // 1700 viên/phút
                reload = 3600f / 1700f;

                targetAir = true;
                targetGround = true;

                // Giật lùi toàn bộ thân súng
                recoil = 1.5f;
                recoilTime = 3f;

                // Âm thanh
                shootSound = IDSounds.mauser;
                shootSoundVolume = 0.75f;

                // Vỏ đạn được gọi thủ công tại tọa độ tùy chỉnh
                ammoUseEffect = Fx.none;

                // Một viên mỗi lần bắn, một nòng chính giữa
                shootX = 0f;
            }
        };

        // --------------------------------
        // RESEARCH: SAU SCATTER
        // --------------------------------

    }
}
