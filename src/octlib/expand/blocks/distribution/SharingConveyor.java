package octlib.expand.blocks.distribution;

import arc.struct.ObjectSet;
import mindustry.Vars;
import mindustry.world.Tile;
import mindustry.world.blocks.distribution.Conveyor;

public class SharingConveyor extends Conveyor {
    public float damageReduce = 0.9f;
    private static final ObjectSet<SharingConveyorBuild> targets = new ObjectSet<>();

    public SharingConveyor(String name) {
        super(name);
    }

    public class SharingConveyorBuild extends ConveyorBuild {

        @Override
        public void damage(float damage) {
            float finalDamage = damage * damageReduce;

            targets.clear();
            collectNearbyConveyors();

            int blocks = targets.size;
            float damagePerBlock = finalDamage / Math.max(1, blocks);

            for (SharingConveyorBuild b : targets) {
                b.realDamage(damagePerBlock);
            }
        }

        public void realDamage(float damage) {
            super.damage(damage);
        }

        private void collectNearbyConveyors() {
            for (int x = tile.x - 1; x <= tile.x + 1; x++) {
                for (int y = tile.y - 1; y <= tile.y + 1; y++) {
                    Tile t = Vars.world.tile(x, y);
                    if (t != null && t.build instanceof SharingConveyorBuild other && other.team == team) {
                        targets.add(other);
                    }
                }
            }
        }
    }
}
