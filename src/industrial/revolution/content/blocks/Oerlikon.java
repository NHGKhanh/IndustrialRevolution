package industrial.revolution.content.blocks;

import industrial.revolution.content.draw.DrawShiftedTurret;

import java.util.Arrays;

import mindustry.content.Blocks;
import mindustry.content.Items;

import arc.Events;
import arc.graphics.Color;
import mindustry.Vars;
import arc.util.Log;
import mindustry.content.Fx;

import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.entities.Mover;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.draw.DrawTurret;
import mindustry.gen.Sounds;
import industrial.revolution.content.IDSounds;
import industrial.revolution.content.IRStatusEffects;
import industrial.revolution.content.ModBullets;

public class Oerlikon {

    public static ItemTurret oerlikon;

    // Lấy vật phẩm HJSON sau khi content đã được nạp.
    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                    "Oerlikon cannot find item: " + id);
        }

        return item;
    }

    public static class OerlikonTurret extends ItemTurret {

        public OerlikonTurret(String name) {
            super(name);

            buildType = OerlikonBuild::new;
        }

        @Override
        public void init() {

            Item steel = getItem("steel");
            Item titanferro = getItem("titanferro");

            Item standardAmmo = getItem("standard-ammo");
            Item heAmmo = getItem("he-ammo");
            Item apcrAmmo = getItem("apcr-ammo");
            Item duAmmo = getItem("depleted-uranium-ammo");

            // Chi phí xây dựng
            requirements(Category.turret, ItemStack.with(
                    titanferro, 60,
                    Items.silicon, 90,
                    Items.surgeAlloy, 50,
                    steel, 60));

            // Trong hàm init() của OerlikonTurret:

            // --------------------------------
            // STANDARD AMMO (Speed 13.5f | Tầm bắn 35 ô = 280f | 180 dmg -> 600 DPS)
            // --------------------------------
            BasicBulletType standard = new BasicBulletType(13.5f, 200f) {
                {
                    lifetime = 280f / speed;

                    width = 6f;
                    height = 11f;

                    ammoMultiplier = 3f;

                    frontColor = Color.valueOf("47ff8c");
                    backColor = Color.valueOf("b0ffce");
                    hitColor = backColor;

                    trailLength = 4;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // --------------------------------
            // HE / AHEAD AMMO (Speed 12f | Tầm bắn 35 ô = 280f | 70 + 100 nổ + 6 mảnh 20
            // dmg)
            // --------------------------------
            BasicBulletType he = new BasicBulletType(12f, 90f) {
                {
                    lifetime = 280f / speed;

                    width = 6f;
                    height = 11f;

                    ammoMultiplier = 3f;

                    splashDamage = 130f;
                    splashDamageRadius = 32f; // Bán kính nổ 4.0 tiles

                    fragBullets = 6;
                    fragBullet = new BasicBulletType(9f, 25f) {
                        {
                            lifetime = 12f;
                            width = 4f;
                            height = 6f;
                            frontColor = Color.valueOf("ff3e00");
                            backColor = Color.valueOf("ff906d");
                        }
                    };

                    frontColor = Color.valueOf("ff3e00");
                    backColor = Color.valueOf("ff906d");
                    hitColor = backColor;

                    trailLength = 4;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitSound = Sounds.explosionArtillery;
                    hitSoundVolume = 0.85f;

                    hitEffect = despawnEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // --------------------------------
            // APCR AMMO (Speed 15f | Tầm bắn 35 + 6 = 41 ô = 328f | 250 dmg -> 833 DPS)
            // --------------------------------
            BasicBulletType apcr = new BasicBulletType(15f, 275f) {
                {
                    rangeChange = 6f * 8f; // Cộng thêm 6 ô (48f) -> Tổng 41 ô (328f)
                    lifetime = (280f + rangeChange) / speed;

                    width = 5f;
                    height = 14f;

                    ammoMultiplier = 3f;

                    pierce = true;
                    pierceCap = 4;

                    frontColor = Color.valueOf("60b5ff");
                    backColor = Color.valueOf("8bc9ff");
                    hitColor = backColor;

                    trailLength = 5;
                    trailWidth = 1.2f;
                    trailColor = backColor;

                    armorMultiplier = 1f;
                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };
            // --------------------------------
            // DEPLETED URANIUM AMMO (933 DPS + Phóng xạ & Làm yếu | Tầm bắn 35 ô = 280f)
            // --------------------------------
            ModBullets.MultiStatusBulletType du = new ModBullets.MultiStatusBulletType() {
                {
                    speed = 13.5f;
                    damage = 330f;
                    lifetime = 280f / speed;

                    width = 6f;
                    height = 12f;

                    ammoMultiplier = 3f;

                    pierce = true;
                    pierceCap = 2; // Xuyên tối đa 2 mục tiêu để tiếp cận được boss phía sau

                    statusChance = 1f;
                    customStatusChance = 1f;

                    // Phóng xạ: 4 DPS trong 6 giây
                    addRadiation(
                            "oerlikon-du-radiation",
                            4f,
                            60f * 6f);

                    // Giảm tốc độ di chuyển và tốc độ tấn công trong 3 giây
                    addStatus(
                            IRStatusEffects.depletedUraniumWeakening,
                            60f * 3f);

                    frontColor = Color.valueOf("f9ff5a");
                    backColor = Color.valueOf("fcffb2");
                    hitColor = backColor;

                    trailLength = 4;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    despawnEffect = Fx.hitBulletColor;
                    hitEffect = Fx.hitBulletBig;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // Đăng ký bốn loại đạn
            ammo(
                    standardAmmo, standard,
                    heAmmo, he,
                    apcrAmmo, apcr,
                    duAmmo, du);

            super.init();
        }

        // Tùy chỉnh vị trí nhả vỏ đạn.
        public class OerlikonBuild extends ItemTurretBuild {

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

                    Fx.casing3.at(ejectX, ejectY, rotation);
                }
            }
        }
    }

    public static void load() {

        oerlikon = new OerlikonTurret("oerlikon") {
            {

                // Kích thước và độ bền
                size = 4;
                health = 2000;

                buildTime = 360f;

                // Hai sprite:
                // Dịch thân turret lên trên, giữ base ở tâm Block.
                float pivotOffset = 7.5f;
                drawer = new DrawShiftedTurret(pivotOffset, new DrawTurret());
                shootY = 14f + pivotOffset;

                // Tầm bắn và vận hành
                range = 280f;
                outlineRadius = 1;
                consumeAmmoOnce = false;
                maxAmmo = 30;
                rotateSpeed = 6f;
                inaccuracy = 2f;
                heatColor = Color.valueOf("ff2210");
                cooldownTime = 90f;

                reload = 3600f / 200f;
                consumePower(60f / 60f);

                targetAir = true;
                targetGround = true;
                shootCone = 30f;

                // Âm thanh
                shootSound = IDSounds.oerlikon;
                shootSoundVolume = 0.5f;

                // Vỏ đạn được gọi thủ công tại tọa độ tùy chỉnh
                ammoUseEffect = Fx.none;

                // Một viên mỗi lần bắn, một nòng chính giữa
                shootX = 0f;
            }

        };
        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = Puma.puma.techNode;

            if (parent == null || Blocks.cyclone.techNode == null) {
                Log.warn("Oerlikon: không tìm thấy Tech Node");
                return;
            }

            Item titanferro = getItem("titanferro");

            // Sao chép chi phí nghiên cứu của Cyclone,
            // thay Titanium bằng Titanferro.
            ItemStack[] cost = Arrays.stream(Blocks.cyclone.techNode.requirements)
                    .map(stack -> new ItemStack(
                            stack.item == Items.titanium ? titanferro : stack.item,
                            stack.amount))
                    .toArray(ItemStack[]::new);

            TechNode node = TechTree.node(oerlikon, cost, () -> {
            });

            node.parent = parent;
            parent.children.add(node);
        });

    }
}
