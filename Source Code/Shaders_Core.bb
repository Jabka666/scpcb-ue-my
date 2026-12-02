Function LoadEffectEx%(File$, Defines$ = "", Necessary% = True)
	Local Effect% = LoadEffect(File, Defines)
	
	If Necessary And GetEffectError() <> "" Then RuntimeErrorEx(Format(Format(GetLocalString("runerr", "effect.failed.load"), File, "{0}"), GetEffectError(), "{1}"))
	UpdateLoadingContinuous()
	Return(Effect)
End Function

Const DEFERRED_PATH$ = "GFX\Shaders\Deferred\"
Const POSTEFFECTS_PATH$ = "GFX\Shaders\PostEffects\"

Global PostEffectQuad%

Global BloomEffect%
Global BloomTex%, BloomH_A%, BloomV_A%, BloomH_B%, BloomV_B%, BloomH_C%, BloomV_C%

Global ColorCorrectionEffect%
Global PresentEffect%

Global SSAOEffect%, SSAOBlurH%, SSAOBlurV%, SSAODepth%, SSAODepthLow%, SSAONormalLow%

Global LinearDepth%

Global SSREffect%

Global NoiseTexture%

Global FXAAEffect%

Global MotionBlurEffect%

Global GammaEffect%

Global FogEffect%

Global BilateralBlurEffect%

Global PostEffect%

Function InitShaders%()
	ReloadPostEffects()
	
	If BloomEffect = 0 Then BloomEffect = LoadEffectEx(POSTEFFECTS_PATH + "Bloom.fx")
	If PresentEffect = 0 Then PresentEffect = LoadEffectEx(POSTEFFECTS_PATH + "Present.fx")
	If SSAOEffect = 0 Then SSAOEffect = LoadEffectEx(POSTEFFECTS_PATH + "SSAO.fx")
	If FXAAEffect = 0 Then FXAAEffect = LoadEffectEx(POSTEFFECTS_PATH + "FXAA.fx")
	If MotionBlurEffect = 0 Then MotionBlurEffect = LoadEffectEx(POSTEFFECTS_PATH + "MotionBlur.fx")
	If FogEffect = 0 Then FogEffect = LoadEffectEx(POSTEFFECTS_PATH + "Fog.fx", "", True)
	If BilateralBlurEffect = 0 Then BilateralBlurEffect = LoadEffectEx(POSTEFFECTS_PATH + "BilateralBlur.fx", "", True)
	If SSREffect = 0 Then SSREffect = LoadEffectEx(POSTEFFECTS_PATH + "SSR.fx", "", True)
	PostEffect = 0
End Function

Global BloomHighestSizeX#, BloomHighestSizeY#
Global BloomLumaInvX#, BloomLumaInvY#
Global BloomBlurAInvX#, BloomBlurAInvY#
Global BloomBlurBInvX#, BloomBlurBInvY#
Global BloomBlurCInvX#, BloomBlurCInvY#
Global BloomFinalInvX#, BloomFinalInvY#

