package octlib.expand.blocks.interfaces;

import arc.math.Mathf;
import arc.util.Time;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Fx;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Fires;
import mindustry.entities.bullet.BulletType;
import mindustry.type.Liquid;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.Floor;
import mindustry.game.Team;

public interface Explodeable {
    BulletType destroyBullet();
    Effect destroyEffect();
    float explosiveness();
    float flammability();
    float charge();
    boolean instantExplode();
    boolean takeDamageFromFire();
    float minFireTemp();

    float maxDurability();
    float defence();

    Block replacementBlock();
    Floor replacementFloor();
    Block replacementOverlay();

    float chainDamage();
    float chainRadius();
    float chainDelay();
    float chainChance();
    boolean chainPierce();

    final Team bulletsTeam = Team.get(128);

    default float durability(Tile tile) {
        return tile.extraData == 0 ? maxDurability() : Float.intBitsToFloat(tile.extraData);
    }

    default void setDurability(Tile tile, float value) {
        if (value >= maxDurability()) {
            tile.extraData = 0;
        } else {
            tile.extraData = Float.floatToIntBits(Math.max(value, 0.001f));
        }
    }

    default void damage(Tile tile, float amount) {
        float dmg = Math.max(amount - defence(), 0f);
        if (dmg > 0f) {
            damagePierce(tile, dmg);
        }
    }

    default void damagePierce(Tile tile, float amount) {
        float next = durability(tile) - amount;
        if (next <= 0f) {
            explode(tile);
        } else {
            setDurability(tile, next);
        }
    }

    default void checkLiquidIgnition(Tile tile, Liquid liquid) {
        if (liquid != null && !Float.isNaN(minFireTemp()) && liquid.temperature >= minFireTemp()) {
            Fires.create(tile);
        }
    }

    default void update(Tile tile) {
        if (Fires.has(tile.x, tile.y)) {
            if (instantExplode()) {
                explode(tile);
            } else if (takeDamageFromFire()) {
                damagePierce(tile, 4f / 60f * Time.delta);
            }
        }
    }

    default void explode(Tile tile) {
        tile.extraData = 0;

        float wx = tile.worldx();
        float wy = tile.worldy();

        if (destroyEffect() != null && destroyEffect() != Fx.none) {
            destroyEffect().at(wx, wy);
        }

        if (destroyBullet() != null) {
            destroyBullet().create(null, bulletsTeam, wx, wy, 0f);
        }

        if (explosiveness() > 0f || flammability() > 0f || charge() > 0f) {
            Damage.dynamicExplosion(
                wx, wy,
                flammability(), explosiveness(), charge(),
                tile.block().size * Vars.tilesize / 2f,
                true, true, null, null
            );
        }

        if (replacementBlock() != null) {
            if (replacementBlock() == Blocks.air) tile.remove();
            else tile.setBlock(replacementBlock());
        }
        if (replacementFloor() != null) {
            tile.setFloor(replacementFloor());
        }
        if (replacementOverlay() != null) {
            tile.setOverlay(replacementOverlay());
        }

        if (chainDamage() > 0f && chainRadius() > 0f) {
            int r = Mathf.ceil(chainRadius());
            float r2 = chainRadius() * chainRadius();

            for (int dx = -r; dx <= r; dx++) {
                for (int dy = -r; dy <= r; dy++) {
                    if ((dx == 0 && dy == 0) || (dx * dx + dy * dy > r2)) continue;
                    Tile other = tile.nearby(dx, dy);
                    if (other == null) continue;
                    if (!Mathf.chance(chainChance())) continue;


                    Time.run(chainDelay(), () -> {
                        if (!Vars.state.isPlaying()) return;

                        if (other.block() instanceof Explodeable b) {
                            if (chainPierce()) b.damagePierce(other, chainDamage());
                            else b.damage(other, chainDamage());
                        } else if (other.floor() instanceof Explodeable f) {
                            if (chainPierce()) f.damagePierce(other, chainDamage());
                            else f.damage(other, chainDamage());
                        }

                        if (other.build != null) {
                            if (chainPierce()) other.build.damagePierce(chainDamage());
                            else other.build.damage(chainDamage());
                        }
                    });
                }
            }
        }
    }
}
