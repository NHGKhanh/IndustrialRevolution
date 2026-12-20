package industrial.revolution.content.blocks;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Time;

import mindustry.Vars;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.ui.Bar;
import mindustry.world.blocks.power.NuclearReactor;
import mindustry.world.draw.DrawDefault;
import mindustry.world.draw.DrawGlowRegion;
import mindustry.world.draw.DrawMulti;
import mindustry.world.draw.DrawRegion;
import mindustry.world.meta.BuildVisibility;

public class UraniumReactor extends NuclearReactor {

    public TextureRegion rimRegion;
    public TextureRegion itemRegion;
    public TextureRegion rotatorRegion;

    // Startup duration: 35 seconds
    public float startupTime = 2100f;

    public UraniumReactor(String name) {
        super(name);

        // Basic properties
        size = 5;
        health = 3500;
        category = Category.power;

        // NOTE: requirements are set in init(), because items declared in
        // HJSON (like steel) do not exist yet when this constructor runs.
        buildTime = 2100f;

        // Storage
        itemCapacity = 20;
        liquidCapacity = 60;

        // Nuclear fuel
        itemDuration = 240;
        heatConsumeRate = 0;

        // Heat and coolant
        heating = 0.025f;
        coolantPower = 0.125f;

        // Startup power requirement: 3500 power/second
        consumePower(3500f / 60f);

        // IMPORTANT: PowerGenerator sets consumesPower = false by default, so the power
        // grid never gives this reactor its power status (it stays 0%). Turn it back
        // on.
        consumesPower = true;


        // Maximum power production: 17,500 power/second
        powerProduction = 17500f / 60f;

        // Explosion
        explosionRadius = 19;
        explosionDamage = 1250;

        // Disable heat color overlay
        coolColor = new Color(1f, 1f, 1f, 0f);
        hotColor = new Color(1f, 1f, 1f, 0f);

        // Disable default flash
        flashThreshold = 2f;

        // Sprite layers
        drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                new DrawDefault(),
                new DrawGlowRegion("-glow") {
                    {
                        color = Color.valueOf("7DFF38");
                        alpha = 0.9f;
                        glowIntensity = 0.8f;
                        glowScale = 6f;
                    }
                });

        // Coolant consumption
        consumeLiquid(
                Liquids.cryofluid,
                heating / coolantPower).update(false);

        buildType = UraniumReactorBuild::new;
    }

    @Override
    public void init() {
        Item steel = Vars.content.item("industrial-revolution-steel");
        Item fuel = Vars.content.item("industrial-revolution-enriched-uranium");

        if (steel == null) {
            throw new RuntimeException("Steel not found!");
        }
        if (fuel == null) {
            throw new RuntimeException("Enriched Uranium not found!");
        }

        // Construction cost
        requirements(
                Category.power,
                BuildVisibility.shown,
                ItemStack.with(
                        Items.titanium, 600,
                        Items.copper, 600,
                        Items.lead, 600,
                        Items.thorium, 400,
                        steel, 350,
                        Items.silicon, 400,
                        Items.metaglass, 500));

        fuelItem = fuel;
        consumeItem(fuel);

        super.init();
    }

    @Override
    public void setBars() {
        super.setBars();

        // Startup progress (0 to 1)
        addBar("startup", (UraniumReactorBuild b) -> new Bar("Startup", Pal.accent, () -> b.warmup));

        // Debug bars: show why the reactor does not start
        // Power satisfaction of the grid (must be 100% to start)
        addBar("powersupply",
                (UraniumReactorBuild b) -> new Bar(() -> "Power supply " + (int) (b.power.status * 100f) + "%",
                        () -> Pal.powerBar, () -> b.power.status));

        // Efficiency = lowest of power, fuel and coolant (must be 100% to start)
        addBar("efficiency", (UraniumReactorBuild b) -> new Bar(() -> "Efficiency " + (int) (b.efficiency * 100f) + "%",
                () -> Pal.ammo, () -> b.efficiency));
    }

    @Override
    public void load() {
        super.load();

        rimRegion = Core.atlas.find(name + "-rim");
        itemRegion = Core.atlas.find(name + "-item");
        rotatorRegion = Core.atlas.find(name + "-rotator");
    }

    public class UraniumReactorBuild extends NuclearReactorBuild {

        // Startup progress: 0 to 1
        public float warmup = 0f;

        // Rotator angle (accumulated, so speed changes smoothly with warmup)
        public float rotAngle = 0f;

        public UraniumReactorBuild() {
            UraniumReactor.this.super();
        }

        @Override
        public void updateTile() {
            super.updateTile();

            // Warmup approaches the current efficiency (power, fuel, coolant).
            // Full startup (1.0) only when everything is at 100%.
            float target = (enabled && productionEfficiency > 0f)
                    ? Mathf.clamp(efficiency)
                    : 0f;

            // Ignore tiny floating-point errors so the output stays exactly at max
            if (target > 0.999f) {
                target = 1f;
            }

            // approachDelta stops exactly at the target (no flickering around it)
            warmup = Mathf.approachDelta(warmup, target, 1f / startupTime);

            // Max 12 degrees per tick at full warmup
            rotAngle += warmup * 12f * Time.delta;
        }

        @Override
        public float getPowerProduction() {
            return super.getPowerProduction() * warmup;
        }

        @Override
        public void drawLight() {
            if (productionEfficiency > 0f && enabled) {
                Drawf.light(
                        x, y,
                        100f,
                        Color.valueOf("7DFF38"),
                        0.65f);
            }
        }

        @Override
        public void draw() {
            super.draw();

            Draw.color();

            // Rim: tinted with the cryofluid color, stronger as the coolant tank fills.
            if (rimRegion.found()) {
                float coolantFill = liquids.get(Liquids.cryofluid) / block.liquidCapacity;
                Drawf.liquid(rimRegion, x, y,
                        Mathf.clamp(coolantFill * 2f),
                        Liquids.cryofluid.color);
            }

            // Rotator: always visible, spins only while warmup > 0
            if (rotatorRegion.found()) {
                Draw.rect(rotatorRegion, x, y, rotAngle);
            }

            // Fuel indicator: only when there is fuel inside
            if (productionEfficiency > 0f && enabled) {
                if (itemRegion.found()) {
                    Draw.rect(itemRegion, x, y);
                }
            }

            // Top layer: always visible (the game's own top is only drawn
            // when there is coolant, so we draw it ourselves)
            if (topRegion.found()) {
                Draw.color();
                Draw.rect(topRegion, x, y);
            }

            Draw.reset();
        }
    }
}