Function ReloadPostEffects%()
	Local MRTColorWidth% = TextureWidth(MRTColor)
	Local MRTColorHeight% = TextureHeight(MRTColor)
	
	PostEffect = 0
	If PostEffectQuad <> 0
		FreeEntity(PostEffectQuad)
		
		If BloomTex <> 0 Then FreeTexture(BloomTex)
		If BloomH_A <> 0 Then FreeTexture(BloomH_A)
		If BloomV_A <> 0 Then FreeTexture(BloomV_A)
		If BloomH_B <> 0 Then FreeTexture(BloomH_B)
		If BloomV_B <> 0 Then FreeTexture(BloomV_B)
		If BloomH_C <> 0 Then FreeTexture(BloomH_C)
		If BloomV_C <> 0 Then FreeTexture(BloomV_C)
		If SSAOBlurV <> 0 Then FreeTexture(SSAOBlurV)
		If SSAOBlurH <> 0 Then FreeTexture(SSAOBlurH)
		If SSAODepth <> 0 Then FreeTexture(SSAODepth)
		If SSAODepthLow <> 0 Then FreeTexture(SSAODepthLow)
		If SSAONormalLow <> 0 Then FreeTexture(SSAONormalLow)
		If LinearDepth <> 0 Then FreeTexture(LinearDepth)
	EndIf
	
	PostEffectQuad = CreateFullscreenQuad(TextureWidth(MRTColor), TextureHeight(MRTColor), QuadCamera)
	EntityTexture(PostEffectQuad, MRTColor, 0, 0)
	EntityOrder(PostEffectQuad, 10000000)
	EntityFX(PostEffectQuad, 8)
	HideEntity(PostEffectQuad)
	
	BloomTex = CreateTexture(MRTColorWidth / 2, MRTColorHeight / 2, 256 + 16384)
	BloomH_A = CreateTexture(MRTColorWidth / 2, MRTColorHeight / 2, 256 + 16384)
	BloomV_A = CreateTexture(MRTColorWidth / 2, MRTColorHeight / 2, 256 + 16384)
	
	BloomH_B = CreateTexture(MRTColorWidth / 4, MRTColorHeight / 4, 256 + 16384)
	BloomV_B = CreateTexture(MRTColorWidth / 4, MRTColorHeight / 4, 256 + 16384)
	
	BloomH_C = CreateTexture(MRTColorWidth / 8, MRTColorHeight / 8, 256 + 16384)
	BloomV_C = CreateTexture(MRTColorWidth / 8, MRTColorHeight / 8, 256 + 16384)
	
	SSAOBlurV = CreateTexture(MRTColorWidth / 2, MRTColorHeight / 2, 256 + 32768)
	SSAOBlurH = CreateTexture(MRTColorWidth / 2, MRTColorHeight / 2, 256 + 32768)
	SSAODepth = CreateTexture(MRTColorWidth, MRTColorHeight, 256 + 8192)
	SSAODepthLow = CreateTexture(MRTColorWidth / 2, MRTColorHeight / 2, 256 + 8192)
	SSAONormalLow = CreateTexture(MRTColorWidth / 2, MRTColorHeight / 2, 256 + 16384)
	
	LinearDepth = CreateTexture(MRTColorWidth, MRTColorHeight, 1024 + 256 + 8192)
	
	BloomHighestSizeX = 1080.0 * Float(TextureWidth(MRTColor)) / Float(TextureHeight(MRTColor))
	BloomHighestSizeY = 1080.0
	
	BloomLumaInvX = 0.5 / TextureWidth(BloomTex) * 2
	BloomLumaInvY = 0.5 / TextureHeight(BloomTex) * 2
	
	BloomBlurAInvX = 0.5 / TextureWidth(BloomTex)
	BloomBlurAInvY = 0.5 / TextureHeight(BloomTex)
	
	BloomBlurBInvX = 1.0 / TextureWidth(BloomV_A)
	BloomBlurBInvY = 1.0 / TextureHeight(BloomV_A)
	
	BloomBlurCInvX = 1.0 / TextureWidth(BloomV_B)
	BloomBlurCInvY = 1.0 / TextureHeight(BloomV_B)
	
	BloomFinalInvX = 0.5 / TextureWidth(BloomTex)
	BloomFinalInvY = 0.5 / TextureHeight(BloomTex)
End Function

