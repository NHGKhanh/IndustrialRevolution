
package industrial.revolution.content;

import arc.math.Mathf;
import arc.struct.Seq;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;
import mindustry.gen.Unit;
import mindustry.type.StatusEffect;

public class ModBullets{

    // Lưu hiệu ứng và thời gian tồn tại
    public static class StatusEntry{
        public StatusEffect effect;
        public float duration;

        public StatusEntry(StatusEffect effect, float duration){
            this.effect = effect;
            this.duration = duration;
        }
    }

    // Đạn hỗ trợ nhiều hiệu ứng trạng thái
    public static class MultiStatusBulletType extends BasicBulletType{

        public Seq<StatusEntry> statusEffects = new Seq<>();

        // Xác suất áp dụng các hiệu ứng tùy chỉnh
        public float customStatusChance = 1f;

        public MultiStatusBulletType(){
            super();
        }

        // Thêm hiệu ứng có sẵn
        public MultiStatusBulletType addStatus(StatusEffect effect, float duration){
            statusEffects.add(new StatusEntry(effect, duration));
            return this;
        }

        // Thêm hiệu ứng phóng xạ với DPS và thời gian riêng
        public MultiStatusBulletType addRadiation(
            String name,
            float damagePerSecond,
            float duration
        ){
            StatusEffect radiation = IRStatusEffects.createRadiation(
                name,
                damagePerSecond
            );

            return addStatus(radiation, duration);
        }

        @Override
        public void hitEntity(Bullet b, Hitboxc entity, float health){
            super.hitEntity(b, entity, health);

            if(entity instanceof Unit unit && Mathf.chance(customStatusChance)){
                for(StatusEntry entry : statusEffects){
                    if(entry.effect != null && entry.duration > 0f){
                        unit.apply(entry.effect, entry.duration);
                    }
                }
            }
        }
    }
}
