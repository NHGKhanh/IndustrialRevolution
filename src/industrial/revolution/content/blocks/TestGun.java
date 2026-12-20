
package industrial.revolution.content.blocks;

import arc.graphics.Color;
import industrial.revolution.content.IDSounds;
import mindustry.content.Fx;
import mindustry.content.Liquids;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.blocks.defense.turrets.PowerTurret;
import mindustry.world.consumers.ConsumeLiquidFilter;
import mindustry.world.draw.DrawRegion;
import mindustry.world.meta.BuildVisibility;

public class TestGun {

    public static PowerTurret testGun;

    public static class TestGunTurret extends PowerTurret {

        public TestGunTurret(String name) {
            super(name);

            buildType = TestGunBuild::new;

            // Nhận nước và Cryofluid
            ConsumeLiquidFilter coolantConsumer = new ConsumeLiquidFilter(
                liquid -> liquid == Liquids.water ||
                          liquid == Liquids.cryofluid,
                0.2f
            );

            coolantConsumer.optional = true;
            coolantConsumer.booster = true;
            consume(coolantConsumer);

            // Tắt hệ số làm mát mặc định,
            // sử dụng hệ số riêng bên dưới
            coolantMultiplier = 0f;
        }

        public class TestGunBuild extends PowerTurretBuild {

            @Override
            protected float baseReloadSpeed() {
                float speed = super.baseReloadSpeed();

                // Cryofluid: tăng 100%
                if (liquids.get(Liquids.cryofluid) > 0.001f) {
                    return speed * 2f;
                }

                // Nước: tăng 50%
                if (liquids.get(Liquids.water) > 0.001f) {
                    return speed * 1.5f;
                }

                return speed;
            }
        }
    }

    public static void load() {

        testGun = new TestGunTurret("test-gun") {{

            // Kích thước và độ bền
            size = 2;
            health = 500;

            // Không cần điện
            hasPower = false;

            // Hiển thị và mở khóa tự do
            buildVisibility = BuildVisibility.shown;
            alwaysUnlocked = true;

            // Không cần nguyên liệu xây dựng
            requirements(Category.turret, new ItemStack[0]);
            buildTime = 0f;
            buildCostMultiplier = 0f;

            // Chỉ dùng sprite test-gun-base
            drawer = new DrawRegion("-base");

            // Thông số bắn
            reload = 60f / 6.6666f;
            rotateSpeed = 90f;
            range = 200f;

            targetAir = true;
            targetGround = true;

            // Âm thanh thử nghiệm
            shootSound = IDSounds.btr80;
            shootSoundVolume = 1f;

            // Đạn cơ bản
            shootType = new BasicBulletType(8f, 10f) {{

                lifetime = 25f;

                width = 4f;
                height = 8f;

                frontColor = Color.white;
                backColor = Color.gray;
                hitColor = Color.gray;

                shootEffect = Fx.shootSmall;
                smokeEffect = Fx.shootSmallSmoke;
                hitEffect = Fx.hitBulletSmall;
                despawnEffect = Fx.none;
            }};
        }};
    }
}
