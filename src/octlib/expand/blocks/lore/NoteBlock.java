package octlib.expand.blocks.lore;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.graphics.gl.Shader;
import arc.math.Mathf;
import arc.scene.Element;
import arc.scene.ui.layout.Table;
import arc.struct.ObjectMap;
import arc.util.Scaling;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Sounds;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;
import octlib.expand.blocks.lore.NoteBlock.DissolvingNoteElement;

public class NoteBlock extends Block {
    public String noteFile = "my-mod-note";
    public Sound openSound = Sounds.none;
    public float openSoundVolume = 1f;

    public Effect updateEffect = Fx.none;
    public float updateEffectChance = 0.05f;
    public float updateEffectSpread = 5f;
    public Color updateEffectColor = Color.white;

    public boolean shakeDialogImage = false;
    public float dialogShakeChance = 0.06f;
    public float dialogShakeX = 4f;
    public float dialogShakeY = 2f;

    public boolean oneShot = false; // no, not OneShot. this isn't it...

    // Burning Note?
    public float burnDamage = 0f;
    public float randomBurnDamage = 12f;
    public float randomBurnDamageChance = 0.08f;

    /** shader shinanigans */
    public String dissolveType = "none";
    public String dissolveColor1 = "#ffaa33ff";
    public String dissolveColor2 = "#ff3300ff";

    public Effect burnEffect = Fx.none; // a fireBALLLLLLLLLLLLLLL
    public float burnEffectChance = 0.3f;

    protected Color parsedDissolveColor1 = new Color(1f, 0.67f, 0.2f, 1f);
    protected Color parsedDissolveColor2 = new Color(1f, 0.2f, 0f, 1f);

    private static final ObjectMap<String, NoteFragShader> shaderCache = new ObjectMap<>();

    // the note... is BURNING
    //                    - Albert Einstein, 760 DC

    public NoteBlock(String name) {
        super(name);
        update = true;
        configurable = true;
        drawTeamOverlay = false;
        buildVisibility = BuildVisibility.editorOnly;
    }

    @Override
    public void init() {
        super.init();
        parsedDissolveColor1 = parseHex(dissolveColor1, parsedDissolveColor1);
        parsedDissolveColor2 = parseHex(dissolveColor2, parsedDissolveColor2);
    }

    protected Color parseHex(String hex, Color fallback) {
        if (hex == null || hex.isEmpty()) return fallback.cpy();
        try {
            return Color.valueOf(hex.startsWith("#") ? hex.substring(1) : hex);
        } catch (Exception ignored) {
            return fallback.cpy();
        }
    }

    protected NoteFragShader resolveShader() {
        if (dissolveType == null) return null;
        String key = dissolveType.toLowerCase().trim();
        if (key.isEmpty() || key.equals("none")) return null;

        if (shaderCache.containsKey(key)) {
            return shaderCache.get(key);
        }

        NoteFragShader shader = null;
        try {
            shader = new NoteFragShader("shaders/note_dissolve.vert", "shaders/note_" + key + ".frag");
        } catch (Exception e) {
            Core.app.post(() -> arc.util.Log.err("Failed to load note shader: " + key, e));
        }
        shaderCache.put(key, shader);
        return shader;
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
        public float getDissolveProgress() {
            if (maxHealth <= 0f) return 0f;
            return Mathf.clamp(1f - (health / maxHealth));
        }

        @Override
        public void updateTile() {
            super.updateTile();

            if (updateEffect != null && updateEffect != Fx.none && Mathf.chanceDelta(updateEffectChance)) {
                updateEffect.at(
                    x + Mathf.range(updateEffectSpread),
                    y + Mathf.range(updateEffectSpread),
                    updateEffectColor
                );
            }

            if (burnDamage > 0f) {
                super.damage(burnDamage * Time.delta);

                if (randomBurnDamage > 0f && Mathf.chanceDelta(randomBurnDamageChance)) {
                    super.damage(randomBurnDamage);
                }

                if (burnEffect != null && burnEffect != Fx.none && Mathf.chanceDelta(burnEffectChance)) {
                    burnEffect.at(
                        x + Mathf.range(updateEffectSpread),
                        y + Mathf.range(updateEffectSpread),
                        parsedDissolveColor1
                    );
                }
            }
        }

        @Override
        public void draw() {
            NoteFragShader shader = resolveShader();
            float progress = getDissolveProgress();

            if (shader == null || !shader.isCompiled() || progress <= 0.001f) {
                super.draw();
                return;
            }

            Draw.draw(Draw.z(), () -> {
                shader.configure(region, progress, parsedDissolveColor1, parsedDissolveColor2, id * 42f);
                Draw.shader(shader);
                super.draw();
                Draw.shader();
            });
        }


        @Override
        public void buildConfiguration(Table table) {
            table.button(Icon.eye, Styles.cleari, () -> {
                if (openSound != null && openSound != Sounds.none) {
                    openSound.at(x, y, 1f, openSoundVolume);
                }

                BaseDialog dialog = new BaseDialog(localizedName);
                TextureRegion noteRegion = resolveNoteRegion();
                DissolvingNoteElement noteView = new DissolvingNoteElement(noteRegion, this);

                dialog.cont.center().add(noteView).grow();
                dialog.addCloseButton();

                dialog.update(() -> {
                    if (dead || !isValid()) {
                        dialog.hide();
                    }
                });

                dialog.show();
            }).size(50f);
        }

        @Override
        public void damage(float amount) {
            if (oneShot) {
                try {
                    if (!dead) {
                        this.kill();
                    }
                } catch (Exception ignored) {
                    // no
                }
            } else {
                super.damage(amount);
            }
        }
    }

