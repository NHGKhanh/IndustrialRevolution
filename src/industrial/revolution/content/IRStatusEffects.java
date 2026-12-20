package industrial.revolution.content;

import arc.graphics.Color;
import mindustry.type.StatusEffect;

public class IRStatusEffects{

    // Hiệu ứng suy yếu dùng chung
    public static StatusEffect depletedUraniumWeakening;

    public static void load(){

        depletedUraniumWeakening = new StatusEffect("depleted-uranium-weakening"){{
            color = Color.valueOf("A6A65A");

            // Giảm 15% tốc độ di chuyển
            speedMultiplier = 0.85f;

            // Giảm 15% tốc độ tấn công
            reloadMultiplier = 0.85f;
        }};
    }

    // Tạo hiệu ứng phóng xạ riêng cho từng turret
    public static StatusEffect createRadiation(String name, float damagePerSecond){

        return new StatusEffect(name){{
            color = Color.valueOf("A6A65A");

            // Chuyển DPS thành sát thương mỗi frame
            damage = damagePerSecond / 60f;
        }};
    }
}
