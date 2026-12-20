package industrial.revolution.content.blocks;

import mindustry.entities.effect.ParticleEffect;
import arc.Events;
import arc.graphics.Color;
import arc.math.Angles;
import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;
import industrial.revolution.content.IDSounds;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.gen.Building;
import mindustry.gen.Sounds;
import mindustry.gen.Teamc;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.MissileBulletType;
import mindustry.entities.pattern.ShootAlternate;
import mindustry.graphics.Drawf;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.blocks.defense.turrets.ItemTurret;

public class Kortik {

    public static ItemTurret kortik;

    private static final float cannonRange = 300f;
    private static final float missileRange = 480f;

    private static final float missileReloadTime = 45f;

    private static final int cannonCapacity = 300;
    private static final int missileCapacity = 8;

    private static final Color cannonRangeColor = Color.valueOf("ff7043");

    private static final Color missileRangeColor = Color.valueOf("59bfff");

    // ================================================
    // LẤY VẬT PHẨM
    // ================================================

    private static Item getItem(String name) {

        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                    "Kortik cannot find item: " + id);
        }

        return item;
    }

    // ================================================
    // CHI PHÍ NGHIÊN CỨU
    // ================================================

    private static ItemStack[] researchCost(
            ItemStack[] parentCost) {

        ItemStack[] result = new ItemStack[parentCost.length];

        for (int i = 0; i < parentCost.length; i++) {

            ItemStack stack = parentCost[i];

            result[i] = new ItemStack(
                    stack.item,
                    Math.round(stack.amount * 1.25f));
        }

        return result;
    }

    // ================================================
    // KORTIK TURRET
    // ================================================

    public static class KortikTurret extends ItemTurret {

        public Item missileItem;
        public MissileBulletType missile;

        public KortikTurret(String name) {
            super(name);
        }

        @Override
        public void init() {

            Item standardAmmo = getItem("standard-ammo");
            Item heAmmo = getItem("he-ammo");
            Item apcrAmmo = getItem("apcr-ammo");

            missileItem = getItem("missile");

            Item surgeAlloy = Items.surgeAlloy;
            Item plastanium = Items.plastanium;
            Item silicon = Items.silicon;
            Item metaglass = Items.metaglass;

            requirements(Category.turret, ItemStack.with(
                    surgeAlloy, 250,
                    plastanium, 200,
                    silicon, 250,
                    metaglass, 100));

            // =================================
            // TÊN LỬA 9M311
            // =================================
            missile = new MissileBulletType(12f, 240f) {
                {
                    width = 8f;
                    height = 25f;
                    lifetime = 36.67f; // Tầm bắn 55 ô (440f / 12f = 36.67f)
                    ammoMultiplier = 1f;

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

                    // Vụ nổ diện rộng quét bầy đàn (6.5 ô)
                    splashDamage = 380f;
                    splashDamageRadius = 52f;
                    scaledSplashDamage = true;

                    // 8 mảnh văng xuyên thấu dọn sạch mục tiêu quanh tâm nổ
                    fragBullets = 8;
                    fragRandomSpread = 360f;
                    fragBullet = new BasicBulletType(9f, 45f) {
                        {
                            lifetime = 10f;
                            width = 5f;
                            height = 8f;
                            pierce = true;
                            pierceCap = 2;
                            trailLength = 4;
                            trailWidth = 1.2f;
                            hitEffect = despawnEffect = Fx.hitBulletSmall;
                        }
                    };

                    // Dẫn đường & âm thanh
                    homingPower = 0.1f;
                    homingRange = 160f;
                    hitSound = IDSounds.atakaHit;
                    despawnSound = Sounds.explosionMissile;
                    hitSoundVolume = 3f;

                    // Hiệu ứng nổ tương xứng với bán kính 6.5 ô
                    hitEffect = Fx.massiveExplosion;
                    despawnEffect = Fx.massiveExplosion;
                }
            };

            // =================================
            // ĐẠN STANDARD
            // =================================

            BasicBulletType standard = new BasicBulletType(15f, 18f) {
                {
                    lifetime = 300f / speed;
                    pierce = true;
                    pierceCap = 1;

                    width = 5f;
                    height = 8f;

                    ammoMultiplier = 6f;

                    frontColor = Color.valueOf("a8e063");
                    backColor = Color.valueOf("55a630");
                    hitColor = backColor;

                    trailLength = 3;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitEffect = Fx.hitBulletColor;
                    despawnEffect = Fx.shootBigSmoke;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // =================================
            // ĐẠN HE
            // =================================

            BasicBulletType he = new BasicBulletType(15f, 10f) {
                {
                    lifetime = 300f / speed;

                    width = 6f;
                    height = 9f;

                    ammoMultiplier = 6f;

                    splashDamage = 20f;
                    splashDamageRadius = 20f;

                    fragBullets = 3;
                    fragBullet = new BasicBulletType(6f, 6f) {
                        {
                            lifetime = 12f;
                            width = 4f;
                            height = 5f;
                        }
                    };

                    frontColor = Color.valueOf("ffb080");
                    backColor = Color.valueOf("e64b32");
                    hitColor = backColor;

                    trailLength = 3;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // =================================
            // ĐẠN APCR
            // =================================

            BasicBulletType apcr = new BasicBulletType(18f, 22f) {
                {
                    rangeChange = 4f * 8f;
                    lifetime = (300f + rangeChange) / speed;

                    width = 5f;
                    height = 9f;

                    ammoMultiplier = 6f;

                    pierce = true;
                    pierceCap = 3;

                    frontColor = Color.valueOf("60b5ff");
                    backColor = Color.valueOf("8bc9ff");
                    hitColor = backColor;

                    trailLength = 3;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;

                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // =================================
            // ĐĂNG KÝ ĐẠN
            // =================================

            ammo(
                    standardAmmo, standard,
                    heAmmo, he,
                    apcrAmmo, apcr,
                    missileItem, missile);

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
        // BUILD RIÊNG CHO KORTIK
        // ================================================

        public class KortikBuild extends ItemTurretBuild {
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
            // TÌM ĐẠN TRONG HÀNG ĐỢI
            // --------------------------------

            private int findAmmoIndex(boolean isMissile) {

                for (int i = 0; i < ammo.size; i++) {

                    ItemTurret.ItemEntry entry = (ItemTurret.ItemEntry) ammo.get(i);

                    if ((entry.item == missileItem) == isMissile
                            && entry.amount >= ammoPerShot) {
                        return i;
                    }
                }

                return -1;
            }

            // --------------------------------
            // CHỌN ĐẠN THEO KHOẢNG CÁCH
            // --------------------------------

            private int selectedAmmoIndex() {

                if (target == null) {

                    int missileIndex = findAmmoIndex(true);

                    if (missileIndex >= 0) {
                        return missileIndex;
                    }

                    return findAmmoIndex(false);
                }

                float distance = target.dst(x, y);

                if (distance > cannonRange) {
                    return findAmmoIndex(true);
                }

                int cannonIndex = findAmmoIndex(false);

                if (cannonIndex >= 0) {
                    return cannonIndex;
                }

                return -1;
            }

            // --------------------------------
            // KIỂM TRA ĐẠN
            // --------------------------------

            @Override
            public boolean hasAmmo() {

                if (!canConsume()) {
                    return false;
                }

                return cannonAmmoCount() >= ammoPerShot
                        || missileCount() >= ammoPerShot
                        || cheating();
            }

            // --------------------------------
            // LOẠI ĐẠN ENGINE SỬ DỤNG
            // --------------------------------

            @Override
            public BulletType peekAmmo() {

                int index = selectedAmmoIndex();

                if (index >= 0) {

                    ItemTurret.ItemEntry entry = (ItemTurret.ItemEntry) ammo.get(index);

                    return entry.type();
                }

                int missileIndex = findAmmoIndex(true);

                if (missileIndex >= 0) {
                    return ((ItemTurret.ItemEntry) ammo.get(missileIndex)).type();
                }

                int cannonIndex = findAmmoIndex(false);

                if (cannonIndex >= 0) {
                    return ((ItemTurret.ItemEntry) ammo.get(cannonIndex)).type();
                }

                return null;
            }

            // --------------------------------
            // TIÊU THỤ ĐẠN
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
            // TÌM MỤC TIÊU TRÊN KHÔNG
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
            // NẠP ĐẠN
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
            // HỒI TÊN LỬA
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
                // TÊN LỬA 9M311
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

                    if (usedAmmo != missile) {
                        return;
                    }

                    float side = shootLeftPod ? -10f : 10f;
                    float forward = 16f;

                    float podX = x + Angles.trnsx(
                            rotation - 90f,
                            side,
                            forward);

                    float podY = y + Angles.trnsy(
                            rotation - 90f,
                            side,
                            forward);

                    missile.create(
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
                // PHÁO 30 MM
                // =================================

                BulletType cannon = peekAmmo();

                if (cannon == null || cannon == missile) {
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
                return 1;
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

                if (revision >= 1) {
                    missileReload = read.f();
                    shootLeftPod = read.bool();
                }
            }
        }
    }

    // ================================================
    // LOAD KORTIK
    // ================================================

    public static void load() {

        kortik = new KortikTurret("kortik") {
            {
                size = 4;
                health = 2500;

                range = missileRange;
                itemCapacity = 4;

                reload = 1f;

                shootY = 16f;

                shoot = new ShootAlternate(15f) {
                    {
                        shots = 2;
                        shotDelay = 0f;

                    }
                };

                inaccuracy = 2f;
                rotateSpeed = 8f;
                shake = 1f;

                targetAir = true;
                targetGround = false;

                consumeAmmoOnce = false;
                maxAmmo = 308;

                buildType = KortikBuild::new;

                drawer = new mindustry.world.draw.DrawTurret();

                recoil = 1.5f;
                recoilTime = 8f;
                outlineRadius = 2;

                shootCone = 10f;

                ammoUseEffect = Fx.casing3;
                ammoEjectBack = 3f;

                heatColor = Color.valueOf("ff2210");
                cooldownTime = 120f;
                shootSound = IDSounds.kortik;
                shootSoundVolume = 0.5f;

                buildTime = 600f;

                consumePower(240f / 60f);
            }
        };

        // =================================
        // RESEARCH: SAU ZU-23-2
        // =================================

        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = ZU232.zu232.techNode;

            if (parent == null) {
                Log.warn("Kortik: không tìm thấy Tech Node ZU-23-2");
                return;
            }

            ItemStack[] cost = researchCost(
                    Blocks.spectre.techNode.requirements);

            TechNode node = TechTree.node(
                    kortik,
                    cost,
                    () -> {
                    });

            node.parent = parent;
            parent.children.add(node);
        });
    }
}
