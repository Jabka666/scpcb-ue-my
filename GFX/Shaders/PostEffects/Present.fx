//--------------------------------------------------------------------------
//	THIS FILE IS A PRIVATE PROPERTY OF EUCLID LABS STUDIO.
//	THIS SHADER MAY NOT BE USED IN ANY PROJECTS
//	WITHOUT THE EXPLICIT PERMISSION OF THE RIGHTS HOLDER. ANY USE OF THESE FILES
//	IN YOUR PROJECTS REQUIRES PRIOR AGREEMENT WITH THE RIGHTS HOLDER.
//	YOU CAN CONTACT US BY MAILING US ON EUCLIDLABSSTUDIO@GMAIL.COM.
//--------------------------------------------------------------------------

#include "..\Deferred\Tools.fx"

DeclareSampler(ColorMap, 0, BLITZ_FILTER_LINEAR, BLITZ_ADDR_CLAMP, BLITZ_ADDR_CLAMP, 0.0, 1);

struct PS_INPUT
{ 
	float4 Pos 				: OUT_POSITION; 
	float2 TexCoord 		: TEXCOORD0;
}; 

PS_INPUT VertexProcess(VS_INPUT input)
{ 
	PS_INPUT output; 
	output.Pos = mul(input.Pos, ViewProj); 
	output.TexCoord = GetScreenTexCoords(output.Pos) + halfPixel;
	return output;
}

inline float3 ApplySoftShadowDither(float3 color, float2 pixelPos)
{
	float luma = GetIntensity(color);
	float shadowMask = smoothstep(0.0, 0.015, luma) * smoothstep(0.28, 0.04, luma);
	if (shadowMask <= 0.001) return color;

	float n1 = frac(sin(dot(pixelPos, float2(12.9898, 78.233))) * 43758.5453);
	float n2 = frac(sin(dot(pixelPos, float2(39.3468, 11.135))) * 24634.6345);
	float dither = (n1 - n2) * (0.95 / 255.0) * shadowMask;
	return saturate(color + dither);
}

float4 Present(PS_INPUT input) : OUTPUT(0)
{
	#ifdef D3D11
		float2 pixelPos = input.Pos.xy;
	#else
		float2 pixelPos = input.TexCoord * ViewportSize.xy;
	#endif

	float3 color = Sample2DLod0(ColorMap, input.TexCoord).rgb;
	return float4(ApplySoftShadowDither(color, pixelPos), 1.0);
}

float4 PresentACES(PS_INPUT input) : OUTPUT(0)
{
	float3 color = Sample2DLod0(ColorMap, input.TexCoord).rgb;
	color = pow(max(ACESFilm(color), 0.0), 0.707);
	return float4(LinearToSRGB(color), 1.0);
}

float4 PresentPow(PS_INPUT input) : OUTPUT(0)
{
	#ifdef D3D11
		float2 pixelPos = input.Pos.xy;
	#else
		float2 pixelPos = input.TexCoord * ViewportSize.xy;
	#endif

	float3 color = Sample2DLod0(ColorMap, input.TexCoord).rgb;
	color = pow(max(color, 0.0), 0.85);
	return float4(ApplySoftShadowDither(LinearToSRGB(color), pixelPos), 1.0);
}

technique Main
{
	pass p0
	{
		Vertex(VertexProcess);
		Pixel(Present);
		
		#ifndef D3D11
		ZWriteEnable = false;
		ClipPlaneEnable = false;
		Lighting = false;
		#endif
	}
}

technique ACES
{
	pass p0
	{
		Vertex(VertexProcess);
		Pixel(PresentACES);
		
		#ifndef D3D11
		ZWriteEnable = false;
		ClipPlaneEnable = false;
		Lighting = false;
		#endif
	}
}

technique Pow
{
	pass p0
	{
		Vertex(VertexProcess);
		Pixel(PresentPow);
		
		#ifndef D3D11
		ZWriteEnable = false;
		ClipPlaneEnable = false;
		Lighting = false;
		#endif
	}
}