Function ProcessBloomAndSSAO%(Cam%, BloomThreshold#, Strength#, Radius#)
	ProcessSSAO(Cam, Strength, Radius)
	
	If BloomEffect = 0 Lor (Not opt\Bloom) Then Return
	
	EffectFloat(BloomEffect, "BloomSensitivity", BloomThreshold)
	
	EffectVector(BloomEffect, "HighestSize", BloomHighestSizeX, BloomHighestSizeY)
	EffectVector(BloomEffect, "BlurInvSize", BloomLumaInvX, BloomLumaInvY)
	RenderEffectQuad(BloomEffect, BloomTex, "Luma")
	
	EffectVector(BloomEffect, "BlurInvSize", BloomBlurAInvX, BloomBlurAInvY)
	EffectFloat(BloomEffect, "BlurSize", 2.0)
	EntityTexture(PostEffectQuad, BloomTex, 0, 1)
	RenderEffectQuad(BloomEffect, BloomH_A, "BloomH")
	
	EntityTexture(PostEffectQuad, BloomH_A, 0, 1)
	RenderEffectQuad(BloomEffect, BloomV_A, "BloomV")
	
	EffectVector(BloomEffect, "BlurInvSize", BloomBlurBInvX, BloomBlurBInvY)
	EffectFloat(BloomEffect, "BlurSize", 8.0)
	EntityTexture(PostEffectQuad, BloomV_A, 0, 1)
	RenderEffectQuad(BloomEffect, BloomH_B, "BloomH")
	
	EntityTexture(PostEffectQuad, BloomH_B, 0, 1)
	RenderEffectQuad(BloomEffect, BloomV_B, "BloomV")
	
	EffectFloat(BloomEffect, "BlurSize", 16.0)
	EffectVector(BloomEffect, "BlurInvSize", BloomBlurCInvX, BloomBlurCInvY)
	
	EntityTexture(PostEffectQuad, BloomV_B, 0, 1)
	RenderEffectQuad(BloomEffect, BloomH_C, "BloomH")
	
	EntityTexture(PostEffectQuad, BloomH_C, 0, 1)
	RenderEffectQuad(BloomEffect, BloomV_C, "BloomV")
	
	EntityTexture(PostEffectQuad, BloomH_A, 0, 1)
	EntityTexture(PostEffectQuad, BloomV_A, 0, 2)
	EntityTexture(PostEffectQuad, BloomH_B, 0, 3)
	EntityTexture(PostEffectQuad, BloomV_B, 0, 4)
	EntityTexture(PostEffectQuad, BloomH_C, 0, 5)
	EntityTexture(PostEffectQuad, BloomV_C, 0, 6)
	
	EffectVector(BloomEffect, "BlurInvSize", 0.0, 0.0)
	RenderEffectQuad(BloomEffect, BloomTex, "Blur")
	
	EffectVector(BloomEffect, "BlurInvSize", BloomFinalInvX, BloomFinalInvY)
	EntityTexture(PostEffectQuad, BloomTex, 0, 1)
	RenderEffectQuad(BloomEffect, MRTColor, "Final", 3)
End Function

Function ProcessFog%(R%, G%, B%)
	If FogEffect = 0 Then Return
	
	CameraFogColor(QuadCamera, R, G, B)
	EntityTexture(PostEffectQuad, MRTAlbedo, 0, 1)
	RenderEffectQuad(FogEffect, TempColorTexture, "Main")
	
	Local Tmp% = MRTColor
	
	MRTColor = TempColorTexture
	
	TempColorTexture = Tmp
	
	EntityTexture(PostEffectQuad, MRTColor, 0, 0)
End Function

Function ProcessSSAO%(Cam%, Strength#, Radius#)
	If SSAOEffect = 0 Lor (Not opt\AmbientOcclusion) Lor IsInsideForest Then Return
	
	EffectFloat(SSAOEffect, "SSAOStrength", Strength)
	EffectFloat(SSAOEffect, "SSAORadius", Radius)
	EffectMatrix(SSAOEffect, "InvViewProj", CurrentIVP)
	EffectMatrix(SSAOEffect, "InvProj", CurrentProj)
	EffectMatrix(SSAOEffect, "ViewMat", CurrentView)
	EffectVector(SSAOEffect, "CameraPosition", CurrentEyeX, CurrentEyeY, CurrentEyeZ)
	EffectFloat(SSAOEffect, "FarClip", CurrentCameraFar)
	
	EntityTexture(PostEffectQuad, MRTNormal, 0, 1)
	EntityTexture(PostEffectQuad, MRTDepth, 0, 2)
	EntityTexture(PostEffectQuad, MRTAlbedo, 0, 3)
	RenderEffectQuad(SSAOEffect, SSAOBlurH, "SSAO", 0)
	
	ProcessBilateralBlur(Cam, SSAOBlurH, SSAOBlurV, SSAODepthLow, SSAONormalLow, MRTColor, 2)
End Function

Function ProcessLinearDepth%(Cam%)
	If (SSAOEffect = 0 Lor (Not opt\AmbientOcclusion)) And (Not opt\VolumetricLights) Then Return
	
	EffectVector(BilateralBlurEffect, "CameraPosition", CurrentEyeX, CurrentEyeY, CurrentEyeZ)
	EffectFloat(BilateralBlurEffect, "FarClip", CurrentCameraFar)
	EffectMatrix(BilateralBlurEffect, "InvViewProj", CurrentIVP)
	
	EntityTexture(PostEffectQuad, MRTNormal, 0, 1)
	EntityTexture(PostEffectQuad, MRTDepth, 0, 2)
	EntityTexture(PostEffectQuad, MRTAlbedo, 0, 3)
	RenderEffectQuad(BilateralBlurEffect, LinearDepth, "Bilateral", 0)
End Function

Function ProcessBilateralBlur%(Cam%, BlurH%, BlurV%, LowDepth%, NormalLow%, Output%, OutputBlend%)
	Local BlurHWidth% = TextureWidth(BlurH)
	Local BlurHHeight% = TextureHeight(BlurH)
	Local BlurVWidth% = TextureWidth(BlurV)
	Local BlurVHeight% = TextureHeight(BlurV)
	
	If BlurHWidth <> BlurVWidth Lor BlurHHeight <> BlurVHeight Then Return
	
	EffectVector(BilateralBlurEffect, "CameraPosition", CurrentEyeX, CurrentEyeY, CurrentEyeZ)
	EffectFloat(BilateralBlurEffect, "FarClip", CurrentCameraFar)
	EffectVector(BilateralBlurEffect, "LowResTexelSize", 1.0 / BlurHWidth, 1.0 / BlurHHeight)
	EffectMatrix(BilateralBlurEffect, "InvViewProj", CurrentIVP)
	
	Local FinalTechnique$ = "Final"
	
	If TextureWidth(LowDepth) <> TextureWidth(LinearDepth)
		RenderEffectQuad(BilateralBlurEffect, LowDepth, "Bilateral", 0)
		RenderEffectQuad(BilateralBlurEffect, NormalLow, "Normal", 0)
	Else
		FinalTechnique = "FinalSimple"
	EndIf
	
	EntityTexture(PostEffectQuad, MRTNormal, 0, 1)
	EntityTexture(PostEffectQuad, LinearDepth, 0, 2)
	EntityTexture(PostEffectQuad, LowDepth, 0, 3)
	EntityTexture(PostEffectQuad, NormalLow, 0, 4)
	
	EntityTexture(PostEffectQuad, BlurH, 0, 0)
	EffectVector(BilateralBlurEffect, "BlurInvSize", 1.0 / BlurHWidth, 0) ; ~ Horizontal
	RenderEffectQuad(BilateralBlurEffect, BlurV, "Blur")
	
	EntityTexture(PostEffectQuad, BlurV, 0, 0)
	EffectVector(BilateralBlurEffect, "BlurInvSize", 0.0, 1.0 / BlurVHeight) ; ~ Vertical
	RenderEffectQuad(BilateralBlurEffect, BlurH, "Blur")
	
	EntityTexture(PostEffectQuad, BlurH, 0, 0)
	RenderEffectQuad(BilateralBlurEffect, Output, FinalTechnique, OutputBlend)
	
	EntityTexture(PostEffectQuad, MRTColor, 0, 0)
End Function

Function ProcessFXAA%(Inpu%, Output%)
	If FXAAEffect = 0 Lor (Not opt\AntiAliasing) Then Return(False)
	
	SetQuadEffect(FXAAEffect)
	ShowEntity(PostEffectQuad)
	EntityBlend(PostEffectQuad, 0)
	EntityTexture(PostEffectQuad, Inpu, 0, 0)
	SetBuffer(Output)
	EffectTechnique(FXAAEffect, "Main")
	CameraViewport(QuadCamera, 0, 0, BufferWidth(Output), BufferHeight(Output))
	RenderEntity(QuadCamera, PostEffectQuad)
	HideEntity(PostEffectQuad)
	Return(True)
End Function

Function ProcessMotionBlur%(Cam%, Strength#)
	If MotionBlurEffect = 0 Lor (Not opt\MotionBlur) Then Return
	
	EffectFloat(MotionBlurEffect, "Strength", Strength)
	EffectMatrix(MotionBlurEffect, "InvViewProj", CurrentIVP)
	EffectFloat(MotionBlurEffect, "Timestep", Min(Float(fps\ElapsedMilliSecs) / 1000.0, 1.0))
	
	EntityTexture(PostEffectQuad, MRTDepth, 0, 1)
	RenderEffectQuad(MotionBlurEffect, TempColorTexture, "Main")
	
	Local Tmp% = MRTColor
	
	MRTColor = TempColorTexture
	TempColorTexture = Tmp
	EntityTexture(PostEffectQuad, MRTColor, 0, 0)
	
	EffectMatrix(MotionBlurEffect, "PrevViewProj", CameraMatrix(Cam, 2, CurrentTween))
End Function

Function PresentGBuffer%(Texture%, Dest% = 0, Depth% = 0, Pow% = 0, Blend% = 0)
	Local OldBuffer% = GraphicsBuffer()
	
	EntityBlend(PostEffectQuad, Blend)
	SetQuadEffect(PresentEffect)
	EntityTexture(PostEffectQuad, Texture, 0, 0)
	Select Pow
		Case 1
			;[Block]
			EffectTechnique(PresentEffect, "ACES")
			;[End Block]
		Case 2
			;[Block]
			EffectTechnique(PresentEffect, "Pow")
			;[End Block]
		Default ; ~ 0
			;[Block]
			EffectTechnique(PresentEffect, "Main")
			;[End Block]
	End Select
	ShowEntity(PostEffectQuad)
	SetBuffer(Dest, Depth)
	CameraViewport(QuadCamera, 0, 0, BufferWidth(Dest), BufferHeight(Dest))
	RenderEntity(QuadCamera, PostEffectQuad)
	HideEntity(PostEffectQuad)
	EntityTexture(PostEffectQuad, MRTColor, 0, 0)
	SetBuffer(OldBuffer, CurrentResDepth)
End Function

Function ClearBuffer%(Buffer%, R%, G%, B%, Alpha%)
	Local PrevBuffer% = GraphicsBuffer()
	
	SetBuffer(Buffer)
	ClsColor(R, G, B, Alpha)
	Cls()
	SetBuffer(PrevBuffer)
End Function

Function RenderEffectQuad%(Effect%, Texture%, Technique$, Blend% = 0)
	SetQuadEffect(Effect)
	ShowEntity(PostEffectQuad)
	EntityBlend(PostEffectQuad, Blend)
	SetBuffer(TextureBuffer(Texture), CurrentResDepth)
	EffectTechnique(Effect, Technique)
	CameraViewport(QuadCamera, 0, 0, TextureWidth(Texture), TextureHeight(Texture))
	RenderEntity(QuadCamera, PostEffectQuad)
	HideEntity(PostEffectQuad)
End Function

Function SetQuadEffect%(Effect%)
	If PostEffect = Effect Then Return
	
	EntityEffect(PostEffectQuad, Effect)
	PostEffect = Effect
End Function
