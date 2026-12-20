package industrial.revolution.content.blocks;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.struct.OrderedSet;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.Edges;
import mindustry.world.Tile;
import mindustry.world.meta.BlockGroup;
import mindustry.world.meta.Env;

import static mindustry.Vars.*;

public class LiquidMassDriver extends Block {

    // ===== Stats =====
    public float range = 440f; // 55 tiles
    public float reload = 200f; // ticks
    public float minDistribute = 10f; // min liquid amount needed to fire / accept

    // ===== Behaviour (same defaults as the item Mass Driver) =====
    public float rotateSpeed = 5f;
    public float translation = 5f;
    public float knockback = 3f;
    public float bulletSpeed = 5.5f;
    public float bulletLifetime = 200f;
    public float shake = 3f;

    // ===== Effects (placeholders, to be discussed) =====
    public BulletType bullet = new LiquidDriverBolt();
    public Effect shootEffect = Fx.shootBig2;
    public Effect smokeEffect = Fx.shootBigSmoke2;
    public Effect receiveEffect = Fx.mineBig;
    public Sound shootSound = Sounds.massdriver;
    public Sound receiveSound = Sounds.massdriverReceive;

    public TextureRegion baseRegion, liquidRegion, topRegion;

    public LiquidMassDriver(String name) {
        super(name);

        update = true;
        solid = true;
        configurable = true;
        hasLiquids = true;
        outputsLiquid = true;
        hasPower = true;
        outlineIcon = false;
        sync = true;
        group = BlockGroup.liquids;
        envEnabled |= Env.space;

        category = Category.liquid;
        size = 2;
        health = 360;
        liquidCapacity = 100f;

        requirements(Category.liquid, ItemStack.with(
                Items.copper, 125,
                Items.lead, 125,
                Items.silicon, 75,
                Items.thorium, 50,
                Items.titanium, 125));

        consumePower(105f / 60f); // 105 power/s

        config(Point2.class, (LiquidMassDriverBuild tile,
                Point2 point) -> tile.link = Point2.pack(point.x + tile.tileX(), point.y + tile.tileY()));
        config(Integer.class, (LiquidMassDriverBuild tile, Integer point) -> tile.link = point);

        buildType = LiquidMassDriverBuild::new;
    }

    @Override
    public void load() {
        super.load();
        baseRegion = Core.atlas.find(name + "-base");
        liquidRegion = Core.atlas.find(name + "-liquid");
        topRegion = Core.atlas.find(name + "-top");
    }

