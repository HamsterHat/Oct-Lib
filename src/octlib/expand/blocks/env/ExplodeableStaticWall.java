package octlib.expand.blocks.env;

import mindustry.content.Blocks;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.world.Block;
import mindustry.world.blocks.environment.Floor;
import mindustry.world.blocks.environment.StaticWall;
import octlib.expand.blocks.interfaces.*;

public class ExplodeableStaticWall extends StaticWall implements Explodeable {
    public BulletType destroyBullet = null;
    public float explosiveness = 0f;
    public float flammability = 0f;
    public float charge = 0f;
    public boolean instantExplode = false;
    public boolean takeDamageFromFire = true;
    public float minFireTemp = 0.7f;

    public float maxDurability = 150f;
    public float defence = 0f;

    public Block replacementBlock = Blocks.air;
    public Floor replacementFloor = null;
    public Block replacementOverlay = null;

    public float chainDamage = 80f;
    public float chainRadius = 1.5f;
    public float chainDelay = 5f;
    public float chainChance = 1f;
    public boolean chainPierce = false;

    public ExplodeableStaticWall(String name) {
        super(name);
        saveData = true;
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
