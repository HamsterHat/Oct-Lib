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



float ridgedNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);

    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));

    float n = mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
    return 1.0 - abs(n * 2.0 - 1.0);
}

float tornPaperFbm(vec2 p) {
    float v = 0.0;
    float amp = 0.55;
    for (int i = 0; i < 5; i++) {
        v += amp * ridgedNoise(p);
        p = vec2(p.x * 0.8 + p.y * 0.6, -p.x * 0.6 + p.y * 0.8) * 2.15 + vec2(1.7, 9.2);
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
    float borderWeight = smoothstep(0.0, 0.42, min(distEdge.x, distEdge.y));

    float bigTears = tornPaperFbm(sUv * 4.2);
    float fineJagged = tornPaperFbm(sUv * 16.0 + vec2(3.1, 7.4)) * 0.22;
    float burnMap = mix(bigTears * 0.72, bigTears, borderWeight) + fineJagged;

    float threshold = p * 1.18;
    float diff = burnMap - threshold;

    if (diff < 0.0) discard;

    float sootZone = 1.0 - smoothstep(0.0, 0.22, diff);
    float sootMottle = tornPaperFbm(sUv * 11.0);
    vec3 sootColor = tex.rgb * mix(0.06, 0.24, sootMottle);
    tex.rgb = mix(tex.rgb, sootColor, sootZone * 0.92);

    float charZone = 1.0 - smoothstep(0.0, 0.075, diff);
    tex.rgb = mix(tex.rgb, vec3(0.03, 0.015, 0.01), charZone);

    float fireFlicker = tornPaperFbm(sUv * 14.0 - vec2(0.0, u_time * 2.2));
    float emberWidth = 0.032 + fireFlicker * 0.025;
    if (diff < emberWidth) {
        float t = clamp(1.0 - (diff / emberWidth), 0.0, 1.0);
        vec3 ember = mix(u_color2.rgb, u_color1.rgb, pow(t, 1.6));
        float hotSpot = smoothstep(0.68, 0.95, fireFlicker) * t;
        ember += u_color1.rgb * hotSpot * 0.65;
        tex.rgb = mix(tex.rgb, ember, smoothstep(0.0, 0.35, t));
    }

    gl_FragColor = tex;
}
