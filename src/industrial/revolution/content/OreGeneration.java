
package industrial.revolution.content;

import arc.Events;
import arc.util.noise.Simplex;

import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Planets;
import mindustry.game.EventType.WorldLoadEvent;
import mindustry.type.Sector;
import mindustry.world.Block;
import mindustry.world.Tile;

public class OreGeneration {

    // Kích thước mảng quặng
    private static final float SCALE = 24.428572f;

    // Độ hiếm: càng cao càng ít quặng
    private static final float THRESHOLD = 0.846f;

    private static boolean loaded = false;

    public static void load() {

        if (loaded) return;
        loaded = true;

        Events.on(WorldLoadEvent.class, e -> {

            // Chỉ áp dụng trong Chiến dịch
            if (!Vars.state.isCampaign()) return;

            Sector sector = Vars.state.rules.sector;
            if (sector == null) return;

            // Chỉ áp dụng cho Serpulo
            if (sector.planet != Planets.serpulo) return;

            // Bỏ qua khu vực đã có bản lưu
            if (sector.save != null) return;

            // Lấy Quặng Sắt 
            Block ore = Vars.content.block(
                "industrial-revolution-iron-ore"
            );

            if (ore == null) return;

            generateOre(ore, sector.id);
        });
    }

    private static void generateOre(Block ore, int sectorId) {

        // Seed cố định theo từng khu vực
        int seed = sectorId + 7777;

        for (Tile tile : Vars.world.tiles) {

            // Không ghi đè công trình hoặc tường
            if (tile.block() != Blocks.air) continue;

            // Không ghi đè quặng có sẵn
            if (tile.overlay() != Blocks.air) continue;

            // Không sinh trên ô chất lỏng
            if (tile.floor().isLiquid) continue;

            double noise = Simplex.noise2d(
                seed,
                2,
                0.5,
                1.0 / SCALE,
                tile.x,
                tile.y
            );

            if (noise > THRESHOLD) {
                tile.setOverlay(ore);
            }
        }
    }
}