    @Override
    public TextureRegion[] icons() {
        return new TextureRegion[] { baseRegion, region, topRegion };
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, range, Pal.accent);
    }

    public enum DriverState {
        idle, accepting, shooting
    }

    /** Data carried by the projectile. */
    public static class LiquidDriverData {
        public Building from, to;
        public Liquid liquid;
        public float amount;
    }

    /** The projectile that carries the liquid. */
    public static class LiquidDriverBolt extends BulletType {

        private static final Color tmp = new Color();

        @Override
        public void draw(Bullet b) {
            float w = 11f, h = 13f;

            Color front = Pal.bulletYellow;
            Color back = Pal.bulletYellowBack;

            if (b.data() instanceof LiquidDriverData data && data.liquid != null) {
                front = data.liquid.color;
                back = tmp.set(data.liquid.color).lerp(Color.black, 0.35f); // lớp sau tối hơn một chút
            }

            Draw.color(back);
            Draw.rect("shell-back", b.x, b.y, w, h, b.rotation() + 90);
            Draw.color(front);
            Draw.rect("shell", b.x, b.y, w, h, b.rotation() + 90);
            Draw.reset();
        }

        @Override
        public void update(Bullet b) {
            if (!(b.data() instanceof LiquidDriverData data)) {
                b.remove();
                return;
            }
            if (data.to == null || data.from == null || data.to.dead() || data.from.dead())
                return;

            float hitDst = 7f;
            float baseDst = data.from.dst(data.to);
            float dst1 = b.dst(data.from);
            boolean intersect = false;

            // bullet passed the target: check whether it went through it (low FPS)
            if (dst1 > baseDst) {
                float angleTo = b.angleTo(data.to);
                float baseAngle = data.to.angleTo(data.from);
                if (Angles.near(angleTo, baseAngle, 2f)) {
                    intersect = true;
                    b.set(data.to.x + Angles.trnsx(baseAngle, hitDst), data.to.y + Angles.trnsy(baseAngle, hitDst));
                }
            }

            if (Mathf.within(b.x, b.y, data.to.x, data.to.y, hitDst) || intersect) {
                if (data.to instanceof LiquidMassDriverBuild t) {
                    t.handlePayload(b, data);
                }
                b.remove();
                return;
            }

            b.vel.setAngle(Mathf.slerpDelta(b.rotation(), b.angleTo(data.to), 0.1f));
        }
    }

    public class LiquidMassDriverBuild extends Building {
        public int link = -1;
        public float rotation = 90;
        public float reloadCounter = 0f;
        public DriverState state = DriverState.idle;
        public OrderedSet<Tile> waitingShooters = new OrderedSet<>();

        public Tile currentShooter() {
            return waitingShooters.isEmpty() ? null : waitingShooters.first();
        }

        @Override
        public void updateTile() {
            Building linkBuild = world.build(link);
            boolean hasLink = linkValid();

            if (hasLink)
                link = linkBuild.pos();

            if (reloadCounter > 0f) {
                reloadCounter = Mathf.clamp(reloadCounter - edelta() / reload);
            }

            Tile current = currentShooter();
            if (current != null && !shooterValid(current)) {
                waitingShooters.remove(current);
            }

            float space = liquidCapacity - liquids.currentAmount();

            if (state == DriverState.idle) {
                if (!waitingShooters.isEmpty() && space >= minDistribute) {
                    state = DriverState.accepting;
                } else if (hasLink) {
                    state = DriverState.shooting;
                }
            }

            // push liquid out to conduits while not shooting
            if (state == DriverState.idle || state == DriverState.accepting) {
                dumpLiquid(liquids.current());
            }

            if (efficiency <= 0f)
                return;

            if (state == DriverState.accepting) {
                if (currentShooter() == null || space < minDistribute) {
                    state = DriverState.idle;
                    return;
                }
                rotation = Angles.moveToward(rotation, tile.angleTo(currentShooter()), rotateSpeed * efficiency);

            } else if (state == DriverState.shooting) {
                if (!hasLink || (!waitingShooters.isEmpty() && space >= minDistribute)) {
                    state = DriverState.idle;
                    return;
                }

                float targetRotation = angleTo(linkBuild);
                LiquidMassDriverBuild other = (LiquidMassDriverBuild) linkBuild;
                float otherSpace = other.block.liquidCapacity - other.liquids.currentAmount();
                boolean sameLiquid = other.liquids.current() == liquids.current()
                        || other.liquids.currentAmount() < 0.2f;

                if (liquids.currentAmount() >= minDistribute && otherSpace >= minDistribute && sameLiquid) {
                    other.waitingShooters.add(tile);

                    if (reloadCounter <= 0.0001f) {
                        rotation = Angles.moveToward(rotation, targetRotation, rotateSpeed * efficiency);

                        if (other.currentShooter() == tile
                                && other.state == DriverState.accepting
                                && Angles.near(rotation, targetRotation, 2f)
                                && Angles.near(other.rotation, targetRotation + 180f, 2f)) {
                            fire(other);
                            float timeToArrive = Math.min(bulletLifetime, dst(other) / bulletSpeed);
                            Time.run(timeToArrive, () -> {
                                other.waitingShooters.remove(tile);
                                other.state = DriverState.idle;
                            });
                            state = DriverState.idle;
                        }
                    }
                }
            }
        }

        protected void fire(LiquidMassDriverBuild target) {
            LiquidDriverData data = new LiquidDriverData();
            data.from = this;
            data.to = target;
            data.liquid = liquids.current();
            float targetSpace = target.block.liquidCapacity - target.liquids.currentAmount();
            data.amount = Math.min(liquids.currentAmount(), targetSpace);
            liquids.remove(data.liquid, data.amount);

            float angle = angleTo(target);
            float sx = x + Angles.trnsx(angle, translation);
            float sy = y + Angles.trnsy(angle, translation);

            bullet.create(this, team, sx, sy, angle, -1f, bulletSpeed, bulletLifetime, data);

            shootEffect.at(sx, sy, angle);
            smokeEffect.at(sx, sy, angle);
            Effect.shake(shake, shake, this);
            shootSound.at(this, Mathf.random(0.9f, 1.1f));

            reloadCounter = 1f;
        }

        public void handlePayload(Bullet b, LiquidDriverData data) {
            float add = Math.min(data.amount, liquidCapacity - liquids.currentAmount());
            if (add > 0f)
                liquids.add(data.liquid, add);

            Effect.shake(shake, shake, this);
            receiveEffect.at(b);
            receiveSound.at(this, Mathf.random(0.9f, 1.1f));
            reloadCounter = 1f;
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid) {
            return linkValid()
                    && liquids.currentAmount() < liquidCapacity - 0.001f
                    && (liquids.current() == liquid || liquids.currentAmount() < 0.2f);
        }

        @Override
        public boolean canDumpLiquid(Building to, Liquid liquid) {
            if (!linkValid())
                return true;
            Tile other = world.tile(link);
            int rel = relativeTo(other.x, other.y);
            int rel2 = relativeTo(Edges.getFacingEdge(to, this));
            return rel != rel2;
        }

        protected boolean linkValid() {
            if (link == -1)
                return false;
            return world.build(link) instanceof LiquidMassDriverBuild other
                    && other.block == block && other.team == team && within(other, range);
        }

        protected boolean shooterValid(Tile other) {
            return other.build instanceof LiquidMassDriverBuild entity
                    && entity.block == block && entity.link == tile.pos() && within(other, range);
        }

        @Override
        public void draw() {
            // 1. base (đứng yên, dưới cùng)
            Draw.z(Layer.block);
            Draw.rect(baseRegion, x, y);

            // vị trí giật lùi của các lớp xoay
            float ox = Angles.trnsx(rotation + 180f, reloadCounter * knockback);
            float oy = Angles.trnsy(rotation + 180f, reloadCounter * knockback);
            float rot = rotation - 90f;

            // 2. thân (xoay được)
            Draw.z(Layer.turret);
            Drawf.shadow(region, x + ox - (size / 2f), y + oy - (size / 2f), rot);
            Draw.rect(region, x + ox, y + oy, rot);

            // 3. liquid (nằm trên thân)
            if (liquids.currentAmount() > 0.01f) {
                Draw.z(Layer.turret + 0.1f);
                Draw.color(liquids.current().color, Mathf.clamp(liquids.currentAmount() / liquidCapacity * 2f));
                Draw.rect(liquidRegion, x + ox, y + oy, rot);
                Draw.reset();
            }

            // 4. top (trên cùng)
            Draw.z(Layer.turret + 0.2f);
            Draw.rect(topRegion, x + ox, y + oy, rot);
        }

        @Override
        public void drawConfigure() {
            float sin = Mathf.absin(Time.time, 6f, 1f);

            Draw.color(Pal.accent);
            Lines.stroke(1f);
            Drawf.circles(x, y, (tile.block().size / 2f + 1) * tilesize + sin - 2f, Pal.accent);

            for (Tile shooter : waitingShooters) {
                Drawf.circles(shooter.drawx(), shooter.drawy(), (tile.block().size / 2f + 1) * tilesize + sin - 2f,
                        Pal.place);
                Drawf.arrow(shooter.drawx(), shooter.drawy(), x, y, size * tilesize + sin, 4f + sin, Pal.place);
            }

            if (linkValid()) {
                Tile target = world.tile(link);
                Drawf.circles(target.drawx(), target.drawy(), (target.block().size / 2f + 1) * tilesize + sin - 2f,
                        Pal.place);
                Drawf.arrow(x, y, target.drawx(), target.drawy(), size * tilesize + sin, 4f + sin);
            }

            Drawf.dashCircle(x, y, range, Pal.accent);
        }

        @Override
        public boolean onConfigureBuildTapped(Building other) {
            if (this == other) {
                if (link == -1)
                    deselect();
                configure(-1);
                return false;
            }

            if (link == other.pos()) {
                configure(-1);
                return false;
            } else if (other.block == block && other.dst(tile) <= range && other.team == team) {
                configure(other.pos());
                return false;
            }

            return true;
        }

        @Override
        public Point2 config() {
            return Point2.unpack(link).sub(tile.x, tile.y);
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.i(link);
            write.f(rotation);
            write.b((byte) state.ordinal());
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            link = read.i();
            rotation = read.f();
            state = DriverState.values()[read.b()];
        }
    }
}
