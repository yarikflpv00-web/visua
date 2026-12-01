#version 330

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

float msdfMedian(vec3 v) {
    return max(min(v.r, v.g), min(max(v.r, v.g), v.b));
}

void main() {
    vec3 msdf = texture(Sampler0, texCoord0).rgb;
    float sd = msdfMedian(msdf);

    vec2 texSize = vec2(textureSize(Sampler0, 0));
    vec2 dUV = abs(dFdx(texCoord0)) + abs(dFdy(texCoord0));
    float texelPerScreenPx = (dUV.x + dUV.y) * 0.5 * texSize.x;
    texelPerScreenPx = max(texelPerScreenPx, 1e-4);

    float screenPxRange = PX_RANGE / texelPerScreenPx;
    float alpha = clamp((sd - 0.5) * screenPxRange + 0.5, 0.0, 1.0);

    if (alpha <= 0.004) {
        discard;
    }
    fragColor = vec4(vertexColor.rgb, vertexColor.a * alpha) * ColorModulator;
}
