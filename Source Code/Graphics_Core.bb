Global ResizeTexture%

Global SMALLEST_POWER_TWO#
Global SMALLEST_POWER_TWO_HALF#

Function InitFastResize%()
	ResizeTexture = CreateTexture(Max(SMALLEST_POWER_TWO, 2048.0), Max(SMALLEST_POWER_TWO, 2048.0), 1 + 2 + 256)
	LoadMissingTexture()
	
	ClsColor(0, 0, 0)
	
	InitDeferred()
	InitShaders()
	PreloadShaders()
End Function

Function Graphics3DEx%(Width%, Height%, Depth% = 32, Mode% = 2)
	SetGfxDriver(opt\GFXDriver)
	If GetEngineSetting("Graphics::DXLevel") >= 100
		If Mode = 1 Then Mode = 4 ; ~ Forcely borderless because fullscreen is glitched on DX11 like DX7
	EndIf
	
	Local Borderless% = False
	Local DsktopWidth% = DesktopWidth()
	Local DsktopHeight% = DesktopHeight()
	
	If Mode = 4 And (Width <> DsktopWidth Lor Height <> DsktopHeight)
		Mode = 3
		Borderless = True
	EndIf
	
	Graphics3D(Width, Height, Depth, Mode)
	
	If Borderless
		api_SetWindowLong(opt\HWND, -16, $80000000)
		api_SetWindowPos(opt\HWND, 0, 0, 0, DsktopWidth, DsktopHeight, $0040)
	EndIf
	
	TextureFilter("", 1 Or 8 Or $80000) ; ~ RGB | MIPMAPS | ASYNC
	TexturePersistentCaching(True) ; ~ Manual texture clear
	SMALLEST_POWER_TWO = 512.0
	While SMALLEST_POWER_TWO < Width Lor SMALLEST_POWER_TWO < Height
		SMALLEST_POWER_TWO *= 2.0
	Wend
	SMALLEST_POWER_TWO_HALF = SMALLEST_POWER_TWO / 2.0
	EngineSetting("Graphics::HardwareSkinning", True) ; ~ This turns on hardware skinning (animations) from HLSL (x3 fps boost)
	EngineSetting("Physics::MeshThickness", 0.0)
	EngineSetting("Physics::LinearCast", "0.15, 0.15")
	EngineSetting("Physics::PenetrationSlop", Float(GetEngineSetting("Physics::PenetrationSlop")) * 0.606)
	EngineSetting("Physics::MaxPenetrationDistance", Float(GetEngineSetting("Physics::MaxPenetrationDistance")) * 0.606)
	EngineSetting("Physics::NumVelocitySteps", 20)
	opt\DXLevel = GetEngineSetting("Graphics::DXLevel")
End Function

