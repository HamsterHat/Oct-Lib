package octlib.expand.blocks.defence;

import arc.struct.ObjectSet;
import mindustry.Vars;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.Wall;

public class LoweringWall extends Wall {
    public float damageReduce = 0.9f;

    public LoweringWall(String name) {
        super(name);
    }

    public class LoweringWallBuild extends WallBuild {

        @Override
        public void damage(float damage) {
            float finalDamage = damage * damageReduce;

            super.damage(finalDamage);
        }
        
    }
}
