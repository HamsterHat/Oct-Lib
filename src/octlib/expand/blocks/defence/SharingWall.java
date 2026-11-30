package octlib.expand.blocks.defence;

import arc.struct.ObjectSet;
import mindustry.Vars;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.Wall;

public class SharingWall extends Wall {
    public float damageReduce = 0.9f;
    private static final ObjectSet<SharingWallBuild> targets = new ObjectSet<>();

    public SharingWall(String name) {
        super(name);
    }

    public class SharingWallBuild extends WallBuild {

        @Override
        public void damage(float damage) {
            float finalDamage = damage * damageReduce;

            targets.clear();
            collectNearbyWalls();

            int blocks = 0;
            for (SharingWallBuild b : targets) {
                blocks += b.block.size * b.block.size;
            }

            float damagePerCell = finalDamage / Math.max(1, blocks);

            for (SharingWallBuild b : targets) {
                float share = damagePerCell * (b.block.size * b.block.size);
                b.realDamage(share);
            }
        }

        public void realDamage(float damage) {
            super.damage(damage);
        }

        private void collectNearbyWalls() {
            int offset = (block.size - 1) / 2;
            int minX = tile.x - offset - 1;
            int minY = tile.y - offset - 1;
            int maxX = minX + block.size + 1;
            int maxY = minY + block.size + 1;

            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    Tile t = Vars.world.tile(x, y);
                    if (t != null && t.build instanceof SharingWallBuild other && other.team == team) {
                        targets.add(other);
                    }
                }
            }
        }
    }
}
