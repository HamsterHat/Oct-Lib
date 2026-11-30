package octlib.expand.blocks.lore;

import arc.Core;
import arc.audio.Sound;
import arc.scene.ui.layout.Table;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Sounds;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;

public class SoundplayBlock extends Block {
    public String soundFile = "my-mod-sound";
    public float volume = 1f;

    public SoundplayBlock(String name) {
        super(name);
        update = true;
        configurable = true;
        drawTeamOverlay = false;
        buildVisibility = BuildVisibility.editorOnly;
    }

    protected Sound resolveSound() {
        String locale = Core.settings.getString("locale", "en");
        String localizedPath = soundFile + "_" + locale;
        String fallbackPath = soundFile + "_en";

        Sound localized = Vars.tree.loadSound(localizedPath);
        if (localized != null && localized != Sounds.none) return localized;

        Sound fallback = Vars.tree.loadSound(fallbackPath);
        if (fallback != null && fallback != Sounds.none) return fallback;

        throw new RuntimeException("Missing sound: " + localizedPath + " / " + fallbackPath);
    }

    public class SoundplayBlockBuild extends Building {
        @Override
        public void buildConfiguration(Table table) {
            table.button(Icon.play, Styles.cleari, () -> {
                resolveSound().at(x, y, 1f, volume);
            }).size(50f);
        }
    }
}
