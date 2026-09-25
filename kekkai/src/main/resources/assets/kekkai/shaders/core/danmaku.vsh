#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in vec4 CoreColor;
in vec4 Params;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;

out float vertexDistance;
out vec4 edgeColor;
out vec4 coreColor;
out vec2 local;
out vec4 params;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    vertexDistance = fog_distance(ModelViewMat, Position, FogShape);
    edgeColor = Color;
    coreColor = CoreColor;
    local = UV0;
    params = Params;
}
