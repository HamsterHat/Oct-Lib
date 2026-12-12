package octlib.expand;

import arc.math.Mathf;
import arc.math.geom.Geometry;
import mindustry.Vars;
import mindustry.world.Tile;
import ocltlib.expand.blocks.interfaces.*;

public class ExplodeablesDamage {

    public static void damage(float x, float y, float radius, float amount) {
        damage(x, y, radius, amount, false, true);
    }

    public static void damagePierce(float x, float y, float radius, float amount) {
        damage(x, y, radius, amount, true, true);
    }

    public static void damage(float x, float y, float radius, float amount, boolean pierce, boolean falloff) {
        if (radius <= 0f || amount <= 0f) return;

        int tileRadius = Mathf.ceil(radius / Vars.tilesize);
        int cx = Vars.world.toTile(x);
        int cy = Vars.world.toTile(y);

        Geometry.circle(cx, cy, Vars.world.width(), Vars.world.height(), tileRadius, (tx, ty) -> {
            Tile tile = Vars.world.rawTile(tx, ty);
            if (tile == null) return;

            float dst = Mathf.dst(x, y, tile.worldx(), tile.worldy());
            if (dst > radius) return;

            float dmg = falloff ? amount * (1f - dst / (radius + 0.001f)) : amount;
            if (dmg <= 0f) return;

            if (tile.block() instanceof Explodeable wall) {
                if (pierce) wall.damagePierce(tile, dmg);
                else wall.damage(tile, dmg);
            } else if (tile.floor() instanceof Explodeable floor) {
                if (pierce) floor.damagePierce(tile, dmg);
                else floor.damage(tile, dmg);
            }
        });
    }
}
