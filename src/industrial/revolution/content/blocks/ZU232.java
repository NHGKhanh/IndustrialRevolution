
package industrial.revolution.content.blocks;

import arc.Events;
import arc.graphics.Color;
import arc.util.Log;

import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.gen.Sounds;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.pattern.ShootBarrel;

import mindustry.game.EventType.ContentInitEvent;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;

import mindustry.world.blocks.defense.turrets.ItemTurret;

import industrial.revolution.content.IDSounds;

public class ZU232 {

    public static ItemTurret zu232;

    // Lấy vật phẩm HJSON.
    // Chỉ gọi trong init(), sau khi toàn bộ content đã được nạp.
    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                    "ZU-23-2 cannot find item: " + id);
        }

        return item;
    }

    // Nhân đôi chi phí nghiên cứu của Puma
    // và cộng thêm 1500 Steel.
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

            int amount = stack.amount * 3;

            if (stack.item == steel) {
                amount += 1500;
            }

            result[i] = new ItemStack(stack.item, amount);
        }

        if (!hasSteel) {
            result[result.length - 1] = new ItemStack(steel, 2000);
        }

        return result;
    }

    // Turret riêng, đăng ký đạn trong init()
    // theo cấu trúc của Minigun.
    public static class ZU232Turret extends ItemTurret {

        public ZU232Turret(String name) {
            super(name);
        }

        @Override
        public void init() {

            Item standardAmmo = getItem("standard-ammo");
            Item heAmmo = getItem("he-ammo");
            Item apcrAmmo = getItem("apcr-ammo");

            // --------------------------------
            // STANDARD AMMO
            // 15 sát thương trực tiếp
            // --------------------------------

            BasicBulletType standard = new BasicBulletType(14f, 13f) {
                {
                    lifetime = 260f / speed;

                    width = 5f;
                    height = 7f;
                    

                    ammoMultiplier = 6f;

                    frontColor = Color.valueOf("47ff8c");
                    backColor = Color.valueOf("b0ffce");
                    hitColor = backColor;
                    hitSound = Sounds.explosionDull;
                    hitSoundVolume = 1f;
                    trailLength = 1;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                    despawnEffect = Fx.shootSmallSmoke;

                }
            };

            // --------------------------------
            // HE AMMO

            // --------------------------------

            BasicBulletType he = new BasicBulletType(14f, 8f) {
                {
                    lifetime = 260f / speed; 

                    width = 5f;
                    height = 7f;
                    

                    ammoMultiplier = 6f;

                    splashDamage = 13f;
                    splashDamageRadius = 20f;
                    fragBullets = 3;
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
                    hitSound = Sounds.explosionArtillery;
                    hitSoundVolume = 0.5f;
                    trailLength = 1;
                    trailWidth = 1.1f;
                    trailColor = backColor;
                    despawnEffect = Fx.blastExplosion;

                    hitEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // --------------------------------
            // APCR AMMO
            // --------------------------------

            BasicBulletType apcr = new BasicBulletType(16f, 20f) {
                {
                    rangeChange = 4f * 8f; // +32 đơn vị
                    lifetime = (260f + rangeChange) / speed;

                    width = 5f;
                    height = 7f;
                    

                    ammoMultiplier = 6f;
                    pierce = true;
                    pierceCap = 4;
                    armorMultiplier = 1f;

                    frontColor = Color.valueOf("60b5ff");
                    backColor = Color.valueOf("8bc9ff");
                    hitColor = backColor;
                    hitSound = Sounds.explosionDull;
                    hitSoundVolume = 1f;
                    trailLength = 1;
                    trailWidth = 1.1f;
                    trailColor = backColor;

                    hitEffect = despawnEffect = Fx.hitBulletColor;
                    shootEffect = Fx.shootSmall;
                    smokeEffect = Fx.shootSmallSmoke;
                }
            };

            // Đăng ký đạn trước super.init()
            ammo(
                    standardAmmo, standard,
                    heAmmo, he,
                    apcrAmmo, apcr);

            super.init();
        }
    }

    // Chỉ tạo block và thiết lập thông số cơ bản trong load().
    public static void load() {

        zu232 = new ZU232Turret("zu232") {
            {

                requirements(
                        Category.turret,
                        ItemStack.with(
                                Items.silicon, 100,

                                Items.titanium, 50,
                                Items.metaglass, 30,
                                Items.plastanium, 80,
                                Items.thorium, 85));

                size = 3;
                health = 950;
                range = 260f;
                reload = 3.6f;

                // Hai nòng khai hỏa đồng thời.
                shoot = new ShootBarrel() {
                    {
                        shots = 2;
                        shotDelay = 0f;

                        // Tọa độ nòng: X, Y, góc lệch.
                        barrels = new float[] {
                                -2f, 0f, 0f,
                                2f, 0f, 0f
                        };
                    }
                };

                inaccuracy = 6f;
                rotateSpeed = 10f;
                outlineRadius = 1;

                targetAir = true;
                targetGround = true;

                consumeAmmoOnce = false;

                maxAmmo = 90;

                // Thân pháo xoay, base đứng yên.
                drawer = new mindustry.world.draw.DrawTurret();

                recoil = 1.5f;
                recoilTime = 8f;

                shootCone = 90f;

                ammoUseEffect = Fx.casing2;
                ammoEjectBack = 3f;

                shootSound = IDSounds.zu232;
                shootSoundVolume = 0.8f;

                // Build time bằng Salvo.
                buildTime = Blocks.salvo.buildTime;
            }
        };

        // --------------------------------
        // RESEARCH: SAU MAUSER
        // --------------------------------

        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = Mauser.mauser.techNode;

            if (parent == null) {
                Log.warn("ZU-23-2: không tìm thấy Tech Node Mauser");
                return;
            }

            Item steel = getItem("steel");

            ItemStack[] cost = researchCost(
                    parent.requirements,
                    steel);

            TechNode node = TechTree.node(
                    zu232,
                    cost,
                    () -> {
                    });

            node.parent = parent;
            parent.children.add(node);
        });
    }
}
