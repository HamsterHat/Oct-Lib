package octlib.expand.blocks.lore;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.g2d.TextureRegion;
import arc.scene.ui.layout.Table;
import arc.util.Scaling;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Sounds;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;

public class NoteBlock extends Block {
    public String noteFile = "my-mod-note";
    public Sound openSound = Sounds.none;
    public float openSoundVolume = 1f;

    public NoteBlock(String name) {
        super(name);
        update = true;
        configurable = true;
        drawTeamOverlay = false;
        buildVisibility = BuildVisibility.editorOnly;
    }

    protected TextureRegion resolveNoteRegion() {
        String locale = Core.settings.getString("locale", "en");
        String localizedKey = noteFile + "_" + locale;
        String fallbackKey = noteFile + "_en";

        if (Core.atlas.has(localizedKey)) return Core.atlas.find(localizedKey);
        if (Core.atlas.has(fallbackKey)) return Core.atlas.find(fallbackKey);
        throw new RuntimeException("Missing note sprite: " + localizedKey + " / " + fallbackKey);
    }

    public class NoteBlockBuild extends Building {


        @Override
        public void buildConfiguration(Table table) {
            table.button(Icon.eye, Styles.cleari, () -> {
                if (openSound != null && openSound != Sounds.none) {
                    openSound.at(x, y, 1f, openSoundVolume);
                }

                BaseDialog dialog = new BaseDialog(localizedName);
                dialog.cont.center().image(resolveNoteRegion()).scaling(Scaling.fit);
                dialog.addCloseButton();
                dialog.show();
            }).size(50f);
        }
    }
}
