
package industrial.revolution.content.blocks;

import arc.Events;
import arc.graphics.Color;
import arc.math.Angles;
import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;

import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.gen.Sounds;
import mindustry.gen.Building;
import mindustry.gen.Teamc;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.MissileBulletType;
import mindustry.entities.effect.ParticleEffect;
import mindustry.entities.pattern.ShootAlternate;
import mindustry.graphics.Drawf;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;

import mindustry.world.blocks.defense.turrets.ItemTurret;

import industrial.revolution.content.ModBullets;
import industrial.revolution.content.IDSounds;
import industrial.revolution.content.IRStatusEffects;

public class Bmpt {

    public static ItemTurret bmpt;

    private static final float cannonRange = 224f;
    private static final float missileRange = 380f;
    private static final float missileReloadTime = 60f;

    private static final int cannonCapacity = 120;
    private static final int missileCapacity = 4;

    private static final Color cannonRangeColor = Color.valueOf("ffb347");

    private static final Color missileRangeColor = Color.valueOf("59bfff");

    // --------------------------------
    // LẤY VẬT PHẨM HJSON
    // --------------------------------

    private static Item getItem(String name) {

        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                    "Bmpt cannot find item: " + id);
        }

        return item;
    }

    // --------------------------------
    // CHI PHÍ NGHIÊN CỨU
    // --------------------------------

    private static ItemStack[] researchCost(
            ItemStack[] parentCost,
            Item steel) {

        boolean hasSteel = false;

        for (ItemStack stack : parentCost) {
            if (stack.item == steel) {
                hasSteel = true;
                break;
            }
        }

        ItemStack[] result = new ItemStack[parentCost.length + (hasSteel ? 0 : 1)];

        for (int i = 0; i < parentCost.length; i++) {

            ItemStack stack = parentCost[i];

            result[i] = new ItemStack(
                    stack.item,
                    stack.amount * 3);
        }

        if (!hasSteel) {
            result[result.length - 1] = new ItemStack(steel, 5500);
        }

        return result;
    }

    // ================================================
    // BMPT TURRET
    // ================================================

    public static class BmptTurret extends ItemTurret {

        public Item missileItem;
        public MissileBulletType atakaMissile;

        public BmptTurret(String name) {
            super(name);
        }

        @Override
        public void init() {

            Item standardAmmo = getItem("standard-ammo");
            Item heAmmo = getItem("he-ammo");
            Item apcrAmmo = getItem("apcr-ammo");
            Item duAmmo = getItem("depleted-uranium-ammo");

            Item steel = getItem("steel");
            Item titanferro = getItem("titanferro");

            missileItem = getItem("missile");

            requirements(Category.turret, ItemStack.with(
                    titanferro, 90,
                    Items.silicon, 90,
                    Items.plastanium, 100,
                    Items.surgeAlloy, 125,
                    steel, 60));

            // --------------------------------
            // ATAKA MISSILE
            // --------------------------------

            atakaMissile = new MissileBulletType(12f, 460f) {
                { // 460 trực tiếp + 360 nổ lan = 820 HP
                    width = 8f;
                    height = 14f;
                    ammoMultiplier = 1f;
                    lifetime = 360f / speed;
                    targetAir = false;

                    homingPower = 0.09f;
                    homingRange = 160f;

                    // Nổ lan 360f bán kính 5.5 ô -> Giết sạch lính T1 đứng gần, để Fortress còn ~89
                    // HP thoi thóp
                    splashDamage = 360f;
                    splashDamageRadius = 44f;
                    scaledSplashDamage = true;

                    weaveScale = 4f;
                    weaveMag = 1.5f;

                    frontColor = Color.valueOf("ffaa5f");
                    backColor = Color.valueOf("ff5e3a");

                    // Hiệu ứng khói xám dày đặc
                    trailColor = Color.valueOf("b0b0b0");
                    trailLength = 12;
                    trailWidth = 2.4f;
                    trailInterval = 1f;
                    trailEffect = new ParticleEffect() {
                        {
                            particles = 6;
                            length = 7f;
                            lifetime = 40f;
                            sizeFrom = 3.2f;
                            sizeTo = 0.4f;
                            colorFrom = Color.valueOf("c8c8c8");
                            colorTo = Color.valueOf("70707055");
                        }
                    };

                    hitSound = IDSounds.atakaHit;
                    despawnSound = Sounds.explosionMissile;
                    hitSoundVolume = 3f;

                    hitEffect = despawnEffect = Fx.blastExplosion;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // --------------------------------
            // STANDARD AMMO
            // --------------------------------

            BasicBulletType standard = new BasicBulletType(13f, 38f) {
                {
                    lifetime = 224f / speed;

                    width = 6f;
                    height = 9f;

                    ammoMultiplier = 6f;

                    frontColor = Color.valueOf("47ff8c");
                    backColor = Color.valueOf("b0ffce");
                    hitColor = backColor;

                    trailLength = 3;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitEffect = Fx.hitBulletColor;
                    despawnEffect = Fx.shootSmallSmoke;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // --------------------------------
            // HE AMMO
            // --------------------------------

            BasicBulletType he = new BasicBulletType(13f, 22f) {
                {
                    lifetime = 224f / speed;

                    width = 7f;
                    height = 10f;

                    ammoMultiplier = 6f;

                    splashDamage = 35f;
                    splashDamageRadius = 36f;

                    fragBullets = 4;
                    fragBullet = new BasicBulletType(6f, 8f) {
                        {
                            lifetime = 12f;
                            width = 4f;
                            height = 5f;
                        }
                    };

                    frontColor = Color.valueOf("ff3e00");
                    backColor = Color.valueOf("ff906d");
                    hitColor = backColor;

                    trailLength = 3;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitSound = Sounds.explosionArtillery;
                    hitSoundVolume = 0.5f;

                    hitEffect = despawnEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // --------------------------------
            // APCR AMMO
            // --------------------------------

            BasicBulletType apcr = new BasicBulletType(15f, 52f) {
                {
                    rangeChange = 4f * 8f;
                    lifetime = (224f + rangeChange) / speed;

                    width = 6f;
                    height = 9f;

                    ammoMultiplier = 6f;

                    pierce = true;
                    pierceCap = 4;
                    armorMultiplier = 1f;

                    trailLength = 3;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    frontColor = Color.valueOf("60b5ff");
                    backColor = Color.valueOf("8bc9ff");
                    hitColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // --------------------------------
            // DEPLETED URANIUM AMMO
            // --------------------------------

            ModBullets.MultiStatusBulletType du = new ModBullets.MultiStatusBulletType() {
                {
                    speed = 13.5f;
                    damage = 72f;

                    lifetime = 224f / speed;

                    width = 6f;
                    height = 12f;

                    ammoMultiplier = 6f;

                    pierce = true;
                    pierceCap = 2;

                    statusChance = 1f;
                    customStatusChance = 1f;

                    addRadiation(
                            "bmpt-du-radiation",
                            4f,
                            60f * 6f);

                    addStatus(
                            IRStatusEffects.depletedUraniumWeakening,
                            60f * 3f);

                    frontColor = Color.valueOf("f9ff5a");
                    backColor = Color.valueOf("fcffb2");
                    hitColor = backColor;

                    trailLength = 3;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    despawnEffect = Fx.hitBulletColor;
                    hitEffect = Fx.hitBulletBig;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // --------------------------------
            // ĐĂNG KÝ ĐẠN
            // --------------------------------

            ammo(
                    standardAmmo, standard,
                    heAmmo, he,
                    apcrAmmo, apcr,
                    duAmmo, du,
                    missileItem, atakaMissile);

            super.init();
        }

        // --------------------------------
        // VÒNG TẦM BẮN KHI ĐẶT THÁP
        // --------------------------------

        @Override
        public void drawPlace(
                int x,
                int y,
                int rotation,
                boolean valid) {

            float drawX = x * Vars.tilesize + offset;
            float drawY = y * Vars.tilesize + offset;

            drawPotentialLinks(x, y);
            drawOverlay(drawX, drawY, rotation);

            Drawf.dashCircle(
                    drawX, drawY,
                    cannonRange,
                    cannonRangeColor);

            Drawf.dashCircle(
                    drawX, drawY,
                    missileRange,
                    missileRangeColor);
        }

        // ================================================
        // BUILD RIÊNG CHO BMPT
        // ================================================

        public class BmptBuild extends ItemTurretBuild {

            @Override
            public void drawSelect() {

                Drawf.dashCircle(
                        x, y,
                        cannonRange,
                        cannonRangeColor);

                Drawf.dashCircle(
                        x, y,
                        missileRange,
                        missileRangeColor);
            }

            // --------------------------------
            // DỮ LIỆU TÊN LỬA
            // --------------------------------

            public float missileReload = missileReloadTime;
            public boolean shootLeftPod = true;

            // --------------------------------
            // ĐẾM ĐẠN PHÁO
            // --------------------------------

            private int cannonAmmoCount() {

                int count = 0;

                for (int i = 0; i < ammo.size; i++) {

                    ItemTurret.ItemEntry entry = (ItemTurret.ItemEntry) ammo.get(i);

                    if (entry.item != missileItem) {
                        count += entry.amount;
                    }
                }

                return count;
            }

            // --------------------------------
            // ĐẾM TÊN LỬA
            // --------------------------------

            private int missileCount() {

                int count = 0;

                for (int i = 0; i < ammo.size; i++) {

                    ItemTurret.ItemEntry entry = (ItemTurret.ItemEntry) ammo.get(i);

                    if (entry.item == missileItem) {
                        count += entry.amount;
                    }
                }

                return count;
            }

            // --------------------------------
            // TÌM VỊ TRÍ ĐẠN TRONG HÀNG ĐỢI
            // --------------------------------

            private int findAmmoIndex(boolean missile) {

                for (int i = 0; i < ammo.size; i++) {

                    ItemTurret.ItemEntry entry = (ItemTurret.ItemEntry) ammo.get(i);

                    if ((entry.item == missileItem) == missile
                            && entry.amount >= ammoPerShot) {
                        return i;
                    }
                }

                return -1;
            }

            // --------------------------------
            // CHỌN ĐẠN THEO MỤC TIÊU
            // --------------------------------

            private int selectedAmmoIndex() {

                if (target == null) {
                    // Chưa có mục tiêu: ưu tiên tên lửa
                    // để engine quét đủ tầm 45 ô.
                    int missile = findAmmoIndex(true);

                    if (missile >= 0) {
                        return missile;
                    }

                    return findAmmoIndex(false);
                }

                float distance = target.dst(x, y);

                if (distance > missileRange) {
                    return -1;
                }

                if (distance > cannonRange) {
                    return findAmmoIndex(true);
                }

                return findAmmoIndex(false);
            }

            // --------------------------------
            // KIỂM TRA ĐẠN
            // --------------------------------

            @Override
            public boolean hasAmmo() {

                if (!canConsume()) {
                    return false;
                }

                // Không phụ thuộc mục tiêu hiện tại.
                // Engine vẫn phải được phép tìm mục tiêu mới.
                return cannonAmmoCount() >= ammoPerShot
                        || missileCount() >= ammoPerShot
                        || cheating();
            }

            // --------------------------------
            // LOẠI ĐẠN ENGINE SẼ SỬ DỤNG
            // --------------------------------

            @Override
            public BulletType peekAmmo() {

                int index = selectedAmmoIndex();

                if (index >= 0) {
                    ItemTurret.ItemEntry entry = (ItemTurret.ItemEntry) ammo.get(index);

                    return entry.type();
                }

                // Khi chưa có loại đạn phù hợp với mục tiêu hiện tại,
                // vẫn trả về một loại đạn hợp lệ để engine tiếp tục hoạt động.
                int missile = findAmmoIndex(true);

                if (missile >= 0) {
                    return ((ItemTurret.ItemEntry) ammo.get(missile)).type();
                }

                int cannon = findAmmoIndex(false);

                if (cannon >= 0) {
                    return ((ItemTurret.ItemEntry) ammo.get(cannon)).type();
                }

                return null;
            }

            // --------------------------------
            // TIÊU THỤ ĐÚNG LOẠI ĐẠN ĐÃ CHỌN
            // --------------------------------

            @Override
            public BulletType useAmmo() {

                if (cheating()) {
                    return peekAmmo();
                }

                int index = selectedAmmoIndex();

                if (index < 0) {
                    return null;
                }

                ItemTurret.ItemEntry entry = (ItemTurret.ItemEntry) ammo.get(index);

                if (entry.amount < ammoPerShot) {
                    return null;
                }

                BulletType type = entry.type();

                entry.amount -= ammoPerShot;
                totalAmmo = Math.max(
                        0,
                        totalAmmo - ammoPerShot);

                if (entry.amount <= 0) {
                    ammo.remove(index);
                }

                return type;
            }

            // --------------------------------
            // TẦM BẮN
            // --------------------------------

            @Override
            public float range() {

                if (target == null) {
                    return missileCount() > 0
                            ? missileRange
                            : cannonRange;
                }

                float distance = target.dst(x, y);

                if (distance > cannonRange) {
                    return missileCount() > 0
                            ? missileRange
                            : cannonRange;
                }

                return cannonAmmoCount() > 0
                        ? cannonRange
                        : missileRange;
            }

            // --------------------------------
            // TÌM MỤC TIÊU
            // Ưu tiên mục tiêu gần, sau đó mới tìm mục tiêu xa
            // --------------------------------

            @Override
            protected void findTarget() {

                if (cannonAmmoCount() > 0) {

                    target = findEnemy(cannonRange);

                    if (target != null) {
                        return;
                    }
                }

                if (missileCount() > 0) {

                    target = findEnemy(missileRange);

                } else {

                    target = null;
                }
            }

            // --------------------------------
            // KIỂM TRA SỨC CHỨA ĐẠN
            // --------------------------------

            @Override
            public boolean acceptItem(
                    Building source,
                    Item item) {

                BulletType type = ammoTypes.get(item);

                if (type == null) {
                    return false;
                }

                if (item == missileItem) {

                    return missileCount() < missileCapacity
                            && totalAmmo + type.ammoMultiplier <= maxAmmo;
                }

                return cannonAmmoCount() + type.ammoMultiplier <= cannonCapacity
                        && totalAmmo + type.ammoMultiplier <= maxAmmo;
            }

            // --------------------------------
            // NẠP ĐẠN TỪ BĂNG CHUYỀN
            // --------------------------------

            @Override
            public void handleItem(
                    Building source,
                    Item item) {

                if (!acceptItem(source, item)) {
                    return;
                }

                super.handleItem(source, item);
            }

            // --------------------------------
            // NHẬN STACK
            // --------------------------------

            @Override
            public int acceptStack(
                    Item item,
                    int amount,
                    Teamc source) {

                BulletType type = ammoTypes.get(item);

                if (type == null || type.ammoMultiplier <= 0f) {
                    return 0;
                }

                int totalSpace = (int) ((maxAmmo - totalAmmo) / type.ammoMultiplier);

                int specificSpace;

                if (item == missileItem) {

                    specificSpace = missileCapacity - missileCount();

                } else {

                    specificSpace = (int) ((cannonCapacity - cannonAmmoCount())
                            / type.ammoMultiplier);
                }

                return Math.max(
                        0,
                        Math.min(
                                amount,
                                Math.min(totalSpace, specificSpace)));
            }

            // --------------------------------
            // NẠP STACK
            // --------------------------------

            @Override
            public void handleStack(
                    Item item,
                    int amount,
                    Teamc source) {

                for (int i = 0; i < amount; i++) {

                    if (!acceptItem(null, item)) {
                        break;
                    }

                    handleItem(null, item);
                }
            }

            // --------------------------------
            // THỜI GIAN HỒI TÊN LỬA
            // --------------------------------

            @Override
            public void updateTile() {

                missileReload = Math.min(
                        missileReloadTime,
                        missileReload + delta());

                super.updateTile();
            }

            // --------------------------------
            // KHAI HỎA
            // --------------------------------

            @Override
            protected void shoot(BulletType type) {

                if (target == null) {
                    return;
                }

                float distance = target.dst(x, y);

                // =================================
                // ATAKA: NGOÀI 28 ĐẾN 45 Ô
                // =================================

                if (distance > cannonRange) {

                    if (distance > missileRange) {
                        return;
                    }

                    if (missileReload < missileReloadTime) {
                        return;
                    }

                    if (missileCount() <= 0) {
                        return;
                    }

                    BulletType usedAmmo = useAmmo();

                    if (usedAmmo != atakaMissile) {
                        return;
                    }

                    float side = shootLeftPod ? -10.5f : 10.5f;
                    float forward = 4.5f;

                    float podX = x + Angles.trnsx(
                            rotation - 90f,
                            side,
                            forward);

                    float podY = y + Angles.trnsy(
                            rotation - 90f,
                            side,
                            forward);

                    atakaMissile.create(
                            this,
                            team,
                            podX,
                            podY,
                            rotation);

                    missileReload = 0f;
                    shootLeftPod = !shootLeftPod;

                    IDSounds.ataka.at(podX, podY);

                    return;
                }

                // =================================
                // PHÁO 30 MM: TRONG 28 Ô
                // =================================

                BulletType cannon = peekAmmo();

                if (cannon == null || cannon == atakaMissile) {
                    return;
                }

                if (!hasAmmo()) {
                    return;
                }

                super.shoot(cannon);
            }

            // --------------------------------
            // LƯU DỮ LIỆU
            // --------------------------------

            @Override
            public byte version() {
                return 3;
            }

            @Override
            public void write(Writes write) {

                super.write(write);

                write.f(missileReload);
                write.bool(shootLeftPod);
            }

            @Override
            public void read(
                    Reads read,
                    byte revision) {

                super.read(read, revision);

                if (revision >= 3) {
                    missileReload = read.f();
                    shootLeftPod = read.bool();
                }
            }
        }
    }

    // ================================================
    // LOAD BMPT
    // ================================================

    public static void load() {

        bmpt = new BmptTurret("bmpt") {
            {
                size = 4;
                health = 2500;

                range = missileRange;
                itemCapacity = 4;

                reload = 60f/15f;

                shootY = 16f;

                shoot = new ShootAlternate(4.75f) {
                    {
                        shots = 1;
                        shotDelay = 0f;
                    }
                };

                inaccuracy = 3f;
                rotateSpeed = 10f;
                shake = 2f;

                targetAir = false;
                targetGround = true;

                consumeAmmoOnce = false;
                maxAmmo = 124;
                consumePower(180f / 60f);

                buildType = BmptBuild::new;

                drawer = new mindustry.world.draw.DrawTurret();

                recoil = 1.5f;
                recoilTime = 8f;
                outlineRadius = 2;

                shootCone = 5f;

                ammoUseEffect = Fx.casing2;
                ammoEjectBack = 3f;

                heatColor = Color.valueOf("ab3400");
                cooldownTime = 90f;

                shootSound = IDSounds.bmpt;
                shootSoundVolume = 0.5f;

                buildTime = Blocks.cyclone.buildTime;
            }
        };

        // =================================
        // RESEARCH: SAU MINIGUN
        // =================================

        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = Minigun.minigun.techNode;

            if (parent == null) {
                Log.warn("Bmpt: không tìm thấy Tech Node Minigun");
                return;
            }

            Item steel = getItem("steel");

            ItemStack[] cost = researchCost(
                    parent.requirements,
                    steel);

            TechNode node = TechTree.node(
                    bmpt,
                    cost,
                    () -> {
                    });

            node.parent = parent;
            parent.children.add(node);
        });
    }
}
