package octlib.expand.entities.bullets;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import octlib.expand.ExplodeablesDamage;

public class ExplodeablesDamagingExplosionBulletType extends BulletType {
    public boolean pierceExplodeables = false;
    public boolean falloffExplodeables = true;
    public float explodeableDamage = -1f;
    public float explodeableRadius = -1f;

    public ExplodeablesDamagingExplosionBulletType() {
        speed = 0f;
        lifetime = 1f;
        damage = 0f;
        collides = false;
        hittable = false;
        absorbable = false;
        reflectable = false;
        keepVelocity = false;
        despawnHit = false;
    }

    @Override
    public void init(Bullet b) {
        super.init(b);

        float dmg = explodeableDamage >= 0f ? explodeableDamage : splashDamage;
        float rad = explodeableRadius >= 0f ? explodeableRadius : splashDamageRadius;

        if (dmg > 0f && rad > 0f) {
            ExplodeablesDamage.damage(b.x, b.y, rad, dmg, pierceExplodeables, falloffExplodeables);
        }

        b.remove();
    }
}
