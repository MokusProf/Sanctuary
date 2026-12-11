#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

in float sphericalVertexDistance;
in float cylindricalVertexDistance;
in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
    mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 4; i++) {
            v += a * noise(p);
            p *= 2.0;
            a *= 0.5;
    }
        return v;
}

void main() {
    float time = GameTime * 1200.0;
    vec2 uv = texCoord0 * vec2(70.0, 45.0);

    float heat = fbm(uv + vec2(0.0, time * 3.0));
    float flicker = fbm(uv * 1.7 + vec2(time * 0.5, time * 5.0));
    float flame = smoothstep(0.38, 0.8, heat * 0.7 + flicker * 0.5);

    if (flame < 0.1) {
    discard;
    }

    vec3 tint = vertexColor.rgb;
    vec3 color = mix(tint, vec3(1.0), smoothstep(0.7, 1.0, flame) * 0.6) * (0.6 + flame * 1.8);

    float fade = 1.0 - total_fog_value(sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd);
    fragColor = vec4(color * fade, flame);
}