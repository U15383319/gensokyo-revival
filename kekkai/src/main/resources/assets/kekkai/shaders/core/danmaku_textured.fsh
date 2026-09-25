#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 edgeColor;
in vec4 coreColor;
in vec2 local;
in vec4 params;

out vec4 fragColor;

// Port of DanmakuCore's textured danmaku shader. The grayscale texture is colorized with an overlay blend of the
// edge color, and a screen blend of the core color.

vec3 overlay(vec3 color, vec3 tint) {
    vec3 multiplyPart = 2.0 * color * tint;
    vec3 screenPart = 1.0 - 2.0 * (1.0 - color) * (1.0 - tint);
    float gray = (color.r + color.g + color.b) / 3.0;
    return gray < 0.5 ? multiplyPart : screenPart;
}

vec3 screenInverse(vec3 color, vec3 tint) {
    return 1.0 - 2.0 * color * (1.0 - tint);
}

void main() {
    vec2 uv = vec2(local.x * 0.5 + 0.5, 0.5 - local.y * 0.5);
    vec4 tex = texture(Sampler0, uv);
    if (tex.a < 0.1) {
        discard;
    }
    vec3 linear = pow(tex.rgb, vec3(2.2));
    vec3 combined = overlay(linear, edgeColor.rgb) * screenInverse(linear, coreColor.rgb);
    vec3 rgb = pow(clamp(combined, 0.0, 1.0), vec3(1.0 / 2.2));

    vec4 color = vec4(rgb, tex.a * edgeColor.a) * ColorModulator;
    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
