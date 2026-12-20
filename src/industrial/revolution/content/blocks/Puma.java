package industrial.revolution.content.blocks;

import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.math.Angles;
import arc.util.Log;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.pattern.ShootPattern;

import mindustry.game.EventType.ContentInitEvent;
import mindustry.gen.Sounds;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.draw.DrawTurret;
import industrial.revolution.content.IDSounds;
import industrial.revolution.content.IRStatusEffects;
import industrial.revolution.content.ModBullets;

public class Puma {

    public static ItemTurret puma;

    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException("Puma cannot find item: " + id);
        }

        return item;
    }

    public static class PumaTurret extends ItemTurret {

        public PumaTurret(String name) {
            super(name);

            buildType = PumaBuild::new;

            // 50 điện/giây, chỉ khi bắt đầu hoặc đang bắn một loạt.
            consumePowerCond(50f / 60f, (PumaBuild build) -> build.queuedBullets > 0 ||
                    (build.isShooting()
                            && build.reloadCounter >= reload
                            && build.ammo.size > 0
                            && build.ammo.peek().amount >= 6
                            && Angles.angleDist(
                                    build.rotation,
                                    Angles.angle(
                                            build.x,
                                            build.y,
                                            build.targetPos.x,
                                            build.targetPos.y)) <= shootCone));
        }

        @Override
        public void load() {
            super.load();

            if (!Core.atlas.isFound(region)) {
                Log.warn("PUMA MISSING: " + name);
            }

            if (!Core.atlas.has(name + "-base")) {
                Log.warn("PUMA MISSING: " + name + "-base");
            }

            if (!Core.atlas.has(name + "-barrel")) {
                Log.warn("PUMA MISSING: " + name + "-barrel");
            }
        }

        @Override
        public void init() {

            Item steel = getItem("steel");

            Item standardAmmo = getItem("standard-ammo");
            Item heAmmo = getItem("he-ammo");
            Item apcrAmmo = getItem("apcr-ammo");
            Item duAmmo = getItem("depleted-uranium-ammo");

            // Build cost giống Minigun
            requirements(Category.turret, ItemStack.with(
                    Items.copper, 130,
                    Items.metaglass, 30,
                    Items.graphite, 80,
                    steel, 85));

            // Build time dài hơn Minigun 90 ticks
            buildTime = Minigun.minigun.buildTime + 90f;

            // --------------------------------
            // STANDARD AMMO (303.75 DPS | Tầm bắn 36 ô = 288f)
            // --------------------------------
            BasicBulletType standard = new BasicBulletType(9f, 67.5f) {
                {
                    lifetime = 288f / speed;
                    width = 7f;
                    height = 10f;
                    ammoMultiplier = 6f;

                    frontColor = Color.valueOf("47ff8c");
                    backColor = Color.valueOf("b0ffce");
                    hitColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;

                    trailLength = 1;
                    trailWidth = 0.6f;
                    trailColor = backColor;

                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // --------------------------------
            // HE AMMO (337.5 DPS + Mảnh vỡ | Tầm bắn 36 ô = 288f)
            // --------------------------------
            BasicBulletType he = new BasicBulletType(9f, 38f) {
                { // Giảm từ 50f xuống 35f để không đè bẹp đạn APCR/DU
                    lifetime = 288f / speed;
                    width = 7f;
                    height = 10f;
                    ammoMultiplier = 6f;

                    splashDamage = 55f;
                    splashDamageRadius = 32f; // Bán kính nổ 4.0 ô

                    fragBullets = 6; 
                    fragBullet = new BasicBulletType(3f, 6f) {
                        {
                            lifetime = 12f;
                            width = 4f;
                            height = 5f;
                        }
                    };

                    frontColor = Color.valueOf("ff3e00");
                    backColor = Color.valueOf("ff906d");
                    hitColor = backColor;

                    hitSound = Sounds.explosionArtillery;
                    hitSoundVolume = 0.65f;

                    trailLength = 1;
                    trailWidth = 0.6f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // --------------------------------
            // APCR AMMO (405 DPS | Tầm bắn 36 + 8 = 44 ô = 352f)
            // --------------------------------
            BasicBulletType apcr = new BasicBulletType(12f, 130f) {
                {
                    rangeChange = 8f * 8f;
                    lifetime = (288f + rangeChange) / speed;
                    width = 7f;
                    height = 10f;
                    ammoMultiplier = 6f;

                    pierce = true;
                    pierceCap = 4;
                    armorMultiplier = 1f;

                    frontColor = Color.valueOf("60b5ff");
                    backColor = Color.valueOf("8bc9ff");
                    hitColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;

                    trailLength = 1;
                    trailWidth = 0.6f;
                    trailColor = backColor;

                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // --------------------------------
            // DEPLETED URANIUM AMMO (472.5 DPS + Phóng xạ & Giảm tốc | Tầm bắn 36 ô = 288f)
            // --------------------------------
            ModBullets.MultiStatusBulletType du = new ModBullets.MultiStatusBulletType() {
                {
                    speed = 9f;
                    damage = 120f;
                    lifetime = 288f / speed; // Đồng bộ tầm bắn 288f (36 ô) giống 3 loại đạn trên
                    width = 7f;
                    height = 10f;
                    ammoMultiplier = 6f;

                    statusChance = 1f;
                    customStatusChance = 1f;

                    // Phóng xạ: 2 DPS trong 5 giây
                    addRadiation("puma-du-radiation", 2f, 60f * 5f);

                    // Giảm tốc độ di chuyển và tốc độ tấn công
                    addStatus(IRStatusEffects.depletedUraniumWeakening, 60f * 2f);

                    frontColor = Color.valueOf("f9ff5a");
                    backColor = Color.valueOf("fcffb2");
                    hitColor = backColor;

                    trailLength = 1;
                    trailWidth = 0.6f;
                    trailColor = backColor;

                    despawnEffect = Fx.hitBulletColor;
                    hitEffect = Fx.hitBulletBig;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // Đăng ký đạn trước super.init()
            ammo(
                    standardAmmo, standard,
                    heAmmo, he,
                    apcrAmmo, apcr,
                    duAmmo, du);

            super.init();
        }

        public class PumaBuild extends ItemTurretBuild {

            // Chỉ bắt đầu một loạt khi cùng loại đạn có đủ 6 viên.
            // Tránh một loạt bị đổi loại đạn giữa chừng.
            @Override
            protected void updateShooting() {
                if (ammo.size > 0 && ammo.peek().amount >= 6) {
                    super.updateShooting();
                }
            }
        }
    }

    // --------------------------------
    // LOAD PUMA
    // --------------------------------

    public static void load() {

        puma = new PumaTurret("puma") {
            {
                category = Category.turret;

                requirements(Category.turret, ItemStack.with(
                        Items.titanium, 130,
                        Items.metaglass, 30,
                        Items.plastanium, 80,
                        Items.thorium, 85,
                        Items.graphite, 80));

                // Kích thước và độ bền giống Minigun
                size = 3;
                health = 2200;
                armor = 5;

                // Tầm bắn và tốc độ xoay
                range = 240f;
                rotateSpeed = 45f;
                inaccuracy = 3f;
                // 3 viên mỗi loạt
                // Khoảng cách giữa các viên: 7.2 ticks
                shoot = new ShootPattern() {
                    {
                        shots = 3;
                        shotDelay = 6f;
                    }
                };

                reload = 40f;
                targetAir = false;
                targetGround = true;
                outlineRadius = 1;

                // Mỗi viên tiêu thụ một đơn vị đạn nội bộ.
                // Một vật phẩm tạo ra 3 viên.
                consumeAmmoOnce = false;
                maxAmmo = 30;

                // Chỉ giật nòng, không giật thân tháp pháo
                recoil = 0f;
                recoilTime = 8f;
                shake = 1f;

                // Hiệu ứng đồ họa
                drawer = new DrawTurret() ;

                ammoUseEffect = Fx.casing3;
                ammoEjectBack = 3f;

                shootSound = IDSounds.puma;
                shootSoundVolume = 1f;
                shootCone = 8f;
            }
        };

        // --------------------------------
        // RESEARCH: SAU SALVO
        // COST: BẰNG CYCLONE
        // --------------------------------

        Events.on(ContentInitEvent.class, e -> {

            TechNode parent = Blocks.salvo.techNode;

            if (parent == null) {
                Log.warn("Puma: không tìm thấy nút Salvo trong cây công nghệ");
                return;
            }

            ItemStack[] cost = Blocks.cyclone.techNode != null
                    ? Blocks.cyclone.techNode.requirements
                    : Blocks.cyclone.researchRequirements();

            TechNode node = TechTree.node(puma, cost, () -> {
            });

            node.parent = parent;
            parent.children.add(node);
        });
    }
}
