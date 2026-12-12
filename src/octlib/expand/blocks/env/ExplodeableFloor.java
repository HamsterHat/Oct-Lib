package octlib.expand.blocks.env;

import arc.math.Mathf;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.Puddles;
import mindustry.entities.bullet.BulletType;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.Floor;
import mindustry.gen.*;
import octlib.expand.blocks.interfaces.*;


public class ExplodeableFloor extends Floor implements Explodeable {
    public BulletType destroyBullet = null;
    public float explosiveness = 0f;
    public float flammability = 0f;
    public float charge = 0f;
    public boolean instantExplode = false;
    public boolean takeDamageFromFire = true;
    public float minFireTemp = 0.7f;

    public float maxDurability = 100f;
    public float defence = 0f;

    public Block replacementBlock = null;
    public Floor replacementFloor = null;
    public Block replacementOverlay = null;

    public float chainDamage = 60f;
    public float chainRadius = 1.5f;
    public float chainDelay = 5f;
    public float chainChance = 1f;
    public boolean chainPierce = false;

    public float liquidAmount = 30f;

    public Effect effect = Fx.none;
    public float effectChance = 0.002f;

    public float minStepMass = -1f;
    public float stepDamageMultiplier = 0.005f;
    public boolean stepDamagePierce = true;


    public ExplodeableFloor(String name) {
        super(name);
        saveData = true;
    }

    @Override
    public boolean updateRender(Tile tile) {
        return effect != null && effect != Fx.none;
    }

    @Override
    public void renderUpdate(UpdateRenderState state) {
        if (!Vars.state.isPaused() && Mathf.chanceDelta(effectChance)) {
            effect.at(state.tile.worldx(), state.tile.worldy());
        }
    }

    @Override
    public void explode(Tile tile) {
        if (liquidDrop != null && liquidAmount > 0f) {
            Puddles.deposit(tile, liquidDrop, liquidAmount);
        }
        Explodeable.super.explode(tile);
    }


    @Override
    public void unitOn(Tile tile, Unit unit) {
        super.unitOn(tile, unit);

        if (minStepMass >= 0f && !unit.isFlying() && !unit.hovering() && unit.mass() >= minStepMass) {
            float dmg = unit.mass() * stepDamageMultiplier * arc.util.Time.delta;
            if (dmg > 0f) {
                if (stepDamagePierce) damagePierce(tile, dmg);
                else damage(tile, dmg);
            }
        }
    }

    @Override public BulletType destroyBullet() { return destroyBullet; }
    @Override public Effect destroyEffect() { return destroyEffect; }
    @Override public float explosiveness() { return explosiveness; }
    @Override public float flammability() { return flammability; }
    @Override public float charge() { return charge; }
    @Override public boolean instantExplode() { return instantExplode; }
    @Override public boolean takeDamageFromFire() { return takeDamageFromFire; }
    @Override public float minFireTemp() { return minFireTemp; }

    @Override public float maxDurability() { return maxDurability; }
    @Override public float defence() { return defence; }

    @Override public Block replacementBlock() { return replacementBlock; }
    @Override public Floor replacementFloor() { return replacementFloor; }
    @Override public Block replacementOverlay() { return replacementOverlay; }

    @Override public float chainDamage() { return chainDamage; }
    @Override public float chainRadius() { return chainRadius; }
    @Override public float chainDelay() { return chainDelay; }
    @Override public float chainChance() { return chainChance; }
    @Override public boolean chainPierce() { return chainPierce; }
}