    public class DissolvingNoteElement extends Element {
        private final TextureRegion noteRegion;
        private final NoteBlockBuild build;
        private float shakeOffsetX = 0f;
        private float shakeOffsetY = 0f;

        public DissolvingNoteElement(TextureRegion noteRegion, NoteBlockBuild build) {
            this.noteRegion = noteRegion;
            this.build = build;
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            if (shakeDialogImage) {
                if (Mathf.chanceDelta(dialogShakeChance)) {
                    shakeOffsetX = Mathf.range(dialogShakeX);
                    shakeOffsetY = Mathf.range(dialogShakeY);
                } else {
                    shakeOffsetX = 0f;
                    shakeOffsetY = 0f;
                }
            }
        }

        @Override
        public void draw() {
            validate();
            Tmp.v1.set(Scaling.fit.apply(noteRegion.width, noteRegion.height, width, height));

            float drawW = Tmp.v1.x;
            float drawH = Tmp.v1.y;
            float drawX = x + (width - drawW) * 0.5f + shakeOffsetX;
            float drawY = y + (height - drawH) * 0.5f + shakeOffsetY;

            NoteFragShader shader = resolveShader();
            float progress = build.getDissolveProgress();

            Draw.color(color.r, color.g, color.b, color.a * parentAlpha);

            if (shader != null && shader.isCompiled() && progress > 0.001f) {
                Draw.flush();
                shader.configure(noteRegion, progress, parsedDissolveColor1, parsedDissolveColor2, build.id * 13.37f);
                Draw.shader(shader);
                Draw.rect(noteRegion, drawX + drawW * 0.5f, drawY + drawH * 0.5f, drawW, drawH);
                Draw.flush();
                Draw.shader();
            } else {
                Draw.rect(noteRegion, drawX + drawW * 0.5f, drawY + drawH * 0.5f, drawW, drawH);
            }
        }
    }

    public static class NoteFragShader extends Shader {
        private float progress;
        private final Color c1 = new Color();
        private final Color c2 = new Color();
        private float seed;
        private float u0, v0, u1, v1;

        public NoteFragShader(String vertPath, String fragPath) {
            super(Vars.tree.get(vertPath), Vars.tree.get(fragPath));
        }

        public void configure(TextureRegion region, float progress, Color col1, Color col2, float seed) {
            this.progress = progress;
            this.c1.set(col1);
            this.c2.set(col2);
            this.seed = seed;
            this.u0 = region.u;
            this.v0 = region.v;
            this.u1 = region.u2;
            this.v1 = region.v2;
        }

        @Override
        public void apply() {
            setUniformf("u_time", Time.time / 60f);
            setUniformf("u_progress", progress);
            setUniformf("u_seed", seed);
            setUniformf("u_color1", c1.r, c1.g, c1.b, c1.a);
            setUniformf("u_color2", c2.r, c2.g, c2.b, c2.a);
            setUniformf("u_uvBounds", u0, v0, u1, v1);
        }
    }
}