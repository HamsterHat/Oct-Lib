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


void main() {
    vec2 uvMin = min(u_uvBounds.xy, u_uvBounds.zw);
    vec2 uvMax = max(u_uvBounds.xy, u_uvBounds.zw);
    vec2 uvSpan = max(uvMax - uvMin, vec2(0.0001));
    vec2 localUv = clamp((v_texCoords - uvMin) / uvSpan, 0.0, 1.0);


    vec2 safeSeed = fract(vec2(u_seed * 0.0173, u_seed * 0.0319)) * 64.0;
    float seed1D = safeSeed.x;
    float p = clamp(u_progress, 0.0, 1.0);
    float tStep = mod(floor(u_time * 18.0), 256.0);

    vec2 sampleLocal = localUv;

    float band = floor(localUv.y * 14.0);
    float bandRand = hash21(vec2(band + seed1D, tStep));
    if (bandRand > 1.0 - p * 0.55) {
        float bigShift = (hash21(vec2(band, tStep + 3.1)) - 0.5) * 0.16 * p;
        sampleLocal.x = fract(sampleLocal.x + bigShift);
    }

    float line = floor(localUv.y * 64.0);
    float lineRand = hash21(vec2(line + seed1D * 1.7, tStep * 2.0));
    if (lineRand > 1.0 - p * 0.7) {
        float microShift = (hash21(vec2(line, tStep + 9.4)) - 0.5) * 0.06 * p;
        sampleLocal.x = clamp(sampleLocal.x + microShift, 0.0, 1.0);
    }

    float splitOffset = 0.018 * p * step(0.45, hash21(vec2(tStep, seed1D)));
    vec2 uvR = uvMin + clamp(sampleLocal + vec2(splitOffset, 0.0), 0.0, 1.0) * uvSpan;
    vec2 uvG = uvMin + sampleLocal * uvSpan;
    vec2 uvB = uvMin + clamp(sampleLocal - vec2(splitOffset, 0.0), 0.0, 1.0) * uvSpan;

    vec4 baseTex = texture2D(u_texture, uvG) * v_color;
    float r = texture2D(u_texture, uvR).r * v_color.r;
    float b = texture2D(u_texture, uvB).b * v_color.b;
    vec4 tex = vec4(r, baseTex.g, b, baseTex.a);

    if (tex.a <= 0.01) discard;

    vec2 macroGrid = floor(localUv * 16.0);
    vec2 microGrid = floor(localUv * 48.0);
    vec2 microLocal = fract(localUv * 48.0);

    float macroRnd = hash21(macroGrid + safeSeed);
    float microRnd = hash21(microGrid + safeSeed * 2.3);
    float burst = hash21(macroGrid + tStep * 0.37);

    float decayMap = macroRnd * 0.62 + microRnd * 0.38;
    float threshold = p * 1.08;
    float diff = decayMap - threshold;

    if (diff < 0.0) discard;

    if (burst < p * 0.35) {
        float colPick = step(0.5, hash21(microGrid + tStep));
        tex.rgb = mix(u_color1.rgb, u_color2.rgb, colPick);
    }

    if (diff < 0.14) {
        float t = 1.0 - (diff / 0.14);
        float pxBox = step(0.12, microLocal.x) * step(0.12, microLocal.y);
        vec3 glitchCol = mix(u_color2.rgb, u_color1.rgb, pxBox * step(0.35, microRnd));
        tex.rgb = mix(tex.rgb, glitchCol, smoothstep(0.0, 0.4, t));
    }

    float scanline = 0.88 + 0.12 * sin(localUv.y * 180.0 + mod(u_time, 62.83) * 30.0);
    tex.rgb *= mix(1.0, scanline, p * 0.8);

    gl_FragColor = tex;
}
