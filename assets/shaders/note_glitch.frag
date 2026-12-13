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

void main() {
    vec2 uvSpan = max(u_uvBounds.zw - u_uvBounds.xy, vec2(0.0001));
    vec2 localUv = clamp((v_texCoords - u_uvBounds.xy) / uvSpan, 0.0, 1.0);
    vec2 sampleUv = v_texCoords;

    float p = clamp(u_progress, 0.0, 1.0);
    float row = floor(localUv.y * 28.0);
    float jitter = hash21(vec2(row + u_seed, floor(u_time * 16.0)));
    if (jitter > 1.0 - p * 0.45) {
        float shift = (hash21(vec2(row, u_time)) - 0.5) * 0.08 * p;
        sampleUv.x = clamp(sampleUv.x + shift, u_uvBounds.x, u_uvBounds.z);
    }

    vec4 tex = texture2D(u_texture, sampleUv) * v_color;
    if (tex.a <= 0.01) discard;

    vec2 grid = floor(localUv * 32.0);
    vec2 cellLocal = fract(localUv * 32.0);
    float rnd = hash21(grid + u_seed);
    float flick = hash21(grid + floor(u_time * 12.0));

    if (rnd < p * 0.95) discard;

    if (flick < p * 0.28) {
        tex.rgb = mix(u_color1.rgb, u_color2.rgb, step(0.5, rnd));
    }

    if (rnd < p * 0.95 + 0.14) {
        float pxMask = step(0.15, cellLocal.x) * step(0.15, cellLocal.y);
        tex.rgb = mix(u_color2.rgb, u_color1.rgb, pxMask);
    }

    gl_FragColor = tex;
}
