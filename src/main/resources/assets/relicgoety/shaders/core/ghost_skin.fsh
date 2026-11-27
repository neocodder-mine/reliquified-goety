#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;

out vec4 fragColor;

const vec3 GHOST_BLUE = vec3(185.0, 225.0, 255.0) / 255.0;

void main() {
    vec4 skin = texture(Sampler0, texCoord0);
    if (skin.a < 0.1) {
        discard;
    }

    float shade = dot(skin.rgb, vec3(0.2126, 0.7152, 0.0722));
    vec4 color = vec4(GHOST_BLUE * mix(0.65, 1.0, shade), skin.a) * vertexColor * ColorModulator;
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
    fragColor = linear_fog(color * lightMapColor, vertexDistance, FogStart, FogEnd, FogColor);
}
