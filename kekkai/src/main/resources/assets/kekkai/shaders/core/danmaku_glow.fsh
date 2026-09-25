#version 150

#moj_import <fog.glsl>

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 edgeColor;
in vec4 coreColor;
in vec2 local;
// x: core size, y: core hardness, z: edge hardness, w: edge glow
in vec4 params;

out vec4 fragColor;

// Port of DanmakuCore's fancy danmaku shader. The quad is shaded as if it were a sphere seen from the front, so
// dot(normal, view) can be computed from the position on the quad.

// https://github.com/dfelinto/blender/blob/master/intern/cycles/kernel/shaders/node_layer_weight.osl
float facingRatio(float facing, float blend) {
    blend = clamp(blend, 0.0, 1.0 - 1e-5);
    blend = (blend < 0.5) ? 2.0 * blend : 0.5 / (1.0 - blend);
    return 1.0 - pow(facing, blend);
}

// https://github.com/dfelinto/blender/blob/master/intern/cycles/kernel/shaders/node_brightness.osl
float brightContrast(float value, float brightness, float contrast) {
    float a = 1.0 + contrast;
    float b = brightness - contrast * 0.5;
    return max(a * value + b, 0.0);
}

void main() {
    float r2 = dot(local, local);
    if (r2 >= 1.0) {
        discard;
    }
    float facing = sqrt(1.0 - r2);

    float edgeFacing = facingRatio(facing, 0.9);
    float edgeFacingRatio = clamp(brightContrast(edgeFacing, -params.x, params.y), 0.0, 1.0);

    vec4 core = mix(vec4(coreColor.rgb, 1.0), vec4(0.0), facingRatio(facing, 0.01));

    float edgeDefine = clamp(brightContrast(edgeFacing, params.z / -2.0, params.z), 0.0, 1.0);
    vec4 edge = mix(vec4(edgeColor.rgb * params.w, edgeColor.a), vec4(edgeColor.rgb, 0.0), edgeDefine);

    vec4 color = mix(core, edge, edgeFacingRatio) * ColorModulator;
    if (color.a < 0.004) {
        discard;
    }
    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
