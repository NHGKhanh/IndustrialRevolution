
package industrial.revolution.content.blocks;

import industrial.revolution.content.draw.DrawShiftedTurret;
import industrial.revolution.content.IDSounds;

import java.util.Arrays;

import arc.Events;
import arc.graphics.Color;
import arc.util.Log;
import mindustry.Vars;

import mindustry.content.Blocks;

import mindustry.content.Fx;

import mindustry.game.EventType.ContentInitEvent;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.pattern.ShootAlternate;

import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;

import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.draw.DrawTurret;

import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.entities.part.RegionPart;

public class AK130 {

    public static ItemTurret ak130;

    // =============================================
    // GET ITEM FROM HJSON
    // =============================================

    private static Item getItem(String name) {
        String id = "industrial-revolution-" + name;
        Item item = Vars.content.item(id);

        if (item == null) {
            throw new IllegalStateException(
                    "AK130 cannot find item: " + id);
        }

        return item;
    }

    // =============================================
    // TURRET CLASS
    // =============================================

    public static class AK130Turret extends ItemTurret {

        public AK130Turret(String name) {
            super(name);
        }

        @Override
        public void init() {

            shootY = 42f;
            Item artilleryShell = getItem("artillery-shell");

            // =================================
            // ARTILLERY AMMO
            // =================================
            BasicBulletType artillery = new BasicBulletType(13f, 200f) {
                {
                    // Range: 60 tiles (480f)
                    lifetime = 480f / speed;

                    width = 11f;
                    height = 20f;
                    ammoMultiplier = 1f;

                    // Splash damage (7 ô)
                    splashDamage = 250f;
                    splashDamageRadius = 56f;
                    scaledSplashDamage = true;

                    // Fragmentation
                    fragBullets = 8;
                    fragRandomSpread = 360f;
                    fragBullet = new BasicBulletType(10f, 18f) {
                        {
                            lifetime = 80f / speed; // 8 ticks = bay tỏa ra 10 ô quanh tâm nổ

                            width = 4f;
                            height = 7f;
                            pierce = true;
                            pierceCap = 2;
                            collidesAir = true;

                            frontColor = Color.valueOf("ff3e00");
                            backColor = Color.valueOf("ff906d");

                            hitEffect = Fx.hitBulletSmall;
                            despawnEffect = Fx.none;
                        }
                    };

                    // Projectile colors
                    frontColor = Color.valueOf("ffe6a6");
                    backColor = Color.valueOf("ffb347");
                    hitColor = backColor;

                    // Trail
                    trailLength = 8;
                    trailWidth = 2f;
                    trailColor = backColor;

                    // Effects
                    hitSound = IDSounds.atakaHit;
                    hitSoundVolume = 1.5f;

                    hitEffect = Fx.massiveExplosion;
                    despawnEffect = Fx.blastExplosion;
                    shootEffect = Fx.shootBig;
                    smokeEffect = Fx.shootBigSmoke;
                }
            };

            // Register ammunition
            ammo(artilleryShell, artillery);

            super.init();
        }
    }

    // =============================================
    // LOAD
    // =============================================

    public static void load() {

        ak130 = new AK130Turret("ak130") {
            {

                // =================================
                // BASIC CONFIGURATION
                // =================================

                size = 5;
                buildTime = Blocks.foreshadow.buildTime;

                health = 5500;

                requirements(
                        Category.turret,
                        Arrays.stream(Blocks.foreshadow.requirements)
                                .map(stack -> new ItemStack(
                                        stack.item,
                                        Math.round(stack.amount * 1.3f)))
                                .toArray(ItemStack[]::new));

                // =================================
                // PIVOT OFFSET
                // =================================

                float pivotOffset = 14f;

                recoils = 2;

                DrawTurret turretDrawer = new DrawTurret();

                turretDrawer.parts.add(new RegionPart("-barrel-left") {
                    {
                        progress = PartProgress.recoil;
                        recoilIndex = 0;
                        under = true;
                        moveY = -3f;
                        outline = false;
                    }
                });

                turretDrawer.parts.add(new RegionPart("-barrel-right") {
                    {
                        progress = PartProgress.recoil;
                        recoilIndex = 1;
                        under = true;
                        moveY = -3f;
                        outline = false;
                    }
                });

                drawer = new DrawShiftedTurret(14f, turretDrawer);

                // =================================
                // FIRING CONFIGURATION
                // =================================

                range = 480f;
                rotateSpeed = 1.25f;
                outlineIcon = false;

                targetAir = true;
                targetGround = true;
                inaccuracy = 0.25f;

                reload = 45f;
                shootCone = 1.5f;

                // Two barrels alternate firing
                shoot = new ShootAlternate(4.75f);

                shootY = 14f + pivotOffset;

                // =================================
                // POWER
                // =================================

                consumePower(16f);

                // =================================
                // AMMO
                // =================================

                maxAmmo = 60;
                consumeAmmoOnce = true;

                ammoUseEffect = Fx.none;

                // =================================
                // SOUND
                // =================================

                shootSound = IDSounds.explosionbig;
                shootSoundVolume = 1f;

            }
        };

        // =============================================
        // RESEARCH: AFTER STRYKER
        // COST: SAME AS FORESHADOW
        // =============================================

        Events.on(ContentInitEvent.class, event -> {

            TechNode parent = Stryker.stryker.techNode;

            if (parent == null || Blocks.foreshadow.techNode == null) {
                Log.warn("AK130: Cannot find Tech Node");
                return;
            }

            ItemStack[] cost = Arrays.stream(Blocks.foreshadow.techNode.requirements)
                    .map(stack -> new ItemStack(
                            stack.item,
                            Math.round(stack.amount * 1.5f)))
                    .toArray(ItemStack[]::new);

            TechNode node = TechTree.node(ak130, cost, () -> {
            });

            node.parent = parent;
            parent.children.add(node);
        });
    }
}
