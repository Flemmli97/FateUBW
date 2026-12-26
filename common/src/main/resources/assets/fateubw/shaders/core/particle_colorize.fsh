#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

vec3 rgb2hsl(vec3 c) {
    float maxC = max(max(c.r, c.g), c.b);
    float minC = min(min(c.r, c.g), c.b);
    float h = 0.0;
    float s = 0.0;
    float l = (maxC + minC) * 0.5;
    if (maxC != minC) {
        float d = maxC - minC;
        s = d / (1 - abs(2 * l - 1));
        if (maxC == c.r)
            h = (c.g - c.b) / d + (c.g < c.b ? 6.0 : 0.0);
        else if (maxC == c.g)
            h = (c.b - c.r) / d + 2.0;
        else
            h = (c.r - c.g) / d + 4.0;
        h /= 6.0;
    }
    return vec3(h, s, l);
}

// Luminance according to ITU-R BT.709-6
float luminance(vec3 color) {
  return 0.2126 * color.r + 0.7152 * color.g + 0.0722 * color.b;
}

float hsl_value(float n1, float n2, float hue) {
  if (hue > 6.0)
    hue -= 6.0;
  else if (hue < 0.0)
    hue += 6.0;

  if (hue < 1.0)
    return n1 + (n2 - n1) * hue;
  else if (hue < 3.0)
    return n2;
  else if (hue < 4.0)
    return n1 + (n2 - n1) * (4.0 - hue);
  else
    return n1;
}

vec3 hsl_lin_linear_rgb(vec3 hsl) {
  if (hsl[1] == 0) {
    return vec3(hsl[2]);
  } else {
    float m2;
    if (hsl[2] <= 0.5)
      m2 = hsl[2] * (1.0 + hsl[1]);
    else
      m2 = hsl[2] + hsl[1] - hsl[2] * hsl[1];
    float m1 = 2.0 * hsl[2] - m2;

    return vec3(hsl_value(m1, m2, hsl[0] * 6.0 + 2.0),
        hsl_value(m1, m2, hsl[0] * 6.0),
        hsl_value(m1, m2, hsl[0] * 6.0 - 2.0));
  }
}

// Implementing https://github.com/GNOME/gimp/blob/master/app/operations/gimpoperationcolorize.c
vec4 colorize(vec4 tex, vec4 color) {
  float lum = luminance(tex.rgb);
  vec3 color_hsl = rgb2hsl(color.rgb);
  float lightness = color_hsl[2] * 2.0 - 1.0;
  if (lightness > 0.0) {
      lum = lum * (1.0 - lightness) + lightness;
  } else if (lightness < 0.0) {
      lum = lum * (lightness + 1.0);
  }
  color_hsl[2] = lum;
  vec3 rgb_out = hsl_lin_linear_rgb(color_hsl);
  tex.rgb = rgb_out;
  return tex;
}

void main() {
  vec4 colorTex = texture(Sampler0, texCoord0);
  vec4 colorIn = vertexColor * ColorModulator;
  vec4 color = colorize(colorTex, colorIn);
  color.a *= colorIn.a;
  if (color.a < 0.2) {
    color.a = 0.2 - (color.a - 0.2) * (color.a - 1.5);
  }
  if (color.a <= 0) {
    discard;
  }
  fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
