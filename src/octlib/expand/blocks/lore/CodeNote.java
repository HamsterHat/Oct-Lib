package octlib.expand.blocks.lore;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import mindustry.entities.Effect;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.gen.Bullet;
import mindustry.gen.Unit;


public class CodeNote extends NoteBlock {
    public Color sparkColor = Color.valueOf("66e3ff");
    public float sparkChance = 0.05f;
    public float sparkSpread = 5f;
    public float sparkSize = 3.5f;

    public final Effect fourPointSpark = new Effect(24f, e -> {
        Draw.color(e.color);
        float len = sparkSize * e.fout();
        float wid = 1.1f * e.fout();
        Drawf.tri(e.x, e.y, wid, len, 0f);
        Drawf.tri(e.x, e.y, wid, len, 90f);
        Drawf.tri(e.x, e.y, wid, len, 180f);
        Drawf.tri(e.x, e.y, wid, len, 270f);
    });

    public CodeNote(String name) {
        super(name);
        destructible = true;
        health = 10;
    }

    public class CodeNoteBuild extends NoteBlockBuild {
        @Override
        public void updateTile() {
            super.updateTile();

            if (Mathf.chanceDelta(sparkChance)) {
                fourPointSpark.at(
                    x + Mathf.range(sparkSpread),
                    y + Mathf.range(sparkSpread),
                    sparkColor
                );
            }
        }

        @Override
        public void damage(float amount) {
            if (!dead) {
                this.kill();
            }
        }



        @Override
        public void onDeconstructed(Unit builder) {
            if (!dead) {
                this.kill();
            }
        }
    }
}
