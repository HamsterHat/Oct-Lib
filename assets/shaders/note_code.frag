#define HIGHP

varying vec4 v_color;
varying vec2 v_texCoords;

uniform sampler2D u_texture;
uniform float u_time;
uniform float u_progress;
uniform float u_seed;
uniform vec4 u_color1;
uniform vec4 u_color2;
uniform vec4 u_uvBounds;

float hash21(vec2 p) {
    p = mod(p, 289.0);
    p = fract(p * vec2(234.34, 435.345));
    p += dot(p, p + 34.23);
    return fract(p.x * p.y);
}


float codeGlyph(vec2 cellUv, float charId) {
    vec2 g = floor(cellUv * vec2(4.0, 6.0));
    float res = 0.0;
    if (g.x < 3.0 && g.y < 5.0) {
        if (charId > 0.94) {
            res = (g.y == 0.0) ? 1.0 : 0.0;
        } else {
            float idx = g.y * 3.0 + g.x;
            float bit = hash21(vec2(floor(charId * 37.0), idx));
            float frame = (g.x == 0.0 || g.x == 2.0) ? 0.35 : 0.0;
            res = step(0.52, bit + frame);
        }
    }
    return res;
}

void main() {
    vec4 tex = texture2D(u_texture, v_texCoords) * v_color;
    if (tex.a <= 0.01) discard;

    vec2 uvMin = min(u_uvBounds.xy, u_uvBounds.zw);
    vec2 uvMax = max(u_uvBounds.xy, u_uvBounds.zw);
    vec2 uvSpan = max(uvMax - uvMin, vec2(0.0001));
    vec2 localUv = clamp((v_texCoords - uvMin) / uvSpan, 0.0, 1.0);

    vec2 safeSeed = fract(vec2(u_seed * 0.0173, u_seed * 0.0319)) * 64.0;
    float p = clamp(u_progress, 0.0, 1.0);
    float tStep = mod(floor(u_time * 7.0), 256.0);

    vec2 macroGrid = floor(localUv * 12.0);
    vec2 charGrid = floor(localUv * 28.0);
    vec2 charUv = fract(localUv * 28.0);

    float macroRnd = hash21(macroGrid + safeSeed);
    float cellRnd = hash21(charGrid + safeSeed * 1.9);
    float decayMap = macroRnd * 0.55 + cellRnd * 0.45;

    float threshold = p * 1.12;
    float diff = decayMap - threshold;

    if (diff < 0.0) discard;

    float charId = hash21(charGrid + tStep * 0.23);
    float glyph = codeGlyph(charUv, charId);

    float taintZone = 1.0 - smoothstep(0.0, 0.26, diff);
    if (taintZone > 0.01) {
        vec3 codeTint = mix(u_color2.rgb, u_color1.rgb, glyph);
        tex.rgb = mix(tex.rgb, codeTint, taintZone * 0.65);
    }

    if (diff < 0.16) {
        float t = clamp(1.0 - (diff / 0.16), 0.0, 1.0);
        vec2 pxGrid = floor(charUv * 4.0);
        float microPx = step(0.45, hash21(charGrid * 4.0 + pxGrid + tStep));
        float pattern = mix(glyph, microPx, smoothstep(0.4, 1.0, t));

        if (pattern < 0.5) discard;

        vec3 activeCol = mix(u_color2.rgb, u_color1.rgb, clamp(charId + t * 0.4, 0.0, 1.0));
        tex.rgb = mix(tex.rgb, activeCol, smoothstep(0.0, 0.35, t));
    }

    gl_FragColor = tex;
}
