package octlib.expand.blocks.defence;

import mindustry.world.blocks.defense.Wall;

public class StructuredWall extends Wall {
    public float healthRemains = 0.5f;

    public StructuredWall(String name) {
        super(name);
    }

    public class StructuredWallBuild extends WallBuild {

        @Override
        public void damage(float damage) {
            if (health >= maxHealth - 0.01f && damage >= maxHealth) {
                super.damage(maxHealth * (1f - healthRemains));
                return;
            }

            super.damage(damage);
        }
    }
}
