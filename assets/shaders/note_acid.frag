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




float valueNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);

    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));

    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float acidFbm(vec2 p) {
    float v = 0.0;
    float amp = 0.55;
    for (int i = 0; i < 5; i++) {
        v += amp * valueNoise(p);
        p = vec2(p.x * 0.8 + p.y * 0.6, -p.x * 0.6 + p.y * 0.8) * 2.1 + vec2(3.4, 7.1);
        amp *= 0.48;
    }
    return v;
}

void main() {
    vec4 tex = texture2D(u_texture, v_texCoords) * v_color;
    if (tex.a <= 0.01) discard;

    vec2 uvMin = min(u_uvBounds.xy, u_uvBounds.zw);
    vec2 uvMax = max(u_uvBounds.xy, u_uvBounds.zw);
    vec2 uvSpan = max(uvMax - uvMin, vec2(0.0001));
    vec2 localUv = clamp((v_texCoords - uvMin) / uvSpan, 0.0, 1.0);

    vec2 seedOffset = fract(vec2(u_seed * 0.0173, u_seed * 0.0319)) * 64.0;
    vec2 sUv = localUv + seedOffset;

    float p = clamp(u_progress, 0.0, 1.0);

    vec2 distEdge = min(localUv, 1.0 - localUv);
    float borderWeight = smoothstep(0.0, 0.35, min(distEdge.x, distEdge.y));

    float pools = acidFbm(sUv * 4.5);
    float corrosion = acidFbm(sUv * 18.0 + vec2(1.9, 5.3)) * 0.18;
    float acidMap = mix(pools * 0.84, pools, borderWeight) + corrosion;

    float threshold = p * 1.15;
    float diff = acidMap - threshold;

    if (diff < 0.0) discard;

    float stainZone = 1.0 - smoothstep(0.0, 0.24, diff);
    float stainMottle = acidFbm(sUv * 10.0);
    vec3 wetStain = tex.rgb * mix(0.28, 0.55, stainMottle) + u_color2.rgb * 0.14 * stainZone;
    tex.rgb = mix(tex.rgb, wetStain, stainZone * 0.85);

    float darkRim = 1.0 - smoothstep(0.0, 0.075, diff);
    tex.rgb = mix(tex.rgb, tex.rgb * 0.12 + u_color2.rgb * 0.15, darkRim);

    float b1 = valueNoise(sUv * 28.0 + vec2(0.0, u_time * 2.4));
    float b2 = valueNoise(sUv * 42.0 - vec2(u_time * 1.7, 0.0));
    float bubbles = smoothstep(0.55, 0.85, b1 * 0.6 + b2 * 0.4);

    float foamWidth = 0.042 + bubbles * 0.028;
    if (diff < foamWidth) {
        float t = clamp(1.0 - (diff / foamWidth), 0.0, 1.0);
        vec3 acidCol = mix(u_color2.rgb, u_color1.rgb, clamp(pow(t, 1.3) + bubbles * 0.45, 0.0, 1.0));
        tex.rgb = mix(tex.rgb, acidCol, smoothstep(0.0, 0.3, t));
    }

    gl_FragColor = tex;
}