Function ScaleImageEx%(SrcImage%, ScaleX#, ScaleY#)
	; ~ Scale image and return
	ScaleImage(SrcImage, ScaleX, ScaleY)
	Return(SrcImage)
End Function

Function ResizeImageEx%(SrcImage%, ScaleX#, ScaleY#)
	; ~ Get the width and height of the source image
	Local SrcWidth# = ImageWidth(SrcImage)
	Local SrcHeight# = ImageHeight(SrcImage)
	
	; ~ Calculate the width and height of the dest image, or the scale
	Local DestWidth# = SrcWidth * ScaleX
	Local DestHeight# = SrcHeight * ScaleY
	
	; ~ Resize the image and return
	ResizeImage(SrcImage, DestWidth, DestHeight)
	Return(SrcImage)
End Function

Function RescaleTexture%(SrcTexture%, ScaleX#, ScaleY#, Flags% = 1)
	; ~ Get the width and height of the source texture
	Local SrcWidth# = TextureWidth(SrcTexture)
	Local SrcHeight# = TextureHeight(SrcTexture)
	
	; ~ Create the Scratch image
	Local ScratchImage% = CreateImage(SrcWidth, SrcHeight)
	; ~ Create the destination texture
	Local DestTexture% = CreateTexture(SrcWidth * ScaleX, SrcHeight * ScaleY, Flags)
	
	; ~ Get the width and height of the destination texture
	Local DestWidth% = TextureWidth(DestTexture)
	Local DestHeight% = TextureHeight(DestTexture)
	
	; ~ Copy rects of the source texture
	CopyRect(0, 0, SrcWidth, SrcHeight, 0, 0, TextureBuffer(SrcTexture), ImageBuffer(ScratchImage))
	
	; ~ Resize scratch image
	ResizeImage(ScratchImage, DestWidth, DestHeight)
	
	; ~ Copy rects of the destination texture
	CopyRect(0, 0, DestWidth, DestHeight, 0, 0, ImageBuffer(ScratchImage), TextureBuffer(DestTexture))
	
	; ~ Free the scratch image
	FreeImage(ScratchImage) : ScratchImage = 0
	; ~ Free the source texture
	FreeTexture(SrcTexture) : SrcTexture = 0
	
	; ~ Return the new texture
	Return(DestTexture)
End Function

Function CreateQuad%(Parent% = 0)
	Local Quad% = CreateMesh(Parent)
	Local Surface% = CreateSurface(Quad)
	Local v0% = AddVertex(Surface, -1.0, 1.0, 0.0, 0.0, 0.0)
	Local v1% = AddVertex(Surface, 1.0, 1.0, 0.0, 1.0, 0.0)
	Local v2% = AddVertex(Surface, 1.0, -1.0, 0.0, 1.0, 1.0)
	Local v3% = AddVertex(Surface, -1.0, -1.0, 0.0, 0.0, 1.0)
	
	AddTriangle(Surface, v0, v1, v2)
	AddTriangle(Surface, v0, v2, v3)
	UpdateNormals(Quad)
	Return(Quad)
End Function

Function CreateFullscreenQuad%(Width%, Height%, Parent% = 0)
	Local Quad% = CreateSprite(Parent)
	
	ScaleSprite(Quad, 1.0, (Float(Height) / Float(Width)))
	
	Local PixelWidth# = 0.0
	Local PixelHeight# = 0.0
	
	If opt\DXLevel < 100 ; ~ DX9 has half-pixel offset
		PixelWidth = 0.5 / Width
		PixelHeight = 0.5 / Height
	EndIf
	
	MoveEntity(Quad, -PixelWidth, PixelHeight, 1.0001)
	Return(Quad)
End Function

;Function RenderGamma%() ; ~ Render gamma for current BackBuffer()
;	If opt\ScreenGamma <> 1.0
;		CopyRect(0, 0, opt\GraphicWidth, opt\GraphicHeight, 0, 0, BackBuffer(), TextureBuffer(MRTColor))
;		ProcessGamma(Lerp(opt\ScreenGamma, 1.0, 0.5))
;		PresentGBuffer(MRTColor, BackBuffer())
;		SetBuffer(BackBuffer())
;	EndIf
;End Function

Global CurrTrisAmount%, BatchesAmount%

Function RenderWorldEx%(Tween#)
	Local i%
	
	CameraProjMode(Camera, 1)
	CameraViewport(Camera, 0, 0, opt\GraphicWidth, opt\GraphicHeight)
	If (Not wi\IsNVGBlinking) Then RenderDeferred(Camera, Tween)
	CameraViewport(Camera, 0, 0, opt\GraphicWidth, opt\GraphicHeight)
	CameraProjMode(Camera, 0)
	
	If (Not wi\IsNVGBlinking)
		Local Tex%
		Local x#, y#, Width#, Height#, Frame%
		
		For i = 0 To MaxOverlayIDAmount - 1
			Local Overlay% = t\OverlayID[i]
			
			If Overlay <> 0 And (Not EntityHidden(Overlay))
				x = 0.0 : y = 0.0
				Width = opt\GraphicWidth : Height = opt\GraphicHeight
				Frame = 0
				Color(EntityColorR(Overlay), EntityColorG(Overlay), EntityColorB(Overlay), 255 * GetEntityAlpha(Overlay))
				Select i
					Case OVERLAY_SCP_420_J
						;[Block]
						x = -opt\GraphicWidth * SCP_420_J_TRIP_EDGE_CROP
						y = -opt\GraphicHeight * SCP_420_J_TRIP_EDGE_CROP
						Width = opt\GraphicWidth - (x * 2)
						Height = opt\GraphicHeight - (y * 2)
						Frame = I_420_J\TripFrame
						;[End Block]
					Case OVERLAY_BURN
						;[Block]
						Frame = OverlayBurnFrame
						;[End Block]
				End Select
				Tex = GetEntityTexture(Overlay, 0)
				If Tex <> 0
					DrawBuffer(TextureBuffer(Tex, Frame), x, y, Width, Height, GetEntityBlend(Overlay))
					FreeTexture(Tex) : Tex = 0
				EndIf
			EndIf
		Next
		
		If ArkBlurImage <> 0 And (Not EntityHidden(ArkBlurImage))
			Tex = GetEntityTexture(ArkBlurImage, 0)
			If Tex <> 0
				Color(EntityColorR(ArkBlurImage), EntityColorG(ArkBlurImage), EntityColorB(ArkBlurImage), 255 * GetEntityAlpha(ArkBlurImage))
				DrawBufferRect(TextureBuffer(Tex), 0, 0, opt\GraphicWidth, opt\GraphicHeight, SMALLEST_POWER_TWO_HALF - mo\Viewport_Center_X, SMALLEST_POWER_TWO_HALF - mo\Viewport_Center_Y, opt\GraphicWidth, opt\GraphicHeight, GetEntityBlend(ArkBlurImage))
				FreeTexture(Tex) : Tex = 0
			EndIf
		EndIf
	EndIf
End Function

Global ArkBlurImage%, ArkBlurTexture%
Global ArkBlurCam%

Function CreateBlurImage%()
	; ~ Create blur Camera
	ArkBlurCam = CreatePivot()
	MoveEntity(ArkBlurCam, 0.0, 0.0, 10000.0)
	HideEntity(ArkBlurCam)
	; ~ Create sprite
	Local Sprite% = CreateMesh(ArkBlurCam)
	Local Surface% = CreateSurface(Sprite)
	
	AddVertex(Surface, -1.0, 1.0, 0.0, 0.0, 0.0)
	AddVertex(Surface, 1.0, 1.0, 0.0, 1.0, 0.0)
	AddVertex(Surface, -1.0, -1.0, 0.0, 0.0, 1.0)
	AddVertex(Surface, 1.0, -1.0, 0.0, 1.0, 1.0)
	AddTriangle(Surface, 0, 1, 2)
	AddTriangle(Surface, 3, 2, 1)
	EntityFX(Sprite, 17)
	ScaleEntity(Sprite, SMALLEST_POWER_TWO / GraphicWidthFloat, SMALLEST_POWER_TWO / GraphicWidthFloat, 1.0)
	PositionEntity(Sprite, 0.0, 0.0, 1.0001)
	EntityOrder(Sprite, -100000)
	EntityBlend(Sprite, 1)
	ArkBlurImage = Sprite
	
	; ~ Create blur texture
	ArkBlurTexture = CreateTextureUsingCacheSystem(SMALLEST_POWER_TWO, SMALLEST_POWER_TWO, 1 + 256)
	EntityTexture(Sprite, ArkBlurTexture)
End Function

Function RenderDreamFilter%(Power#)
	If Power <= 0.001
		If (Not EntityHidden(ArkBlurImage)) Then HideEntity(ArkBlurImage)
		Return
	EndIf
	If EntityHidden(ArkBlurImage) Then ShowEntity(ArkBlurImage)
	EntityAlpha(ArkBlurImage, Power)
	CopyRect(0, 0, opt\GraphicWidth, opt\GraphicHeight, SMALLEST_POWER_TWO_HALF - mo\Viewport_Center_X, SMALLEST_POWER_TWO_HALF - mo\Viewport_Center_Y, BackBuffer(), TextureBuffer(ArkBlurTexture))
End Function

Function FreeDreamFilter%()
	ArkBlurTexture = 0
	FreeEntity(ArkBlurImage) : ArkBlurImage = 0
	FreeEntity(ArkBlurCam) : ArkBlurCam = 0
End Function

Function PlayMovie%(MoviePath$)
	If (Not opt\PlayStartup) Then Return
	HidePointer()
	
	Local ScaledGraphicHeight%
	; ~ The aspect ratio to target
	Local TargetAspectRatio# = 16.0 / 9.0
	; ~ Calculate the target height based on the screen's aspect ratio
	Local Ratio# = GraphicWidthFloat / GraphicHeightFloat
	
	If Ratio > TargetAspectRatio
		ScaledGraphicHeight = opt\GraphicHeight
	Else
		ScaledGraphicHeight = Int(opt\GraphicWidth / TargetAspectRatio)
	EndIf
	
	Local MovieFile$ = "GFX\Menu\" + MoviePath
	Local Movie% = OpenMovie_Strict(MovieFile + ".webm")
	Local SplashScreenAudio% = StreamSound_Strict(MovieFile + ".ogg", opt\SFXVolume * opt\MasterVolume)
	Local Close% = False
	
	Repeat
		Cls()
		DrawMovie(Movie, 0, (mo\Viewport_Center_Y - ScaledGraphicHeight / 2), opt\GraphicWidth, ScaledGraphicHeight)
		RenderLoadingText(mo\Viewport_Center_X, opt\GraphicHeight - (35 * MenuScale), GetLocalString("menu", "anykey"), True, True)
		Delay(10)
		Flip(False)
		
		If GetKey() <> 0 Lor MouseHit(1) Lor (Not IsStreamPlaying_Strict(SplashScreenAudio))
			ResetLoadingTextColor()
			StopStream_Strict(SplashScreenAudio) : SplashScreenAudio = 0
			CloseMovie(Movie) : Movie = 0
			Close = True
		EndIf
	Until Close
	
	Cls()
	Flip(opt\VSync)
	ShowPointer()
End Function

Function PlayIntroMovie%()
	Local MovieFile$ = "GFX\Menu\startup_Intro"
	Local Movie% = OpenMovie_Strict(MovieFile + ".webm")
	
	HidePointer()
	
	Local MovieAudio% = StreamSound_Strict(MovieFile + ".ogg", opt\SFXVolume * opt\MasterVolume)
	Local MovieWidthValue% = MovieWidth(Movie)
	Local MovieHeightValue% = MovieHeight(Movie)
	
	If MovieWidthValue <= 0 Lor MovieHeightValue <= 0
		MovieWidthValue = 16
		MovieHeightValue = 9
	EndIf
	
	Local DrawWidth% = opt\GraphicWidth
	Local DrawHeight% = Int(Float(DrawWidth) * Float(MovieHeightValue) / Float(MovieWidthValue))
	
	If DrawHeight > opt\GraphicHeight
		DrawHeight = opt\GraphicHeight
		DrawWidth = Int(Float(DrawHeight) * Float(MovieWidthValue) / Float(MovieHeightValue))
	EndIf
	
	Local DrawX% = mo\Viewport_Center_X - (DrawWidth / 2)
	Local DrawY% = mo\Viewport_Center_Y - (DrawHeight / 2)
	Local MovieStartTime% = MilliSecs()
	Local MovieTimeout% = 120000
	Local MovieDuration# = MovieLength(Movie)
	
	If MovieDuration > 0.0
		MovieTimeout = Min(Int(MovieDuration * 1000.0) + 5000, MovieTimeout)
	EndIf
	
	Repeat
		ClsColor(0, 0, 0)
		Cls()
		DrawMovie(Movie, DrawX, DrawY, DrawWidth, DrawHeight)
		Delay(10)
		Flip(False)
	Until (Not MoviePlaying(Movie)) Lor ((MilliSecs() - MovieStartTime) >= MovieTimeout)
	
	StopStream_Strict(MovieAudio) : MovieAudio = 0
	CloseMovie(Movie) : Movie = 0
	
	ClsColor(0, 0, 0)
	Cls()
	Flip(opt\VSync)
	ResetInput()
	ResetTimingAccumulator()
End Function

Function ShouldPlaySpiralMovie%()
	Local MovieFile$ = "GFX\Menu\spiral"
	
	If FileType(MovieFile + ".webm") <> 1 Lor FileType(MovieFile + ".ogg") <> 1 Then Return(False)
	Return(Rand(100) <= 5)
End Function

Function PlaySpiralMovie%()
	Local MovieFile$ = "GFX\Menu\spiral"
	
	If FileType(MovieFile + ".webm") <> 1 Lor FileType(MovieFile + ".ogg") <> 1 Then Return(False)
	
	Local Movie% = OpenMovie(MovieFile + ".webm")
	
	If Movie = 0 Then Return(False)
	
	SetStreamPaused_Strict(MusicCHN, True)
	
	Local MovieAudio% = StreamSound_Strict(MovieFile + ".ogg", opt\SFXVolume * opt\MasterVolume)
	
	If MovieAudio <= 0
		SetStreamPaused_Strict(MusicCHN, False)
		CloseMovie(Movie) : Movie = 0
		Return(False)
	EndIf
	
	Local MovieWidthValue% = MovieWidth(Movie)
	Local MovieHeightValue% = MovieHeight(Movie)
	
	If MovieWidthValue <= 0 Lor MovieHeightValue <= 0
		MovieWidthValue = 16
		MovieHeightValue = 9
	EndIf
	
	Local DrawWidth% = opt\GraphicWidth
	Local DrawHeight% = Int(Float(DrawWidth) * Float(MovieHeightValue) / Float(MovieWidthValue))
	
	If DrawHeight > opt\GraphicHeight
		DrawHeight = opt\GraphicHeight
		DrawWidth = Int(Float(DrawHeight) * Float(MovieWidthValue) / Float(MovieHeightValue))
	EndIf
	
	Local DrawX% = mo\Viewport_Center_X - (DrawWidth / 2)
	Local DrawY% = mo\Viewport_Center_Y - (DrawHeight / 2)
	Local MovieStartTime% = MilliSecs()
	Local MovieTimeout% = 120000
	Local MovieDuration# = MovieLength(Movie)
	Local MovieDurationMS% = Int(MovieDuration * 1000.0)
	
	If MovieDuration > 0.0 Then MovieTimeout = Min(MovieDurationMS + 5000, MovieTimeout)
	
	Local CurrTime%, Elapsed%, PressedKey%, FadeAlpha#
	Local Closing% = False
	Local FadeOutStart% = 0
	Local FadeTime% = 250
	
	HidePointer()
	ResetInput()
	
	Repeat
		CurrTime = MilliSecs()
		Elapsed = CurrTime - MovieStartTime
		PressedKey = GetKey()
		
		If (Not Closing)
			If PressedKey = 27 Lor PressedKey = 32 Lor PressedKey = 13 Lor MouseHit(1)
				Closing = True
				FadeOutStart = CurrTime
			ElseIf (Not MoviePlaying(Movie)) Lor (Not IsStreamPlaying_Strict(MovieAudio)) Lor Elapsed >= MovieTimeout
				Closing = True
				FadeOutStart = CurrTime - FadeTime
			EndIf
		EndIf
		
		ClsColor(0, 0, 0)
		Cls()
		DrawMovie(Movie, DrawX, DrawY, DrawWidth, DrawHeight)
		
		FadeAlpha = 0.0
		If Closing
			FadeAlpha = 255.0 * Clamp(Float(CurrTime - FadeOutStart) / Float(FadeTime), 0.0, 1.0)
		ElseIf Elapsed < FadeTime
			FadeAlpha = 255.0 * (1.0 - (Float(Elapsed) / Float(FadeTime)))
		ElseIf MovieDurationMS > 0 And (MovieDurationMS - Elapsed) < FadeTime
			FadeAlpha = 255.0 * (1.0 - (Float(MovieDurationMS - Elapsed) / Float(FadeTime)))
		EndIf
		
		If FadeAlpha > 0.0
			Color(0, 0, 0, FadeAlpha)
			Rect(0, 0, opt\GraphicWidth, opt\GraphicHeight, True)
			Color(255, 255, 255)
		EndIf
		
		Delay(10)
		Flip(False)
	Until Closing And ((CurrTime - FadeOutStart) >= FadeTime)
	
	StopStream_Strict(MovieAudio) : MovieAudio = 0
	CloseMovie(Movie) : Movie = 0
	SetStreamPaused_Strict(MusicCHN, False)
	
	Local GameFadeStart% = MilliSecs()
	
	Repeat
		RenderGame()
		FadeAlpha = 255.0 * (1.0 - Clamp(Float(MilliSecs() - GameFadeStart) / Float(FadeTime), 0.0, 1.0))
		Color(0, 0, 0, FadeAlpha)
		Rect(0, 0, opt\GraphicWidth, opt\GraphicHeight, True)
		Color(255, 255, 255)
		Delay(10)
		Flip(False)
	Until (MilliSecs() - GameFadeStart) >= FadeTime
	
	HidePointer()
	ResetInput()
	ResetTimingAccumulator()
	Return(True)
End Function

Function PlayStartupVideos%()
	Local i%
	Local MovieFile$
	
	For i = 0 To 3
		Select i
			Case 0
				;[Block]
				MovieFile = "startup_Undertow"
				;[End Block]
			Case 1
				;[Block]
				MovieFile = "startup_TSS"
				;[End Block]
			Case 2
				;[Block]
				MovieFile = "startup_UET"
				;[End Block]
			Case 3
				;[Block]
				MovieFile = "startup_Warning"
				;[End Block]
		End Select
		PlayMovie(MovieFile)
	Next
End Function

Global ScreenshotCount% = 1
Global ScreenshotCooldown%

While FileType("Screenshots\Screenshot" + ScreenshotCount + ".png") = 1
	ScreenshotCount += 1
Wend

Function GetScreenshot%()
	If ScreenshotCooldown > MilliSecs() Then Return
	
	If FileType("Screenshots\") <> 2 Then CreateDir("Screenshots")
	SaveBuffer(BackBuffer(), "Screenshots\Screenshot" + ScreenshotCount + ".png")
	If (Not MainMenuOpen) Then CreateHintMsg(GetLocalString("msg", "screenshot"))
	PlaySound_Strict(LoadTempSound("SFX\General\Screenshot.ogg"))
	ScreenshotCount += 1
	
	ScreenshotCooldown = MilliSecs() + 1000
End Function

Global TextOffset% = 0

Function SetFontEx%(Font%)
	Local FontName$ = "Default"
	
	Select Font
		Case fo\FontID[Font_Default]
			;[Block]
			FontName = "Default"
			;[End Block]
		Case fo\FontID[Font_Default_Big]
			;[Block]
			FontName = "Default_Big"
			;[End Block]
		Case fo\FontID[Font_Digital]
			;[Block]
			FontName = "Digital"
			;[End Block]
		Case fo\FontID[Font_Digital_Big]
			;[Block]
			FontName = "Digital_Big"
			;[End Block]
		Case fo\FontID[Font_Journal]
			;[Block]
			FontName = "Journal"
			;[End Block]
		Case fo\FontID[Font_Console]
			;[Block]
			FontName = "Console"
			;[End Block]
		Case fo\FontID[Font_Credits]
			;[Block]
			FontName = "Credits"
			;[End Block]
		Case fo\FontID[Font_Credits_Big]
			;[Block]
			FontName = "Credits_Big"
			;[End Block]
	End Select
	TextOffset = Int(GetFileLocalString(FontsFile, FontName, "Offset"))
	SetFont(Font)
End Function

Function TextEx%(x%, y%, Txt$, AlignX% = False, AlignY% = False)
	If Len(Txt) > 1 ; ~ Non formatted
		BeginBatching()
		Text(x, y + TextOffset, Txt, AlignX, AlignY)
		EndBatching()
		Return
	EndIf
	Text(x, y + TextOffset, Txt, AlignX, AlignY)
End Function

Function SetTextureAnisotropic%()
	Select opt\Anisotropic
		Case 0
			;[Block]
			opt\AnisotropicLevel = 0
			;[End Block]
		Case 1
			;[Block]
			opt\AnisotropicLevel = 2
			;[End Block]
		Case 2
			;[Block]
			opt\AnisotropicLevel = 4
			;[End Block]
		Case 3
			;[Block]
			opt\AnisotropicLevel = 8
			;[End Block]
		Default ; ~ 4
			;[Block]
			opt\AnisotropicLevel = 16
			;[End Block]
	End Select
End Function

Function SetTextureQuality%()
	Select opt\TextureQuality
		Case 0
			;[Block]
			opt\TextureQualityLevel = 4
			;[End Block]
		Case 1
			;[Block]
			opt\TextureQualityLevel = 2
			;[End Block]
		Default ; ~ 2
			;[Block]
			opt\TextureQualityLevel = 1
			;[End Block]
	End Select
End Function

Function SetLightingQuality%()
	Local p.Props, it.Items, n.NPCs
	
	Select opt\LightingQuality
		Case 0 ; ~ Very low (all shadows disabled)
			;[Block]
			For p.Props = Each Props
				If p\OBJ <> 0 Then SetShadowsCasting(p\OBJ, False)
			Next
			For it.Items = Each Items
				If it\OBJ <> 0 Then SetShadowsCasting(it\OBJ, False)
			Next
			For n.NPCs = Each NPCs
				If n\OBJ <> 0 Then SetShadowsCasting(n\OBJ, False)
				If n\OBJ2 <> 0 Then SetShadowsCasting(n\OBJ2, False)
				If n\OBJ3 <> 0 Then SetShadowsCasting(n\OBJ3, False)
			Next
			;[End Block]
		Case 1 ; ~ Low (static + dynamic)
			;[Block]
			For p.Props = Each Props
				If p\OBJ <> 0 Then SetShadowsCasting(p\OBJ, False)
			Next
			For it.Items = Each Items
				If it\OBJ <> 0 Then SetShadowsCasting(it\OBJ, False)
			Next
			For n.NPCs = Each NPCs
				If n\OBJ <> 0 Then SetShadowsCasting(n\OBJ, False)
				If n\OBJ2 <> 0 Then SetShadowsCasting(n\OBJ2, False)
				If n\OBJ3 <> 0 Then SetShadowsCasting(n\OBJ3, False)
			Next
			;[End Block]
		Case 2 ; ~ Medium (props + static + dynamic)
			;[Block]
			For p.Props = Each Props
				If p\OBJ <> 0 Then SetShadowsCasting(p\OBJ, True)
			Next
			For it.Items = Each Items
				If it\OBJ <> 0 Then SetShadowsCasting(it\OBJ, False)
			Next
			For n.NPCs = Each NPCs
				If n\OBJ <> 0 Then SetShadowsCasting(n\OBJ, False)
				If n\OBJ2 <> 0 Then SetShadowsCasting(n\OBJ2, False)
				If n\OBJ3 <> 0 Then SetShadowsCasting(n\OBJ3, False)
			Next
			;[End Block]
		Case 3 ; ~ High (props + items + static + dynamic)
			;[Block]
			For p.Props = Each Props
				If p\OBJ <> 0 Then SetShadowsCasting(p\OBJ, True)
			Next
			For it.Items = Each Items
				If it\OBJ <> 0 Then SetShadowsCasting(it\OBJ, True)
			Next
			For n.NPCs = Each NPCs
				If n\OBJ <> 0 Then SetShadowsCasting(n\OBJ, False)
				If n\OBJ2 <> 0 Then SetShadowsCasting(n\OBJ2, False)
				If n\OBJ3 <> 0 Then SetShadowsCasting(n\OBJ3, False)
			Next
			;[End Block]
		Default ; ~ 4 ~ Ultra (props + items + NPCs + static + dynamic)
			;[Block]
			For p.Props = Each Props
				If p\OBJ <> 0 Then SetShadowsCasting(p\OBJ, True)
			Next
			For it.Items = Each Items
				If it\OBJ <> 0 Then SetShadowsCasting(it\OBJ, True)
			Next
			For n.NPCs = Each NPCs
				If n\OBJ <> 0 Then SetShadowsCasting(n\OBJ, True)
				If n\OBJ2 <> 0 Then SetShadowsCasting(n\OBJ2, True)
				If n\OBJ3 <> 0 Then SetShadowsCasting(n\OBJ3, True)
			Next
			;[End Block]
	End Select
End Function

Function ApplyGraphicOptions%()
	TextureAnisotropic(opt\AnisotropicLevel)
	TextureDivisor(opt\TextureQualityLevel)
End Function
