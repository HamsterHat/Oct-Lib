package octlib.expand.entities.effects;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import mindustry.entities.Effect;
import mindustry.graphics.Layer;

public class FramesEffect extends Effect {
    public String spriteName = "error";
    public int frames = 1;
    public float frameTime = 3f;
    public float defaultSize = 64f;

    public FramesEffect() {
        layer = Layer.effect + 10f;
    }

    @Override
    public void init() {
        lifetime = frames * frameTime;
        clip = Math.max(defaultSize * 2f, 100f);
    }

    @Override
    public void render(EffectContainer e) {
        int frame = Mathf.clamp((int) (e.fin() * frames), 0, frames - 1);
        TextureRegion region = Core.atlas.find(spriteName + frame);
        float s = e.rotation > 0.1f ? e.rotation : defaultSize;

        Draw.z(layer);
        if (region.found()) {
            Draw.color(Color.white);
            Draw.rect(region, e.x, e.y, s, s, 0f);
        } else {
            Draw.color(Color.magenta);
            Fill.square(e.x, e.y, s / 2f);
        }
        Draw.reset();
    }
}
