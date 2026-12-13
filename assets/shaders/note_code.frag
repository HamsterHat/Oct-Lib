#ifdef GL_ES
precision mediump float;
#endif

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
    p = fract(p * vec2(234.34, 435.345));
    p += dot(p, p + 34.23);
    return fract(p.x * p.y);
}

float codeGlyph(vec2 cellUv, float charId) {
    vec2 g = floor(cellUv * vec2(4.0, 6.0));
    if (g.x >= 3.0 || g.y >= 5.0) return 0.0;
    if (charId > 0.94) {
        return (g.y == 0.0) ? 1.0 : 0.0;
    }
    float idx = g.y * 3.0 + g.x;
    float bit = hash21(vec2(floor(charId * 37.0), idx));
    float frame = (g.x == 0.0 || g.x == 2.0) ? 0.35 : 0.0;
    return step(0.52, bit + frame);
}

void main() {
    vec4 tex = texture2D(u_texture, v_texCoords) * v_color;
    if (tex.a <= 0.01) discard;

    vec2 uvSpan = max(u_uvBounds.zw - u_uvBounds.xy, vec2(0.0001));
    vec2 localUv = clamp((v_texCoords - u_uvBounds.xy) / uvSpan, 0.0, 1.0);

    float p = clamp(u_progress, 0.0, 1.0);
    vec2 grid = floor(localUv * 24.0);
    vec2 cellUv = fract(localUv * 24.0);
    float rnd = hash21(grid + u_seed);
    float charId = hash21(grid + floor(u_time * 6.0) * 0.17);

    if (rnd < p * 0.85) discard;

    if (rnd < p * 0.85 + 0.22) {
        float glyph = codeGlyph(cellUv, charId);
        if (glyph < 0.5) discard;
        tex.rgb = mix(u_color2.rgb, u_color1.rgb, charId);
    }

    gl_FragColor = tex;
}
