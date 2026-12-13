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

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash21(i), hash21(i + vec2(1.0, 0.0)), f.x),
        mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0, 1.0)), f.x),
        f.y
    );
}

float fbm(vec2 p) {
    float v = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        v += amp * noise(p);
        p *= 2.03;
        amp *= 0.5;
    }
    return v;
}

void main() {
    vec4 tex = texture2D(u_texture, v_texCoords) * v_color;
    if (tex.a <= 0.01) discard;

    vec2 uvSpan = max(u_uvBounds.zw - u_uvBounds.xy, vec2(0.0001));
    vec2 localUv = clamp((v_texCoords - u_uvBounds.xy) / uvSpan, 0.0, 1.0);
    vec2 sUv = localUv + vec2(u_seed, u_seed * 0.7);

    float p = clamp(u_progress, 0.0, 1.0);
    float n1 = fbm(sUv * 9.0 + vec2(sin(u_time * 0.8), cos(u_time * 0.8)) * 0.25);
    float n2 = noise(sUv * 26.0 + u_time * 1.8);
    float mask = n1 * 0.82 + n2 * 0.18;
    float thresh = p * 1.08;

    if (mask < thresh) discard;

    float edge = thresh + 0.11 - mask;
    if (edge > 0.0) {
        float t = clamp(edge / 0.11, 0.0, 1.0);
        float bubble = step(0.55, noise(sUv * 38.0 - vec2(0.0, u_time * 2.5)));
        vec3 acidCol = mix(u_color2.rgb, u_color1.rgb, clamp(t + bubble * 0.35, 0.0, 1.0));
        tex.rgb = mix(tex.rgb, acidCol, smoothstep(0.0, 0.35, t));
    }

    gl_FragColor = tex;
}
