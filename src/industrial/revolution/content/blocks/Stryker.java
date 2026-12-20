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

import mindustry.entities.part.RegionPart;
import mindustry.game.EventType.ContentInitEvent;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.draw.DrawTurret;
import mindustry.gen.Sounds;
import industrial.revolution.content.IDSounds;

public class Stryker {

    public static ItemTurret stryker;

    // Lấy vật phẩm HJSON sau khi content đã được nạp.
    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                    "Stryker cannot find item: " + id);
        }

        return item;
    }

    public static class StrykerTurret extends ItemTurret {

        public StrykerTurret(String name) {
            super(name);

            buildType = StrykerBuild::new;
        }

        @Override
        public void init() {

            Item steel = getItem("steel");
            Item titanferro = getItem("titanferro");

            Item artilleryShell = getItem("artillery-shell");

            // Chi phí xây dựng
            requirements(Category.turret, ItemStack.with(
                    titanferro, 600,
                    Items.silicon, 300,
                    Items.surgeAlloy, 150,
                    steel, 350));

            BasicBulletType artillery = new BasicBulletType(12f, 450f) {
                {
                    // 130 trực tiếp + 210 nổ lan = 340 sát thương tại tâm (vừa đủ oneshot Pulsar
                    // 324 EHP)
                    lifetime = 440f / speed;

                    width = 9f;
                    height = 18f;
                    ammoMultiplier = 1f;

                    // Nổ lan 210f bán kính 5.5 ô -> Dọn sạch Crawler (200 HP) & Dagger (150 HP)
                    // đứng gần tâm
                    splashDamage = 300f;
                    splashDamageRadius = 48f;
                    scaledSplashDamage = true;

                    // 8 mảnh văng xuyên 2 mục tiêu -> Quét nốt lính T1 đứng ở rìa vòng nổ
                    fragBullets = 8;
                    fragRandomSpread = 360f;
                    collidesAir = false;
                    fragBullet = new BasicBulletType(10f, 30f) {
                        {
                            lifetime = 12f;
                            width = 6f;
                            height = 10f;
                            pierce = true;
                            collidesAir = true;
                            pierceCap = 2;
                            frontColor = Color.valueOf("ff3e00");
                            backColor = Color.valueOf("ff906d");
                        }
                    };

                    frontColor = Color.valueOf("ffe6a6");
                    backColor = Color.valueOf("ffb347");
                    hitColor = backColor;

                    trailLength = 6;
                    trailWidth = 1.5f;
                    trailColor = backColor;

                    hitSound = Sounds.explosionArtillery;
                    hitSoundVolume = 1f;

                    hitEffect = despawnEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // Đăng ký đạn
            ammo(
                    artilleryShell, artillery);

            super.init();
        }

        // Tùy chỉnh vị trí nhả vỏ đạn.
        public class StrykerBuild extends ItemTurretBuild {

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

        stryker = new StrykerTurret("stryker") {
            {

                // Kích thước và độ bền
                size = 4;
                health = 2000;

                buildTime = 360f;

                // Dịch thân turret lên trên, giữ base ở tâm Block.
                float pivotOffset = 7.25f;

                DrawTurret turretDrawer = new DrawTurret();

                // Nòng pháo giật lùi 8 pixel.
                turretDrawer.parts.add(new RegionPart("-barrel") {
                    {
                        progress = PartProgress.recoil;
                        under = true;
                        moveY = -2f;
                        outline = false;
                    }
                });

                drawer = new DrawShiftedTurret(pivotOffset, turretDrawer);

                shootY = 24f;
                outlineIcon = false;

                // Tầm bắn và vận hành
                range = 440f;
                consumePower(120f / 60f);
                consumeAmmoOnce = true;
                maxAmmo = 10;
                rotateSpeed = 2.5f;
                inaccuracy = 0.25f;
                shootCone = 1f;

                // Thời gian nạp lại
                reload = 3600f / 24f;

                targetAir = false;
                targetGround = true;
                shootCone = 5f;

                // Âm thanh
                shootSound = IDSounds.stryker;
                shootSoundVolume = 0.75f;

                // Vỏ đạn được gọi thủ công tại tọa độ tùy chỉnh
                ammoUseEffect = Fx.none;

                // Một viên mỗi lần bắn, một nòng chính giữa
                shootX = 0f;
            }

        };
        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = Oerlikon.oerlikon.techNode;

            if (parent == null || Blocks.spectre.techNode == null) {
                Log.warn("Stryker: không tìm thấy Tech Node");
                return;
            }

            Item titanferro = getItem("titanferro");

            // Sao chép chi phí nghiên cứu của Cyclone,
            // thay Titanium bằng Titanferro.
            ItemStack[] cost = Arrays.stream(Blocks.spectre.techNode.requirements)
                    .map(stack -> new ItemStack(
                            stack.item == Items.titanium ? titanferro : stack.item,
                            stack.amount))
                    .toArray(ItemStack[]::new);

            TechNode node = TechTree.node(stryker, cost, () -> {
            });

            node.parent = parent;
            parent.children.add(node);
        });

    }
}
