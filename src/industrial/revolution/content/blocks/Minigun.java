package industrial.revolution.content.blocks;

import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.util.Log;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.pattern.ShootAlternate;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.Liquid;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.consumers.ConsumeLiquidFilter;
import mindustry.gen.Sounds;
import industrial.revolution.content.IRStatusEffects;
import industrial.revolution.content.ModBullets;

public class Minigun {

    public static ItemTurret minigun;

    // Lấy vật phẩm đã được khai báo bằng HJSON.
    // CHỈ gọi hàm này trong init() của block, không gọi trong constructor hay
    // load().
    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException("Minigun cannot find item: " + id);
        }

        return item;
    }

    public static class MinigunTurret extends ItemTurret {

        public ConsumeLiquidFilter coolantConsumer;

        public MinigunTurret(String name) {
            super(name);

            buildType = MinigunBuild::new;

            coolantConsumer = new ConsumeLiquidFilter(
                    liquid -> liquid == Liquids.water || liquid == Liquids.cryofluid,
                    0.3f);

            // Chất làm mát là nguyên liệu hỗ trợ, không bắt buộc
            coolantConsumer.optional = true; // không có chất làm mát vẫn bắn được
            coolantConsumer.booster = true;

            consume(coolantConsumer);
        }

        // Kiểm tra sprite: nếu thiếu ảnh sẽ có dòng MINIGUN MISSING trong last_log.txt
        @Override
        public void load() {
            super.load();
            if (!Core.atlas.isFound(region))
                Log.warn("MINIGUN MISSING: " + name);
            if (!Core.atlas.has(name + "-base"))
                Log.warn("MINIGUN MISSING: " + name + "-base");
            if (!Core.atlas.has(name + "-liquid"))
                Log.warn("MINIGUN MISSING: " + name + "-liquid");
        }

        // init() được game gọi SAU KHI toàn bộ content (kể cả hjson) đã nạp xong,
        // nên ở đây mới tra được item steel và các loại đạn viết bằng hjson.
        @Override
        public void init() {

            Item steel = getItem("steel");
            Item standardAmmo = getItem("standard-ammo");
            Item heAmmo = getItem("he-ammo");
            Item apcrAmmo = getItem("apcr-ammo");
            Item duAmmo = getItem("depleted-uranium-ammo");

            // Chi phí xây dựng (có steel)
            requirements(Category.turret, ItemStack.with(
                    Items.copper, 130,
                    Items.metaglass, 30,
                    Items.graphite, 80,
                    steel, 85));

            // --------------------------------
            // STANDARD AMMO (200 DPS | Tầm bắn 30 ô = 240f)
            // --------------------------------
            BasicBulletType standard = new BasicBulletType(9f, 15f) {
                {
                    lifetime = 240f / 9f;
                    width = 7f;
                    height = 10f;
                    ammoMultiplier = 3f;

                    frontColor = Color.valueOf("47ff8c");
                    backColor = Color.valueOf("b0ffce");
                    hitColor = backColor;
                    trailLength = 1;
                    trailWidth = 0.6f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // --------------------------------
            // HE AMMO (266.6 DPS + Mảnh vỡ | Tầm bắn 30 ô = 240f)
            // --------------------------------
            BasicBulletType he = new BasicBulletType(9f, 10f) {
                {
                    lifetime = 240f / 9f;
                    width = 7f;
                    height = 10f;
                    ammoMultiplier = 3f;

                    splashDamage = 20f;
                    splashDamageRadius = 24f;

                    fragBullets = 4;
                    fragBullet = new BasicBulletType(4f, 4f) {
                        {
                            lifetime = 12f;
                            width = 4f;
                            height = 5f;
                        }
                    };

                    frontColor = Color.valueOf("ff3e00");
                    backColor = Color.valueOf("ff906d");
                    hitColor = backColor;
                    trailLength = 1;
                    trailWidth = 0.6f;
                    trailColor = backColor;

                    hitSound = Sounds.explosionArtillery;
                    hitSoundVolume = 0.55f;

                    hitEffect = despawnEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // --------------------------------
            // APCR AMMO (320 DPS | Tầm bắn 30 + 8 = 38 ô = 304f)
            // --------------------------------
            BasicBulletType apcr = new BasicBulletType(12f, 24f) {
                {
                    rangeChange = 8f * 8f; // Đặt rangeChange lên TRƯỚC
                    lifetime = (240f + rangeChange) / 12f; // Chia đúng cho tốc độ 12f

                    width = 7f;
                    height = 10f;
                    ammoMultiplier = 3f;

                    pierce = true;
                    pierceCap = 4;
                    armorMultiplier = 1f;

                    frontColor = Color.valueOf("60b5ff");
                    backColor = Color.valueOf("8bc9ff");
                    hitColor = backColor;
                    trailLength = 1;
                    trailWidth = 0.6f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // --------------------------------
            // DEPLETED URANIUM AMMO (426.6 DPS + Phóng xạ & Giảm tốc | Tầm bắn 30 ô = 240f)
            // --------------------------------
            ModBullets.MultiStatusBulletType du = new ModBullets.MultiStatusBulletType() {
                {
                    speed = 9f;
                    damage = 37.5f; 
                    lifetime = 240f / 9f;
                    width = 7f;
                    height = 10f;
                    ammoMultiplier = 3f;

                    statusChance = 1f;
                    customStatusChance = 1f;

                    // Phóng xạ: 2 DPS trong 5 giây
                    addRadiation("minigun-du-radiation", 2f, 60f * 5f);

                    // Giảm tốc độ di chuyển và tốc độ tấn công
                    addStatus(IRStatusEffects.depletedUraniumWeakening, 60f * 2f);

                    frontColor = Color.valueOf("f9ff5a");
                    backColor = Color.valueOf("fcffb2");
                    hitColor = backColor;
                    trailLength = 1;
                    trailWidth = 0.6f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // Đăng ký các loại đạn (phải trước super.init())
            ammo(
                    standardAmmo, standard,
                    heAmmo, he,
                    apcrAmmo, apcr,
                    duAmmo, du);

            super.init();
        }

        public class MinigunBuild extends ItemTurretBuild {

            @Override
            protected void updateReload() {

                float speedBoost = 1f;

                Liquid coolant = coolantConsumer.getConsumed(this);

                if (coolant == Liquids.cryofluid) {
                    speedBoost = 2f;
                } else if (coolant == Liquids.water) {
                    speedBoost = 1.5f;
                }

                reloadCounter += delta()
                        * ammoReloadMultiplier()
                        * baseReloadSpeed()
                        * speedBoost;
            }
        }
    }

    // Gọi trong ModContent.load(): chỉ TẠO block, chưa đụng tới item hjson.
    public static void load() {

        minigun = new MinigunTurret("minigun") {
            {
                category = Category.turret;

                // Chi phí tạm (chỉ item gốc), bản đầy đủ có steel được đặt trong init()
                requirements(Category.turret, ItemStack.with(
                        Items.titanium, 130,
                        Items.metaglass, 30,
                        Items.graphite, 80,
                        Items.plastanium, 80,
                        Items.thorium, 85));

                // Kích thước và độ bền
                size = 3;
                health = 2200;
                armor = 5;

                // Tầm bắn và vận hành
                range = 240f;
                rotateSpeed = 6f;
                reload = 4.5f;
                inaccuracy = 5f;
                shootCone = 180f;

                // Giật lùi
                recoil = 2.88f;
                recoilTime = 25f;
                shake = 1.5f;

                // Cơ chế bắn
                shoot = new ShootAlternate(9);
                shootEffect = Fx.shootBig;
                ammoUseEffect = Fx.casing3;

                // Đạn và làm mát
                maxAmmo = 60;
                liquidCapacity = 60f;
            }
        };

        // --- Research: đặt sau Salvo, chi phí bằng Cyclone ---
        Events.on(ContentInitEvent.class, e -> {
            TechNode salvoNode = Blocks.salvo.techNode;
            if (salvoNode == null) {
                Log.warn("Minigun: không tìm thấy nút Salvo trong cây công nghệ");
                return;
            }

            ItemStack[] cost = Blocks.cyclone.techNode != null
                    ? Blocks.cyclone.techNode.requirements
                    : Blocks.cyclone.researchRequirements();

            TechNode minigunNode = TechTree.node(minigun, cost, () -> {
            });
            minigunNode.parent = salvoNode;
            salvoNode.children.add(minigunNode);
        });
    }
}