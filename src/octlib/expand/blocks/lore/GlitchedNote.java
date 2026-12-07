package octlib.expand.blocks.lore;

import arc.graphics.Color;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.scene.ui.Image;
import arc.scene.ui.layout.Table;
import arc.util.Scaling;
import arc.util.Time;
import mindustry.entities.Effect;
import mindustry.gen.Icon;
import mindustry.gen.Sounds;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;

public class GlitchedNote extends NoteBlock {
    public Color glitchColor1 = Color.valueOf("ff0055");
    public Color glitchColor2 = Color.valueOf("00ffcc");

    public float glitchChance = 0.08f;
    public float glitchSpread = 6f;
    public boolean shakeDialogImage = true;

    public final Effect glitchEffect = new Effect(18f, e -> {
        Draw.color(e.color);
        float w = Mathf.randomSeed(e.id, 1.5f, 5f);
        float h = Mathf.randomSeed(e.id + 1, 1f, 2.5f);
        Fill.rect(e.x, e.y, w, h);
    });

    public GlitchedNote(String name) {
        super(name);
    }

    public class GlitchedNoteBuild extends NoteBlockBuild {
        @Override
        public void updateTile() {
            super.updateTile();

            if (Mathf.chanceDelta(glitchChance)) {
                Color col = Mathf.chance(0.5) ? glitchColor1 : glitchColor2;
                glitchEffect.at(
                    x + Mathf.range(glitchSpread),
                    y + Mathf.range(glitchSpread),
                    col
                );
            }
        }

        @Override
        public void buildConfiguration(Table table) {
            table.button(Icon.eye, Styles.cleari, () -> {
                if (openSound != null && openSound != Sounds.none) {
                    openSound.at(x, y, 1f, openSoundVolume);
                }

                BaseDialog dialog = new BaseDialog(localizedName);
                TextureRegion region = resolveNoteRegion();
                Image img = new Image(region);
                img.setScaling(Scaling.fit);

                if (shakeDialogImage) {
                    img.update(() -> {
                        if (Mathf.chanceDelta(0.06)) {
                            img.setTranslation(Mathf.range(4f), Mathf.range(2f));
                        } else {
                            img.setTranslation(0f, 0f);
                        }
                    });
                }

                dialog.cont.center().add(img);
                dialog.addCloseButton();
                dialog.show();
            }).size(50f);
        }
    }
}
