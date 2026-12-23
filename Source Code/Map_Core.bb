RenderLoading(50, GetLocalString("loading", "core.mat"))

Include "Source Code\Materials_Core.bb"

RenderLoading(55, GetLocalString("loading", "core.texcache"))

Include "Source Code\Texture_Cache_Core.bb"

Include "Source Code\Instances_Core.bb"

Const RoomScale# = 8.0 / 2048.0

Type Props
	Field Name$
	Field OBJ%
	Field room.Rooms
	Field TexPath$
	Field IsCooler%
	Field IsRoomVariant%
End Type

Type TempProps
	Field Name$
	Field x#, y#, z#
	Field Pitch#, Yaw#, Roll#
	Field ScaleX#, ScaleY#, ScaleZ#
	Field HasCollision%
	Field FX%
	Field Texture$
	Field R#, G#, B#
	Field RoomTemplate.RoomTemplates
End Type

Type PropLamps
	Field OBJ%
	Field room.Rooms
End Type

Type PropWatches
	Field OBJ%
	Field SecondsArrow%, MinutesArrow%, HoursArrow%
	Field room.Rooms
End Type

Type PropCooler
	Field OBJ%
	Field room.Rooms
End Type

Type PropTapeRecorder
	Field Owner.Props
	Field OBJ%
	Field room.Rooms
	Field Sound%
	Field SoundCHN%
	Field Range#
	Field Volume#
	Field IsVoice%
End Type

Function MaskRecursive%(Entity%, Mask%)
	If Entity = 0 Then Return
	
	MaskEntity(Entity, Mask Or EntityMask(Entity))
	
	Local i%, ChildrenCount% = CountChildren(Entity)
	
	For i = 1 To ChildrenCount
		MaskRecursive(GetChild(Entity, i), Mask)
	Next
End Function

Function CreateProp.Props(room.Rooms, Name$, x#, y#, z#, Pitch#, Yaw#, Roll#, ScaleX#, ScaleY#, ScaleZ#, HasCollision%, FX%, TexturePath$, R# = 255.0, G# = 255.0, B# = 255.0)
	If room <> Null
		Local RoomName$ = room\RoomTemplate\Name
	EndIf
	
	CatchErrors("CreateProp(RoomName: " + RoomName + ", Name: " + Name + ", x: " + x + ", y: " + y + ", z: " + z + ", Pitch: " + Pitch + ", Yaw: " + Yaw + ", Roll: " + Roll + ", ScaleX: " + ScaleX + ", ScaleY: " + ScaleY + ", ScaleZ: " + ScaleZ + ", HasCollision: " + HasCollision + ", FX: " + FX + ", TexturePath: " + TexturePath + ")")
	
	Local p.Props
	
	p.Props = New Props
	p\Name = Name
	p\room = room
	p\TexPath = TexturePath
	
	If Name = "watches.b3d"
		p\OBJ = LoadAnimMesh_Strict("GFX\Map\Props\" + Name)
	Else
		p\OBJ = CopyInstanceBase("GFX\Map\Props\" + Name, TexturePath)
	EndIf
	PositionEntity(p\OBJ, x, y, z)
	RotateEntity(p\OBJ, Pitch, Yaw, Roll)
	If room <> Null Then EntityParent(p\OBJ, room\OBJ)
	ScaleEntity(p\OBJ, ScaleX, ScaleY, ScaleZ)
	EntityType(p\OBJ, HasCollision) ; ~ NOTICE: Const HIT_MAP% = 1
	EntityFX(p\OBJ, FX)
	EntityPickMode(p\OBJ, True)
	EntityColor(p\OBJ, R, G, B)
	MaskRecursive(p\OBJ, 256)
	
	Select Name
		Case "watches.b3d"
			;[Block]
			Local pw.PropWatches
			
			pw.PropWatches = New PropWatches
			pw\OBJ = p\OBJ
			pw\room = p\room
			pw\SecondsArrow = FindChild(pw\OBJ, "bigarrow")
			pw\MinutesArrow = FindChild(pw\OBJ, "middlearrow")
			pw\HoursArrow = FindChild(pw\OBJ, "smallarrow")
			;[End Block]
		Case "lamp_c.b3d", "lamp_h.b3d"
			;[Block]
			Local pl.PropLamps
			
			pl.PropLamps = New PropLamps
			pl\OBJ = p\OBJ
			pl\room = p\room
			;[End Block]
		Case "water_cooler.b3d"
			;[Block]
			Local pc.PropCooler
			
			pc.PropCooler = New PropCooler
			pc\OBJ = p\OBJ
			pc\room = p\room
			;[End Block]
	End Select
	
	CatchErrors("Uncaught: CreateProp(RoomName: " + RoomName + ", Name: " + Name + ", x: " + x + ", y: " + y + ", z: " + z + ", Pitch: " + Pitch + ", Yaw: " + Yaw + ", Roll: " + Roll + ", ScaleX: " + ScaleX + ", ScaleY: " + ScaleY + ", ScaleZ: " + ScaleZ + ", HasCollision: " + HasCollision + ", FX: " + FX + ", TexturePath: " + TexturePath + ")")
	
	Return(p)
End Function

Function CreateTapeRecorder.PropTapeRecorder(room.Rooms, x#, y#, z#, Pitch#, Yaw#, Roll#, ScaleValue#, SoundPath$, Range# = 10.0, Volume# = 1.0, IsVoice% = True)
	Local tr.PropTapeRecorder
	Local PropScale# = ScaleValue
	
	; ~ Props are parented to a room whose mesh is scaled by RoomScale. CreateProp
	; ~ applies its scale after parenting, so compensate to preserve world size.
	If room <> Null Then PropScale = ScaleValue / RoomScale
	
	tr.PropTapeRecorder = New PropTapeRecorder
	tr\Owner = CreateProp(room, "tape_recorder.b3d", x, y, z, Pitch, Yaw, Roll, PropScale, PropScale, PropScale, HIT_MAP, 0, "")
	tr\OBJ = tr\Owner\OBJ
	tr\room = room
	tr\Sound = LoadSound_Strict(SoundPath)
	tr\Range = Range
	tr\Volume = Volume
	tr\IsVoice = IsVoice
	
	Return(tr)
End Function

Function UpdateProps%()
	Local pl.PropLamps, pw.PropWatches, pc.PropCooler, tr.PropTapeRecorder
	
	If BreachTime > 0
		Local Seconds% = BreachTime Mod 60
		
		If Seconds <> PrevBreachSeconds
			PrevBreachSeconds = Seconds
			
			Local Minutes% = (BreachTime / 60) Mod 60
			Local Hours% = BreachTime / 3600
			Local SecondsAngle# = Seconds * 6.0
			Local MinuteAngle# = Minutes * 6.0
			Local HourAngle# = ((Hours Mod 12) + Minutes / 60.0) * 30.0
			
			For pw.PropWatches = Each PropWatches
				If pw\room <> Null And pw\room\VisibleFromPlayer And pw\room\Dist < 6.0
					RotateEntity(pw\SecondsArrow, 0.0, -SecondsAngle, 0.0)
					RotateEntity(pw\MinutesArrow, 0.0, -MinuteAngle, 0.0)
					RotateEntity(pw\HoursArrow, 0.0, -HourAngle, 0.0)
					PlaySoundEx(snd_I\WatchesSFX, Camera, pw\OBJ, 4.0, 0.6)
				EndIf
			Next
		EndIf
	EndIf
	
	If me\BigCameraShake > 0.0
		Local ShakeValue# = Sin(MilliSec) * Min(5.0 * me\BigCameraShake, 15.0)
		
		For pl.PropLamps = Each PropLamps
			If pl\room <> Null And pl\room\VisibleFromPlayer And pl\room\Dist < 10.0 Then RotateEntity(pl\OBJ, ShakeValue, EntityYaw(pl\OBJ, True), EntityRoll(pl\OBJ, True), True)
		Next
	EndIf
	
	For tr.PropTapeRecorder = Each PropTapeRecorder
		If tr\SoundCHN <> 0
			If ChannelPlaying(tr\SoundCHN)
				UpdateSoundOrigin(tr\SoundCHN, Camera, tr\OBJ, tr\Range, tr\Volume, tr\IsVoice)
			Else
				tr\SoundCHN = 0
			EndIf
		ElseIf PlayerRoom = tr\room
			If InteractObject(tr\OBJ, 0.8) Then tr\SoundCHN = PlaySoundEx(tr\Sound, Camera, tr\OBJ, tr\Range, tr\Volume, tr\IsVoice)
		EndIf
	Next
	
	opttimer\CoolerTimer = opttimer\CoolerTimer - fps\Factor[0]
	If opttimer\CoolerTimer <= 0.0
		me\PickedCooler = Null
		For pc.PropCooler = Each PropCooler
			If PlayerRoom = pc\room And (EntityDistanceSquared(pc\OBJ, me\Collider) < 0.64 And EntityPick(Camera, 0.8) = pc\OBJ)
				me\PickedCooler = pc
				Exit
			EndIf
		Next
		opttimer\CoolerTimer = 50.0
	EndIf
	
	If me\PickedCooler <> Null
		If InteractObject(me\PickedCooler\OBJ, 0.8)
			Local EmptyCup.Items = Null
			Local i%
			
			For i = 0 To MaxItemAmount - 1
				If Inventory(i) <> Null
					If Inventory(i)\ItemTemplate\ID = it_emptycup
						EmptyCup = Inventory(i)
						Exit
					EndIf
				EndIf
			Next
			If EmptyCup <> Null
				RemoveItem(EmptyCup)
				EmptyCup.Items = CreateItem("Cup", it_cup, 0.0, 0.0, 0.0, 200, 200, 200, 0.2)
				EmptyCup\Name = "WATER"
				EmptyCup\DisplayName = Format(GetLocalString("items", "cupof"), GetLocalString("misc", "water"))
				PickItem(EmptyCup)
				PlaySound_Strict(LoadTempSound("SFX\SCP\294\Dispense1.ogg"))
				CreateMsg(GetLocalString("msg", "refill"))
				opttimer\CoolerTimer = 250.0
			Else
				CreateMsg(GetLocalString("msg", "cup.needed"))
			EndIf
			me\PickedCooler = Null
		EndIf
	EndIf
End Function

Function RemoveProp%(p.Props)
	FreeEntity(p\OBJ) : p\OBJ = 0
	Delete(p) : p = Null
End Function

Function RemoveTapeRecorder%(tr.PropTapeRecorder)
	StopChannel(tr\SoundCHN) : tr\SoundCHN = 0
	If tr\Sound <> 0 Then FreeSound_Strict(tr\Sound) : tr\Sound = 0
	If tr\Owner <> Null Then RemoveProp(tr\Owner) : tr\Owner = Null
	tr\OBJ = 0
	Delete(tr) : tr = Null
End Function

Const LightRangeScale# = RoomScale * 1.3
Global LightVolume#, TempLightVolume#

Type TempLights
	Field RoomTemplate.RoomTemplates
	Field LType%
	Field x#, y#, z#
	Field Range#
	Field R%, G%, B%
	Field Pitch#, Yaw#
	Field InnerConeAngle%, OuterConeAngle#
	Field HasSprite%
	Field SpriteScale#
	Field CastShadows%
	Field Scattering#
	Field Length#
End Type

Type Lights
	Field OBJ%
	Field x#, y#, z#
	Field Range#, Length#
	Field R#, G#, B#
	Field Intensity#
	Field Flickers% = False
	Field LType%
	Field Fade#
	Field FOV#, FOVTan#
	Field SpriteScale#
	Field CastShadows%
	Field Scattering#
	Field Scripted% = False
	Field Visible%
	Field Curve#
	Field Blink#
	Field room.Rooms
End Type

; ~ TODO: SHOULD BE COMPLETELY REDONE
;[Block]
Type AlarmLamp
	Field OBJ%
	Field ConeOBJ%, ConeOBJ2%
	Field MoveSpeed#, Range#
	Field room.Rooms
	Field light.Lights
End Type

Function CreateAlarmLamp.AlarmLamp(room.Rooms, x#, y#, z#, Range#, R%, G%, B%, Pitch#, Yaw#, Roll#, MoveSpeed#, FOV# = 60.0, SpriteScale# = 1.0, CastShadows% = True)
	Local al.AlarmLamp
	
	al.AlarmLamp = New AlarmLamp
	al\room = room
	al\MoveSpeed = MoveSpeed
	al\Range = Range
	
	al\OBJ = CreatePivot()
	PositionEntity(al\OBJ, x, y, z)
	
	al\ConeOBJ = CopyEntity(misc_I\LightConeModel)
	PositionEntity(al\ConeOBJ, x, y, z)
	RotateEntity(al\ConeOBJ, 270.0, 0.0, 0.0)
	ScaleEntity(al\ConeOBJ, 0.01 * SpriteScale, 0.01 * SpriteScale, 0.01 * SpriteScale)
	EntityColor(al\ConeOBJ, R, G, B)
	EntityAlpha(al\ConeOBJ, 0.15)
	EntityBlend(al\ConeOBJ, 3)
	EntityParent(al\ConeOBJ, al\OBJ)
	
	al\ConeOBJ2 = CopyEntity(misc_I\LightConeModel)
	PositionEntity(al\ConeOBJ2, x, y, z)
	RotateEntity(al\ConeOBJ2, 90.0, 0.0, 0.0)
	ScaleEntity(al\ConeOBJ2, 0.01 * SpriteScale, 0.01 * SpriteScale, 0.01 * SpriteScale)
	EntityColor(al\ConeOBJ2, R, G, B)
	EntityAlpha(al\ConeOBJ2, 0.15)
	EntityBlend(al\ConeOBJ2, 3)
	EntityParent(al\ConeOBJ2, al\OBJ)
	
	al\light = AddLight(Null, x, y, z, DEFERRED_LIGHT_SPOT, Range, R, G, B, False, SpriteScale, CastShadows, FOV)
	al\light\Scattering = 0.0 : al\light\Flickers = False
	RotateEntity(al\light\OBJ, 0.0, 0.0, 0.0)
	EntityParent(al\light\OBJ, al\OBJ)
	
	al\light = AddLight(Null, x, y, z, DEFERRED_LIGHT_SPOT, Range, R, G, B, False, SpriteScale, CastShadows, FOV)
	al\light\Scattering = 0.0 : al\light\Flickers = False
	RotateEntity(al\light\OBJ, 180.0, 0.0, 0.0)
	EntityParent(al\light\OBJ, al\OBJ)
	
	RotateEntity(al\OBJ, Pitch, Yaw, Roll)
	EntityParent(al\OBJ, room\OBJ)
	
	Return(al)
End Function

Function UpdateAlarmLights%()
	Local al.AlarmLamp
	
	If SecondaryLightOn <= 0.1
		For al.AlarmLamp = Each AlarmLamp
			If (Not EntityHidden(al\ConeOBJ)) Then HideEntity(al\ConeOBJ)
			If (Not EntityHidden(al\ConeOBJ2)) Then HideEntity(al\ConeOBJ2)
		Next
		Return
	EndIf
	
	For al.AlarmLamp = Each AlarmLamp
		If al\room <> Null And al\room\VisibleFromPlayer
			Local Dist# = EntityDistanceSquared(Camera, al\OBJ)
			Local MaxDist# = (LightRenderDistance + (al\Range * al\Range)) * LightVolume
			
			If Dist < MaxDist
				If EntityHidden(al\ConeOBJ) Then ShowEntity(al\ConeOBJ)
				If EntityHidden(al\ConeOBJ2) Then ShowEntity(al\ConeOBJ2)
				TurnEntity(al\OBJ, al\MoveSpeed * fps\Factor[0], 0.0, 0.0)
			Else
				If (Not EntityHidden(al\ConeOBJ)) Then HideEntity(al\ConeOBJ)
				If (Not EntityHidden(al\ConeOBJ2)) Then HideEntity(al\ConeOBJ2)
			EndIf
		Else
			If (Not EntityHidden(al\ConeOBJ)) Then HideEntity(al\ConeOBJ)
			If (Not EntityHidden(al\ConeOBJ2)) Then HideEntity(al\ConeOBJ2)
		EndIf
	Next
End Function


Function RemoveAlarmLamp%(al.AlarmLamp)
	FreeEntity(al\ConeOBJ) : al\ConeOBJ = 0
	FreeEntity(al\ConeOBJ2) : al\ConeOBJ2 = 0
	FreeEntity(al\OBJ) : al\OBJ = 0
	Delete(al)
End Function
;[End Block]

Function AddLight.Lights(room.Rooms, x#, y#, z#, LType%, Range#, R%, G%, B%, HasSprite% = True, SpriteScale# = 1.0, CastShadows% = True, FOV# = 90.0)
	Local l.Lights
	
	l.Lights = New Lights
	l\room = room
	
	l\FOV = FOV
	l\FOVTan = Tan(FOV * 0.5)
	
	l\OBJ = CreatePivot()
	PositionEntity(l\OBJ, x, y, z, True)
	If room <> Null Then EntityParent(l\OBJ, room\OBJ)
	HideEntity(l\OBJ)
	
	l\LType = LType
	
	R = (R + Rnd(-2.0, 2.0)) * 2.0
	G = (G + Rnd(-2.0, 2.0)) * 2.0
	B = (B + Rnd(-2.0, 2.0)) * 2.0
	
	l\Intensity = (R + G + B) / 255.0 / 3.0
	l\R = R
	l\G = G
	l\B = B
	l\Range = Range
	l\SpriteScale = SpriteScale
	l\CastShadows = CastShadows
	If room <> Null
		If Rand(50) = 1 And (Not (CastShadows Lor HasSprite)) ; ~ TODO: Use scripted instead?
			Local RID% = room\RoomTemplate\RoomID
			
			If RID <> r_cont1_173_intro And RID <> r_gate_a And RID <> r_gate_b And RID <> r_dimension_106 And RID <> r_dimension_1499 Then l\Flickers = True
		EndIf
	EndIf
	Return(l)
End Function

Global IsBlackOut%, PrevIsBlackOut%
Global SecondaryLightOn#

Global LightRenderDistance#

Type LightPool
	Field l.Lights
End Type

Function UpdateLightVolume%()
	If SecondaryLightOn > 0.01
		If opttimer\LightsTimer < 8.0
			opttimer\LightsTimer = opttimer\LightsTimer + fps\Factor[0]
		Else
			Local HideDist# = fog\HideDistance * fog\HideDistance
			Local l.Lights, lp.LightPool
			
			Delete Each LightPool
			For l.Lights = Each Lights
				If (l\room = Null Lor l\room\VisibleFromPlayer)
					Local Dist# = EntityDistanceSquared(Camera, l\OBJ)
					
					If Dist < HideDist + (l\Range * l\Range) Then TempLightVolume = Max((TempLightVolume + (l\Intensity * l\Intensity) * ((fog\HideDistance - Sqr(Dist)) / fog\HideDistance)) / 4.5, 1.0)
					lp.LightPool = New LightPool
					lp\l = l
					l\Visible = True
				Else
					If (Not EntityHidden(l\OBJ)) Then HideEntity(l\OBJ)
					l\Visible = False
				EndIf
			Next
			opttimer\LightsTimer = 0.0
		EndIf
		LightVolume = CurveValue(TempLightVolume / (1.0 + ((SecondaryLightOn <= 0.1) * (wi\NightVision = 0))), LightVolume, 40.0)
	Else
		LightVolume = CurveValue(0.6, LightVolume, 40.0)
		opttimer\LightsTimer = 0.0
	EndIf
	
	SetEmissiveMultiply(CurveValue(Min(SecondaryLightOn, 1.0), GetEmissiveMultiply(), 5.0))
End Function

Function UpdateLights%()
	Local lp.LightPool, l.Lights
	Local BlinkFactor# = (fps\Factor[0] / 35.0)
	
	LightRenderDistance = PowTwo(Max(GetCameraRangeFar(Camera) * 0.606, 7.0))
	
	If SecondaryLightOn <= 0.1
		For lp.LightPool = Each LightPool
			l = lp\l
			If (Not EntityHidden(l\OBJ)) Then HideEntity(l\OBJ)
		Next
		Return
	EndIf
	
	For lp.LightPool = Each LightPool
		l = lp\l
		
		Local LightOBJHidden%
		
		If l\LType <> DEFERRED_LIGHT_DIRECTIONAL 
			Local Dist# = EntityDistanceSquared(Camera, l\OBJ)
			Local MaxDist# = (LightRenderDistance + (l\Range * l\Range))
			
			l\Blink = Max(l\Blink - BlinkFactor, 0.0)
			l\Curve = CurveValue((l\Blink <= 0.0), l\Curve, 2.5)
			l\Fade = GetFade(Dist, MaxDist / 1.2, MaxDist) * l\Curve
			
			If opttimer\LightsTimer = 0.0
				LightOBJHidden = EntityHidden(l\OBJ)
				
				If Dist < MaxDist
					Local ShouldFlickering% = (Rand(50) = 1 And l\Flickers And (Not l\Scripted))
					
					If LightOBJHidden And (Not l\Scripted)
						ShowEntity(l\OBJ)
						LightOBJHidden = False
					EndIf
					
					If ShouldFlickering
						HideEntity(l\OBJ)
						PlaySoundEx(snd_I\LightSFX[Rand(0, 2)], Camera, l\OBJ, 4.0)
						SetEmitter(Null, EntityX(l\OBJ, True), EntityY(l\OBJ, True), EntityZ(l\OBJ, True), 20)
					EndIf
				ElseIf (Not LightOBJHidden)
					HideEntity(l\OBJ)
				EndIf
			EndIf
		Else
			If (Not l\Scripted) And EntityHidden(l\OBJ) Then ShowEntity(l\OBJ)
			l\Fade = 1.0
		EndIf
	Next
End Function

Function RemoveLight%(l.Lights)
	FreeEntity(l\OBJ) : l\OBJ = 0
	Delete(l)
End Function

Type SoundEmitters
	Field OBJ%
	Field ID%
	Field Range#
	Field SoundCHN%
	Field room.Rooms
End Type

Type TempSoundEmitters
	Field x#, y#, z#
	Field ID%
	Field Range#
	Field RoomTemplate.RoomTemplates
End Type

Function CreateSoundEmitter.SoundEmitters(room.Rooms, ID%, x#, y#, z#, Range#)
	Local se.SoundEmitters
	
	se.SoundEmitters = New SoundEmitters
	se\room = room
	
	se\OBJ = CreatePivot()
	PositionEntity(se\OBJ, x, y, z)
	If room <> Null Then EntityParent(se\OBJ, room\OBJ)
	
	se\ID = ID
	se\Range = Range
	
	Return(se)
End Function

Function UpdateSoundEmitters%()
	Local se.SoundEmitters
	
	For se.SoundEmitters = Each SoundEmitters
		If se\room <> Null
			If se\room = PlayerRoom Lor se\room\Dist < 6.0
				If EntityDistanceSquared(se\OBJ, me\Collider) < (se\Range * se\Range)
					se\SoundCHN = LoopSoundEx(snd_I\RoomAmbience[se\ID - 1], se\SoundCHN, Camera, se\OBJ, se\Range)
				Else
					If se\SoundCHN <> 0 Then StopChannel(se\SoundCHN) : se\SoundCHN = 0
				EndIf
			EndIf
		EndIf
	Next
End Function

Function RemoveSoundEmitter%(se.SoundEmitters)
	StopChannel(se\SoundCHN) : se\SoundCHN = 0
	FreeEntity(se\OBJ) : se\OBJ = 0
	Delete(se)
End Function

; ~ TODO: REWRITE THIS. MESH (PROPS, LIGHTS AND ETC) SHOULDN'T BE ATTACHED TO ROOMS ONLY
Function LoadRMesh%(File$, rt.RoomTemplates, HasCollision% = True, VariantRoom.Rooms = Null)
	CatchErrors("LoadRMesh(" + File + ")")
	
	; ~ Read the file
	Local f% = ReadFile_Strict(File)
	
	If f = 0 Then RuntimeErrorEx(Format(GetLocalString("runerr", "file"), File))
	
	ClsColor(0, 0, 0)
	
	Local i%, j%, k%, x#, y#, z#
	Local Vertex%
	Local Temp1i% = 0, Temp2i% = 0, Temp3i% = 0
	Local Temp1s$
	Local CollisionMeshes% = CreatePivot()
	Local IsRMesh$ = ReadString(f)
	Local RMeshVersion%
	
	Select IsRMesh
		Case "RoomMesh"
			;[Block]
			RMeshVersion = 1
			;[End Block]
		Case "RoomMesh2"
			;[Block]
			RMeshVersion = 2
			;[End Block]
		Case "RoomMesh2.1"
			;[Block]
			RMeshVersion = 3
			;[End Block]
		Default
			;[Block]
			RuntimeErrorEx(Format(Format(GetLocalString("runerr", "notrmesh"), File, "{0}"), IsRMesh, "{1}"))
			;[End Block]
	End Select
	
	Local FilePath$ = StripFileName(File)
	
	; ~ Drawn meshes
	Local Opaque% = CreateMesh(), Alpha% = CreateMesh()
	
	Local ChildMesh%
	Local Surf%, Tex%[2], Brush%
	Local IsAlpha%
	Local u#, v#
	
	Local Count% = ReadInt(f)
	Local Count2%
	
	For i = 1 To Count ; ~ Drawn mesh
		ChildMesh = CreateMesh()
		
		Surf = CreateSurface(ChildMesh)
		
		Brush = CreateBrush()
		
		Tex[0] = 0 : Tex[1] = 0
		
		IsAlpha = 0
		
		; ~ Enable texture manage for rooms textures
		For j = 0 To 1
			Temp1i = ReadByte(f)
			If Temp1i <> 0
				Temp1s = ReadString(f)
				If FileType(FilePath + Temp1s) = 1 ; ~ Check if texture is existing in original path
					If Temp1i < 3
						Tex[j] = LoadTextureCheckingIfInCache(FilePath + Temp1s)
					Else
						Tex[j] = LoadTextureCheckingIfInCache(FilePath + Temp1s, 3)
					EndIf
				ElseIf FileType(MapTexturesFolder + Temp1s) = 1 ; ~ If not, check the MapTexturesFolder
					If Temp1i < 3
						Tex[j] = LoadTextureCheckingIfInCache(MapTexturesFolder + Temp1s)
					Else
						Tex[j] = LoadTextureCheckingIfInCache(MapTexturesFolder + Temp1s, 3)
					EndIf
				EndIf
				If Tex[j] <> 0
					If Temp1i = 1 Then TextureBlend(Tex[j], 2)
					IsAlpha = 2
					If Temp1i = 3
						IsAlpha = 1
						BrushFX(Brush, 32)
					EndIf
					TextureCoords(Tex[j], 1 - j)
				EndIf
			EndIf
		Next
		
		If Tex[1] <> 0
			BrushTexture(Brush, Tex[1], 0, 0)
		Else
			BrushTexture(Brush, MissingTexture, 0, 0)
		EndIf
		
		SetDeferredBrush(Brush)
		
		If IsAlpha > 0 Then PaintSurface(Surf, Brush)
		
		FreeBrush(Brush) : Brush = 0
		
		Count2 = ReadInt(f) ; ~ Vertices
		
		For j = 1 To Count2
			; ~ World coords
			x = ReadFloat(f) : y = ReadFloat(f) : z = ReadFloat(f)
			Vertex = AddVertex(Surf, x, y, z)
			
			; ~ Texture coords
			For k = 0 To 1
				u = ReadFloat(f) : v = ReadFloat(f)
				VertexTexCoords(Surf, Vertex, u, v, 0.0, k)
			Next
			
			; ~ Colors
			Temp1i = ReadByte(f)
			Temp2i = ReadByte(f)
			Temp3i = ReadByte(f)
			VertexColor(Surf, Vertex, Temp1i, Temp2i, Temp3i, 1.0)
			
			; ~ Normals
			If RMeshVersion >= 2
				Local NX# = ReadFloat(f)
				Local NY# = ReadFloat(f)
				Local NZ# = ReadFloat(f)
				
				VertexNormal(Surf, Vertex, NX, NZ, NY)
			EndIf
		Next
		
		Count2 = ReadInt(f) ; ~ Polys
		For j = 1 To Count2
			Temp1i = ReadInt(f) : Temp2i = ReadInt(f) : Temp3i = ReadInt(f)
			AddTriangle(Surf, Temp1i, Temp2i, Temp3i)
		Next
		
		If IsAlpha = 1
			UpdateNormals(ChildMesh, True)
			AddMesh(ChildMesh, Alpha)
			EntityAlpha(ChildMesh, 0.0)
		Else
			AddMesh(ChildMesh, Opaque)
			EntityParent(ChildMesh, CollisionMeshes)
			EntityAlpha(ChildMesh, 0.0)
			EntityType(ChildMesh, HasCollision) ; ~ NOTICE: Const HIT_MAP% = 1
			EntityPickMode(ChildMesh, True)
			
			; ~ Make collision double-sided
			If HasCollision
				Local FlipChild% = CopyMesh(ChildMesh)
				
				EntityParent(FlipChild, CollisionMeshes)
				EntityAlpha(FlipChild, 0.0)
				EntityPickMode(FlipChild, True)
				FlipMesh(FlipChild)
			EndIf
		EndIf
	Next
	
	Local HiddenMesh% = CreateMesh()
	
	Count = ReadInt(f) ; ~ Invisible collision mesh
	For i = 1 To Count
		Surf = CreateSurface(HiddenMesh)
		Count2 = ReadInt(f) ; ~ Vertices
		For j = 1 To Count2
			; ~ World coords
			x = ReadFloat(f) : y = ReadFloat(f) : z = ReadFloat(f)
			Vertex = AddVertex(Surf, x, y, z)
		Next
		
		Count2 = ReadInt(f) ; ~ Polys
		For j = 1 To Count2
			Temp1i = ReadInt(f) : Temp2i = ReadInt(f) : Temp3i = ReadInt(f)
			AddTriangle(Surf, Temp1i, Temp2i, Temp3i)
			AddTriangle(Surf, Temp1i, Temp3i, Temp2i)
		Next
	Next
	
	Count = ReadInt(f) ; ~ Point entities
	
	Local ts.TempScreens, twp.TempWayPoints, tl.TempLights, tse.TempSoundEmitters, tp.TempProps
	Local VariantProp.Props
	Local lColor$, Intensity#
	Local ff%, Temp2s$
	
	If rt <> Null Lor VariantRoom <> Null ; ~ TEMPORARY SOLUTION
		For i = 1 To Count
			Temp1s = ReadString(f)
			Select Temp1s
				Case "screen"
					;[Block]
					; ~ Skip coordinates
					ReadFloat(f)
					ReadFloat(f)
					ReadFloat(f)
					
					Temp2s = ReadString(f)
					RuntimeErrorEx(Format(Format(GetLocalString("runerr", "screen.support"), rt\RoomID), "GFX\Map\Screens\" + Temp2s))
					;[End Block]
				Case "save_screen"
					;[Block]
					ts.TempScreens = New TempScreens
					ts\RoomTemplate = rt
					
					ts\x = ReadFloat(f) * RoomScale
					ts\y = ReadFloat(f) * RoomScale
					ts\z = ReadFloat(f) * RoomScale
					
					ReadString(f)
					
					ts\Pitch = ReadFloat(f)
					ts\Yaw = ReadFloat(f)
					ts\Roll = ReadFloat(f)
					
					ts\ScaleX = ReadFloat(f) * RoomScale
					ts\ScaleY = ReadFloat(f) * RoomScale
					ts\ScaleZ = ReadFloat(f) * RoomScale
					
					ts\ImgPath = ReadString(f)
					;[End Block]
				Case "waypoint"
					;[Block]
					twp.TempWayPoints = New TempWayPoints
					twp\RoomTemplate = rt
					
					twp\x = ReadFloat(f) * RoomScale
					twp\y = ReadFloat(f) * RoomScale
					twp\z = ReadFloat(f) * RoomScale
					;[End Block]
				Case "light"
					;[Block]
					tl.TempLights = New TempLights
					tl\RoomTemplate = rt
					
					tl\x = ReadFloat(f) * RoomScale
					tl\y = ReadFloat(f) * RoomScale
					tl\z = ReadFloat(f) * RoomScale
					tl\LType = DEFERRED_LIGHT_POINT
					tl\Range = ReadFloat(f) * LightRangeScale
					
					lColor = ReadString(f)
					Intensity = ReadFloat(f)
					tl\R = Int(Piece(lColor, 1)) * Intensity
					tl\G = Int(Piece(lColor, 2)) * Intensity
					tl\B = Int(Piece(lColor, 3)) * Intensity
					
					tl\HasSprite = ReadByte(f)
					tl\SpriteScale = ReadFloat(f)
					tl\CastShadows = ReadByte(f)
					tl\Scattering = ReadFloat(f)
					
					If RMeshVersion >= 3
						tl\Length = ReadFloat(f)
						tl\Pitch = ReadFloat(f)
						tl\Yaw = ReadFloat(f)
						
						For ff = 1 To 28 : ReadInt(f) : Next ; ~ For future
					Else
						tl\Length = 0.5
						tl\Pitch = 0.0
						tl\Yaw = 0.0
						For ff = 1 To 31 : ReadInt(f) : Next ; ~ For future
					EndIf
					;[End Block]
				Case "spotlight"
					;[Block]
					tl.TempLights = New TempLights
					tl\RoomTemplate = rt
					
					tl\x = ReadFloat(f) * RoomScale
					tl\y = ReadFloat(f) * RoomScale
					tl\z = ReadFloat(f) * RoomScale
					tl\LType = DEFERRED_LIGHT_SPOT
					tl\Range = ReadFloat(f) * LightRangeScale
					
					lColor = ReadString(f)
					Intensity = ReadFloat(f)
					tl\R = Int(Piece(lColor, 1)) * Intensity
					tl\G = Int(Piece(lColor, 2)) * Intensity
					tl\B = Int(Piece(lColor, 3)) * Intensity
					
					tl\HasSprite = ReadByte(f)
					tl\SpriteScale = ReadFloat(f)
					tl\CastShadows = ReadByte(f)
					
					tl\Pitch = ReadFloat(f)
					tl\Yaw = ReadFloat(f)
					
					tl\OuterConeAngle = ReadFloat(f)
					tl\Scattering = ReadFloat(f)
					tl\Length = ReadFloat(f)
					
					For ff = 1 To 30 : ReadFloat(f) : Next ; ~ For future
					;[End Block]
				Case "dirlight"
					;[Block]
					tl.TempLights = New TempLights
					tl\RoomTemplate = rt
					
					tl\LType = DEFERRED_LIGHT_DIRECTIONAL
					
					lColor = ReadString(f)
					Intensity = ReadFloat(f)
					tl\R = Int(Piece(lColor, 1, " ")) * Intensity
					tl\G = Int(Piece(lColor, 2, " ")) * Intensity
					tl\B = Int(Piece(lColor, 3, " ")) * Intensity
					
					tl\CastShadows = ReadByte(f)
					tl\Pitch = ReadFloat(f)
					tl\Yaw = ReadFloat(f)
					
					For ff = 1 To 30 : ReadFloat(f) : Next ; ~ For future
					;[End Block]
				Case "soundemitter"
					;[Block]
					tse.TempSoundEmitters = New TempSoundEmitters
					tse\RoomTemplate = rt
					
					tse\x = ReadFloat(f) * RoomScale
					tse\y = ReadFloat(f) * RoomScale
					tse\z = ReadFloat(f) * RoomScale
					
					tse\ID = ReadInt(f)
					
					tse\Range = ReadFloat(f)
					;[End Block]
				Case "model"
					;[Block]
					Temp2s = ReadString(f)
					RuntimeErrorEx(Format(Format(GetLocalString("runerr", "model.support"), rt\Name, "{0}"), "GFX\Map\Props\" + Temp2s + ".b3d", "{1}"))
					;[End Block]
				Case "mesh"
					;[Block]
					Local PropX# = ReadFloat(f)
					Local PropY# = ReadFloat(f)
					Local PropZ# = ReadFloat(f)
					
					Local PropName$ = ReadString(f) + ".b3d"
					
					Local PropPitch# = ReadFloat(f)
					Local PropYaw# = ReadFloat(f)
					Local PropRoll# = ReadFloat(f)
					
					Local PropScaleX# = ReadFloat(f)
					Local PropScaleY# = ReadFloat(f)
					Local PropScaleZ# = ReadFloat(f)
					
					Local PropHasCollision% = ReadByte(f)
					Local PropFX% = ReadInt(f)
					Local PropTexture$ = ReadString(f)
					
					Local PropR% = 255
					Local PropG% = 255
					Local PropB% = 255
					
					If RMeshVersion >= 3
						PropR = ReadFloat(f)
						PropG = ReadFloat(f)
						PropB = ReadFloat(f)
					EndIf
					
					If rt <> Null
						tp.TempProps = New TempProps
						tp\RoomTemplate = rt
						tp\x = PropX * RoomScale
						tp\y = PropY * RoomScale
						tp\z = PropZ * RoomScale
						tp\Name = PropName
						tp\Pitch = PropPitch
						tp\Yaw = PropYaw
						tp\Roll = PropRoll
						tp\ScaleX = PropScaleX
						tp\ScaleY = PropScaleY
						tp\ScaleZ = PropScaleZ
						tp\HasCollision = PropHasCollision
						tp\FX = PropFX
						tp\Texture = PropTexture
						tp\R = PropR
						tp\G = PropG
						tp\B = PropB
					ElseIf VariantRoom <> Null
						VariantProp.Props = CreateProp(VariantRoom, PropName, 0.0, 0.0, 0.0, PropPitch, PropYaw, PropRoll, PropScaleX, PropScaleY, PropScaleZ, PropHasCollision, PropFX, PropTexture, PropR, PropG, PropB)
						PositionEntity(VariantProp\OBJ, PropX, PropY, PropZ)
						RotateEntity(VariantProp\OBJ, PropPitch, PropYaw, PropRoll)
						VariantProp\IsRoomVariant = True
					EndIf
					;[End Block]
				Case "reflectionprobe" ; ~ Skip
					;[Block]
					Local VertexCount% = ReadInt(f)
					
					For j = 1 To VertexCount
						x = ReadFloat(f) : y = ReadFloat(f) : z = ReadFloat(f)
					Next
					
					Local TrisCount% = ReadInt(f)
					
					For j = 1 To TrisCount
						Temp1i = ReadInt(f) : Temp2i = ReadInt(f) : Temp3i = ReadInt(f)
					Next
					;[End Block]
			End Select
		Next
	EndIf
	
	Temp1i = CopyMesh(Alpha)
	FlipMesh(Temp1i)
	AddMesh(Temp1i, Alpha)
	FreeEntity(Temp1i) : Temp1i = 0
	
	If Brush <> 0 Then FreeBrush(Brush) : Brush = 0
	
	If RMeshVersion < 2 Then UpdateNormals(Opaque, True) ; ~ Update normals flat
	UpdateTB(Opaque) ; ~ Update tangents and binormals for normal mapping
	
	AddMesh(Alpha, Opaque)
	FreeEntity(Alpha) : Alpha = 0
	
	EntityFX(Opaque, 2)
	
	EntityAlpha(HiddenMesh, 0.0)
	EntityType(HiddenMesh, HasCollision) ; ~ NOTICE: Const HIT_MAP% = 1
	EntityAlpha(Opaque, 1.0)
	
	Local OBJ% = CreatePivot()
	
	CreatePivot(OBJ) ; ~ Skip "meshes" object
	EntityParent(Opaque, OBJ)
	EntityParent(HiddenMesh, OBJ)
	CreatePivot(OBJ) ; ~ Skip "pointentites" object
	CreatePivot(OBJ) ; ~ Skip "solidentites" object
	EntityParent(CollisionMeshes, OBJ)
	
	SetShadowsCasting(Opaque, True)
	
	CloseFile(f)
	
	UpdateLoadingContinuous()
	
	CatchErrors("Uncaught: LoadRMesh(" + File + ")")
	
	Return(OBJ)
End Function

Const ForestGridSize% = 10

Type Forest
	Field TileMesh%[5]
	Field DetailMesh%[4]
	Field Grid%[PowTwo(ForestGridSize) + 11]
	Field TileEntities%[PowTwo(ForestGridSize) + 1]
	Field Forest_Pivot%
	Field ForestDoors.Doors[2]
	Field DetailEntities%[2]
End Type

; ~ Forest Constants
;[Block]
Const Deviation_Chance% = 40 ; ~ Out of 100
Const Branch_Chance% = 65
Const Branch_Max_Life% = 4
Const Branch_Die_Chance% = 18
Const Max_Deviation_Distance% = 3
Const Return_Chance% = 27
Const Center% = 5
Const MinDoorPos% = 3, MaxDoorPos% = 7
;[End Block]

Function GenForestGrid%(fr.Forest)
	CatchErrors("GenForestGrid()")
	
	Local Door1Pos%, Door2Pos%
	Local i%, j%
	
	Door1Pos = Rand(MinDoorPos, MaxDoorPos)
	Door2Pos = Rand(MinDoorPos, MaxDoorPos)
	
	; ~ Clear the grid
	For i = 0 To ForestGridSize - 1
		For j = 0 To ForestGridSize - 1
			fr\Grid[(j * ForestGridSize) + i] = 0
		Next
	Next
	
	; ~ Set the position of the concrete and doors
	fr\Grid[Door1Pos] = 3
	fr\Grid[((ForestGridSize - 1) * ForestGridSize) + Door2Pos] = 3
	
	; ~ Generate the path
	Local PathX% = Door2Pos
	Local PathY% = 1
	Local Dir% = 1 ; ~ 0 = left, 1 = up, 2 = right
	
	fr\Grid[((ForestGridSize - 1 - PathY) * ForestGridSize) + PathX] = 1
	
	Local Deviated%
	
	While PathY < ForestGridSize - 4
		If Dir = 1 ; ~ Determine whether to go forward or to the side
			If Chance(Deviation_Chance)
				; ~ Pick a branch direction
				Dir = 2 * Rand(0, 1)
				; ~ Make sure you have not passed max side distance
				Dir = TurnIfDeviating(Max_Deviation_Distance, PathX, Center, Dir)
				Deviated = TurnIfDeviating(Max_Deviation_Distance, PathX, Center, Dir, True)
				If Deviated Then fr\Grid[((ForestGridSize - 1 - PathY) * ForestGridSize) + PathX] = 1
				PathX = MoveForward(Dir, PathX, PathY)
				PathY = MoveForward(Dir, PathX, PathY, True)
			EndIf
		Else
			; ~ We are going to the side, so determine whether to keep going or go forward again
			Dir = TurnIfDeviating(Max_Deviation_Distance, PathX, Center, Dir)
			Deviated = TurnIfDeviating(Max_Deviation_Distance, PathX, Center, Dir, True)
			If Deviated Lor Chance(Return_Chance) Then Dir = 1
			
			PathX = MoveForward(Dir, PathX, PathY)
			PathY = MoveForward(Dir, PathX, PathY, True)
			; ~ If we just started going forward go twice so as to avoid creating a potential 2x2 line
			If Dir = 1
				fr\Grid[((ForestGridSize - 1 - PathY) * ForestGridSize) + PathX] = 1
				PathX = MoveForward(Dir, PathX, PathY)
				PathY = MoveForward(Dir, PathX, PathY, True)
			EndIf
		EndIf
		; ~ Add our position to the grid
		fr\Grid[((ForestGridSize - 1 - PathY) * ForestGridSize) + PathX] = 1
	Wend
	; ~ Finally, bring the path back to the door now that we have reached the end
	Dir = 1
	While PathY < ForestGridSize - 2
		PathX = MoveForward(Dir, PathX, PathY)
		PathY = MoveForward(Dir, PathX, PathY, True)
		fr\Grid[((ForestGridSize - 1 - PathY) * ForestGridSize) + PathX] = 1
	Wend
	
	If PathX <> Door1Pos
		Dir = 0
		If Door1Pos > PathX Then Dir = 2
		While PathX <> Door1Pos
			PathX = MoveForward(Dir, PathX, PathY)
			PathY = MoveForward(Dir, PathX, PathY, True)
			fr\Grid[((ForestGridSize - 1 - PathY) * ForestGridSize) + PathX] = 1
		Wend
	EndIf
	
	; ~ Attempt to create new branches
	Local NewY%, TempY%, NewX%
	Local BranchPos%, LeftMost%, RightMost%
	
	NewY = -3 ; ~ Used for counting off; branches will only be considered once every 4 units so as to avoid potentially too many branches
	While NewY < ForestGridSize - 6
		NewY += 4
		TempY = NewY
		NewX = 0 
		If Chance(Branch_Chance)
			; ~ Create a branch at this spot
			; ~ Determine if on left or on right
			BranchPos = 2 * Rand(0, 1)
			; ~ Get leftmost or rightmost path in this row
			LeftMost = ForestGridSize - 1
			RightMost = 0
			For i = 0 To ForestGridSize - 1
				If fr\Grid[((ForestGridSize - 1 - NewY) * ForestGridSize) + i] = 1
					LeftMost = Min(LeftMost, i)
					RightMost = Max(RightMost, i)
				EndIf
			Next
			If BranchPos = 0
				NewX = LeftMost - 1
			Else
				NewX = RightMost + 1
			EndIf
			; ~ Before creating a branch make sure it won't pass the border and there are no 1's above or below
			If NewX >= 0 And NewX < ForestGridSize And fr\Grid[((ForestGridSize - 1 - TempY - 1) * ForestGridSize) + NewX] <> 1 And fr\Grid[((ForestGridSize - 1 - TempY + 1) * ForestGridSize) + NewX] <> 1
				fr\Grid[((ForestGridSize - 1 - TempY) * ForestGridSize) + NewX] = -1 ; ~ Make -1s so you don't confuse your branch for a path
				If BranchPos = 0
					NewX = LeftMost - 2
				Else
					NewX = RightMost + 2
				EndIf
				; ~ Before continuing the branch make sure it won't pass the border
				If NewX >= 0 And NewX < ForestGridSize
					fr\Grid[((ForestGridSize - 1 - TempY) * ForestGridSize) + NewX] = -1 ; ~ Branch out twice to avoid creating an unwanted 2x2 path with the real path
					i = 2
					While i < Branch_Max_Life
						i += 1
						If Chance(Branch_Die_Chance) Then Exit
						If Rand(0, 3) = 0 ; ~ Have a higher chance to go up to confuse the player
							NewX += (1 - 2 * (BranchPos = 0))
						Else
							TempY += 1
						EndIf
						
						; ~ before continuing the branch make sure it won't pass the border and there are no 1's above
						If NewX < 0 Lor NewX >= ForestGridSize Lor fr\Grid[((ForestGridSize - 1 - TempY - 1) * ForestGridSize) + NewX] = 1 Then Exit
						
						fr\Grid[((ForestGridSize - 1 - TempY) * ForestGridSize) + NewX] = -1 ; ~ Make -1s so you don't confuse your branch for a path
						If TempY >= ForestGridSize - 2 Then Exit
					Wend
				EndIf
			EndIf
		EndIf
	Wend
	
	If opt\DebugMode
		Local x%, y%
		
		Repeat
			ShowPointer()
			Cls()
			
			MousePosX = MouseX()
			MousePosY = MouseY()
			
			i = ForestGridSize - 1
			For x = 0 To ForestGridSize - 1
				For y = 0 To ForestGridSize - 1
					If fr\Grid[x + (y * ForestGridSize)] = 0
						Color(50, 50, 50)
						Rect((i * 32) * MenuScale, (y * 32) * MenuScale, 30 * MenuScale, 30 * MenuScale)
					Else
						Color(255, 255, 255)
						Rect((i * 32) * MenuScale, (y * 32) * MenuScale, 30 * MenuScale, 30 * MenuScale)
					EndIf
				Next
				i -= 1
			Next
			
			i = ForestGridSize - 1
			For x = 0 To ForestGridSize - 1
				For y = 0 To ForestGridSize - 1
					If MouseOn((i * 32) * MenuScale, (y * 32) * MenuScale, 32 * MenuScale, 32 * MenuScale)
						Color(255, 0, 0)
					Else
						Color(0, 0, 0)
					EndIf
					TextEx(((i * 32) + 2) * MenuScale, ((y * 32) + 2) * MenuScale, fr\Grid[x + (y * ForestGridSize)])
				Next
				i -= 1
			Next
			
			RenderLoadingText(mo\Viewport_Center_X, opt\GraphicHeight - (35 * MenuScale), GetLocalString("menu", "anykey"), True, True)
			
			Flip()
			RenderCursor()
		Until (GetKey() <> 0 Lor MouseHit(1))
	EndIf
	
	; ~ Change branches from -1s to 1s
	For i = 1 To ForestGridSize - 2
		For j = 0 To ForestGridSize - 1
			Local Index% = (i * ForestGridSize) + j
			
			If fr\Grid[Index] = -1 Then fr\Grid[Index] = 1
		Next
	Next
	
	CatchErrors("Uncaught: GenForestGrid()")
End Function

; ~ Shapes ID Constants
;[Block]
Const ROOM1% = 0
Const ROOM2% = 1
Const ROOM2C% = 2
Const ROOM3% = 3
Const ROOM4% = 4
;[End Block]

Function PlaceForest%(fr.Forest, x#, y#, z#, r.Rooms)
	CatchErrors("PlaceForest(" + x + ", " + y + ", " + z + ")")
	
	Local tX%, tY%
	Local Tile_Size# = 12.0
	Local Tile_Type%
	Local Tile_Entity%, Detail_Entity%
	Local Tempf1#, Tempf2#, Tempf3#, Tempf4#
	Local i%, Width%, lX%, lY%, d%
	
	DestroyForest(fr, False)
	
	fr\Forest_Pivot = CreatePivot()
	PositionEntity(fr\Forest_Pivot, x, y, z, True)
	
	; ~ Load assets
	Local hMap%[5], Mask%[5]
	Local GroundTexture% = LoadTexture_Strict("GFX\Map\Textures\forestfloor.png")
	Local PathTexture% = LoadTexture_Strict("GFX\Map\Textures\forestpath.png")
	
	hMap[ROOM1] = LoadTexture_Strict("GFX\Map\Forest\forest1h.png", 1 + 131072)
	Mask[ROOM1] = LoadTexture_Strict("GFX\Map\Forest\forest1h_mask.png", 1 + 2 + 131072)
	
	hMap[ROOM2] = LoadTexture_Strict("GFX\Map\Forest\forest2h.png", 1 + 131072)
	Mask[ROOM2] = LoadTexture_Strict("GFX\Map\Forest\forest2h_mask.png", 1 + 2 + 131072)
	
	hMap[ROOM2C] = LoadTexture_Strict("GFX\Map\Forest\forest2Ch.png", 1 + 131072)
	Mask[ROOM2C] = LoadTexture_Strict("GFX\Map\Forest\forest2Ch_mask.png", 1 + 2 + 131072)
	
	hMap[ROOM3] = LoadTexture_Strict("GFX\Map\Forest\forest3h.png", 1 + 131072)
	Mask[ROOM3] = LoadTexture_Strict("GFX\Map\Forest\forest3h_mask.png", 1 + 2 + 131072)
	
	hMap[ROOM4] = LoadTexture_Strict("GFX\Map\Forest\forest4h.png", 1 + 131072)
	Mask[ROOM4] = LoadTexture_Strict("GFX\Map\Forest\forest4h_mask.png", 1 + 2 + 131072)
	
	For i = ROOM1 To ROOM4
		fr\TileMesh[i] = LoadTerrain(hMap[i], 0.03, GroundTexture, PathTexture, Mask[i])
		HideEntity(fr\TileMesh[i])
		DeleteSingleTextureEntryFromCache(Mask[i]) : Mask[i] = 0
	Next
	DeleteSingleTextureEntryFromCache(GroundTexture) : GroundTexture = 0
	DeleteSingleTextureEntryFromCache(PathTexture) : PathTexture = 0
	
	; ~ Detail meshes
	fr\DetailMesh[0] = LoadMesh_Strict("GFX\Map\Props\tree1.b3d")
	fr\DetailMesh[1] = LoadMesh_Strict("GFX\Map\Props\rock.b3d")
	fr\DetailMesh[2] = LoadMesh_Strict("GFX\Map\Props\tree2.b3d")
	fr\DetailMesh[3] = LoadRMesh(RoomPartsPath + "cont2_860_1_wall.rmesh", Null)
	
	For i = 0 To 2
		CreateInstanceHider(fr\DetailMesh[i])
	Next
	HideEntity(fr\DetailMesh[3])
	
	Tempf3 = MeshWidth(fr\TileMesh[ROOM1])
	Tempf1 = Tile_Size / Tempf3
	
	For tX = 0 To ForestGridSize - 1
		For tY = 1 To ForestGridSize - 2
			Local Index% = (tY * ForestGridSize) + tX
			
			If fr\Grid[Index] = 1
				Tile_Type = 0
				If tX + 1 < ForestGridSize Then Tile_Type = (fr\Grid[Index + 1] > 0)
				If tX - 1 >= 0 Then Tile_Type += (fr\Grid[Index - 1] > 0)
				
				If tY + 1 < ForestGridSize Then Tile_Type += (fr\Grid[((tY + 1) * ForestGridSize) + tX] > 0)
				If tY - 1 >= 0 Then Tile_Type += (fr\Grid[((tY - 1) * ForestGridSize) + tX] > 0)
				
				Local Angle# = 0.0
				
				Select Tile_Type
					Case 1
						;[Block]
						Tile_Entity = CopyInstanced(fr\TileMesh[ROOM1])
						
						If fr\Grid[((tY + 1) * ForestGridSize) + tX] > 0
							Angle = 180.0
						ElseIf fr\Grid[(tY * ForestGridSize) + (tX - 1)] > 0
							Angle = 270.0
						ElseIf fr\Grid[(tY * ForestGridSize) + (tX + 1)] > 0
							Angle = 90.0
						EndIf
						
						Tile_Type = ROOM1 + 1
						;[End Block]
					Case 2
						;[Block]
						If fr\Grid[((tY - 1) * ForestGridSize) + tX] > 0 And fr\Grid[((tY + 1) * ForestGridSize) + tX] > 0
							Tile_Entity = CopyInstanced(fr\TileMesh[ROOM2])
							Tile_Type = ROOM2 + 1
						ElseIf fr\Grid[Index + 1] > 0 And fr\Grid[Index - 1] > 0
							Tile_Entity = CopyInstanced(fr\TileMesh[ROOM2])
							Angle = 90.0
							Tile_Type = ROOM2 + 1
						Else
							Tile_Entity = CopyInstanced(fr\TileMesh[ROOM2C])
							If fr\Grid[Index - 1] > 0 And fr\Grid[((tY + 1) * ForestGridSize) + tX] > 0
								Angle = 180.0
							ElseIf fr\Grid[Index + 1] > 0 And fr\Grid[((tY - 1) * ForestGridSize) + tX] > 0
								Angle = 0.0
							ElseIf fr\Grid[Index - 1] > 0 And fr\Grid[((tY - 1) * ForestGridSize) + tX] > 0
								Angle = 270.0
							Else
								Angle = 90.0
							EndIf
							Tile_Type = ROOM2C + 1
						EndIf
						;[End Block]
					Case 3
						;[Block]
						Tile_Entity = CopyInstanced(fr\TileMesh[ROOM3])
						
						If fr\Grid[((tY - 1) * ForestGridSize) + tX] = 0
							Angle = 180.0
						ElseIf fr\Grid[Index - 1] = 0
							Angle = 90.0
						ElseIf fr\Grid[Index + 1] = 0
							Angle = 270.0
						EndIf
						
						Tile_Type = ROOM3 + 1
						;[End Block]
					Case 4
						;[Block]
						Tile_Entity = CopyInstanced(fr\TileMesh[ROOM4])
						
						Angle = (fr\Grid[Index] Mod 4) * 90.0
						
						Tile_Type = ROOM4 + 1
						;[End Block]
				End Select
				
				If Tile_Type > 0
					; ~ Place trees and other details
					; ~ Only placed on spots where the value of the heightmap is above 100
					SetBuffer(TextureBuffer(hMap[Tile_Type - 1]))
					Width = TextureWidth(hMap[Tile_Type - 1])
					Tempf4 = (Tempf3 / Float(Width))
					For lX = 3 To Width - 2
						For lY = 3 To Width - 2
							GetColor(lX, Width - lY)
							
							Local ColorR% = ColorRed()
							Local DetailEntityPosX# = (lX * Tempf4) - (Tempf3 / 2.0)
							Local DetailEntityPosZ# = (lY * Tempf4) - (Tempf3 / 2.0)
							
							If ColorR > Rand(100, 255)
								Detail_Entity = 0
								Select Rand(0, 7)
									Case 0, 1, 2, 3, 4, 5, 6 ; ~ Create a tree
										;[Block]
										Detail_Entity = CopyInstanced(fr\DetailMesh[0])
										Tempf2 = Rnd(0.25, 0.4)
										For i = 0 To 3
											d = CopyInstanced(fr\DetailMesh[2])
											RotateEntity(d, 0.0, (90.0 * i) + Rnd(-20.0, 20.0), 0.0)
											EntityParent(d, Detail_Entity)
											EntityFX(d, 1)
										Next
										ScaleEntity(Detail_Entity, Tempf2 * 1.1, Tempf2, Tempf2 * 1.1, True)
										PositionEntity(Detail_Entity, DetailEntityPosX, ColorR * 0.03 - Rnd(3.0, 3.2), DetailEntityPosZ, True)
										RotateEntity(Detail_Entity, Rnd(-5.0, 5.0), Rnd(360.0), 0.0, True)
										;[End Block]
									Case 7 ; ~ Add a rock
										;[Block]
										Detail_Entity = CopyInstanced(fr\DetailMesh[1])
										ScaleEntity(Detail_Entity, 0.1, 0.1, 0.1, True)
										PositionEntity(Detail_Entity, DetailEntityPosX, ColorR * 0.03 - 1.5, DetailEntityPosZ, True)
										RotateEntity(Detail_Entity, 0.0, Rnd(360.0), 0.0, True)
										;[End Block]
								End Select
								If Detail_Entity <> 0
									EntityAutoFade(Detail_Entity, 7.5, 7.5)
									EntityFX(Detail_Entity, 1)
									EntityParent(Detail_Entity, Tile_Entity)
								EndIf
							EndIf
						Next
					Next
					SetBuffer(BackBuffer())
					
					ScaleEntity(Tile_Entity, Tempf1, Tempf1, Tempf1)
					
					Local ItemPlaced%[4], iX#, iZ#
					Local tYFloor% = Floor(tY / 3)
					Local it.Items = Null
					
					If (tY Mod 3) = 2 And (Not ItemPlaced[tYFloor])
						ItemPlaced[tYFloor] = True
						
						If Tile_Type = ROOM1 + 1
							iX = 0.4 : iZ = 0.0
						ElseIf Tile_Type = ROOM2C + 1
							iX = 1.7 : iZ = -1.0
						Else
							iX = 0.0 : iZ = 0.0
						EndIf
						it.Items = CreateItem("Log #" + Int(tYFloor + 1), it_paper, iX, 0.2, iZ)
						EntityParent(it\Collider, Tile_Entity)
					EndIf
					
					TurnEntity(Tile_Entity, 0.0, Angle, 0.0)
					PositionEntity(Tile_Entity, x + (tX * Tile_Size), y, z + (tY * Tile_Size), True)
					EntityType(Tile_Entity, HIT_MAP)
					EntityFX(Tile_Entity, 1)
					EntityParent(Tile_Entity, fr\Forest_Pivot)
					EntityPickMode(Tile_Entity, True)
					
					If it <> Null Then EntityParent(it\Collider, 0)
					
					fr\TileEntities[tX + (tY * ForestGridSize)] = Tile_Entity
					HideEntity(fr\TileEntities[tX + (tY * ForestGridSize)])
				EndIf
			EndIf
		Next
	Next
	; ~ Place the wall
	For i = 0 To 1
		tY = i * (ForestGridSize - 1)
		For tX = MinDoorPos To MaxDoorPos
			If fr\Grid[(tY * ForestGridSize) + tX] = 3
				fr\DetailEntities[i] = CopyEntity(fr\DetailMesh[3])
				ScaleEntity(fr\DetailEntities[i], RoomScale, RoomScale, RoomScale)
				
				fr\ForestDoors[i] = CreateDoor(Null, 0.0, 32.0 * RoomScale, 0.0, 180.0, False, WOODEN_DOOR, KEY_860, "", fr\DetailEntities[i])
				fr\ForestDoors[i]\Locked = 2
				
				EntityType(fr\DetailEntities[i], HIT_MAP)
				EntityPickMode(fr\DetailEntities[i], True)
				PositionEntity(fr\DetailEntities[i], x + (tX * Tile_Size), y, z + (tY * Tile_Size) + (Tile_Size / 2) - (Tile_Size * i), True)
				RotateEntity(fr\DetailEntities[i], 0.0, 180.0 * i, 0.0)
				EntityParent(fr\DetailEntities[i], fr\Forest_Pivot)
				Exit
			EndIf
		Next
	Next
	For i = ROOM1 To ROOM4
		DeleteSingleTextureEntryFromCache(hMap[i]) : hMap[i] = 0
	Next
	HideEntity(fr\Forest_Pivot)
	
	CatchErrors("Uncaught: PlaceForest(" + x + ", " + y + ", " + z + ")")
End Function

Function PlaceMapCreatorForest%(fr.Forest, x#, y#, z#, r.Rooms)
	CatchErrors("PlaceMapCreatorForest(" + x + ", " + y + ", " + z + ")")
	
	Local tX%, tY%
	Local Tile_Size# = 12.0
	Local Tile_Type%, Detail_Entity%
	Local Tile_Entity%
	Local Tempf1#, Tempf2#, Tempf3#, Tempf4#
	Local i%, Width%, lX%, lY%, d%
	
	DestroyForest(fr, False)
	
	fr\Forest_Pivot = CreatePivot()
	PositionEntity(fr\Forest_Pivot, x, y, z, True)
	
	; ~ Load assets
	Local hMap%[5], Mask%[5]
	Local GroundTexture% = LoadTexture_Strict("GFX\Map\Textures\forestfloor.png")
	Local PathTexture% = LoadTexture_Strict("GFX\Map\Textures\forestpath.png")
	
	hMap[ROOM1] = LoadTexture_Strict("GFX\Map\Forest\forest1h.png", 1 + 131072)
	Mask[ROOM1] = LoadTexture_Strict("GFX\Map\Forest\forest1h_mask.png", 1 + 2 + 131072)
	
	hMap[ROOM2] = LoadTexture_Strict("GFX\Map\Forest\forest2h.png", 1 + 131072)
	Mask[ROOM2] = LoadTexture_Strict("GFX\Map\Forest\forest2h_mask.png", 1 + 2 + 131072)
	
	hMap[ROOM2C] = LoadTexture_Strict("GFX\Map\Forest\forest2Ch.png", 1 + 131072)
	Mask[ROOM2C] = LoadTexture_Strict("GFX\Map\Forest\forest2Ch_mask.png", 1 + 2 + 131072)
	
	hMap[ROOM3] = LoadTexture_Strict("GFX\Map\Forest\forest3h.png", 1 + 131072)
	Mask[ROOM3] = LoadTexture_Strict("GFX\Map\Forest\forest3h_mask.png", 1 + 2 + 131072)
	
	hMap[ROOM4] = LoadTexture_Strict("GFX\Map\Forest\forest4h.png", 1 + 131072)
	Mask[ROOM4] = LoadTexture_Strict("GFX\Map\Forest\forest4h_mask.png", 1 + 2 + 131072)
	
	For i = ROOM1 To ROOM4
		fr\TileMesh[i] = LoadTerrain(hMap[i], 0.03, GroundTexture, PathTexture, Mask[i])
		HideEntity(fr\TileMesh[i])
		DeleteSingleTextureEntryFromCache(Mask[i]) : Mask[i] = 0
	Next
	DeleteSingleTextureEntryFromCache(GroundTexture) : GroundTexture = 0
	DeleteSingleTextureEntryFromCache(PathTexture) : PathTexture = 0
	
	; ~ Detail meshes
	fr\DetailMesh[0] = LoadMesh_Strict("GFX\Map\Props\tree1.b3d")
	fr\DetailMesh[1] = LoadMesh_Strict("GFX\Map\Props\rock.b3d")
	fr\DetailMesh[2] = LoadMesh_Strict("GFX\Map\Props\tree2.b3d")
	fr\DetailMesh[3] = LoadRMesh(RoomPartsPath + "cont2_860_1_wall.rmesh", Null)
	
	For i = 0 To 2
		CreateInstanceHider(fr\DetailMesh[i])
	Next
	HideEntity(fr\DetailMesh[3])
	
	Tempf3 = MeshWidth(fr\TileMesh[ROOM1])
	Tempf1 = Tile_Size / Tempf3
	
	For tX = 0 To ForestGridSize - 1
		For tY = 0 To ForestGridSize - 1
			Local Index% = (tY * ForestGridSize) + tX
			
			If fr\Grid[Index] > 0
				Tile_Type = 0
				
				Local Angle# = 0.0
				
				Tile_Type = Ceil(Float(fr\Grid[Index]) / 4.0)
				If Tile_Type = 6 Then Tile_Type = 2
				Angle = (fr\Grid[Index] Mod 4) * 90.0
				
				Tile_Entity = CopyInstanced(fr\TileMesh[Tile_Type - 1])
				
				If Tile_Type > 0
					; ~ Place trees and other details
					; ~ Only placed on spots where the value of the heightmap is above 100
					SetBuffer(TextureBuffer(hMap[Tile_Type - 1]))
					Width = TextureWidth(hMap[Tile_Type - 1])
					Tempf4 = (Tempf3 / Float(Width))
					For lX = 3 To Width - 2
						For lY = 3 To Width - 2
							GetColor(lX, Width - lY)
							
							Local ColorR% = ColorRed()
							Local DetailEntityPosX# = (lX * Tempf4) - (Tempf3 / 2.0)
							Local DetailEntityPosZ# = (lY * Tempf4) - (Tempf3 / 2.0)
							
							If ColorR > Rand(100, 255)
								Detail_Entity = 0
								Select Rand(0, 7)
									Case 0, 1, 2, 3, 4, 5, 6 ; ~ Create a tree
										;[Block]
										Detail_Entity = CopyInstanced(fr\DetailMesh[0])
										Tempf2 = Rnd(0.25, 0.4)
										For i = 0 To 3
											d = CopyInstanced(fr\DetailMesh[2])
											RotateEntity(d, 0.0, (90.0 * i) + Rnd(-20.0, 20.0), 0.0)
											EntityParent(d, Detail_Entity)
											EntityFX(d, 1)
										Next
										ScaleEntity(Detail_Entity, Tempf2 * 1.1, Tempf2, Tempf2 * 1.1, True)
										PositionEntity(Detail_Entity, DetailEntityPosX, ColorR * 0.03 - Rnd(3.0, 3.2), DetailEntityPosZ, True)
										RotateEntity(Detail_Entity, Rnd(-5.0, 5.0), Rnd(360.0), 0.0, True)
										;[End Block]
									Case 7 ; ~ Add a rock
										;[Block]
										Detail_Entity = CopyInstanced(fr\DetailMesh[1])
										ScaleEntity(Detail_Entity, 0.1, 0.1, 0.1, True)
										PositionEntity(Detail_Entity, DetailEntityPosX, ColorR * 0.03 - 1.5, DetailEntityPosZ, True)
										RotateEntity(Detail_Entity, 0.0, Rnd(360.0), 0.0, True)
										;[End Block]
								End Select
								If Detail_Entity <> 0
									EntityAutoFade(Detail_Entity, 7.5, 7.5)
									EntityFX(Detail_Entity, 1)
									EntityParent(Detail_Entity, Tile_Entity)
								EndIf
							EndIf
						Next
					Next
					SetBuffer(BackBuffer())
					
					ScaleEntity(Tile_Entity, Tempf1, Tempf1, Tempf1)
					
					Local ItemPlaced%[4], iX#, iZ#
					Local tYFloor% = Floor(tY / 3)
					Local it.Items = Null
					
					If (tY Mod 3) = 2 And (Not ItemPlaced[tYFloor])
						ItemPlaced[tYFloor] = True
						
						If Tile_Type = ROOM1 + 1
							iX = 0.4 : iZ = 0.0
						ElseIf Tile_Type = ROOM2C + 1
							iX = 1.7 : iZ = -1.0
						Else
							iX = 0.0 : iZ = 0.0
						EndIf
						it.Items = CreateItem("Log #" + Int(tYFloor + 1), it_paper, iX, 0.2, iZ)
						EntityParent(it\Collider, Tile_Entity)
					EndIf
					
					TurnEntity(Tile_Entity, 0.0, Angle, 0.0)
					PositionEntity(Tile_Entity, x + (tX * Tile_Size), y, z + (tY * Tile_Size), True)
					EntityType(Tile_Entity, HIT_MAP)
					EntityFX(Tile_Entity, 1)
					EntityParent(Tile_Entity, fr\Forest_Pivot)
					EntityPickMode(Tile_Entity, True)
					
					If it <> Null Then EntityParent(it\Collider, 0)
					
					fr\TileEntities[tX + (tY * ForestGridSize)] = Tile_Entity
					HideEntity(fr\TileEntities[tX + (tY * ForestGridSize)])
				EndIf
				
				If Ceil(Float(fr\Grid[Index]) / 4.0) = 6
					For i = 0 To 1
						If fr\ForestDoors[i] = Null
							fr\DetailEntities[i] = CopyEntity(fr\DetailMesh[3])
							ScaleEntity(fr\DetailEntities[i], RoomScale, RoomScale, RoomScale)
							
							fr\ForestDoors[i] = CreateDoor(Null, 0.0, 32.0 * RoomScale, 0.0, 180.0, False, WOODEN_DOOR, KEY_860, "", fr\DetailEntities[i])
							fr\ForestDoors[i]\Locked = 2
							
							EntityType(fr\DetailEntities[i], HIT_MAP)
							EntityPickMode(fr\DetailEntities[i], True)
							PositionEntity(fr\DetailEntities[i], x + (tX * Tile_Size), y, z + (tY * Tile_Size), True)
							RotateEntity(fr\DetailEntities[i], 0.0, Angle + 180.0, 0.0)
							MoveEntity(fr\DetailEntities[i], 0.0, 0.0, -6.0)
							EntityParent(fr\DetailEntities[i], fr\Forest_Pivot)
							Exit
						EndIf
					Next
				EndIf
			EndIf
		Next
	Next
	For i = ROOM1 To ROOM4
		DeleteSingleTextureEntryFromCache(hMap[i]) : hMap[i] = 0
	Next
	HideEntity(fr\Forest_Pivot)
	
	CatchErrors("Uncaught: PlaceMapCreatorForest(" + x + ", " + y + ", " + z + ")")
End Function

Function DestroyForest%(fr.Forest, RemoveGrid% = True)
	CatchErrors("DestroyForest(" + RemoveGrid + ")")
	
	Local tX%, tY%, i%
	
	For tX = 0 To ForestGridSize - 1
		For tY = 0 To ForestGridSize - 1
			Local Index% = tX + (tY * ForestGridSize)
			
			If fr\TileEntities[Index] <> 0
				FreeEntity(fr\TileEntities[Index]) : fr\TileEntities[Index] = 0
				If RemoveGrid Then fr\Grid[Index] = 0
			EndIf
		Next
	Next
	For i = 0 To 1
		If fr\ForestDoors[i] <> Null Then RemoveDoor(fr\ForestDoors[i])
		If fr\DetailEntities[i] <> 0 Then FreeEntity(fr\DetailEntities[i]) : fr\DetailEntities[i] = 0
	Next
	If fr\Forest_Pivot <> 0 Then FreeEntity(fr\Forest_Pivot) : fr\Forest_Pivot = 0
	For i = ROOM1 To ROOM4
		If fr\TileMesh[i] <> 0 Then FreeEntity(fr\TileMesh[i]) : fr\TileMesh[i] = 0
	Next
	For i = 0 To 3
		If fr\DetailMesh[i] <> 0 Then FreeEntity(fr\DetailMesh[i]) : fr\DetailMesh[i] = 0
	Next
	
	CatchErrors("Uncaught: DestroyForest(" + RemoveGrid + ")")
End Function

Global RoomTempID%

Type RoomTemplates
	Field OBJ%, ID%
	Field OBJPath$
	Field Zone%[5]
	Field Shape%, Name$, RoomID% ; ~ Name is for debugging
	Field Commonness%
	Field DisableDecals%
	Field SpecialClip%
	Field DisableOverlapCheck% = True
	Field MinX#, MinY#, MinZ#
	Field MidX#, MidY#, MidZ#
	Field MaxX#, MaxY#, MaxZ#
	Field BoundsMinX#, BoundsMinY#, BoundsMinZ#
	Field BoundsMaxX#, BoundsMaxY#, BoundsMaxZ#
	Field BoundsMidX#, BoundsMidY#, BoundsMidZ#
End Type

Type RoomVariants
	Field RoomTemplate.RoomTemplates
	Field Path$
	Field Ordinal%
	Field Used%
	Field ShuffleKey#
End Type

; ~ Room ID constants
;[Block]
; ~ LCZ
Const r_room1_storage% = 0
Const r_room1_lcz% = 1
Const r_cont1_005% = 2
Const r_cont1_173% = 3, r_cont1_173_intro% = 4, r_cont1_205% = 5, r_cont1_914% = 6
Const r_room2_lcz% = 7, r_room2_2_lcz% = 8, r_room2_3_lcz% = 9, r_room2_4_lcz% = 10, r_room2_5_lcz% = 11, r_room2_6_lcz% = 12, r_room2_7_lcz% = 13
Const r_room2_closets% = 14, r_room2_closets_2% = 15
Const r_room2_elevator% = 16
Const r_room2_gw% = 17, r_room2_gw_2% = 18
Const r_room2_js% = 19
Const r_room2_sl% = 20
Const r_room2_storage% = 21
Const r_room2_tesla_lcz% = 22
Const r_room2_test_lcz% = 23
Const r_cont2_012% = 24, r_cont2_427_714_860_1025% = 25, r_cont2_500_1499% = 26, r_cont2_1123% = 27
Const r_room2c_lcz% = 28, r_room2c_2_lcz% = 29, r_room2c_3_lcz% = 30
Const r_room2c_gw_lcz% = 31
Const r_cont2c_066_1162_arc% = 32
Const r_room3_storage% = 33
Const r_room3_lcz% = 34, r_room3_2_lcz% = 35, r_room3_3_lcz% = 36
Const r_cont3_372% = 37, r_cont3_513% = 38
Const r_room4_lcz% = 39, r_room4_2_lcz% = 40, r_room4_3_lcz% = 41
Const r_room4_ic% = 42
; ~ CHECKPOINT
Const r_room2_checkpoint_lcz_hcz% = 43
; ~ HCZ
Const r_room1_hcz% = 44
Const r_cont1_035% = 45, r_cont1_079% = 46, r_cont1_106% = 47, r_cont1_895% = 48
Const r_room2_hcz% = 49, r_room2_2_hcz% = 50, r_room2_3_hcz% = 51, r_room2_4_hcz% = 52, r_room2_5_hcz% = 53, r_room2_6_hcz% = 54, r_room2_7_hcz% = 55
Const r_room2_mt% = 56
Const r_room2_nuke% = 57
Const r_room2_servers_hcz% = 58
Const r_room2_shaft% = 59
Const r_room2_tesla_hcz% = 60, r_room2_tesla_2_hcz% = 61
Const r_room2_test_hcz% = 62
Const r_cont2_008% = 63, r_cont2_049% = 64, r_cont2_409% = 65
Const r_room2c_hcz% = 66, r_room2c_2_hcz% = 67, r_room2c_3_hcz% = 68
Const r_cont2c_096% = 69
Const r_room3_hcz% = 70, r_room3_2_hcz% = 71, r_room3_3_hcz% = 72
Const r_cont3_009% = 73, r_cont3_966% = 74
Const r_room4_hcz% = 75, r_room4_2_hcz% = 76, r_room4_3_hcz% = 77
Const r_room4_gw% = 78
; ~ CHECKPOINT
Const r_room2_checkpoint_hcz_ez% = 79
; ~ EZ
Const r_gate_a_entrance% = 80, r_gate_a% = 81, r_gate_b_entrance% = 82, r_gate_b% = 83
Const r_room1_cmr% = 84
Const r_room1_ez% = 85
Const r_room1_lifts% = 86
Const r_room1_scientists% = 87
Const r_room2_ez% = 88, r_room2_2_ez% = 89, r_room2_3_ez% = 90, r_room2_4_ez% = 91, r_room2_5_ez% = 92, r_room2_6_ez% = 93, r_room2_7_ez% = 94
Const r_room2_cafeteria% = 95
Const r_room2_ic% = 96
Const r_room2_medibay% = 97
Const r_room2_office% = 98, r_room2_office_2% = 99
Const r_room2_servers_ez% = 100
Const r_room2_scientists% = 101, r_room2_scientists_2% = 102, r_room2_scientists_3% = 103, r_room2_scientists_4% = 104
Const r_room2_tesla_ez% = 105
Const r_cont2_860_1% = 106
Const r_room2c_ez% = 107, r_room2c_2_ez% = 108
Const r_room2c_ec% = 109
Const r_room2c_research% = 110
Const r_room3_gw% = 111
Const r_room3_office% = 112
Const r_room3_ez% = 113, r_room3_2_ez% = 114, r_room3_3_ez% = 115, r_room3_4_ez% = 116
Const r_room4_ez% = 117, r_room4_2_ez% = 118, r_room4_3_ez% = 119
; ~ OTHERS
Const r_dimension_106% = 120, r_dimension_1499% = 121
;[End Block]

Function FindRoomID%(RoomName$)
	Select RoomName
		Case "room1_storage"
			;[Block]
			Return(r_room1_storage)
			;[End Block]
		Case "room1_lcz"
			;[Block]
			Return(r_room1_lcz)
			;[End Block]
		Case "cont1_005"
			;[Block]
			Return(r_cont1_005)
			;[End Block]
		Case "cont1_173"
			;[Block]
			Return(r_cont1_173)
			;[End Block]
		Case "cont1_173_intro"
			;[Block]
			Return(r_cont1_173_intro)
			;[End Block]
		Case "cont1_205"
			;[Block]
			Return(r_cont1_205)
			;[End Block]
		Case "cont1_914"
			;[Block]
			Return(r_cont1_914)
			;[End Block]
		Case "room2_lcz"
			;[Block]
			Return(r_room2_lcz)
			;[End Block]
		Case "room2_2_lcz"
			;[Block]
			Return(r_room2_2_lcz)
			;[End Block]
		Case "room2_3_lcz"
			;[Block]
			Return(r_room2_3_lcz)
			;[End Block]
		Case "room2_4_lcz"
			;[Block]
			Return(r_room2_4_lcz)
			;[End Block]
		Case "room2_5_lcz"
			;[Block]
			Return(r_room2_5_lcz)
			;[End Block]
		Case "room2_6_lcz"
			;[Block]
			Return(r_room2_6_lcz)
			;[End Block]
		Case "room2_7_lcz"
			;[Block]
			Return(r_room2_7_lcz)
			;[End Block]
		Case "room2_closets"
			;[Block]
			Return(r_room2_closets)
			;[End Block]
		Case "room2_closets_2"
			;[Block]
			Return(r_room2_closets_2)
			;[End Block]
		Case "room2_elevator"
			;[Block]
			Return(r_room2_elevator)
			;[End Block]
		Case "room2_gw"
			;[Block]
			Return(r_room2_gw)
			;[End Block]
		Case "room2_gw_2"
			;[Block]
			Return(r_room2_gw_2)
			;[End Block]
		Case "room2_js"
			;[Block]
			Return(r_room2_js)
			;[End Block]
		Case "room2_sl"
			;[Block]
			Return(r_room2_sl)
			;[End Block]
		Case "room2_storage"
			;[Block]
			Return(r_room2_storage)
			;[End Block]
		Case "room2_tesla_lcz"
			;[Block]
			Return(r_room2_tesla_lcz)
			;[End Block]
		Case "room2_test_lcz"
			;[Block]
			Return(r_room2_test_lcz)
			;[End Block]
		Case "cont2_012"
			;[Block]
			Return(r_cont2_012)
			;[End Block]
		Case "cont2_427_714_860_1025"
			;[Block]
			Return(r_cont2_427_714_860_1025)
			;[End Block]
		Case "cont2_500_1499"
			;[Block]
			Return(r_cont2_500_1499)
			;[End Block]
		Case "cont2_1123"
			;[Block]
			Return(r_cont2_1123)
			;[End Block]
		Case "room2c_lcz"
			;[Block]
			Return(r_room2c_lcz)
			;[End Block]
		Case "room2c_2_lcz"
			;[Block]
			Return(r_room2c_2_lcz)
			;[End Block]
		Case "room2c_3_lcz"
			;[Block]
			Return(r_room2c_3_lcz)
			;[End Block]
		Case "room2c_gw_lcz"
			;[Block]
			Return(r_room2c_gw_lcz)
			;[End Block]
		Case "cont2c_066_1162_arc"
			;[Block]
			Return(r_cont2c_066_1162_arc)
			;[End Block]
		Case "room3_storage"
			;[Block]
			Return(r_room3_storage)
			;[End Block]
		Case "room3_lcz"
			;[Block]
			Return(r_room3_lcz)
			;[End Block]
		Case "room3_2_lcz"
			;[Block]
			Return(r_room3_2_lcz)
			;[End Block]
		Case "room3_3_lcz"
			;[Block]
			Return(r_room3_3_lcz)
			;[End Block]
		Case "cont3_372"
			;[Block]
			Return(r_cont3_372)
			;[End Block]
		Case "cont3_513"
			;[Block]
			Return(r_cont3_513)
			;[End Block]
		Case "room4_lcz"
			;[Block]
			Return(r_room4_lcz)
			;[End Block]
		Case "room4_2_lcz"
			;[Block]
			Return(r_room4_2_lcz)
			;[End Block]
		Case "room4_3_lcz"
			;[Block]
			Return(r_room4_3_lcz)
			;[End Block]
		Case "room4_ic"
			;[Block]
			Return(r_room4_ic)
			;[End Block]
		Case "room2_checkpoint_lcz_hcz"
			;[Block]
			Return(r_room2_checkpoint_lcz_hcz)
			;[End Block]
		Case "room1_hcz"
			;[Block]
			Return(r_room1_hcz)
			;[End Block]
		Case "cont1_035"
			;[Block]
			Return(r_cont1_035)
			;[End Block]
		Case "cont1_079"
			;[Block]
			Return(r_cont1_079)
			;[End Block]
		Case "cont1_106"
			;[Block]
			Return(r_cont1_106)
			;[End Block]
		Case "cont1_895"
			;[Block]
			Return(r_cont1_895)
			;[End Block]
		Case "room2_hcz"
			;[Block]
			Return(r_room2_hcz)
			;[End Block]
		Case "room2_2_hcz"
			;[Block]
			Return(r_room2_2_hcz)
			;[End Block]
		Case "room2_3_hcz"
			;[Block]
			Return(r_room2_3_hcz)
			;[End Block]
		Case "room2_4_hcz"
			;[Block]
			Return(r_room2_4_hcz)
			;[End Block]
		Case "room2_5_hcz"
			;[Block]
			Return(r_room2_5_hcz)
			;[End Block]
		Case "room2_6_hcz"
			;[Block]
			Return(r_room2_6_hcz)
			;[End Block]
		Case "room2_7_hcz"
			;[Block]
			Return(r_room2_7_hcz)
			;[End Block]
		Case "room2_mt"
			;[Block]
			Return(r_room2_mt)
			;[End Block]
		Case "room2_nuke"
			;[Block]
			Return(r_room2_nuke)
			;[End Block]
		Case "room2_servers_hcz"
			;[Block]
			Return(r_room2_servers_hcz)
			;[End Block]
		Case "room2_shaft"
			;[Block]
			Return(r_room2_shaft)
			;[End Block]
		Case "room2_tesla_hcz"
			;[Block]
			Return(r_room2_tesla_hcz)
			;[End Block]
		Case "room2_tesla_2_hcz"
			;[Block]
			Return(r_room2_tesla_2_hcz)
			;[End Block]
		Case "room2_test_hcz"
			;[Block]
			Return(r_room2_test_hcz)
			;[End Block]
		Case "cont2_008"
			;[Block]
			Return(r_cont2_008)
			;[End Block]
		Case "cont2_049"
			;[Block]
			Return(r_cont2_049)
			;[End Block]
		Case "cont2_409"
			;[Block]
			Return(r_cont2_409)
			;[End Block]
		Case "room2c_hcz"
			;[Block]
			Return(r_room2c_hcz)
			;[End Block]
		Case "room2c_2_hcz"
			;[Block]
			Return(r_room2c_2_hcz)
			;[End Block]
		Case "room2c_3_hcz"
			;[Block]
			Return(r_room2c_3_hcz)
			;[End Block]
		Case "cont2c_096"
			;[Block]
			Return(r_cont2c_096)
			;[End Block]
		Case "room3_hcz"
			;[Block]
			Return(r_room3_hcz)
			;[End Block]
		Case "room3_2_hcz"
			;[Block]
			Return(r_room3_2_hcz)
			;[End Block]
		Case "room3_3_hcz"
			;[Block]
			Return(r_room3_3_hcz)
			;[End Block]
		Case "cont3_009"
			;[Block]
			Return(r_cont3_009)
			;[End Block]
		Case "cont3_966"
			;[Block]
			Return(r_cont3_966)
			;[End Block]
		Case "room4_hcz"
			;[Block]
			Return(r_room4_hcz)
			;[End Block]
		Case "room4_2_hcz"
			;[Block]
			Return(r_room4_2_hcz)
			;[End Block]
		Case "room4_3_hcz"
			;[Block]
			Return(r_room4_3_hcz)
			;[End Block]
		Case "room4_gw"
			;[Block]
			Return(r_room4_gw)
			;[End Block]
		Case "room2_checkpoint_hcz_ez"
			;[Block]
			Return(r_room2_checkpoint_hcz_ez)
			;[End Block]
		Case "gate_a_entrance"
			;[Block]
			Return(r_gate_a_entrance)
			;[End Block]
		Case "gate_a"
			;[Block]
			Return(r_gate_a)
			;[End Block]
		Case "gate_b_entrance"
			;[Block]
			Return(r_gate_b_entrance)
			;[End Block]
		Case "gate_b"
			;[Block]
			Return(r_gate_b)
			;[End Block]
		Case "room1_scientists"
			;[Block]
			Return(r_room1_scientists)
			;[End Block]
		Case "room1_cmr"
			;[Block]
			Return(r_room1_cmr)
			;[End Block]
		Case "room1_ez"
			;[Block]
			Return(r_room1_ez)
			;[End Block]
		Case "room1_lifts"
			;[Block]
			Return(r_room1_lifts)
			;[End Block]
		Case "room2_ez"
			;[Block]
			Return(r_room2_ez)
			;[End Block]
		Case "room2_2_ez"
			;[Block]
			Return(r_room2_2_ez)
			;[End Block]
		Case "room2_3_ez"
			;[Block]
			Return(r_room2_3_ez)
			;[End Block]
		Case "room2_4_ez"
			;[Block]
			Return(r_room2_4_ez)
			;[End Block]
		Case "room2_5_ez"
			;[Block]
			Return(r_room2_5_ez)
			;[End Block]
		Case "room2_6_ez"
			;[Block]
			Return(r_room2_6_ez)
			;[End Block]
		Case "room2_7_ez"
			;[Block]
			Return(r_room2_7_ez)
			;[End Block]
		Case "room2_cafeteria"
			;[Block]
			Return(r_room2_cafeteria)
			;[End Block]
		Case "room2_ic"
			;[Block]
			Return(r_room2_ic)
			;[End Block]
		Case "room2_medibay"
			;[Block]
			Return(r_room2_medibay)
			;[End Block]
		Case "room2_office"
			;[Block]
			Return(r_room2_office)
			;[End Block]
		Case "room2_office_2"
			;[Block]
			Return(r_room2_office_2)
			;[End Block]
		Case "room2_servers_ez"
			;[Block]
			Return(r_room2_servers_ez)
			;[End Block]
		Case "room2_scientists"
			;[Block]
			Return(r_room2_scientists)
			;[End Block]
		Case "room2_scientists_2"
			;[Block]
			Return(r_room2_scientists_2)
			;[End Block]
		Case "room2_scientists_3"
			;[Block]
			Return(r_room2_scientists_3)
			;[End Block]
		Case "room2_scientists_4"
			;[Block]
			Return(r_room2_scientists_4)
			;[End Block]
		Case "room2_tesla_ez"
			;[Block]
			Return(r_room2_tesla_ez)
			;[End Block]
		Case "cont2_860_1"
			;[Block]
			Return(r_cont2_860_1)
			;[End Block]
		Case "room2c_ez"
			;[Block]
			Return(r_room2c_ez)
			;[End Block]
		Case "room2c_2_ez"
			;[Block]
			Return(r_room2c_2_ez)
			;[End Block]
		Case "room2c_ec"
			;[Block]
			Return(r_room2c_ec)
			;[End Block]
		Case "room2c_research"
			;[Block]
			Return(r_room2c_research)
			;[End Block]
		Case "room3_gw"
			;[Block]
			Return(r_room3_gw)
			;[End Block]
		Case "room3_office"
			;[Block]
			Return(r_room3_office)
			;[End Block]
		Case "room3_ez"
			;[Block]
			Return(r_room3_ez)
			;[End Block]
		Case "room3_2_ez"
			;[Block]
			Return(r_room3_2_ez)
			;[End Block]
		Case "room3_3_ez"
			;[Block]
			Return(r_room3_3_ez)
			;[End Block]
		Case "room3_4_ez"
			;[Block]
			Return(r_room3_4_ez)
			;[End Block]
		Case "room4_ez"
			;[Block]
			Return(r_room4_ez)
			;[End Block]
		Case "room4_2_ez"
			;[Block]
			Return(r_room4_2_ez)
			;[End Block]
		Case "room4_3_ez"
			;[Block]
			Return(r_room4_3_ez)
			;[End Block]
		Case "dimension_106"
			;[Block]
			Return(r_dimension_106)
			;[End Block]
		Case "dimension_1499"
			;[Block]
			Return(r_dimension_1499)
			;[End Block]
		Default
			;[Block]
			Return(-1)
			;[End Block]
	End Select
End Function

Function CreateRoomTemplate.RoomTemplates(MeshPath$)
	Local rt.RoomTemplates
	
	rt.RoomTemplates = New RoomTemplates
	rt\OBJPath = "GFX\Map\" + MeshPath
	rt\ID = RoomTempID
	RoomTempID += 1
	
	Return(rt)
End Function

Function LoadRoomTemplates%(File$)
	CatchErrors("LoadRoomTemplates(" + File + ")")
	
	Local Loc$, i%
	Local rt.RoomTemplates = Null
	Local rv.RoomVariants, rv2.RoomVariants
	Local StrTemp$ = ""
	Local VariantCount%, DuplicateVariant%
	Local f% = OpenFile_Strict(File)
	
	While (Not Eof(f))
		Loc = Trim(ReadLine(f))
		If Left(Loc, 1) = "["
			Loc = Mid(Loc, 2, Len(Loc) - 2)
			
			StrTemp = IniGetString(File, Loc, "Mesh Path")
			
			rt.RoomTemplates = CreateRoomTemplate(StrTemp)
			rt\Name = Lower(Loc)
			rt\RoomID = FindRoomID(rt\Name)
			
			StrTemp = IniGetString(File, Loc, "Shape")
			
			Select StrTemp
				Case "1"
					;[Block]
					rt\Shape = ROOM1
					;[End Block]
				Case "2"
					;[Block]
					rt\Shape = ROOM2
					;[End Block]
				Case "2C"
					;[Block]
					rt\Shape = ROOM2C
					;[End Block]
				Case "3"
					;[Block]
					rt\Shape = ROOM3
					;[End Block]
				Case "4"
					;[Block]
					rt\Shape = ROOM4
					;[End Block]
			End Select
			
			For i = 0 To 4
				rt\Zone[i] = IniGetInt(File, Loc, "Zone" + (i + 1))
			Next
			
			rt\SpecialClip = IniGetInt(File, Loc, "SpecialClip")
			rt\Commonness = Clamp(IniGetInt(File, Loc, "Commonness"), 0, 100)
			rt\DisableDecals = IniGetInt(File, Loc, "DisableDecals")
			rt\DisableOverlapCheck = IniGetInt(File, Loc, "DisableOverlapCheck")
			
			VariantCount = Max(IniGetInt(File, Loc, "VariantCount"), 0)
			For i = 1 To VariantCount
				StrTemp = Replace(Trim(IniGetString(File, Loc, "Variant" + i)), "/", "\")
				If StrTemp = ""
					DebugLog("Room variant entry is empty: " + Loc + "/Variant" + i)
				Else
					DuplicateVariant = False
					For rv2.RoomVariants = Each RoomVariants
						If Lower(rv2\Path) = Lower(StrTemp)
							DuplicateVariant = True
							Exit
						EndIf
					Next
					If DuplicateVariant
						DebugLog("Duplicate room variant ignored: " + StrTemp)
					Else
						rv.RoomVariants = New RoomVariants
						rv\RoomTemplate = rt
						rv\Path = StrTemp
						rv\Ordinal = i
					EndIf
				EndIf
			Next
		EndIf
	Wend
	
	CloseFile(f)
	
	CatchErrors("Uncaught: LoadRoomTemplates(" + File + ")")
End Function

Function LoadRoomMesh%(rt.RoomTemplates)
	If FileExtension(rt\OBJPath) = "rmesh" ; ~ File is .rmesh
		rt\OBJ = LoadRMesh(rt\OBJPath, rt)
	ElseIf FileExtension(rt\OBJPath) = "b3d" ; ~ File is .b3d
		RuntimeErrorEx(Format(GetLocalString("runerr", "b3d"), rt\OBJPath))
	Else ; ~ File not found
		RuntimeErrorEx(Format(GetLocalString("runerr", "notfound"), rt\OBJPath))
	EndIf
	
	If rt\OBJ = 0 Then RuntimeErrorEx(Format(GetLocalString("runerr", "failedload"), rt\OBJPath))
	
	CalculateRoomTemplateExtents(rt)
	
	MaskRecursive(rt\OBJ, 256)
	HideEntity(rt\OBJ)
End Function

Function RemoveRoomTemplate%(rt.RoomTemplates)
	Local rv.RoomVariants
	
	For rv.RoomVariants = Each RoomVariants
		If rv\RoomTemplate = rt Then Delete(rv)
	Next
	
	FreeEntity(rt\OBJ) : rt\OBJ = 0
	Delete(rt)
End Function

; ~ Room Objects Constants
;[Block]
Const MaxRoomObjects% = 32
Const MaxRoomLevers% = 4
Const MaxRoomDoors% = 8
Const MaxRoomNPCs% = 16
Const MaxRoomSecurityCams% = 8
Const MaxRoomEmitters% = 8
Const MaxRoomLights% = 4
Const MaxRoomElevators% = 4
Const MaxRoomAdjacents% = 4
Const MaxRoomTextures% = 3
;[End Block]

Type Rooms
	Field Zone%
	Field Found%
	Field OBJ%
	Field x#, y#, z#
	Field Angle%
	Field RoomTemplate.RoomTemplates
	Field Dist#
	Field SoundCHN%
	Field fr.Forest
	Field Objects%[MaxRoomObjects], ScriptedObject%[MaxRoomObjects], PrevObjectAlpha#[MaxRoomObjects], PrevObjectAlphaActivated%[MaxRoomObjects]
	Field RoomLevers.Levers[MaxRoomLevers]
	Field RoomDoors.Doors[MaxRoomDoors]
	Field NPC.NPCs[MaxRoomNPCs]
	Field RoomSecurityCams.SecurityCams[MaxRoomSecurityCams]
	Field RoomEmitters.Emitter[MaxRoomEmitters]
	Field RoomLights.Lights[MaxRoomLights]
	Field RoomElevators.Elevators[MaxRoomElevators]
	Field Adjacent.Rooms[MaxRoomAdjacents]
	Field AdjDoor.Doors[MaxRoomAdjacents]
	Field VisibleFromPlayer%
	Field Textures%[MaxRoomTextures]
	Field MaxWayPointY#
	Field MinX#, MinY#, MinZ#
	Field MidX#, MidY#, MidZ#
	Field MaxX#, MaxY#, MaxZ#
	Field BoundingBox%, BoundingBoxFull%
	Field HiddenAlpha% = True
	Field RoomCenter%
	Field VariantOBJ%
	Field VariantPath$
	Field VariantAssigned%
End Type

Global ElectricalCenterExists%
Global CafeteriaRoom.Rooms

Global PlayerRoom.Rooms

Function CreateRoom.Rooms(Zone%, RoomShape%, x#, y#, z#, RoomID% = -1, Angle# = 0.0)
	CatchErrors("CreateRoom.Rooms(" + RoomShape + ", " + x + ", " + y + ", " + z + ", " + RoomID + ")")
	
	Local r.Rooms, rt.RoomTemplates
	Local i%, DebugBox% = 0
	
	r.Rooms = New Rooms
	r\Zone = Zone
	r\x = x : r\y = y : r\z = z
	
	If RoomID <> -1
		For rt.RoomTemplates = Each RoomTemplates
			If rt\RoomID = RoomID
				r\RoomTemplate = rt
				
				If rt\OBJ = 0 Then LoadRoomMesh(rt)
				
				r\OBJ = CopyEntity(rt\OBJ)
				
				r\BoundingBox = CreatePivot(r\OBJ)
				PositionEntity(r\BoundingBox, r\RoomTemplate\BoundsMidX, r\RoomTemplate\BoundsMidY, r\RoomTemplate\BoundsMidZ)
				ScaleEntity(r\BoundingBox, (r\RoomTemplate\BoundsMaxX - r\RoomTemplate\BoundsMinX), (r\RoomTemplate\BoundsMaxY - r\RoomTemplate\BoundsMinY), (r\RoomTemplate\BoundsMaxZ - r\RoomTemplate\BoundsMinZ))
				
				r\BoundingBoxFull = CreatePivot(r\OBJ)
				PositionEntity(r\BoundingBoxFull, r\RoomTemplate\MidX, r\RoomTemplate\MidY, r\RoomTemplate\MidZ)
				ScaleEntity(r\BoundingBoxFull, (r\RoomTemplate\MaxX - r\RoomTemplate\MinX), (r\RoomTemplate\MaxY - r\RoomTemplate\MinY), (r\RoomTemplate\MaxZ - r\RoomTemplate\MinZ))
				
				If opt\DebugMode
					DebugBox = CreateCube(r\BoundingBox)
					ScaleEntity(DebugBox, 0.5, 0.5, 0.5)
					EntityFX(DebugBox, 1)
					EntityAlpha(DebugBox, 0.5)
					EntityColor(DebugBox, Rnd(255.0), Rnd(255.0), Rnd(255.0))
				EndIf
				
				ScaleEntity(r\OBJ, RoomScale, RoomScale, RoomScale)
				EntityType(r\OBJ, HIT_MAP)
				EntityPickMode(r\OBJ, True)
				PositionEntity(r\OBJ, x, y, z)
				
				For i = 0 To MaxRoomObjects - 1
					r\ScriptedObject[i] = False
				Next
				FillRoom(r)
				
				r\Angle = Angle
				RotateEntity(r\OBJ, 0.0, Angle, 0.0)
				
				CalculateRoomExtents(r)
				
				Return(r)
			EndIf
		Next
	EndIf
	
	Local Temp% = 0
	
	For rt.RoomTemplates = Each RoomTemplates
		For i = 0 To 4
			If rt\Zone[i] = Zone
				If rt\Shape = RoomShape
					Temp += rt\Commonness
					Exit
				EndIf
			EndIf
		Next
	Next
	
	Local RandomRoom% = Rand(Temp)
	
	Temp = 0
	For rt.RoomTemplates = Each RoomTemplates
		For i = 0 To 4
			If rt\Zone[i] = Zone And rt\Shape = RoomShape
				Temp += rt\Commonness
				If RandomRoom > Temp - rt\Commonness And RandomRoom <= Temp
					r\RoomTemplate = rt
					
					If rt\OBJ = 0 Then LoadRoomMesh(rt)
					
					r\OBJ = CopyEntity(rt\OBJ)
					
					r\BoundingBox = CreatePivot(r\OBJ)
					PositionEntity(r\BoundingBox, r\RoomTemplate\BoundsMidX, r\RoomTemplate\BoundsMidY, r\RoomTemplate\BoundsMidZ)
					ScaleEntity(r\BoundingBox, (r\RoomTemplate\BoundsMaxX - r\RoomTemplate\BoundsMinX), (r\RoomTemplate\BoundsMaxY - r\RoomTemplate\BoundsMinY), (r\RoomTemplate\BoundsMaxZ - r\RoomTemplate\BoundsMinZ))
					
					r\BoundingBoxFull = CreatePivot(r\OBJ)
					PositionEntity(r\BoundingBoxFull, r\RoomTemplate\MidX, r\RoomTemplate\MidY, r\RoomTemplate\MidZ)
					ScaleEntity(r\BoundingBoxFull, (r\RoomTemplate\MaxX - r\RoomTemplate\MinX), (r\RoomTemplate\MaxY - r\RoomTemplate\MinY), (r\RoomTemplate\MaxZ - r\RoomTemplate\MinZ))
					
					If opt\DebugMode
						DebugBox = CreateCube(r\BoundingBox)
						ScaleEntity(DebugBox, 0.5, 0.5, 0.5)
						EntityFX(DebugBox, 1)
						EntityAlpha(DebugBox, 0.5)
						EntityColor(DebugBox, Rnd(255.0), Rnd(255.0), Rnd(255.0))
					EndIf
					
					ScaleEntity(r\OBJ, RoomScale, RoomScale, RoomScale)
					EntityType(r\OBJ, HIT_MAP)
					EntityPickMode(r\OBJ, True)
					PositionEntity(r\OBJ, x, y, z)
					
					For i = 0 To MaxRoomObjects - 1
						r\ScriptedObject[i] = False
					Next
					FillRoom(r)
					
					r\Angle = Angle
					RotateEntity(r\OBJ, 0.0, Angle, 0.0)
					
					CalculateRoomExtents(r)
					
					Return(r)
				EndIf
			EndIf
		Next
	Next
	
	CatchErrors("Uncaught: CreateRoom.Rooms(" + RoomShape + ", " + x + ", " + y + ", " + z + ", " + RoomID + "))")
End Function

Function RemoveRoom%(r.Rooms)
	Local i%
	
	StopChannel(r\SoundCHN) : r\SoundCHN = 0
	For i = 0 To MaxRoomTextures - 1
		If r\Textures[i] <> 0 Then DeleteSingleTextureEntryFromCache(r\Textures[i]) : r\Textures[i] = 0
	Next
	For i = 0 To MaxRoomObjects - 1
		If r\Objects[i] <> 0 Then EntityParent(r\Objects[i], 0)
	Next
	For i = 0 To MaxRoomObjects - 1
		If r\Objects[i] <> 0 Then FreeEntity(r\Objects[i]) : r\Objects[i] = 0
	Next
	ClearRoomVariant(r)
	
	If r\RoomCenter <> 0 Then FreeEntity(r\RoomCenter) : r\RoomCenter = 0
	FreeEntity(r\OBJ) : r\OBJ = 0
	Delete(r)
End Function

Function IsRoomVariantFileValid%(Path$)
	If FileType(Path) <> 1
		DebugLog("Room variant file not found: " + Path)
		Return(False)
	EndIf
	
	Local f% = ReadFile(Path)
	
	If f = 0
		DebugLog("Room variant file could not be opened: " + Path)
		Return(False)
	EndIf
	
	Local Header$ = ReadString(f)
	
	CloseFile(f)
	
	If Header <> "RoomMesh" And Header <> "RoomMesh2" And Header <> "RoomMesh2.1"
		DebugLog("Room variant has an invalid RMesh header: " + Path)
		Return(False)
	EndIf
	Return(True)
End Function

Function ClearRoomVariant%(r.Rooms)
	Local p.Props
	
	For p.Props = Each Props
		If p\room = r And p\IsRoomVariant Then RemoveProp(p)
	Next
	
	If r\VariantOBJ <> 0
		EntityParent(r\VariantOBJ, 0)
		FreeEntity(r\VariantOBJ) : r\VariantOBJ = 0
	EndIf
	r\VariantPath = ""
End Function

Function LoadRoomVariant%(r.Rooms, Path$)
	ClearRoomVariant(r)
	
	If Path = "" Then Return(True)
	
	If (Not IsRoomVariantFileValid(Path)) Then Return(False)
	
	r\VariantOBJ = LoadRMesh(Path, Null, True, r)
	If r\VariantOBJ = 0
		DebugLog("Room variant failed to load: " + Path)
		Return(False)
	EndIf
	
	EntityParent(r\VariantOBJ, r\OBJ)
	PositionEntity(r\VariantOBJ, 0.0, 0.0, 0.0)
	RotateEntity(r\VariantOBJ, 0.0, 0.0, 0.0)
	ScaleEntity(r\VariantOBJ, 1.0, 1.0, 1.0)
	EntityType(r\VariantOBJ, HIT_MAP)
	EntityPickMode(r\VariantOBJ, True)
	r\VariantPath = Path
	Return(True)
End Function

Function FindNextVariantRoom.Rooms(rt.RoomTemplates)
	Local r.Rooms, Result.Rooms = Null
	
	For r.Rooms = Each Rooms
		If r\RoomTemplate = rt And (Not r\VariantAssigned)
			If Result = Null
				Result = r
			ElseIf r\x < Result\x Lor (r\x = Result\x And r\z < Result\z) Lor (r\x = Result\x And r\z = Result\z And r\y < Result\y)
				Result = r
			EndIf
		EndIf
	Next
	Return(Result)
End Function

Function FindNextRoomVariant.RoomVariants(rt.RoomTemplates)
	Local rv.RoomVariants, Result.RoomVariants = Null
	
	For rv.RoomVariants = Each RoomVariants
		If rv\RoomTemplate = rt And (Not rv\Used)
			If Result = Null
				Result = rv
			ElseIf rv\ShuffleKey < Result\ShuffleKey Lor (rv\ShuffleKey = Result\ShuffleKey And rv\Ordinal < Result\Ordinal)
				Result = rv
			EndIf
		EndIf
	Next
	Return(Result)
End Function

Function AssignRoomVariants%()
	Local rt.RoomTemplates, rv.RoomVariants, r.Rooms
	Local HasVariants%, Seed%
	
	For r.Rooms = Each Rooms
		r\VariantAssigned = False
	Next
	
	For rt.RoomTemplates = Each RoomTemplates
		HasVariants = False
		For rv.RoomVariants = Each RoomVariants
			If rv\RoomTemplate = rt
				rv\Used = False
				Seed = GenerateSeedNumber(RandomSeed + "|" + rt\Name + "|" + Lower(rv\Path))
				rv\ShuffleKey = GetSeedValue(0.0, 1000000.0, Seed)
				If IsRoomVariantFileValid(rv\Path)
					HasVariants = True
				Else
					rv\Used = True
				EndIf
			EndIf
		Next
		
		If HasVariants
			Repeat
				r.Rooms = FindNextVariantRoom(rt)
				
				If r = Null Then Exit
				
				r\VariantAssigned = True
				
				rv.RoomVariants = FindNextRoomVariant(rt)
				If rv <> Null
					rv\Used = True
					If LoadRoomVariant(r, rv\Path) Then DebugLog("Room variant assigned: " + rt\Name + " at " + r\x + ", " + r\y + ", " + r\z + " -> " + rv\Path)
				EndIf
			Forever
		EndIf
	Next
End Function

Type TempWayPoints
	Field x#, y#, z#
	Field RoomTemplate.RoomTemplates
End Type

Const MaxConnectedWaypoints% = 4

Type WayPoints
	Field OBJ%
	Field door.Doors
	Field room.Rooms
	Field State%
	Field connected.WayPoints[MaxConnectedWaypoints]
	Field Dist#[5]
	Field Fcost#, Gcost#, Hcost#
	Field parent.WayPoints
End Type

Function CreateWaypoint.WayPoints(door.Doors, room.Rooms, x#, y#, z#)
	Local w.WayPoints
	
	w.WayPoints = New WayPoints
	w\OBJ = CreatePivot()
	PositionEntity(w\OBJ, x, y, z)
	If room <> Null Then EntityParent(w\OBJ, room\OBJ)
	
	w\room = room
	w\door = door
	
	Return(w)
End Function

Function RemoveWaypoint%(w.WayPoints)
	FreeEntity(w\OBJ) : w\OBJ = 0
	Delete(w)
End Function

; ~ Button ID Constants
;[Block]
Const BUTTON_DEFAULT% = 0
Const BUTTON_KEYCARD% = 1
Const BUTTON_KEYPAD% = 2
Const BUTTON_SCANNER% = 3
Const BUTTON_ELEVATOR% = 4
;[End Block]

Function CreateButton%(ButtonID% = BUTTON_DEFAULT, x#, y#, z#, Pitch# = 0.0, Yaw# = 0.0, Roll# = 0.0, Parent% = 0, Locked% = False, Instanced% = True)
	Local OBJ% = 0
	
	If Instanced
		OBJ = CopyInstanced(d_I\ButtonModelID[ButtonID])
	Else
		OBJ = CopyEntity(d_I\ButtonModelID[ButtonID])
		ShowInstanceTree(OBJ) ; ~ The template tree is hidden, a placed copy must be visible
	EndIf
	ScaleEntity(OBJ, 0.03, 0.03, 0.03)
	PositionEntity(OBJ, x, y, z)
	RotateEntity(OBJ, Pitch, Yaw, Roll)
	EntityPickMode(OBJ, True)
	If Locked
		EntityTexture(OBJ, d_I\ButtonTextureID[BUTTON_RED_TEXTURE])
		EntityInstance(OBJ, GetChild(d_I\ButtonGroup[ButtonID], BUTTON_RED_TEXTURE + 1))
	Else
		EntityTexture(OBJ, d_I\ButtonTextureID[BUTTON_GREEN_TEXTURE])
		EntityInstance(OBJ, GetChild(d_I\ButtonGroup[ButtonID], BUTTON_GREEN_TEXTURE + 1))
	EndIf
	If Parent <> 0 Then EntityParent(OBJ, Parent)
	
	If (Not Instanced)
		UpdateEntityMaterial(OBJ)
		EntityInstance(OBJ, 0)
	EndIf
	
	Return(OBJ)
End Function

Function UpdateButton%(OBJ%)
	If EntityDistanceSquared(me\Collider, OBJ) < 0.64
		Local Pvt% = GetDummyPivot(EntityX(Camera), EntityY(Camera), EntityZ(Camera))
		
		PointEntity(Pvt, OBJ)
		If EntityPick(Pvt, 0.8) = OBJ
			d_I\ClosestButton = OBJ
			Return(True)
		EndIf
	EndIf
	Return(False)
End Function

Type Doors
	Field OBJ%, OBJ2%, FrameOBJ%, Buttons%[2], ButtonsGroup%[2], Group%[3]
	Field Locked%, LockedUpdated%, Open%, Angle%, OpenState#, FastOpen%
	Field DoorType%, Dist#, Nearby%
	Field Cont2_049JokeDoor%, Cont2_049JokePlayed%
	Field Cont2_049JokeTimer#
	Field Timer%, TimerState#
	Field KeyCard%
	Field room.Rooms
	Field DisableWaypoint%
	Field SoundCHN%, SoundCHN2%
	Field Code%
	Field AutoClose%
	Field LinkedDoor.Doors
	Field IsElevatorDoor% = False
	Field MTFClose% = True
	Field ElevatorPanel%[2]
	Field PlayCautionSFX%
	Field IsAffected% = False
	Field IsBreak% = False
	Field BreakDirection#
	Field DoorColl%
	Field HasOneSide% = False
	Field ButtonTextureID%, ButtonDirection%
	Field AnimateDoor%, AnimateButton%
	Field EndingTrigger% = False
End Type

; ~ Door ID Constants
;[Block]
Const DEFAULT_DOOR% = 0
Const ELEVATOR_DOOR% = 1
Const HEAVY_DOOR% = 2
Const BIG_DOOR% = 3
Const OFFICE_DOOR% = 4
Const WOODEN_DOOR% = 5
Const FENCE_DOOR% = 6
Const ONE_SIDED_DOOR% = 7
Const SCP_914_DOOR% = 8
;[End Block]

; ~ Doors Dimensions Constants
;[Block]
Const DEFAULT_DOOR_WIDTH# = 203.0 * RoomScale / 11.0814 ; ~ MeshWidth(d_I\DoorModelID[DEFAULT_DOOR])
Const DEFAULT_DOOR_HEIGHT# = 313.0 * RoomScale / 24.2875 ; ~ MeshHeight(d_I\DoorModelID[DEFAULT_DOOR])
Const DEFAULT_DOOR_DEPTH# = 15.0 * RoomScale / 1.05759 ; ~ MeshDepth(d_I\DoorModelID[DEFAULT_DOOR])

Const ONE_SIDED_DOOR_WIDTH# = 203.0 * RoomScale / 12.8785 ; ~ MeshWidth(d_I\DoorModelID[ONE_SIDED_DOOR])
Const ONE_SIDED_DOOR_HEIGHT# = 313.0 * RoomScale / 24.3672 ; ~ MeshHeight(d_I\DoorModelID[ONE_SIDED_DOOR])
Const ONE_SIDED_DOOR_DEPTH# = 15.0 * RoomScale / 1.05749 ; ~ MeshDepth(d_I\DoorModelID[ONE_SIDED_DOOR])
;[End Block]

Function CreateDoor.Doors(room.Rooms, x#, y#, z#, Angle#, Open% = False, DoorType% = DEFAULT_DOOR, Keycard% = KEY_MISC, Code% = 0, CustomParent% = 0)
	Local d.Doors
	Local Parent%, i%
	Local FrameScaleX#, FrameScaleY#, FrameScaleZ#
	Local DoorScaleX#, DoorScaleY#, DoorScaleZ#
	Local FrameModelID%, DoorModelID_1%, DoorModelID_2%, ButtonID%
	
	If room <> Null
		Parent = room\OBJ
	Else
		Parent = CustomParent
	EndIf
	
	d.Doors = New Doors
	
	; ~ (Keycard > 0) - KEY CARD
	; ~ (Keycard = 0) - DEFAULT
	; ~ (Keycard > -4 And Keycard < 0) - HAND
	; ~ (Keycard <= -4) - KEY
	
	d\KeyCard = Keycard 
	
	d\Code = Code
	
	d\Angle = Angle
	d\Open = Open
	
	; ~ Set "d\Locked = 1" for elevator doors to fix buttons color. Anyway the door will be unlocked by "UpdateElevators" function. -- Jabka
	d\DoorType = DoorType
	
	d\MTFClose = True
	
	d\room = room
	
	Local Scale#
	
	Select DoorType
		Case DEFAULT_DOOR
			;[Block]
			DoorModelID_1 = DOOR_DEFAULT_MODEL
			DoorModelID_2 = DoorModelID_1
			DoorScaleX = DEFAULT_DOOR_WIDTH : DoorScaleY = DEFAULT_DOOR_HEIGHT : DoorScaleZ = DEFAULT_DOOR_DEPTH
			
			FrameModelID = DOOR_DEFAULT_FRAME_MODEL
			FrameScaleX = RoomScale : FrameScaleY = RoomScale : FrameScaleZ = RoomScale
			;[End Block]
		Case ONE_SIDED_DOOR, SCP_914_DOOR
			;[Block]
			DoorModelID_1 = DOOR_ONE_SIDED_MODEL
			DoorModelID_2 = DoorModelID_1
			DoorScaleX = ONE_SIDED_DOOR_WIDTH : DoorScaleY = ONE_SIDED_DOOR_HEIGHT : DoorScaleZ = ONE_SIDED_DOOR_DEPTH
			
			FrameModelID = DOOR_DEFAULT_FRAME_MODEL
			FrameScaleX = RoomScale : FrameScaleY = RoomScale : FrameScaleZ = RoomScale
			;[End Block]
		Case ELEVATOR_DOOR
			;[Block]
			DoorModelID_1 = DOOR_ELEVATOR_MODEL
			DoorModelID_2 = DoorModelID_1
			DoorScaleX = RoomScale : DoorScaleY = RoomScale : DoorScaleZ = RoomScale
			
			FrameModelID = DOOR_DEFAULT_FRAME_MODEL
			FrameScaleX = RoomScale : FrameScaleY = RoomScale : FrameScaleZ = RoomScale
			
			d\Locked = 1
			;[End Block]
		Case HEAVY_DOOR
			;[Block]
			DoorModelID_1 = DOOR_HEAVY_MODEL_1
			DoorModelID_2 = DOOR_HEAVY_MODEL_2
			DoorScaleX = RoomScale : DoorScaleY = RoomScale : DoorScaleZ = RoomScale
			
			FrameModelID = DOOR_DEFAULT_FRAME_MODEL
			FrameScaleX = RoomScale : FrameScaleY = RoomScale : FrameScaleZ = RoomScale
			;[End Block]
		Case BIG_DOOR
			;[Block]
			DoorModelID_1 = DOOR_BIG_MODEL_1
			DoorModelID_2 = DOOR_BIG_MODEL_2
			Scale = 55.0 * RoomScale
			DoorScaleX = Scale : DoorScaleY = Scale : DoorScaleZ = Scale
			
			FrameModelID = DOOR_BIG_FRAME_MODEL
			FrameScaleX = Scale : FrameScaleY = Scale : FrameScaleZ = Scale
			;[End Block]
		Case OFFICE_DOOR
			;[Block]
			DoorModelID_1 = DOOR_OFFICE_MODEL
			DoorScaleX = RoomScale : DoorScaleY = RoomScale : DoorScaleZ = RoomScale
			
			FrameModelID = DOOR_OFFICE_FRAME_MODEL
			FrameScaleX = RoomScale : FrameScaleY = RoomScale : FrameScaleZ = RoomScale
			;[End Block]
		Case WOODEN_DOOR
			;[Block]
			DoorModelID_1 = DOOR_WOODEN_MODEL
			DoorScaleX = 46.0 * RoomScale : DoorScaleY = 44.0 * RoomScale : DoorScaleZ = 46.0 * RoomScale
			
			FrameModelID = DOOR_WOODEN_FRAME_MODEL
			FrameScaleX = 45.0 * RoomScale : FrameScaleY = 44.0 * RoomScale : FrameScaleZ = 80.0 * RoomScale
			;[End Block]
		Case FENCE_DOOR
			;[Block]
			DoorModelID_1 = DOOR_FENCE_MODEL
			Scale = 100.0 * RoomScale
			DoorScaleX = Scale : DoorScaleY = Scale : DoorScaleZ = Scale
			;[End Block]
	End Select
	
	For i = 0 To 2
		d\Group[i] = -1
	Next
	
	Local Temp% = (DoorType = BIG_DOOR)
	
	If DoorType <> FENCE_DOOR
		d\FrameOBJ = CopyInstanced(d_I\DoorFrameModelID[FrameModelID])
		ScaleEntity(d\FrameOBJ, FrameScaleX, FrameScaleY, FrameScaleZ)
		If Temp Then EntityType(d\FrameOBJ, HIT_MAP)
		EntityPickMode(d\FrameOBJ, True)
		d\Group[2] = FrameModelID
	Else
		d\FrameOBJ = CreatePivot()
	EndIf
	PositionEntity(d\FrameOBJ, x, y, z)
	MaskRecursive(d\FrameOBJ, 256)
	
	d\OBJ = CopyInstanced(d_I\DoorModelID[DoorModelID_1])
	ScaleEntity(d\OBJ, DoorScaleX, DoorScaleY, DoorScaleZ)
	PositionEntity(d\OBJ, x, y, z)
	RotateEntity(d\OBJ, 0.0, Angle, 0.0)
	EntityType(d\OBJ, HIT_DOOR)
	EntityPickMode(d\OBJ, True)
	MaskRecursive(d\OBJ, 256)
	EntityParent(d\OBJ, Parent)
	d\Group[0] = DoorModelID_1
	
	d\HasOneSide = (DoorType = OFFICE_DOOR Lor DoorType = WOODEN_DOOR Lor DoorType = FENCE_DOOR)
	
	If (Not d\HasOneSide)
		d\OBJ2 = CopyInstanced(d_I\DoorModelID[DoorModelID_2])
		ScaleEntity(d\OBJ2, DoorScaleX, DoorScaleY, DoorScaleZ)
		PositionEntity(d\OBJ2, x, y, z)
		RotateEntity(d\OBJ2, 0.0, Angle + ((Not Temp) * 180.0), 0.0)
		EntityType(d\OBJ2, HIT_DOOR)
		EntityPickMode(d\OBJ2, True)
		MaskRecursive(d\OBJ2, 256)
		EntityParent(d\OBJ2, Parent)
		d\Group[1] = DoorModelID_2
	EndIf
	
	For i = 0 To 1
		If d\HasOneSide
			d\Buttons[i] = CreatePivot()
			PositionEntity(d\Buttons[i], x - (0.22 + 0.12 * (DoorType = FENCE_DOOR)), y + (0.6 + 0.1 * (DoorType = FENCE_DOOR)), z + 0.1 + (i * (-0.2)))
			EntityRadius(d\Buttons[i], 0.1)
			EntityPickMode(d\Buttons[i], True, False)
			EntityParent(d\Buttons[i], d\FrameOBJ)
		Else
			If Code <> 0
				ButtonID = BUTTON_KEYPAD
			ElseIf Keycard > KEY_MISC
				ButtonID = BUTTON_KEYCARD
			ElseIf Keycard > KEY_860 And Keycard < KEY_MISC
				ButtonID = BUTTON_SCANNER
			Else
				ButtonID = BUTTON_DEFAULT
				If DoorType = ELEVATOR_DOOR
					If i = 1 Then ButtonID = BUTTON_ELEVATOR
					
					d\ElevatorPanel[i] = CopyEntity(d_I\ElevatorPanelModel)
					ScaleEntity(d\ElevatorPanel[i], RoomScale, RoomScale, RoomScale)
					RotateEntity(d\ElevatorPanel[i], 0.0, i * 180.0, 0.0)
					PositionEntity(d\ElevatorPanel[i], x, y + 1.27, z + 0.13 + (i * (-0.26)))
					EntityParent(d\ElevatorPanel[i], d\FrameOBJ)
				EndIf
			EndIf
			d\Buttons[i] = CreateButton(ButtonID, x + ((Not Temp) * (0.6 + (i * (-1.2)))) + (Temp * ((-432.0 + (i * 864.0)) * RoomScale)), y + 0.7, z + ((Not Temp) * ((-0.1) + (i * 0.2))) + (Temp * ((192.0 + (i * (-384.0)))) * RoomScale), 0.0, ((Not Temp) * (i * 180.0)) + (Temp * (90.0 + (i * 180.0))), 0.0, d\FrameOBJ, d\Locked)
			d\ButtonsGroup[i] = ButtonID
			NameEntity(d\Buttons[i], "B:" + Handle(d))
		EndIf
	Next
	RotateEntity(d\FrameOBJ, 0.0, Angle, 0.0)
	EntityParent(d\FrameOBJ, Parent)
	UpdateDoorInstances(d)
	
	Return(d)
End Function

Function UpdateDoorInstances%(d.Doors, Custom% = -1)
	If d\HasOneSide Then Return
	
	Local TextureID%, i%, j%, ButtonChild%, Child%
	
	If Custom <> -1
		TextureID = Custom
	Else	
		If d\KeyCard = KEY_005
			TextureID = BUTTON_106_TEXTURE
		ElseIf d\OpenState > 0.0 And d\OpenState < 180.0
			TextureID = BUTTON_YELLOW_TEXTURE
		ElseIf (d\Locked = 1 And d\IsElevatorDoor <> 1) Lor d\IsBreak
			TextureID = BUTTON_RED_TEXTURE
		Else
			TextureID = BUTTON_GREEN_TEXTURE
		EndIf
	EndIf
	
	For i = 0 To 1
		If d\Buttons[i] <> 0
			If CountChildren(d_I\ButtonGroup[d\ButtonsGroup[i]]) = 0
				EntityTexture(d\Buttons[i], d_I\ButtonTextureID[TextureID])
				UpdateEntityMaterial(d\Buttons[i])
			Else
				Child = GetChild(d_I\ButtonGroup[d\ButtonsGroup[i]], TextureID + 1)
				EntityInstance(d\Buttons[i], Child)
				
				For j = 0 To 4
					ButtonChild = FindChild(d\Buttons[i], "Button" + j)
					If ButtonChild <> 0 Then EntityInstance(ButtonChild, FindChild(Child, "Button" + j))
				Next
			EndIf
		EndIf
	Next
	d\ButtonTextureID = TextureID
End Function

Function BreakDoor%(d.Doors, x#, y#, z#)
	Local emit.Emitter
	Local NotOneSide% = (Not d\HasOneSide)
	Local i%
	
	If NotOneSide
		Local DoorX# = EntityX(d\OBJ, True)
		Local DoorY# = EntityY(d\OBJ, True)
		Local DoorZ# = EntityZ(d\OBJ, True)
		
		emit.Emitter = SetEmitter(Null, DoorX, DoorY, DoorZ, 16)
		EntityParent(emit\Owner, d\OBJ)
		
		PlaySoundEx(snd_I\OpenDoorFastSFX, Camera, d\FrameOBJ, 10.0, 1.0)
		
		For i = 0 To 1
			If d\Buttons[i] <> 0
				PlaySoundEx(snd_I\SparkShortSFX, Camera, d\Buttons[i], 10.0, 1)
				Exit
			EndIf
		Next
	EndIf
	d\BreakDirection = 66
	If d\IsBreak Lor d\DoorType = ELEVATOR_DOOR Then Return
	
	Local Dist# = EntityDistanceSquared(d\FrameOBJ, Camera)
	
	If Dist < 64.0 Then me\BigCameraShake = Max(me\BigCameraShake, 8.0 - Sqr(Dist))
	
	TFormPoint(x, y, z, 0, d\FrameOBJ)
	
	d\OpenState = 180.0
	d\Open = True
	d\BreakDirection = (TFormedZ() <= 0.0)
	d\IsBreak = True
	EntityFX(d\OBJ, 16)
	If d\OBJ2 <> 0 Then EntityFX(d\OBJ2, 16)
	
	If NotOneSide
		emit.Emitter = SetEmitter(Null, DoorX, DoorY, DoorZ, 16)
		EntityParent(emit\Owner, d\OBJ)
		
		PlaySoundEx(snd_I\OpenDoorFastSFX, Camera, d\FrameOBJ, 10.0, 1.0)
	EndIf
	PlaySoundEx(LoadTempSound("SFX\Door\DoorBang.ogg"), Camera, d\OBJ)
End Function

Function AffectDecayDoor%(d.Doors)
	If d\IsAffected Lor CountChildren(d_I\DoorGroup[d\Group[0]]) < 2 Then Return
	
	d\IsAffected = True
	
	Local Child% = 0
	
	Select d\DoorType
		Case DEFAULT_DOOR, ONE_SIDED_DOOR, ELEVATOR_DOOR
			;[Block]
			Child = 1
			;[End Block]
		Case BIG_DOOR, HEAVY_DOOR
			;[Block]
			Child = 2
			;[End Block]
	End Select
	
	If Child = 0 Then Return
	
	If d\Group[0] <> -1 Then EntityInstance(d\OBJ, GetChild(d_I\DoorGroup[d\Group[0]], Child))
	If d\Group[1] <> -1 And d\OBJ2 <> 0 Then EntityInstance(d\OBJ2, GetChild(d_I\DoorGroup[d\Group[1]], Child))
	If d\Group[2] <> -1 Then EntityInstance(d\FrameOBJ, GetChild(d_I\FrameGroup[d\Group[2]], Child))
End Function

; ~ This function is written for SCP-1123's event
Function ChangeDoorYPositon%(d.Doors, y#)
	Local i%
	
	PositionEntity(d\FrameOBJ, EntityX(d\FrameOBJ, True), y, EntityZ(d\FrameOBJ, True), True)
	PositionEntity(d\OBJ, EntityX(d\OBJ, True), y, EntityZ(d\OBJ, True), True)
	ResetEntity(d\OBJ)
	If d\OBJ2 <> 0
		PositionEntity(d\OBJ2, EntityX(d\OBJ2, True), y, EntityZ(d\OBJ2, True), True)
		ResetEntity(d\OBJ2)
	EndIf
	For i = 0 To 1
		If d\Buttons[i] <> 0 Then PositionEntity(d\Buttons[i], EntityX(d\Buttons[i], True), y + 0.7, EntityZ(d\Buttons[i], True), True)
	Next
End Function

Function UpdateDoors%()
	Local d.Doors
	Local i%
	Local SinValue#
	Local FPSFactorEx#
	Local HideDist# = 900.0
	Local FPSFactorDoubled# = fps\Factor[0] * 2.0
	
	d_I\ClosestButton = 0
	d_I\ClosestButtonIndex = 0
	d_I\ClosestDoor = Null
	
	opttimer\DoorsTimer = opttimer\DoorsTimer - fps\Factor[0]
	If opttimer\DoorsTimer <= 0.0
		For d.Doors = Each Doors
			d\Nearby = (EntityDistanceSquared(d\FrameOBJ, me\Collider) <= HideDist)
		Next
		opttimer\DoorsTimer = 50.0
	EndIf
	
	Local PlayerPosX# = EntityX(me\Collider)
	Local PlayerPosZ# = EntityZ(me\Collider)
	
	For d.Doors = Each Doors
		If d\Nearby Lor (d\IsElevatorDoor > 0) ; ~ Make elevator doors update everytime because if not, this can cause a bug where the elevators suddenly won't work -- ENDSHN
			Local PrevOpenState# = d\OpenState
			
			If (Not d\IsBreak)
				Local OpenFactor# = (d\FastOpen + 1 - (d\IsAffected * 0.375))
				
				If d\Open
					d\LockedUpdated = False
					If d\OpenState < 180.0
						Select d\DoorType
							Case DEFAULT_DOOR
								;[Block]
								d\OpenState = Min(180.0, d\OpenState + (FPSFactorDoubled * OpenFactor))
								FPSFactorEx = Sin(d\OpenState) * OpenFactor * fps\Factor[0] / 80.0
								MoveEntity(d\OBJ, FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, FPSFactorEx, 0.0, 0.0)
								;[End Block]
							Case ELEVATOR_DOOR
								;[Block]
								d\OpenState = Min(180.0, d\OpenState + (FPSFactorDoubled * OpenFactor))
								FPSFactorEx = Sin(d\OpenState) * OpenFactor * fps\Factor[0] / 162.0
								MoveEntity(d\OBJ, FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, FPSFactorEx, 0.0, 0.0)
								;[End Block]
							Case HEAVY_DOOR
								;[Block]
								d\OpenState = Min(180.0, d\OpenState + (FPSFactorDoubled * OpenFactor))
								SinValue = Sin(d\OpenState)
								MoveEntity(d\OBJ, SinValue * OpenFactor * fps\Factor[0] / 90.0, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, SinValue * OpenFactor * fps\Factor[0] / 155.0, 0.0, 0.0)
								;[End Block]
							Case BIG_DOOR
								;[Block]
								d\OpenState = Min(180.0, d\OpenState + (fps\Factor[0] * 0.8 * OpenFactor))
								FPSFactorEx = Sin(d\OpenState) * fps\Factor[0] / 180.0 * OpenFactor
								MoveEntity(d\OBJ, FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, -FPSFactorEx, 0.0, 0.0)
								;[End Block]
							Case OFFICE_DOOR, WOODEN_DOOR, FENCE_DOOR
								;[Block]
								If d\room <> Null
									d\OpenState = CurveAngle(180.0, d\OpenState, 40.0) + (fps\Factor[0] * 0.01)
									RotateEntity(d\OBJ, 0.0, d\room\Angle + d\Angle + (d\OpenState / 2.5), 0.0)
								EndIf
								;[End Block]
							Case ONE_SIDED_DOOR
								;[Block]
								d\OpenState = Min(180.0, d\OpenState + (FPSFactorDoubled * OpenFactor))
								FPSFactorEx = Sin(d\OpenState) * OpenFactor * fps\Factor[0] / 80.0
								MoveEntity(d\OBJ, FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, -FPSFactorEx, 0.0, 0.0)
								;[End Block]
							Case SCP_914_DOOR ; ~ Used for SCP-914 only
								;[Block]
								d\OpenState = Min(180.0, d\OpenState + (fps\Factor[0] * 1.4))
								FPSFactorEx = Sin(d\OpenState) * fps\Factor[0] / 114.0
								MoveEntity(d\OBJ, FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, -FPSFactorEx, 0.0, 0.0)
								;[End Block]
						End Select
					Else
						d\FastOpen = False
						If PrevOpenState < 180.0
							ResetEntity(d\OBJ)
							If d\OBJ2 <> 0 Then ResetEntity(d\OBJ2)
						EndIf
						If d\TimerState > 0.0
							d\TimerState = Max(0.0, d\TimerState - fps\Factor[0])
							If d\PlayCautionSFX And (d\TimerState + fps\Factor[0] > 110.0 And d\TimerState <= 110.0) Then d\SoundCHN = PlaySoundEx(snd_I\CautionSFX, Camera, d\OBJ)
							If d\TimerState = 0.0
								d\SoundCHN = 0
								OpenCloseDoor(d)
							EndIf
						EndIf
					EndIf
				Else
					If d\OpenState > 0.0
						d\LockedUpdated = False
						Select d\DoorType
							Case DEFAULT_DOOR
								;[Block]
								d\OpenState = Max(0.0, d\OpenState - (FPSFactorDoubled * OpenFactor))
								FPSFactorEx = Sin(d\OpenState) * OpenFactor * (-fps\Factor[0]) / 80.0
								MoveEntity(d\OBJ, FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, FPSFactorEx, 0.0, 0.0)
								;[End Block]
							Case ELEVATOR_DOOR
								;[Block]
								d\OpenState = Max(0.0, d\OpenState - (FPSFactorDoubled * OpenFactor))
								FPSFactorEx = Sin(d\OpenState) * OpenFactor * (-fps\Factor[0]) / 162.0
								MoveEntity(d\OBJ, FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, FPSFactorEx, 0.0, 0.0)
								;[End Block]
							Case HEAVY_DOOR
								;[Block]
								d\OpenState = Max(0.0, d\OpenState - (FPSFactorDoubled * OpenFactor))
								SinValue = Sin(d\OpenState)
								MoveEntity(d\OBJ, SinValue * OpenFactor * (-fps\Factor[0]) / 90.0, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, SinValue * OpenFactor * (-fps\Factor[0]) / 155.0, 0.0, 0.0)
								;[End Block]
							Case BIG_DOOR
								;[Block]
								d\OpenState = Max(0.0, d\OpenState - (fps\Factor[0] * 0.8 * OpenFactor))
								FPSFactorEx = Sin(d\OpenState) * OpenFactor * fps\Factor[0] / 180.0
								MoveEntity(d\OBJ, -FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, FPSFactorEx, 0.0, 0.0)
								If d\OpenState < 15.0 And d\OpenState + fps\Factor[0] >= 15.0 Then SetEmitter(Null, EntityX(d\FrameOBJ, True), EntityY(d\FrameOBJ, True), EntityZ(d\FrameOBJ, True), 11)
								;[End Block]
							Case OFFICE_DOOR, WOODEN_DOOR, FENCE_DOOR
								;[Block]
								d\OpenState = 0.0
								RotateEntity(d\OBJ, 0.0, EntityYaw(d\FrameOBJ), 0.0)
								;[End Block]
							Case ONE_SIDED_DOOR
								;[Block]
								d\OpenState = Max(0.0, d\OpenState - (FPSFactorDoubled * OpenFactor))
								FPSFactorEx = Sin(d\OpenState) * OpenFactor * fps\Factor[0] / 80.0
								MoveEntity(d\OBJ, -FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, FPSFactorEx, 0.0, 0.0)
								;[End Block]
							Case SCP_914_DOOR ; ~ Used for SCP-914 only
								;[Block]
								d\OpenState = Max(0.0, d\OpenState - (fps\Factor[0] * 1.4))
								FPSFactorEx = Sin(d\OpenState) * fps\Factor[0] / 114.0
								MoveEntity(d\OBJ, -FPSFactorEx, 0.0, 0.0)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, FPSFactorEx, 0.0, 0.0)
								;[End Block]
						End Select
					ElseIf (Not d\LockedUpdated)
						Local FrameX# = EntityX(d\FrameOBJ, True)
						Local FrameY# = EntityY(d\FrameOBJ, True)
						Local FrameZ# = EntityZ(d\FrameOBJ, True)
						
						PositionEntity(d\OBJ, FrameX, FrameY, FrameZ)
						If d\OBJ2 <> 0 Then PositionEntity(d\OBJ2, FrameX, FrameY, FrameZ)
						Select d\DoorType
							Case DEFAULT_DOOR, ONE_SIDED_DOOR, SCP_914_DOOR
								;[Block]
								MoveEntity(d\OBJ, 0.0, 0.0, 8.0 * RoomScale)
								If d\OBJ2 <> 0 Then MoveEntity(d\OBJ2, 0.0, 0.0, 8.0 * RoomScale)
								;[End Block]
							Case OFFICE_DOOR
								;[Block]
								MoveEntity(d\OBJ, 92.0 * RoomScale, 0.0, 0.0)
								;[End Block]
							Case WOODEN_DOOR
								;[Block]
								MoveEntity(d\OBJ, 68.0 * RoomScale, 0.0, 0.0)
								;[End Block]
							Case FENCE_DOOR
								;[Block]
								MoveEntity(d\OBJ, 114.0 * RoomScale, 0.0, 0.0)
								;[End Block]
						End Select
						
						d\FastOpen = False
						d\LockedUpdated = True
					EndIf
				EndIf
				
				If d\DoorType = BIG_DOOR
					If d\Locked = 2 And d\OpenState > 48.0
						d\Open = False
						d\OpenState = Min(d\OpenState, 48.0)
					EndIf
					If EntityDistanceSquared(me\Collider, d\FrameOBJ) < 0.1225 And d\OpenState > 6.0 And d\OpenState < 48.0 And (Not d\Open)
						If (Not me\Terminated) And (Not chs\GodMode)
							PlaySound_Strict(LoadTempSound("SFX\SCP\914\PlayerDeath.ogg"))
							msg\DeathMsg = Format(GetLocalString("death", "door"), SubjectName)
							Kill(True)
						EndIf
					EndIf
				EndIf
			ElseIf ((Not IsEqual(Abs(EntityPitch(d\OBJ)), 89.9, 0.001)) Lor (d\OBJ2 = 0 Lor (Not IsEqual(Abs(EntityPitch(d\OBJ2)), 89.9, 0.001)))) And d\BreakDirection <> 66
				Local Push# = d\BreakDirection * 2 - 1
				Local TargetPitch# = -89.9 + ((Push > 0.0) * 179.8)
				Local ScaleX# = EntityScaleX(d\FrameOBJ, True)
				Local ScaleZ# = EntityScaleZ(d\FrameOBJ, True)
				Local FrameYaw# = EntityYaw(d\FrameOBJ)
				
				TFormPoint(-GetSeedValue(0.2, 0.3, 0) / ScaleX, 0.0, GetSeedValue(0.2, 0.4, 0) * Push / ScaleZ, d\FrameOBJ, 0)
				MoveEntityToLocation(d\OBJ, TFormedX(), TFormedY() + 0.045, TFormedZ(), TargetPitch, FrameYaw + GetSeedValue(-15.0, 15.0, 0), 0.0, GetSeedValue(0.02, 0.03, 32))
				
				If d\OBJ2 <> 0
					TFormPoint(GetSeedValue(0.2, 0.3, 16) / ScaleX, 0.0, GetSeedValue(0.2, 0.4, 16) * Push / ScaleZ, d\FrameOBJ, 0)
					If d\DoorType = BIG_DOOR Then TargetPitch = -TargetPitch
					MoveEntityToLocation(d\OBJ2, TFormedX(), TFormedY() + 0.045, TFormedZ(), -TargetPitch, FrameYaw + ((d\DoorType <> BIG_DOOR) * 180.0) + GetSeedValue(-15.0, 15.0, 64), 0.0, GetSeedValue(0.02, 0.03, 64))
				EndIf
			ElseIf GetEntityType(d\OBJ) <> HIT_ITEM ; ~ Set to HIT_ITEM so items can't fall through
				EntityType(d\OBJ, HIT_ITEM)
				If d\OBJ2 <> 0 Then EntityType(d\OBJ2, HIT_ITEM)
			EndIf
			
			If d\Nearby
				Local AnimShift#
				
				If d\AnimateButton <> 0
					Local ButtonEntity% = d\Buttons[d\AnimateButton - 1]
					
					AnimShift = 20.0 * (Not d\ButtonDirection)
					If AnimTime(ButtonEntity) > 0.99 + AnimShift 
						AnimateEx(ButtonEntity, AnimTime(ButtonEntity), 1.0 + AnimShift, 20.0 + AnimShift, 2.0, False)
						If AnimTime(ButtonEntity) >= 19.9 + AnimShift Then d\AnimateButton = 0
					Else
						d\AnimateButton = 0
					EndIf
				ElseIf d\AnimateDoor
					If AnimTime(d\OBJ) > 0.99
						AnimShift = 22.0 * (d\Locked > 0)
						AnimateEx(d\OBJ, AnimTime(d\OBJ), 1.0 + AnimShift, 22.0 + AnimShift, 0.6, False)
						If AnimTime(d\OBJ) >= 21.9 + AnimShift Then d\AnimateDoor = False
					EndIf
				EndIf
				
				If d\Locked > 0 Lor d\IsElevatorDoor > 0
					If GetEntityType(d\OBJ) = HIT_DOOR
						EntityType(d\OBJ, HIT_MAP)
						If d\OBJ2 <> 0 Then EntityType(d\OBJ2, HIT_MAP)
					EndIf
				ElseIf GetEntityType(d\OBJ) = HIT_MAP
					EntityType(d\OBJ, HIT_DOOR)
					If d\OBJ2 <> 0 Then EntityType(d\OBJ2, HIT_DOOR)
				EndIf
				
				UpdateSoundOrigin(d\SoundCHN, Camera, d\FrameOBJ)
				
				Local FindButton% = (1 - (d\Open And d\HasOneSide))
				
				If ((d\OpenState >= 180.0 Lor d\OpenState <= 0.0) And FindButton) And GrabbedEntity = 0
					For i = 0 To 1
						If d\Buttons[i] <> 0
							If IsEqual(PlayerPosX, EntityX(d\Buttons[i], True), 1.0) And IsEqual(PlayerPosZ, EntityZ(d\Buttons[i], True), 1.0) And UpdateButton(d\Buttons[i])
								d_I\ClosestDoor = d
								d_I\ClosestButtonIndex = i + 1
								Exit
							EndIf
						EndIf
					Next
				EndIf
				If (Not d\HasOneSide)
					Local DesiredTex% = BUTTON_GREEN_TEXTURE
					
					If d\KeyCard = KEY_005
						DesiredTex = BUTTON_106_TEXTURE
					ElseIf d\OpenState > 0.0 And d\OpenState < 180.0
						DesiredTex = BUTTON_YELLOW_TEXTURE
					ElseIf (d\Locked = 1 And d\IsElevatorDoor <> 1) Lor d\IsBreak
						DesiredTex = BUTTON_RED_TEXTURE
					EndIf
					If d\ButtonTextureID <> DesiredTex Then UpdateDoorInstances(d, DesiredTex)
				EndIf
			EndIf
		EndIf
	Next
	If d_I\ClosestDoor <> Null
		If d_I\ClosestDoor\Open And d_I\ClosestDoor\OpenState = 180.0 And d_I\ClosestDoor\AutoClose And d_I\ClosestDoor\Locked = 0 And RemoteDoorOn
			If I_714\Using = 0 And wi\GasMask <> 4 And wi\HazmatSuit <> 4 Then PlaySound_Strict(snd_I\HorrorSFX[7])
			OpenCloseDoor(d_I\ClosestDoor) : d_I\ClosestDoor\AutoClose = False
		EndIf
	EndIf
End Function

Global CODE_DR_MAYNARD%, CODE_DR_GEARS, CODE_CMR%, CODE_MAINTENANCE_TUNNELS%
; ~ Doors Code Constants
;[Block]
Const CODE_DR_BURTON% = 8593
Const CODE_DR_HARP% = 7816
Const CODE_DR_L% = 2411
Const CODE_SC_FRANKLIN% = 6387
Const CODE_CONT1_035% = 5731
Const CODE_LOCKED% = -1
;[End Block]

Function PlayCont2_049Joke%(room.Rooms)
	TFormPoint(-1744.0, -320.0, -710.0, room\OBJ, 0)
	PlaySoundEx(LoadTempSound("SFX\SCP\Joke\B" + Rand(0, 3) + ".ogg"), Camera, GetDummyPivot(TFormedX(), TFormedY(), TFormedZ()), 8.0, 0.5)
End Function

Function ResetCont2_049JokeDoor%()
	Local d.Doors
	
	For d.Doors = Each Doors
		If d\Cont2_049JokeDoor
			d\Cont2_049JokePlayed = False
			d\Cont2_049JokeTimer = 70.0 * Rnd(8.0, 15.0)
			Exit
		EndIf
	Next
End Function

Function UseDoor%(PlaySFX% = True)
	If (Not CanAcceptWorldInput()) Then Return
	
	Local Temp% = KEY_MISC
	Local elev.Elevators
	
	If d_I\ClosestDoor\EndingTrigger
		If (Not (EndingA3Active Lor EndingA3Requested))
			PlaySound_Strict(ButtonSFX[Rand(0, 2)])
;			SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
			d_I\ClosestDoor\AnimateButton = d_I\ClosestButtonIndex
			d_I\ClosestDoor\ButtonDirection = True
			SetAnimTime(d_I\ClosestButton, 1.0)
			EndingA3Requested = True
		EndIf
		Return
	EndIf
	
	If SelectedItem <> Null Then Temp = GetUsingItem(SelectedItem)
	
	If d_I\ClosestDoor\Cont2_049JokeDoor And (Not d_I\ClosestDoor\Cont2_049JokePlayed)
		If SelectedItem = Null Lor Temp <> KEY_MISC
			d_I\ClosestDoor\Cont2_049JokePlayed = True
			d_I\ClosestDoor\Cont2_049JokeTimer = 70.0 * Rnd(25.0, 50.0)
			PlayCont2_049Joke(d_I\ClosestDoor\room)
		EndIf
	EndIf
	
	Local CurrCase% = (d_I\ClosestDoor\KeyCard > KEY_MISC) + (2 * (d_I\ClosestDoor\KeyCard > KEY_860 And d_I\ClosestDoor\KeyCard < KEY_MISC)) + (3 * (d_I\ClosestDoor\Code <> 0)) + (4 * (d_I\ClosestDoor\DoorType = WOODEN_DOOR Lor d_I\ClosestDoor\DoorType = OFFICE_DOOR Lor d_I\ClosestDoor\DoorType = FENCE_DOOR)) + (5 * (d_I\ClosestDoor\DoorType = ELEVATOR_DOOR))
	Local BreakTheDoor% = False
	
	Select CurrCase
		Case 1 ; ~ Key Card
			;[Block]
			If SelectedItem = Null
				If msg\Timer < 70.0 * 5.0 Then CreateMsg(GetLocalString("msg", "key.require"))
				PlaySound_Strict(ButtonSFX[Rand(0, 2)])
				Return
			Else
				If Temp <= KEY_MISC
					If msg\Timer < 70.0 * 5.0 Then CreateMsg(GetLocalString("msg", "key.require"))
				Else
					If Temp = KEY_CARD_6
						CreateMsg(GetLocalString("msg", "key.slot.6"))
					Else
						If d_I\ClosestDoor\Locked = 1 Lor d_I\ClosestDoor\IsBreak
							If Temp = KEY_005
								CreateMsg(GetLocalString("msg", "key.nothappend.005"))
							Else
								CreateMsg(GetLocalString("msg", "key.nothappend"))
							EndIf
						Else
							If Temp = KEY_005
								If SelectedItem\ItemTemplate\ID = it_coarse005 Then BreakTheDoor = True
								CreateMsg(GetLocalString("msg", "key.005"))
							Else
								If Temp < d_I\ClosestDoor\KeyCard
									If d_I\ClosestDoor\KeyCard = KEY_005
										If msg\Timer < 70.0 * 5.0 Then CreateMsg(GetLocalString("msg", "key.required.106"))
									Else
										CreateMsg(Format(GetLocalString("msg", "key.higher"), d_I\ClosestDoor\KeyCard - 2))
									EndIf
								Else
									CreateMsg(GetLocalString("msg", "key.slot"))
								EndIf
							EndIf
						EndIf
					EndIf
					SelectedItem = Null
				EndIf
				If (d_I\ClosestDoor\Locked <> 1) And (((Temp > KEY_MISC) And (Temp <> KEY_CARD_6) And (Temp >= d_I\ClosestDoor\KeyCard)) Lor (Temp = KEY_005)) And (Not d_I\ClosestDoor\IsBreak)
					PlaySound_Strict(snd_I\KeyCardSFX[0])
;					SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				Else
					If Temp <= KEY_MISC
						PlaySound_Strict(ButtonSFX[Rand(0, 2)])
					Else
						PlaySound_Strict(snd_I\KeyCardSFX[1])
					EndIf
					Return
				EndIf
			EndIf
			;[End Block]
		Case 2 ; ~ DNA
			;[Block]
			If SelectedItem = Null
				If msg\Timer < 70.0 * 5.0 Then CreateMsg(GetLocalString("msg", "dna.denied_1"))
				PlaySound_Strict(snd_I\ScannerSFX[1])
;				SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				Return
			Else
				If ((Temp >= KEY_MISC) Lor (Temp < KEY_HAND_YELLOW)) And (Temp <> KEY_005)
					If msg\Timer < 70.0 * 5.0 Then CreateMsg(GetLocalString("msg", "dna.denied_1"))
				Else
					If (d_I\ClosestDoor\KeyCard <> Temp) And (Temp <> KEY_005)
						CreateMsg(GetLocalString("msg", "dna.denied_2"))
					Else
						If d_I\ClosestDoor\Locked = 1 Lor d_I\ClosestDoor\IsBreak
							If Temp = KEY_005
								CreateMsg(GetLocalString("msg", "key.nothappend.005"))
							Else
								CreateMsg(GetLocalString("msg", "dna.nothappend"))
							EndIf
						Else
							If Temp = KEY_005
								CreateMsg(GetLocalString("msg", "dna.granted.005"))
								If SelectedItem\ItemTemplate\ID = it_coarse005 Then BreakTheDoor = True
							Else
								CreateMsg(GetLocalString("msg", "dna.granted"))
							EndIf
						EndIf
					EndIf
					SelectedItem = Null
				EndIf
				If (d_I\ClosestDoor\Locked = 0) And ((Temp = d_I\ClosestDoor\KeyCard) Lor (Temp = KEY_005)) And (Not d_I\ClosestDoor\IsBreak)
					PlaySound_Strict(snd_I\ScannerSFX[0])
;					SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				Else
					PlaySound_Strict(snd_I\ScannerSFX[1])
;					SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
					Return
				EndIf
			EndIf
			;[End Block]
		Case 3 ; ~ Keypad
			;[Block]
			If SelectedItem = Null
				If (d_I\ClosestDoor\Locked = 0) And (d_I\ClosestDoor\Code <> CODE_LOCKED) And (d_I\ClosestDoor\Code = Int(msg\KeyPadInput)) And (Not d_I\ClosestDoor\IsBreak)
					PlaySound_Strict(snd_I\ScannerSFX[0])
				Else
					PlaySound_Strict(snd_I\ScannerSFX[1])
					Return
				EndIf
			Else
				If Temp = KEY_005
					If d_I\ClosestDoor\Locked = 1 Lor d_I\ClosestDoor\IsBreak
						CreateMsg(GetLocalString("msg", "keypad.nothappend.005"))
					Else
						CreateMsg(GetLocalString("msg", "keypad.nothappend"))
					EndIf
				EndIf
				If SelectedItem\ItemTemplate\ID = it_coarse005 Then BreakTheDoor = True
				SelectedItem = Null
				
				If (d_I\ClosestDoor\Locked = 0) And (d_I\ClosestDoor\Code <> CODE_LOCKED) And (Temp = KEY_005) And (Not d_I\ClosestDoor\IsBreak)
					PlaySound_Strict(snd_I\ScannerSFX[0])
;					SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				Else
					PlaySound_Strict(snd_I\ScannerSFX[1])
;					SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
					Return
				EndIf
			EndIf
			
			Select d_I\ClosestDoor\Code
				Case CODE_DR_MAYNARD
					;[Block]
					GiveAchievement("maynard")
					;[End Block]
				Case CODE_DR_BURTON
					;[Block]
					GiveAchievement("burton")
					;[End Block]
				Case CODE_SC_FRANKLIN
					;[Block]
					GiveAchievement("franklin")
					;[End Block]
				Case CODE_DR_GEARS
					;[Block]
					GiveAchievement("gears")
					;[End Block]
				Case CODE_DR_HARP
					;[Block]
					GiveAchievement("harp")
					;[End Block]
				Case CODE_CMR
					;[Block]
					GiveAchievement("cmr")
					;[End Block]
			End Select
			;[End Block]
		Case 4 ; ~ Office/Wooden/Fence Door
			;[Block]
			If d_I\ClosestDoor\Locked > 0
				If SelectedItem = Null
					If msg\Timer < 70.0 * 5.0 Then CreateMsg(GetLocalString("msg", "wood.wontbudge"))
					If d_I\ClosestDoor\DoorType = OFFICE_DOOR Lor d_I\ClosestDoor\DoorType = FENCE_DOOR
						PlaySound_Strict(snd_I\DoorBudgeSFX[0])
						SetAnimTime(d_I\ClosestDoor\OBJ, 1.0)
						d_I\ClosestDoor\AnimateDoor = True
					Else
						PlaySound_Strict(snd_I\DoorBudgeSFX[1])
					EndIf
;					SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				Else
					If (Temp > KEY_860) And (Temp <> KEY_005)
						If msg\Timer < 70.0 * 5.0 Then CreateMsg(GetLocalString("msg", "wood.wontbudge"))
					Else
						If d_I\ClosestDoor\Locked = 2
							If Temp <> KEY_005
								CreateMsg(GetLocalString("msg", "wood.not.fit"))
							Else
								CreateMsg(GetLocalString("msg", "wood.nothappend.005"))
							EndIf
						ElseIf (Temp <> d_I\ClosestDoor\KeyCard) And (Temp <> KEY_005)
							CreateMsg(GetLocalString("msg", "wood.not.fit"))
						Else
							CreateMsg(GetLocalString("msg", "wood.unlock"))
							d_I\ClosestDoor\Locked = 0
							If forest_event <> Null And forest_event\room = PlayerRoom
								If forest_event\EventState = 0.0
									forest_event\EventState4 = 0.0
									If SelectedItem\ItemTemplate\ID = it_fine860
										forest_event\EventState4 = 1.0
										RemoveNPC(forest_event\room\NPC[0])
									EndIf
								EndIf
								CreateConsoleMsg("")
								CreateConsoleMsg(GetLocalString("misc", "warning2"), 255, 0, 0)
								CreateConsoleMsg("")
							EndIf
						EndIf
						SelectedItem = Null
					EndIf
;					SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
					If (Temp > KEY_860) And (Temp <> KEY_005)
						If d_I\ClosestDoor\DoorType = OFFICE_DOOR Lor d_I\ClosestDoor\DoorType = FENCE_DOOR
							PlaySound_Strict(snd_I\DoorBudgeSFX[0])
							SetAnimTime(d_I\ClosestDoor\OBJ, 1.0)
							d_I\ClosestDoor\AnimateDoor = True
						Else
							PlaySound_Strict(snd_I\DoorBudgeSFX[1])
						EndIf
					Else
						PlaySound_Strict(snd_I\DoorLockSFX)
					EndIf
				EndIf
				Return
			Else
				If d_I\ClosestDoor\DoorType = OFFICE_DOOR Lor d_I\ClosestDoor\DoorType = FENCE_DOOR
					PlaySound_Strict(snd_I\DoorBudgeSFX[0])
					SetAnimTime(d_I\ClosestDoor\OBJ, 1.0)
					d_I\ClosestDoor\AnimateDoor = True
				EndIf
			EndIf
			;[End Block]
		Case 5 ; ~ Elevator Door
			;[Block]
			If d_I\ClosestDoor\Locked = 1
				Select d_I\ClosestDoor\IsElevatorDoor
					Case 0
						;[Block]
						CreateMsg(GetLocalString("msg", "elev.broken"))
						d_I\ClosestDoor\ButtonDirection = True
						;[End Block]
					Case 1
						;[Block]
						CreateMsg(GetLocalString("msg", "elev.called"))
						d_I\ClosestDoor\ButtonDirection = True
						;[End Block]
					Case 2
						;[Block]
						If msg\Txt = GetLocalString("msg", "elev.called")
							CreateMsg(GetLocalString("msg", "elev.already"))
						Else
							Select Rand(10)
								Case 1
									;[Block]
									CreateMsg(GetLocalString("msg", "elev.stop"))
									;[End Block]
								Case 2
									;[Block]
									CreateMsg(GetLocalString("msg", "elev.faster"))
									;[End Block]
								Case 3
									;[Block]
									CreateMsg(GetLocalString("msg", "elev.mav"))
									;[End Block]
								Default
									;[Block]
									CreateMsg(GetLocalString("msg", "elev.already"))
									;[End Block]
							End Select
						EndIf
						For elev.Elevators = Each Elevators
							If elev\room = PlayerRoom
								If d_I\ClosestDoor = elev\door1
									If elev\Inside
										d_I\ClosestDoor\ButtonDirection = (Not (elev\ToFloor <> UpperFloor))
									Else
										d_I\ClosestDoor\ButtonDirection = True
									EndIf
									Exit
								EndIf
								If d_I\ClosestDoor = elev\door2
									If elev\Inside
										d_I\ClosestDoor\ButtonDirection = (Not (elev\ToFloor = UpperFloor))
									Else
										d_I\ClosestDoor\ButtonDirection = True
									EndIf
									Exit
								EndIf
							EndIf
						Next
						;[End Block]
					Case 3
						;[Block]
						CreateMsg(GetLocalString("msg", "elev.floor"))
						d_I\ClosestDoor\ButtonDirection = True
						;[End Block]
				End Select
				If d_I\ClosestDoor\IsElevatorDoor = 0
					PlaySound_Strict(ButtonLockedSFX[Rand(0, 2)])
				Else
					PlaySound_Strict(ButtonSFX[Rand(0, 2)])
				EndIf
;				SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				d_I\ClosestDoor\AnimateButton = d_I\ClosestButtonIndex
				SetAnimTime(d_I\ClosestButton, 1.0 + (20.0 * (Not d_I\ClosestDoor\ButtonDirection)))
				Return
			Else
				PlaySound_Strict(ButtonSFX[Rand(0, 2)])
;				SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				d_I\ClosestDoor\AnimateButton = d_I\ClosestButtonIndex
				For elev.Elevators = Each Elevators
					If elev\room = PlayerRoom
						If d_I\ClosestDoor = elev\door1
							d_I\ClosestDoor\ButtonDirection = (Not (elev\ToFloor <> UpperFloor))
							Exit
						EndIf
						If d_I\ClosestDoor = elev\door2
							d_I\ClosestDoor\ButtonDirection = (Not (elev\ToFloor = UpperFloor))
							Exit
						EndIf
					EndIf
				Next
				SetAnimTime(d_I\ClosestButton, 1.0 + (20.0 * (Not d_I\ClosestDoor\ButtonDirection)))
			EndIf
			;[End Block]
		Default ; ~ Default Door
			;[Block]
			If d_I\ClosestDoor\Locked = 1 Lor d_I\ClosestDoor\IsBreak
				If d_I\ClosestDoor\Open
					CreateMsg(GetLocalString("msg", "button.nothappend"))
				Else
					CreateMsg(GetLocalString("msg", "button.locked"))
				EndIf
				PlaySound_Strict(ButtonLockedSFX[Rand(0, 2)])
;				SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				d_I\ClosestDoor\AnimateButton = d_I\ClosestButtonIndex
				d_I\ClosestDoor\ButtonDirection = True
				SetAnimTime(d_I\ClosestButton, 1.0)
				Return
			Else
				PlaySound_Strict(ButtonSFX[Rand(0, 2)])
;				SetPlayerModelAnimation(PLAYER_ANIM_LEFT_INTERACT + me\Crouch, d_I\ClosestButton)
				d_I\ClosestDoor\AnimateButton = d_I\ClosestButtonIndex
				d_I\ClosestDoor\ButtonDirection = True
				SetAnimTime(d_I\ClosestButton, 1.0)
			EndIf
			;[End Block]
	End Select
	
	If BreakTheDoor And d_I\ClosestDoor\LinkedDoor = Null
		d_I\ClosestDoor\IsBreak = d_I\ClosestDoor\Open
		BreakDoor(d_I\ClosestDoor, EntityX(me\Collider), EntityY(me\Collider), EntityZ(me\Collider))
		me\BigCameraShake = 3.0
		Return
	EndIf
	OpenCloseDoor(d_I\ClosestDoor, PlaySFX)
End Function

Function OpenCloseDoor%(d.Doors, PlaySFX% = True, PlayCautionSFX% = False)
	If d\IsBreak Then Return
	
	d\PlayCautionSFX = PlayCautionSFX
	
	d\Open = (Not d\Open)
	If d\LinkedDoor <> Null
		d\LinkedDoor\Open = (Not d\LinkedDoor\Open)
		d\PlayCautionSFX = True
		d\LinkedDoor\PlayCautionSFX = True
	EndIf
	
	If d\Open
		If d\LinkedDoor <> Null Then d\LinkedDoor\TimerState = d\LinkedDoor\Timer
		d\TimerState = d\Timer
	EndIf
	
	Local DoorType% = d\DoorType
	
	If DoorType = ONE_SIDED_DOOR Lor DoorType = SCP_914_DOOR Then DoorType = DEFAULT_DOOR
	
	If PlaySFX
		Local SoundRand% = Rand(0, 2)
		
		If DoorType = WOODEN_DOOR
			If PlayerRoom\RoomTemplate\RoomID = r_cont2_860_1
				SoundRand = 2
			Else
				SoundRand = Rand(0, 1)
			EndIf
		EndIf
		
		Local SoundOpen%, SoundClose%
		
		SoundClose = CloseDoorSFX(DoorType, SoundRand)
		If DoorType = BIG_DOOR And d\Locked = 2
			SoundOpen = snd_I\BigDoorErrorSFX[Rand(0, 2)]
		Else
			SoundOpen = OpenDoorSFX(DoorType, SoundRand)
		EndIf
		If d\IsAffected
			SoundClose = snd_I\CloseDecayDoorSFX[DoorType]
			SoundOpen = snd_I\OpenDecayDoorSFX[DoorType]
		EndIf
		
		If d\Open
			d\SoundCHN = PlaySoundEx(SoundOpen, Camera, d\OBJ)
		Else
			d\SoundCHN = PlaySoundEx(SoundClose, Camera, d\OBJ)
		EndIf
	EndIf
End Function

Function RemoveDoor%(d.Doors)
	Local i%
	
	StopChannel(d\SoundCHN) : d\SoundCHN = 0
	StopChannel(d\SoundCHN2) : d\SoundCHN2 = 0
	FreeEntity(d\OBJ) : d\OBJ = 0
	If d\OBJ2 <> 0 Then FreeEntity(d\OBJ2) : d\OBJ2 = 0
	For i = 0 To 1
		If d\Buttons[i] <> 0 Then FreeEntity(d\Buttons[i]) : d\Buttons[i] = 0
		If d\ElevatorPanel[i] <> 0 Then FreeEntity(d\ElevatorPanel[i]) : d\ElevatorPanel[i] = 0
	Next
	FreeEntity(d\FrameOBJ) : d\FrameOBJ = 0
	Delete(d)
End Function

Type Elevators
	Field State#
	Field FacilityPoint%
	Field FloorPoint%
	Field IgnoreRotation%
	Field Inside%
	Field ToFloor%
	Field IsWorking%
	Field door1.Doors
	Field door2.Doors
	Field room.Rooms
End Type

; ~ Elevator Floor Constants
;[Block]
Const LowerFloor% = -1
Const NullFloor% = 0
Const UpperFloor% = 1
Const FloorOther% = 2
Const Floor1499% = 3
;[End Block]

Const ElevatorPivotShift# = 240.0 * RoomScale

Function CreateElevator.Elevators(room.Rooms, x1#, y1#, z1#, x2#, y2#, z2#, IgnoreRotation% = True)
	Local elev.Elevators
	
	elev.Elevators = New Elevators
	elev\room = room
	elev\IgnoreRotation = IgnoreRotation
	elev\IsWorking = True
	elev\ToFloor = UpperFloor - (2 * (y2 < y1))
	
	elev\FacilityPoint = CreatePivot()
	PositionEntity(elev\FacilityPoint, x1, y1 + ElevatorPivotShift, z1)
	EntityParent(elev\FacilityPoint, room\OBJ)
	
	elev\FloorPoint = CreatePivot()
	PositionEntity(elev\FloorPoint, x2, y2 + ElevatorPivotShift, z2)
	EntityParent(elev\FloorPoint, room\OBJ)
	
	Return(elev)
End Function

Function UpdateElevatorPanel%(d.Doors, TextureID%)
	Local i%
	
	For i = 0 To 1
		If d\ElevatorPanel[i] <> 0
			EntityTexture(d\ElevatorPanel[i], d_I\ElevatorPanelTextureID[TextureID])
			UpdateEntityMaterial(d\ElevatorPanel[i])
		EndIf
	Next
End Function

Function UpdateElevators096%(elev.Elevators)
	Local PrevEventState# = elev\State
	Local emit.Emitter
	
	If elev\State < 0.0
		elev\State = 0.0
		PrevEventState = 0.0
	EndIf
	
	If elev\door1\OpenState = 0.0 And (Not elev\door1\Open)
		If elev\Inside And elev\State = 0.0
			TeleportEntity(n_I\Curr096\Collider, EntityX(elev\door1\FrameOBJ), EntityY(elev\door1\FrameOBJ) + 1.0, EntityZ(elev\door1\FrameOBJ), n_I\Curr096\CollRadiusH)
			PointEntity(n_I\Curr096\Collider, elev\FacilityPoint)
			RotateEntity(n_I\Curr096\Collider, 0.0, EntityYaw(n_I\Curr096\Collider), 0.0)
			MoveEntity(n_I\Curr096\Collider, 0.0, 0.0, -0.5)
			n_I\Curr096\CurrentRoom = PlayerRoom
			n_I\Curr096\State = 6.0
			SetNPCFrame(n_I\Curr096, 1.0)
			elev\door1\Locked = 1
			UpdateElevatorPanel(elev\door1, (elev\ToFloor <> UpperFloor))
			
			elev\State = elev\State + (fps\Factor[0] * 1.4)
		EndIf
	EndIf
	
	If elev\State > 0.0
		If PrevEventState = 0.0 Then elev\room\SoundCHN = PlaySound_Strict(LoadTempSound("SFX\SCP\096\ElevatorSlam.ogg"), True)
		
		If elev\State > 70.0 * 1.9 And elev\State < (70.0 * 2.0) + fps\Factor[0]
			me\BigCameraShake = 7.0
		ElseIf elev\State > 70.0 * 4.2 And elev\State < (70.0 * 4.25) + fps\Factor[0]
			me\BigCameraShake = 2.0
		ElseIf elev\State > 70.0 * 5.9 And elev\State < (70.0 * 5.95) + fps\Factor[0]
			me\BigCameraShake = 2.0
		ElseIf elev\State > 70.0 * 7.25 And elev\State < (70.0 * 7.3) + fps\Factor[0]
			me\BigCameraShake = 2.0
			elev\door1\FastOpen = True : elev\door1\Open = True
			emit.Emitter = SetEmitter(Null, EntityX(elev\door1\OBJ, True), EntityY(elev\door1\OBJ, True), EntityZ(elev\door1\OBJ, True), 16)
			EntityParent(emit\Owner, elev\door1\OBJ)
		ElseIf elev\State > 70.0 * 8.1 And elev\State < 70.0 * 8.15 + fps\Factor[0]
			n_I\Curr096\State = 5.0
			n_I\Curr096\LastSeen = 1.0
			me\BigCameraShake = 2.0
		EndIf
		
		If elev\State <= 70.0 * 8.1 Then elev\door1\OpenState = Min(elev\door1\OpenState, 20.0)
		elev\State = elev\State + fps\Factor[0]
	EndIf
End Function

Function UpdateElevators%()
	Local elev.Elevators
	
	For elev.Elevators = Each Elevators
		If elev\room = PlayerRoom
			If (Not elev\IsWorking)
				elev\door1\IsElevatorDoor = 0
				elev\door1\Locked = 1
				elev\door2\IsElevatorDoor = 0
				elev\door2\Locked = 1
				Continue
			EndIf
			
			Local n.NPCs, it.Items, de.Decals
			Local PlayerX# = EntityX(me\Collider, True)
			Local PlayerY# = EntityY(me\Collider, True)
			Local PlayerZ# = EntityZ(me\Collider, True)
			Local FirstPivotX# = EntityX(elev\FacilityPoint, True)
			Local FirstPivotY# = EntityY(elev\FacilityPoint, True)
			Local FirstPivotZ# = EntityZ(elev\FacilityPoint, True)
			Local SecondPivotX# = EntityX(elev\FloorPoint, True)
			Local SecondPivotY# = EntityY(elev\FloorPoint, True)
			Local SecondPivotZ# = EntityZ(elev\FloorPoint, True)
			Local Offset# = 280.0 * RoomScale + (0.015 * fps\Factor[0])
			
			elev\Inside = (IsInsideElevator(PlayerX, PlayerY, PlayerZ, FirstPivotX, FirstPivotY, FirstPivotZ, Offset) Lor IsInsideElevator(PlayerX, PlayerY, PlayerZ, SecondPivotX, SecondPivotY, SecondPivotZ, Offset))
			
			elev\door1\IsElevatorDoor = 1
			elev\door2\IsElevatorDoor = 1
			If elev\door1\Open And (Not elev\door2\Open) And elev\door1\OpenState = 180.0
				elev\State = -1.0
				elev\door1\Locked = 0
				If (d_I\ClosestButton = elev\door2\Buttons[0] Lor d_I\ClosestButton = elev\door2\Buttons[1]) And mo\MouseHit1
					OpenCloseDoor(elev\door1, False)
					UpdateElevatorPanel(elev\door2, (elev\ToFloor <> UpperFloor))
				EndIf
			ElseIf elev\door2\Open And (Not elev\door1\Open) And elev\door2\OpenState = 180.0
				elev\State = 1.0
				elev\door2\Locked = 0
				If (d_I\ClosestButton = elev\door1\Buttons[0] Lor d_I\ClosestButton = elev\door1\Buttons[1]) And mo\MouseHit1
					OpenCloseDoor(elev\door2, False)
					UpdateElevatorPanel(elev\door1, (elev\ToFloor = UpperFloor))
				EndIf
			ElseIf IsEqual(elev\door1\OpenState, elev\door2\OpenState, 0.2)
				elev\door1\IsElevatorDoor = 2
				elev\door2\IsElevatorDoor = 2
			EndIf
			
			elev\door1\Locked = 1
			elev\door2\Locked = 1
			If elev\door1\Open
				elev\door1\IsElevatorDoor = 3
				If elev\Inside
					elev\door1\Locked = 0
					elev\door1\IsElevatorDoor = 1
				EndIf
			EndIf
			If elev\door2\Open
				elev\door2\IsElevatorDoor = 3
				If elev\Inside
					elev\door2\Locked = 0
					elev\door2\IsElevatorDoor = 1
				EndIf
			EndIf
			
			If n_I\Curr096 <> Null
				If n_I\Curr096\State > 1.0 And n_I\Curr096\Target = Null And InFacility = NullFloor And elev\Inside
					UpdateElevators096(elev)
					Continue
				EndIf
			EndIf
			
			If (Not elev\door1\Open) And (Not elev\door2\Open)
				If elev\Inside Then CanSave = 0
				
				elev\door1\Locked = 1
				elev\door2\Locked = 1
				If elev\door1\OpenState = 0.0 And elev\door2\OpenState = 0.0
					Local FirstPivotYaw# = EntityYaw(elev\FacilityPoint, True)
					Local SecondPivotYaw# = EntityYaw(elev\FloorPoint, True)
					Local Minus022# = (280.0 * RoomScale) - 0.22
					Local Plus022# = ((-280.0) * RoomScale) + 0.22
					Local FPSFactor01# = fps\Factor[0] * 0.1
					Local OBJPosX#, OBJPosY#, OBJPosZ#
					
					If elev\State < 0.0
						elev\State = elev\State - fps\Factor[0]
						If elev\Inside
							If (Not ChannelPlaying(elev\door1\SoundCHN2))
								elev\door1\SoundCHN2 = PlaySound_Strict(snd_I\ElevatorMoveSFX)
								UpdateElevatorPanel(elev\door1, (elev\ToFloor <> UpperFloor))
							EndIf
							me\CameraShake = Sin(Abs(elev\State) / 3.0) * 0.3
						Else
							If InFacility = NullFloor
								If (Not ChannelPlaying(elev\door1\SoundCHN2))
									elev\door1\SoundCHN2 = PlaySoundEx(snd_I\ElevatorMoveFadeOutSFX, Camera, elev\FacilityPoint, 6.0)
									UpdateElevatorPanel(elev\door1, (elev\ToFloor <> UpperFloor))
								Else
									UpdateSoundOrigin(elev\door1\SoundCHN2, Camera, elev\FacilityPoint, 6.0)
								EndIf
							Else
								If (Not ChannelPlaying(elev\door1\SoundCHN2))
									elev\door1\SoundCHN2 = PlaySoundEx(snd_I\ElevatorMoveFadeInSFX, Camera, elev\FloorPoint, 6.0)
									UpdateElevatorPanel(elev\door1, (elev\ToFloor <> UpperFloor))
								Else
									UpdateSoundOrigin(elev\door1\SoundCHN2, Camera, elev\FloorPoint, 6.0)
								EndIf
							EndIf
						EndIf
						
						If elev\State < -500.0
							elev\door1\Locked = 1
							elev\door2\Locked = 0
							
							If elev\Inside
								If (Not elev\IgnoreRotation)
									CalculateElevatorOffsetWithRotation(PlayerX, PlayerZ, FirstPivotX, FirstPivotZ, SecondPivotYaw, FirstPivotYaw, Plus022, Minus022)
									RotateEntity(me\Collider, EntityPitch(me\Collider, True), SecondPivotYaw + AngleDist(EntityYaw(me\Collider, True), FirstPivotYaw), EntityRoll(me\Collider, True), True)
								Else
									CalculateElevatorOffsetWithoutRotation(PlayerX, PlayerZ, FirstPivotX, FirstPivotZ, Plus022, Minus022)
								EndIf
								TeleportEntity(me\Collider, SecondPivotX + ShiftPosX, FPSFactor01 + SecondPivotY + (PlayerY - FirstPivotY), SecondPivotZ + ShiftPosZ, 0.3, True)
								me\DropSpeed = 0.0
								opttimer\LightsTimer = 0.0
								UpdateLightVolume()
								opttimer\DoorsTimer = 0.0
								UpdateDoors()
								opttimer\RoomsTimer = 0.0
								UpdateRooms()
								UpdateMouseLook()
								
								elev\door1\SoundCHN = PlaySoundEx(OpenDoorSFX(ELEVATOR_DOOR, Rand(0, 2)), Camera, elev\door1\OBJ)
							EndIf
							
							For n.NPCs = Each NPCs
								OBJPosX = EntityX(n\Collider, True) : OBJPosY = EntityY(n\Collider, True) : OBJPosZ = EntityZ(n\Collider, True)
								If IsInsideElevator(OBJPosX, OBJPosY, OBJPosZ, FirstPivotX, FirstPivotY, FirstPivotZ, Offset)
									If (Not elev\IgnoreRotation)
										CalculateElevatorOffsetWithRotation(OBJPosX, OBJPosZ, FirstPivotX, FirstPivotZ, SecondPivotYaw, FirstPivotYaw, Plus022, Minus022)
										RotateEntity(n\Collider, EntityPitch(n\Collider, True), SecondPivotYaw + AngleDist(EntityYaw(n\Collider, True), FirstPivotYaw), EntityRoll(n\Collider, True), True)
									Else
										CalculateElevatorOffsetWithoutRotation(OBJPosX, OBJPosZ, FirstPivotX, FirstPivotZ, Plus022, Minus022)
									EndIf
									n\DropSpeed = 0.0
									TeleportEntity(n\Collider, SecondPivotX + ShiftPosX, FPSFactor01 + SecondPivotY + (OBJPosY - FirstPivotY), SecondPivotZ + ShiftPosZ, n\CollRadiusH, True)
								EndIf
							Next
							UpdateNPCs()
							
							For it.Items = Each Items
								OBJPosX = EntityX(it\Collider, True) : OBJPosY = EntityY(it\Collider, True) : OBJPosZ = EntityZ(it\Collider, True)
								If IsInsideElevator(OBJPosX, OBJPosY, OBJPosZ, FirstPivotX, FirstPivotY, FirstPivotZ, Offset)
									If (Not elev\IgnoreRotation)
										CalculateElevatorOffsetWithRotation(OBJPosX, OBJPosZ, FirstPivotX, FirstPivotZ, SecondPivotYaw, FirstPivotYaw, Plus022, Minus022)
										RotateEntity(it\Collider, EntityPitch(it\Collider, True), SecondPivotYaw + AngleDist(EntityYaw(it\Collider, True), FirstPivotYaw), EntityRoll(it\Collider, True), True)
									Else
										CalculateElevatorOffsetWithoutRotation(OBJPosX, OBJPosZ, FirstPivotX, FirstPivotZ, Plus022, Minus022)
									EndIf
									it\DropSpeed = 0.0
									TeleportEntity(it\Collider, SecondPivotX + ShiftPosX, FPSFactor01 + SecondPivotY + (OBJPosY - FirstPivotY), SecondPivotZ + ShiftPosZ, 0.01, True)
								EndIf
							Next
							opttimer\ItemsTimer = 0.0
							UpdateItems()
							
							For de.Decals = Each Decals
								OBJPosX = EntityX(de\OBJ, True) : OBJPosY = EntityY(de\OBJ, True) : OBJPosZ = EntityZ(de\OBJ, True)
								If IsInsideElevator(OBJPosX, OBJPosY, OBJPosZ, FirstPivotX, FirstPivotY, FirstPivotZ, Offset)
									If (Not elev\IgnoreRotation)
										CalculateElevatorOffsetWithRotation(OBJPosX, OBJPosZ, FirstPivotX, FirstPivotZ, SecondPivotYaw, FirstPivotYaw, Plus022, Minus022)
										RotateEntity(de\OBJ, EntityPitch(de\OBJ, True), SecondPivotYaw + AngleDist(EntityYaw(de\OBJ, True), FirstPivotYaw), EntityRoll(de\OBJ, True), True)
									Else
										CalculateElevatorOffsetWithoutRotation(OBJPosX, OBJPosZ, FirstPivotX, FirstPivotZ, Plus022, Minus022)
									EndIf
									TeleportEntity(de\OBJ, SecondPivotX + ShiftPosX, FPSFactor01 + SecondPivotY + (OBJPosY - FirstPivotY), SecondPivotZ + ShiftPosZ, -0.01, True)
								EndIf
							Next
							opttimer\DecalsTimer = 0.0
							UpdateDecals()
							
							OpenCloseDoor(elev\door2, (Not elev\Inside))
							elev\door1\Open = False
							
							UpdateElevatorPanel(elev\door1, ELEVATOR_PANEL_IDLE)
							UpdateElevatorPanel(elev\door2, ELEVATOR_PANEL_IDLE)
							ShiftPosX = 0.0 : ShiftPosZ = 0.0
							PlaySoundEx(snd_I\ElevatorBeepSFX, Camera, elev\FloorPoint, 4.0)
							
							elev\State = 0.0
						EndIf
					Else
						elev\State = elev\State + fps\Factor[0]
						If elev\Inside
							If (Not ChannelPlaying(elev\door2\SoundCHN2))
								elev\door2\SoundCHN2 = PlaySound_Strict(snd_I\ElevatorMoveSFX)
								UpdateElevatorPanel(elev\door2, (elev\ToFloor = UpperFloor))
							EndIf
							me\CameraShake = Sin(Abs(elev\State) / 3.0) * 0.3
						Else
							If InFacility = NullFloor
								If (Not ChannelPlaying(elev\door2\SoundCHN2))
									elev\door2\SoundCHN2 = PlaySoundEx(snd_I\ElevatorMoveFadeInSFX, Camera, elev\FacilityPoint, 6.0)
									UpdateElevatorPanel(elev\door2, (elev\ToFloor = UpperFloor))
								Else
									UpdateSoundOrigin(elev\door2\SoundCHN2, Camera, elev\FacilityPoint, 6.0)
								EndIf
							Else
								If (Not ChannelPlaying(elev\door2\SoundCHN2))
									elev\door2\SoundCHN2 = PlaySoundEx(snd_I\ElevatorMoveFadeOutSFX, Camera, elev\FloorPoint, 6.0)
									UpdateElevatorPanel(elev\door2, (elev\ToFloor = UpperFloor))
								Else
									UpdateSoundOrigin(elev\door2\SoundCHN2, Camera, elev\FloorPoint, 6.0)
								EndIf
							EndIf
						EndIf
						
						If elev\State > 500.0
							elev\door1\Locked = 0
							elev\door2\Locked = 1
							If elev\Inside
								If (Not elev\IgnoreRotation)
									CalculateElevatorOffsetWithRotation(PlayerX, PlayerZ, SecondPivotX, SecondPivotZ, FirstPivotYaw, SecondPivotYaw, Plus022, Minus022)
									RotateEntity(me\Collider, EntityPitch(me\Collider, True), FirstPivotYaw + AngleDist(EntityYaw(me\Collider, True), SecondPivotYaw), EntityRoll(me\Collider, True), True)
								Else
									CalculateElevatorOffsetWithoutRotation(PlayerX, PlayerZ, SecondPivotX, SecondPivotZ, Plus022, Minus022)
								EndIf
								TeleportEntity(me\Collider, FirstPivotX + ShiftPosX, FPSFactor01 + FirstPivotY + (PlayerY - SecondPivotY), FirstPivotZ + ShiftPosZ, 0.3, True)
								me\DropSpeed = 0.0
								opttimer\LightsTimer = 0.0
								UpdateLightVolume()
								opttimer\DoorsTimer = 0.0
								UpdateDoors()
								opttimer\RoomsTimer = 0.0
								UpdateRooms()
								UpdateMouseLook()
								
								elev\door2\SoundCHN = PlaySoundEx(OpenDoorSFX(ELEVATOR_DOOR, Rand(0, 2)), Camera, elev\door2\OBJ)
							EndIf
							
							For n.NPCs = Each NPCs
								OBJPosX = EntityX(n\Collider, True) : OBJPosY = EntityY(n\Collider, True) : OBJPosZ = EntityZ(n\Collider, True)
								If IsInsideElevator(OBJPosX, OBJPosY, OBJPosZ, SecondPivotX, SecondPivotY, SecondPivotZ, Offset)
									If (Not elev\IgnoreRotation)
										CalculateElevatorOffsetWithRotation(OBJPosX, OBJPosZ, SecondPivotX, SecondPivotZ, FirstPivotYaw, SecondPivotYaw, Plus022, Minus022)
										RotateEntity(n\Collider, EntityPitch(n\Collider, True), FirstPivotYaw + AngleDist(EntityYaw(n\Collider, True), SecondPivotYaw), EntityRoll(n\Collider, True), True)
									Else
										CalculateElevatorOffsetWithoutRotation(OBJPosX, OBJPosZ, SecondPivotX, SecondPivotZ, Plus022, Minus022)
									EndIf
									n\DropSpeed = 0.0
									TeleportEntity(n\Collider, FirstPivotX + ShiftPosX, FPSFactor01 + FirstPivotY + (OBJPosY - SecondPivotY), FirstPivotZ + ShiftPosZ, n\CollRadiusH, True)
								EndIf
							Next
							UpdateNPCs()
							
							For it.Items = Each Items
								OBJPosX = EntityX(it\Collider, True) : OBJPosY = EntityY(it\Collider, True) : OBJPosZ = EntityZ(it\Collider, True)
								If IsInsideElevator(OBJPosX, OBJPosY, OBJPosZ, SecondPivotX, SecondPivotY, SecondPivotZ, Offset)
									If (Not elev\IgnoreRotation)
										CalculateElevatorOffsetWithRotation(OBJPosX, OBJPosZ, SecondPivotX, SecondPivotZ, FirstPivotYaw, SecondPivotYaw, Plus022, Minus022)
										RotateEntity(it\Collider, EntityPitch(it\Collider, True), FirstPivotYaw + AngleDist(EntityYaw(it\Collider, True), SecondPivotYaw), EntityRoll(it\Collider, True), True)
									Else
										CalculateElevatorOffsetWithoutRotation(OBJPosX, OBJPosZ, SecondPivotX, SecondPivotZ, Plus022, Minus022)
									EndIf
									it\DropSpeed = 0.0
									TeleportEntity(it\Collider, FirstPivotX + ShiftPosX, FPSFactor01 + FirstPivotY + (OBJPosY - SecondPivotY), FirstPivotZ + ShiftPosZ, 0.01, True)
								EndIf
							Next
							opttimer\ItemsTimer = 0.0
							UpdateItems()
							
							For de.Decals = Each Decals
								OBJPosX = EntityX(de\OBJ, True) : OBJPosY = EntityY(de\OBJ, True) : OBJPosZ = EntityZ(de\OBJ, True)
								If IsInsideElevator(OBJPosX, OBJPosY, OBJPosZ, SecondPivotX, SecondPivotY, SecondPivotZ, Offset)
									If (Not elev\IgnoreRotation)
										CalculateElevatorOffsetWithRotation(OBJPosX, OBJPosZ, SecondPivotX, SecondPivotZ, FirstPivotYaw, SecondPivotYaw, Plus022, Minus022)
										RotateEntity(de\OBJ, EntityPitch(de\OBJ, True), FirstPivotYaw + AngleDist(EntityYaw(de\OBJ, True), SecondPivotYaw), EntityRoll(de\OBJ, True), True)
									Else
										CalculateElevatorOffsetWithoutRotation(OBJPosX, OBJPosZ, SecondPivotX, SecondPivotZ, Plus022, Minus022)
									EndIf
									TeleportEntity(de\OBJ, FirstPivotX + ShiftPosX, FPSFactor01 + FirstPivotY + (OBJPosY - SecondPivotY), FirstPivotZ + ShiftPosZ, -0.01, True)
								EndIf
							Next
							opttimer\DecalsTimer = 0.0
							UpdateDecals()
							
							OpenCloseDoor(elev\door1, (Not elev\Inside))
							elev\door2\Open = False
							
							UpdateElevatorPanel(elev\door1, ELEVATOR_PANEL_IDLE)
							UpdateElevatorPanel(elev\door2, ELEVATOR_PANEL_IDLE)
							ShiftPosX = 0.0 : ShiftPosZ = 0.0
							PlaySoundEx(snd_I\ElevatorBeepSFX, Camera, elev\FacilityPoint, 4.0)
							
							elev\State = 0.0
						EndIf
					EndIf
				EndIf
				UpdateDoorInstances(elev\door1, BUTTON_YELLOW_TEXTURE)
				UpdateDoorInstances(elev\door2, BUTTON_YELLOW_TEXTURE)
			EndIf
		EndIf
	Next
End Function

Function RemoveElevator%(elev.Elevators)
	FreeEntity(elev\FacilityPoint) : elev\FacilityPoint = 0
	FreeEntity(elev\FloorPoint) : elev\FloorPoint = 0
	
	RemoveDoor(elev\door1)
	RemoveDoor(elev\door2)
	
	Delete(elev)
End Function

Type Decals
	Field OBJ%, ID%
	Field Size#, SizeChange#, MaxSize#
	Field Alpha#, AlphaChange#
	Field BlendMode%, FX%
	Field R%, G%, B%
	Field Timer#, LifeTime#
	Field IsDecalOnFloor%
	Field room.Rooms
End Type

Global SCP914Decal.Decals

Type DecalBase
	Field OBJ%, ID%
	Field BlendMode%, FX%
End Type

Function FindDecalBase%(ID%, FX%, BlendMode%)
	Local db.DecalBase
	
	For db.DecalBase = Each DecalBase
		If db\ID = ID And db\FX = FX And db\BlendMode = BlendMode Then Return(db\OBJ)
	Next
	
	db.DecalBase = New DecalBase
	db\OBJ = CreateQuad()
	db\ID = ID
	db\FX = FX
	db\BlendMode = BlendMode
	
	Local State% = DEFERRED_TRANSPARENT
	
	If FX And 1 Then State = State Or DEFERRED_FULLBRIGHT
	
	SetDeferredEntity(db\OBJ, False, DEFERRED_ADDITIVE Or State)
	EntityFX(db\OBJ, FX)
	EntityBlend(db\OBJ, BlendMode)
	EntityAlpha(db\OBJ, 1.0)
	EntityTexture(db\OBJ, de_I\DecalTextureID[ID])
	UpdateEntityMaterial(db\OBJ, DEFERRED_ADDITIVE Or State)
	CreateInstanceHider(db\OBJ)
	
	MaskEntity(db\OBJ, 32)
	Return(db\OBJ)
End Function

Function CreateDecal.Decals(ID%, x#, y#, z#, Pitch#, Yaw#, Roll#, Size# = 1.0, Alpha# = 1.0, FX% = 0, BlendMode% = 1, R% = 0, G% = 0, B% = 0)
	If ID >= MaxDecalTextureIDAmount Lor de_I\DecalTextureID[ID] = 0 Then RuntimeErrorEx(Format(GetLocalString("runerr", "decals"), ID))
	
	Local de.Decals
	
	de.Decals = New Decals
	de\ID = ID
	de\Size = Size
	de\Alpha = Alpha
	de\FX = FX : de\BlendMode = BlendMode
	de\R = R : de\G = G : de\B = B
	de\MaxSize = 1.0
	de\IsDecalOnFloor = (Pitch > 89.0 And Pitch < 91.0)
	
	de\OBJ = CopyInstanced(FindDecalBase(ID, FX, BlendMode))
	PositionEntity(de\OBJ, x, y, z, True)
	ScaleEntity(de\OBJ, Size, Size, 1.0, True)
	RotateEntity(de\OBJ, Pitch, Yaw, Roll, True)
	EntityAlpha(de\OBJ, Alpha)
	If R <> 0 Lor G <> 0 Lor B <> 0 Then EntityColor(de\OBJ, R, G, B)
	ShowEntity(de\OBJ)
	MaskEntity(de\OBJ, 32)
	
	de\room = FindEntityRoom(de\OBJ)
	
	EntityDestructor(de\OBJ, FuncPtr(DecalDestructor))
	
	Return(de)
End Function

Function RemoveDecal%(de.Decals)
	If de = Null Then Return
	
	FreeEntity(de\OBJ)
End Function

Function DecalDestructor%(Entity%)
	Local de.Decals
	
	For de.Decals = Each Decals
		If de\OBJ = Entity
			Delete(de)
			Exit
		EndIf
	Next
End Function

Function UpdateDecals%()
	Local de.Decals
	
	If opttimer\DecalsTimer <= 0.0
		Local HideDist# = PowTwo(GetCameraRangeFar(Camera) * CameraRangeScale)
		
		For de.Decals = Each Decals
			If de\LifeTime > 0.0 Then de\LifeTime = Max(de\LifeTime - 70.0, 5.0)
			If de\LifeTime = 5.0
				RemoveDecal(de)
				Continue
			EndIf
			
			If EntityDistanceSquared(de\OBJ, me\Collider) < HideDist And (de\room = Null Lor de\room\VisibleFromPlayer)
				If EntityHidden(de\OBJ) Then ShowEntity(de\OBJ)
			ElseIf (Not EntityHidden(de\OBJ))
				HideEntity(de\OBJ)
			EndIf
		Next
		opttimer\DecalsTimer = 35.0
	Else
		opttimer\DecalsTimer = opttimer\DecalsTimer - fps\Factor[0]
	EndIf
	
	For de.Decals = Each Decals
		If (Not EntityHidden(de\OBJ))
			Local DecalPosY# = EntityY(de\OBJ, True)
			
			If de\SizeChange <> 0.0
				de\Size = de\Size + (de\SizeChange * fps\Factor[0])
				ScaleEntity(de\OBJ, de\Size, de\Size, 1.0, True)
				
				Select de\ID
					Case DECAL_CORROSIVE_1
						;[Block]
						If de\Timer <= 0.0
							Local Angle# = Rnd(360.0)
							Local Temp# = Rnd(de\Size)
							Local de2.Decals
							
							de2.Decals = CreateDecal(DECAL_CORROSIVE_2, EntityX(de\OBJ, True) + Cos(Angle) * Temp, DecalPosY - 0.0005, EntityZ(de\OBJ, True) + Sin(Angle) * Temp, EntityPitch(de\OBJ, True), EntityYaw(de\OBJ, True), EntityRoll(de\OBJ, True), Rnd(0.1, 0.5))
							EntityParent(de2\OBJ, GetParent(de\OBJ))
							PlaySoundEx(snd_I\DecaySFX[Rand(3)], Camera, de2\OBJ, 10.0, Rnd(0.1, 0.5))
							de\Timer = Rnd(50.0, 100.0)
						Else
							de\Timer = de\Timer - fps\Factor[0]
						EndIf
						;[End Block]
				End Select
				
				If de\Size >= de\MaxSize
					de\SizeChange = 0.0
					de\Size = de\MaxSize
				EndIf
			EndIf
			
			If de\AlphaChange <> 0.0
				de\Alpha = Min(de\Alpha + (fps\Factor[0] * de\AlphaChange), 1.0)
				EntityAlpha(de\OBJ, de\Alpha)
			EndIf
			
			If de\Size <= 0.0 Lor de\Alpha <= 0.0
				RemoveDecal(de)
				Continue
			EndIf
			
			If de\IsDecalOnFloor
				Local Dist# = DistanceSquared(EntityX(me\Collider), EntityX(de\OBJ, True), EntityZ(me\Collider), EntityZ(de\OBJ, True))
				Local ActualSize# = (de\Size * 0.8) * (de\Size * 0.8)
				
				If (Dist < ActualSize) And IsEqual(EntityY(me\Collider) - 0.3, DecalPosY, 0.05)
					Select de\ID
						Case DECAL_CORROSIVE_1
							;[Block]
							If de\FX <> 1
								DecalStep = 1
								me\CurrSpeed = CurveValue(0.0, me\CurrSpeed, Max(100.0 - (Sqr(ActualSize - Dist)) * 15.0, 1.0))
								me\CrouchState = Max(me\CrouchState, (ActualSize - Dist) * 0.5)
							Else
								DustParticleChance = 1
							EndIf
							;[End Block]
						Case DECAL_BLOOD_1, DECAL_BLOOD_2, DECAL_BLOOD_3, DECAL_BLOOD_4, DECAL_BLOOD_5, DECAL_BLOOD_6, DECAL_BLOOD_DRAG_STRAIGHT, DECAL_BLOOD_DRAG_TURN, DECAL_BLOOD_DROP_1, DECAL_BLOOD_DROP_2, DECAL_427, DECAL_WATER, DECAL_999
							;[Block]
							DecalStep = 2
							;[End Block]
					End Select
				EndIf
			EndIf
		EndIf
	Next
End Function

Type SecurityCams
	Field BaseOBJ%, CameraOBJ%, MonitorOBJ%, Pvt%
	Field ScrOBJ%
	Field Screen%, Cam%, ScrOverlay%
	Field Angle#, Turn#, CurrAngle#
	Field State#, PlayerState%
	Field SoundCHN%
	Field InSight% = False
	Field RenderInterval#
	Field room.Rooms
	Field FollowPlayer%
	Field CoffinEffect%
	Field AllowSaving%
	Field Dir%
	Field ScriptedMonitor% = False
	Field ScriptedCamera% = False
	Field FrameTimer%
	Field TexID%
End Type

Function CreateSecurityCam.SecurityCams(room.Rooms, x1#, y1#, z1#, Pitch1#, Screen% = False, x2# = 0.0, y2# = 0.0, z2# = 0.0, Pitch2# = 0.0, Yaw2# = 0.0, Roll2# = 0.0)
	Local sc.SecurityCams
	
	sc.SecurityCams = New SecurityCams
	sc\room = room
	sc\ScriptedCamera = False
	sc\ScriptedMonitor = False
	
	sc\BaseOBJ = CopyEntity(sc_I\CamModelID[CAM_BASE_MODEL])
	ScaleEntity(sc\BaseOBJ, 0.0015, 0.0015, 0.0015)
	PositionEntity(sc\BaseOBJ, x1, y1, z1)
	If room <> Null Then EntityParent(sc\BaseOBJ, room\OBJ)
	HideEntity(sc\BaseOBJ)
	
	sc\CameraOBJ = CopyEntity(sc_I\CamModelID[CAM_HEAD_MODEL])
	ScaleEntity(sc\CameraOBJ, 0.01, 0.01, 0.01)
	RotateEntity(sc\CameraOBJ, Pitch1, 0.0, 0.0)
	HideEntity(sc\CameraOBJ)
	
	sc\Screen = Screen
	If Screen
		sc\AllowSaving = True
		
		sc\RenderInterval = 8.0
		
		Local Scale# = RoomScale * 1.8
		
		sc\ScrOBJ = CreateQuad()
		ScaleEntity(sc\ScrOBJ, MeshWidth(mon_I\MonitorModelID[MONITOR_DEFAULT_MODEL]) * Scale * 0.475, MeshHeight(mon_I\MonitorModelID[MONITOR_DEFAULT_MODEL]) * Scale * 0.475, 1.0)
		PositionEntity(sc\ScrOBJ, x2, y2, z2)
		MoveEntity(sc\ScrOBJ, 0.0, 0.0, -0.01)
		RotateEntity(sc\ScrOBJ, Pitch2, Yaw2, Roll2)
		EntityFX(sc\ScrOBJ, 16)
		If room <> Null Then EntityParent(sc\ScrOBJ, room\OBJ)
		HideEntity(sc\ScrOBJ)
		SetDeferredEntity(sc\ScrOBJ, False, DEFERRED_FULLBRIGHT Or DEFERRED_DISABLEFOG)
		EntityTexture(sc\ScrOBJ, sc_I\ScreenTex)
		EntityColor(sc\ScrOBJ, 200.0, 200.0, 200.0)
		
		sc\ScrOverlay = CreateSprite(sc\ScrOBJ)
		ScaleSprite(sc\ScrOverlay, 1.0, 1.0)
		MoveEntity(sc\ScrOverlay, 0.0, 0.0, -0.005)
		EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[MONITOR_DEFAULT_OVERLAY])
		SpriteViewMode(sc\ScrOverlay, 2)
		EntityFX(sc\ScrOverlay, 1 + 16)
		EntityBlend(sc\ScrOverlay, 3)
		SetDeferredEntity(sc\ScrOverlay, False, DEFERRED_FULLBRIGHT Or DEFERRED_TRANSPARENT)
		HideEntity(sc\ScrOverlay)
		
		sc\MonitorOBJ = CopyEntity(mon_I\MonitorModelID[MONITOR_DEFAULT_MODEL], sc\ScrOBJ)
		ScaleEntity(sc\MonitorOBJ, Scale, Scale, Scale, True)
		
		sc\Cam = CreateCamera()
		CameraViewport(sc\Cam, 0, 0, 512, 512)
		CameraRange(sc\Cam, 0.05, 7.0 * CameraRangeScale)
		CameraZoom(sc\Cam, 0.8)
		If sc\room\RoomTemplate\RoomID <> r_cont1_173_intro
			CameraFogMode(sc\Cam, 1)
			CameraFogRange(sc\Cam, 0.1, 6.0)
		EndIf
		HideEntity(sc\Cam)
	EndIf
	
	Return(sc)
End Function

Function TurnOffSecurityCam%(room.Rooms, TurnOff%)
	Local sc.SecurityCams
	
	For sc.SecurityCams = Each SecurityCams
		If sc\room = room
			If TurnOff
				If sc\Screen
					If sc\CoffinEffect <> 1 Then sc\CoffinEffect = 0
					HideEntity(sc\ScrOverlay)
					HideEntity(sc\ScrOBJ)
					sc\Screen = False
				EndIf
			ElseIf (Not sc\Screen)
				If sc\CoffinEffect = 0 Then sc\CoffinEffect = 2
				ShowEntity(sc\ScrOverlay)
				ShowEntity(sc\ScrOBJ)
				sc\Screen = True
			EndIf
			Exit
		EndIf
	Next
End Function

Function UpdateSecurityCams%()
	If SecondaryLightOn <= 0.1 Then Return
	
	CatchErrors("UpdateSecurityCams()")
	
	; ~ CoffinEffect = 0, not affected by SCP-895
	; ~ CoffinEffect = 1, constantly affected by SCP-895
	; ~ CoffinEffect = 2, SCP-079 can broadcast SCP-895 feed on this screen
	; ~ CoffinEffect = 3, SCP-079 broadcasting SCP-895 feed
	
	Local sc.SecurityCams
	Local HideDist# = PowTwo(Min(fog\HideDistance, fog\FarDist * LightVolume * CameraRangeScale))
	Local DoVisibilityCheck% = ((MilliSec Mod 100) < 20)
	
	For sc.SecurityCams = Each SecurityCams
		Local Close% = False
		
		If sc\room <> Null
			Close = sc\room\VisibleFromPlayer
		Else
			Close = (EntityDistanceSquared(me\Collider, sc\CameraOBJ) < 36.0)
		EndIf
		
		If Close Lor sc = sc_I\CoffinCam
			If sc\FollowPlayer
				If sc\Pvt = 0
					sc\Pvt = CreatePivot(sc\BaseOBJ)
					EntityParent(sc\Pvt, 0) ; ~ Sets position and rotation of the pivot to the cam object
				EndIf
				If DoVisibilityCheck
					If EntityVisible(sc\CameraOBJ, Camera)
						If sc <> sc_I\CoffinCam Then MTFCameraCheckDetected = (MTFCameraCheckTimer > 0.0)
						PointEntity(sc\Pvt, Camera)
					EndIf
				EndIf
				RotateEntity(sc\CameraOBJ, CurveAngle(EntityPitch(sc\Pvt), EntityPitch(sc\CameraOBJ), 75.0), CurveAngle(EntityYaw(sc\Pvt), EntityYaw(sc\CameraOBJ), 75.0), 0.0)
				PositionEntity(sc\CameraOBJ, EntityX(sc\BaseOBJ, True), EntityY(sc\BaseOBJ, True) - 0.083, EntityZ(sc\BaseOBJ, True))
			Else
				If sc\Turn > 0.0
					If (Not sc\Dir)
						sc\CurrAngle = sc\CurrAngle + (0.2 * fps\Factor[0])
						If sc\CurrAngle > sc\Turn * 1.3 Then sc\Dir = True
					Else
						sc\CurrAngle = sc\CurrAngle - (0.2 * fps\Factor[0])
						If sc\CurrAngle < (-sc\Turn) * 1.3 Then sc\Dir = False
					EndIf
				EndIf
				PositionEntity(sc\CameraOBJ, EntityX(sc\BaseOBJ, True), EntityY(sc\BaseOBJ, True) - 0.083, EntityZ(sc\BaseOBJ, True))
				RotateEntity(sc\CameraOBJ, EntityPitch(sc\CameraOBJ), sc\room\Angle + sc\Angle + Clamp(sc\CurrAngle, -sc\Turn, sc\Turn), 0.0)
				
				If sc\Cam <> 0 And sc\InSight
					PositionEntity(sc\Cam, EntityX(sc\CameraOBJ, True), EntityY(sc\CameraOBJ, True), EntityZ(sc\CameraOBJ, True))
					RotateEntity(sc\Cam, EntityPitch(sc\CameraOBJ), EntityYaw(sc\CameraOBJ), 0.0)
					MoveEntity(sc\Cam, 0.0, 0.0, 0.1)
				EndIf
				
				If sc <> sc_I\CoffinCam And DoVisibilityCheck
					If Abs(DeltaYaw(sc\CameraOBJ, Camera)) < 60.0 And EntityVisible(sc\CameraOBJ, Camera)
						If (MilliSec Mod 1350) < 800
							If sc\TexID <> 0
								EntityTexture(sc\CameraOBJ, sc_I\CamTextureID[CAM_HEAD_DEFAULT_TEXTURE])
								UpdateEntityMaterial(sc\CameraOBJ)
								sc\TexID = 0
							EndIf
						Else
							If sc\TexID <> 1
								EntityTexture(sc\CameraOBJ, sc_I\CamTextureID[CAM_HEAD_RED_LIGHT_TEXTURE])
								UpdateEntityMaterial(sc\CameraOBJ)
								sc\TexID = 1
							EndIf
						EndIf
						MTFCameraCheckDetected = (MTFCameraCheckTimer > 0.0)
					EndIf
				EndIf
			EndIf
		EndIf
		
		If Close
			If sc\Screen
				If me\Sanity < -800.0
					me\RestoreSanity = False
					me\Sanity = -1010.0
					msg\DeathMsg = GetLocalString("death", "895")
					If me\VomitTimer < -10.0 Then Kill(False, True, True)
				EndIf
				
				If DoVisibilityCheck
					If EntityDistanceSquared(me\Collider, sc\ScrOBJ) < HideDist
						sc\InSight = (EntityInView(sc\MonitorOBJ, Camera) And (sc\ScriptedMonitor Lor EntityVisible(Camera, sc\ScrOBJ)))
					Else
						sc\InSight = False
					EndIf
				EndIf
				
				If (me\BlinkTimer > -6.0 Lor me\BlinkTimer < -11.0) And sc\InSight
					Local RID% = sc\room\RoomTemplate\RoomID
					
					If RID = r_cont1_205 Lor RID = r_cont1_173_intro Lor RID = r_room2_sl Then sc\CoffinEffect = 0
					
					If sc\State < sc\RenderInterval
						sc\State = sc\State + fps\Factor[0]
					Else
						sc\State = 0.0
					EndIf
					
					Select sc\CoffinEffect
						Case 1, 3
							;[Block]
							If I_714\Using <> 2 And wi\HazmatSuit <> 4 And wi\GasMask <> 4 And (Not chs\NoTarget)
								me\Sanity = me\Sanity - (fps\Factor[0] * (1.0 + (0.2 * SelectedDifficulty\OtherFactors)) / (1.0 + I_714\Using))
								me\RestoreSanity = False
								If SelectedDifficulty\SaveType = DIFFICULTY_SAVE_TYPE_SAVE_ON_SCREENS Then CanSave = 0
								
								Local Value# = Clamp(15000.0 / (-me\Sanity), 20.0, 200.0)
								Local Pvt% = GetDummyPivot(EntityX(Camera), EntityY(Camera), EntityZ(Camera))
								
								PointEntity(Pvt, sc\ScrOBJ)
								RotateEntity(me\Collider, EntityPitch(me\Collider), CurveAngle(EntityYaw(Pvt), EntityYaw(me\Collider), Value), 0.0)
								
								TurnEntity(Pvt, 90.0, 0.0, 0.0)
								CameraPitch = CurveAngle(EntityPitch(Pvt), CameraPitch + 90.0, Value)
								CameraPitch -= 90.0
								
								If me\Sanity < -800.0
									If Rand(3) = 1 Then EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[MONITOR_DEFAULT_OVERLAY])
									If Rand(6) < 5
										EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[Rand(MONITOR_895_OVERLAY_1, MONITOR_895_OVERLAY_11)])
										If sc\PlayerState = 1 Then PlaySound_Strict(snd_I\HorrorSFX[1])
										sc\PlayerState = 2
										sc\SoundCHN = LoopSoundLocal(snd_I\HorrorSFX[4], sc\SoundCHN)
									EndIf
									me\BlurTimer = 1000.0
									If me\VomitTimer = 0.0 Then me\VomitTimer = 1.0
								ElseIf me\Sanity < -500.0
									If Rand(7) = 1 Then EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[MONITOR_DEFAULT_OVERLAY])
									If Rand(50) = 1
										EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[Rand(MONITOR_895_OVERLAY_1, MONITOR_895_OVERLAY_11)])
										If sc\PlayerState <= 0 Then PlaySound_Strict(snd_I\HorrorSFX[0])
										sc\PlayerState = Max(sc\PlayerState, 1)
									EndIf
								ElseIf me\Sanity < -210.0
									If sc\PlayerState = 0
										sc\PlayerState = -1
										EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[Rand(MONITOR_895_OVERLAY_1, MONITOR_895_OVERLAY_11)])
										PlaySound_Strict(snd_I\HorrorSFX[10])
									ElseIf Rand(7) = 1
										EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[MONITOR_DEFAULT_OVERLAY])
									EndIf
								Else
									EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[MONITOR_DEFAULT_OVERLAY])
								EndIf
							Else
								EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[MONITOR_DEFAULT_OVERLAY])
							EndIf
							;[End Block]
						Case 2
							;[Block]
							If sc\PlayerState = 0 Then sc\PlayerState = Rand(50000, 55000) - (20000 * SelectedDifficulty\AggressiveNPCs)
							
							Local Temp% = (MilliSec Mod sc\PlayerState)
							
							If Rand(500 - (480 * (Temp < 600))) = 1
								sc\FrameTimer = (sc\FrameTimer + 1) Mod 6
								EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[MONITOR_079_OVERLAYS_3], sc\FrameTimer)
								UpdateEntityMaterial(sc\ScrOverlay, DEFERRED_FULLBRIGHT Or DEFERRED_TRANSPARENT, sc\FrameTimer)
							EndIf
							If SelectedDifficulty\SaveType = DIFFICULTY_SAVE_TYPE_SAVE_ON_SCREENS
								If Temp < 600 And sc\InSight Then CanSave = 0
							EndIf
							If Temp >= Rand(600)
								EntityTexture(sc\ScrOverlay, mon_I\MonitorOverlayID[MONITOR_DEFAULT_OVERLAY])
							ElseIf (Not ChannelPlaying(sc\SoundCHN))
								sc\SoundCHN = PlaySound_Strict(LoadTempSound("SFX\SCP\079\Broadcast" + Rand(0, 2) + ".ogg"))
								sc\CoffinEffect = 3 : sc\PlayerState = 0
							EndIf
							;[End Block]
					End Select
				EndIf
			EndIf
			If (Not sc\InSight) And (Not sc\ScriptedCamera) Then sc\SoundCHN = LoopSoundEx(snd_I\CameraSFX, sc\SoundCHN, Camera, sc\CameraOBJ, 4.0)
		EndIf
	Next
	
	CatchErrors("Uncaught: UpdateSecurityCams()")
End Function

Function RenderSecurityCams%()
	If SecondaryLightOn <= 0.1 Then Return
	
	CatchErrors("RenderSecurityCams()")
	
	Local sc.SecurityCams
	Local HideDist# = PowTwo(Min(fog\HideDistance, fog\FarDist * LightVolume * CameraRangeScale))
	
	For sc.SecurityCams = Each SecurityCams
		Local Close% = False
		If sc\room <> Null
			Close = sc\room\VisibleFromPlayer
		Else
			Close = (EntityDistanceSquared(me\Collider, sc\CameraOBJ) < 36.0)
		EndIf
		
		If Close
			If sc\Screen
				If (me\BlinkTimer > -6.0 Lor me\BlinkTimer < -11.0) And EntityDistanceSquared(me\Collider, sc\ScrOBJ) < HideDist And sc\InSight
					If sc\room\RoomTemplate\RoomID <> r_cont1_205
						If EntityHidden(sc\ScrOBJ) Then ShowEntity(sc\ScrOBJ)
						If EntityHidden(sc\ScrOverlay) Then ShowEntity(sc\ScrOverlay)
					EndIf
					
					If sc\State >= sc\RenderInterval
						If Rand(5) = 5 Lor sc_I\CoffinCam = Null Lor sc\CoffinEffect <> 3
							RenderDeferred(sc\Cam, 1.0, RENDER_OFFSCREEN)
						Else
							ShowEntity(sc_I\CoffinCam\room\OBJ)
							EntityAlpha(GetChild(sc_I\CoffinCam\room\OBJ, 2), 1.0)
							ShowEntity(sc_I\CoffinCam\Cam)
							
							RenderDeferred(sc_I\CoffinCam\Cam, 1.0, RENDER_OFFSCREEN)
							
							HideEntity(sc_I\CoffinCam\Cam)
							HideEntity(sc_I\CoffinCam\room\OBJ)
						EndIf
						CopyRectStretch(0, 0, TextureWidth(MRTAlbedo), TextureHeight(MRTAlbedo), 0, 0, TextureWidth(sc_I\ScreenTex), TextureHeight(sc_I\ScreenTex), TextureBuffer(MRTAlbedo), TextureBuffer(sc_I\ScreenTex))
					EndIf
				Else
					If (Not EntityHidden(sc\ScrOBJ)) Then HideEntity(sc\ScrOBJ)
					If (Not EntityHidden(sc\ScrOverlay)) Then HideEntity(sc\ScrOverlay)
				EndIf
			EndIf
		EndIf
	Next
	SetBuffer(BackBuffer())
	
	CatchErrors("Uncaught: RenderSecurityCams()")
End Function

Function UpdateMonitorSaving%()
	If SelectedDifficulty\SaveType <> DIFFICULTY_SAVE_TYPE_SAVE_ON_SCREENS Lor InvOpen Lor I_294\Using Lor OtherOpen <> Null Lor d_I\SelectedDoor <> Null Lor SelectedScreen <> Null Lor me\Terminated Lor SecondaryLightOn <= 0.1 Then Return
	If SecondaryLightOn <= 0.1 Then Return
	
	Local sc.SecurityCams
	
	For sc.SecurityCams = Each SecurityCams
		If sc\AllowSaving And sc\Screen
			Local Close% = False
			If sc\room <> Null
				Close = sc\room\VisibleFromPlayer
			Else
				Close = (EntityDistanceSquared(me\Collider, sc\CameraOBJ) < 36.0)
			EndIf
			
			If Close
				If sc\InSight And EntityDistanceSquared(sc\ScrOBJ, Camera) < 1.0 And GrabbedEntity = 0 And d_I\ClosestButton = 0
					HandEntity = sc\MonitorOBJ
					If mo\MouseHit1 Then sc_I\SelectedMonitor = sc
					
					If sc_I\SelectedMonitor = sc
						Local Value# = Clamp(15000.0 / (-me\Sanity), 20.0, 200.0)
						Local Pvt% = GetDummyPivot(EntityX(Camera), EntityY(Camera), EntityZ(Camera))
						
						PointEntity(Pvt, sc\MonitorOBJ)
						RotateEntity(me\Collider, EntityPitch(me\Collider), CurveAngle(EntityYaw(Pvt), EntityYaw(me\Collider), Value), 0.0)
						TurnEntity(Pvt, 90.0, 0.0, 0.0)
						CameraPitch = CurveAngle(EntityPitch(Pvt), CameraPitch + 90.0, Value)
						CameraPitch -= 90.0
					EndIf
				ElseIf sc_I\SelectedMonitor = sc
					sc_I\SelectedMonitor = Null
				EndIf
			ElseIf sc_I\SelectedMonitor = sc
				sc_I\SelectedMonitor = Null
			EndIf
		EndIf
	Next
End Function

Function RemoveSecurityCam%(sc.SecurityCams)
	StopChannel(sc\SoundCHN) : sc\SoundCHN = 0
	If sc\Pvt <> 0 Then FreeEntity(sc\Pvt) : sc\Pvt = 0
	FreeEntity(sc\CameraOBJ) : sc\CameraOBJ = 0
	FreeEntity(sc\BaseOBJ) : sc\BaseOBJ = 0
	If sc\Screen
		FreeEntity(sc\MonitorOBJ) : sc\MonitorOBJ = 0
		FreeEntity(sc\ScrOverlay) : sc\ScrOverlay = 0
		FreeEntity(sc\ScrOBJ) : sc\ScrOBJ = 0
		FreeEntity(sc\Cam) : sc\Cam = 0
	EndIf
	Delete(sc)
End Function

Function UpdateCheckpointMonitors%()
	mon_I\CheckpointMonitorTimer += fps\Factor[0]
	If mon_I\CheckpointMonitorTimer > 100.0 Then mon_I\CheckpointMonitorTimer = 0.0
	
	Local CurrZone% = Min(CurrentZone, 1)
	
	If mon_I\UpdateCheckpoint[CurrZone]
		If mon_I\CheckpointMonitorTimer < 50.0
			If mon_I\CheckpointTextureID[CurrZone] <> 1
				ChangeCheckpointMonitorTexture(mon_I\MonitorModelID[CurrZone + 1], mon_I\MonitorOverlayID[MONITOR_LOCKDOWN_1_OVERLAY], 2)
				mon_I\CheckpointTextureID[CurrZone] = 1
			EndIf
		Else
			If mon_I\CheckpointTextureID[CurrZone] <> 0
				ChangeCheckpointMonitorTexture(mon_I\MonitorModelID[CurrZone + 1], mon_I\MonitorOverlayID[MONITOR_LOCKDOWN_1_OVERLAY], CurrZone)
				mon_I\CheckpointTextureID[CurrZone] = 0
			EndIf
		EndIf
	Else
		If mon_I\CheckpointTextureID[CurrZone] <> 2
			ChangeCheckpointMonitorTexture(mon_I\MonitorModelID[CurrZone + 1], mon_I\MonitorOverlayID[MONITOR_LOCKDOWN_2_OVERLAY], 0)
			mon_I\CheckpointTextureID[CurrZone] = 2
		EndIf
	EndIf
End Function

Function ChangeCheckpointMonitorTexture%(Entity%, CurrTex%, ID%)
	Local SurfCount% = CountSurfaces(Entity)
	Local i%, Surface%, Brush%, Texture%
	
	For i = 2 To SurfCount
		Surface = GetSurface(Entity, i)
		Brush = GetSurfaceBrush(Surface)
		If Brush <> 0
			Texture = GetBrushTexture(Brush, 0)
			If Texture <> 0
				If Lower(StripPath(TextureName(Texture))) <> "monitortexture.jpg"
					BrushTexture(Brush, CurrTex, ID)
					SetDeferredBrush(Brush, -1, ID)
					PaintSurface(Surface, Brush)
					
					FreeTexture(Texture) : Texture = 0
					FreeBrush(Brush) : Brush = 0
					Exit
				EndIf
				FreeTexture(Texture) : Texture = 0
			EndIf
			FreeBrush(Brush) : Brush = 0
		EndIf
	Next
End Function

Type Screens
	Field OBJ%
	Field ImgPath$
	Field Img%, Texture%
	Field ScreenEventID%
	Field State#, State2#
	Field Display096%
	Field FrameTimer%
	Field CurrScreenID%
	Field Nearby%
	Field light.Lights
	Field room.Rooms
End Type

Global SelectedScreen.Screens

Type TempScreens
	Field ImgPath$
	Field x#, y#, z#
	Field Pitch#, Yaw#, Roll#
	Field ScaleX#, ScaleY#, ScaleZ#
	Field RoomTemplate.RoomTemplates
End Type

; ~ Chat Screen ID Constants
;[Block]
Const cs_clickable% = 0
Const cs_attention% = 1
Const cs_009_warning% = 2
Const cs_427% = 3
Const cs_500% = 4
Const cs_714% = 5
Const cs_860% = 6
Const cs_1025% = 7
Const cs_1499% = 8
Const cs_error% = 9
Const cs_ue% = 10
Const cs_logo% = 11
Const cs_reminder% = 12
Const cs_not_clickable% = 13
Const cs_warheads_alpha% = 14
Const cs_warheads_omega% = 15
;[End Block]

Function FindChatScreenEventID%(ChatScreenName$)
	If Instr(ChatScreenName, "chatscreen") <> 0 Then Return(cs_clickable)
	If Instr(ChatScreenName, "reminder") <> 0 Then Return(cs_reminder)
	
	Select ChatScreenName
		Case "screen_attention.png"
			;[Block]
			Return(cs_attention)
			;[End Block]
		Case "screen_009_warning.png"
			;[Block]
			Return(cs_009_warning)
			;[End Block]
		Case "screen_427.png"
			;[Block]
			Return(cs_427)
			;[End Block]
		Case "screen_500.png"
			;[Block]
			Return(cs_500)
			;[End Block]
		Case "screen_714.png"
			;[Block]
			Return(cs_714)
			;[End Block]
		Case "screen_860.png"
			;[Block]
			Return(cs_860)
			;[End Block]
		Case "screen_1025.png"
			;[Block]
			Return(cs_1025)
			;[End Block]
		Case "screen_1499.png"
			;[Block]
			Return(cs_1499)
			;[End Block]
		Case "screen_error.png"
			;[Block]
			Return(cs_error)
			;[End Block]
		Case "screen_UE.png"
			;[Block]
			Return(cs_ue)
			;[End Block]
		Case "screen_logo.png"
			;[Block]
			Return(cs_logo)
			;[End Block]
		Case "screen_warheads.png"
			;[Block]
			Return(cs_warheads_alpha)
			;[End Block]
		Case "screen_warheads(2).png"
			;[Block]
			Return(cs_warheads_omega)
			;[End Block]
		Default
			;[Block]
			Return(cs_not_clickable)
			;[End Block]
	End Select
End Function

Function CreateScreen.Screens(room.Rooms, x#, y#, z#, Pitch#, Yaw#, Roll#, ScaleX#, ScaleY#, ScaleZ#, ImgPath$)
	Local s.Screens
	
	s.Screens = New Screens
	s\OBJ = CopyEntity(misc_I\SaveScreen)
	PositionEntity(s\OBJ, x, y, z, True)
	RotateEntity(s\OBJ, Pitch, Yaw, Roll, True)
	ScaleEntity(s\OBJ, ScaleX, ScaleY, ScaleZ, True)
	EntityPickMode(s\OBJ, True)
	If room <> Null Then EntityParent(s\OBJ, room\OBJ)
	
	s\ScreenEventID = FindChatScreenEventID(ImgPath)
	s\CurrScreenID = 1
	s\ImgPath = "GFX\Map\Screens\" + ImgPath
	s\room = room
	
	SetDeferredEntity(s\OBJ)
	SetScreenTexture(s)
	
	s\light = AddLight(room, x, y, z, DEFERRED_LIGHT_SPOT, 100.0 * LightRangeScale, 220, 220, 220, False, 0.0, False, 160.0)
	s\light\Scattering = 0.0 : s\light\Flickers = False
	RotateEntity(s\light\OBJ, Pitch, Yaw, Roll, True)
	MoveEntity(s\light\OBJ, 0.0, 0.0, 0.005)
	
	Return(s)
End Function

Function SetScreenTexture%(s.Screens)
	Select s\ScreenEventID
		Case cs_attention, cs_error, cs_reminder, cs_427, cs_500, cs_714, cs_860, cs_1025, cs_1499
			;[Block]
			s\Texture = LoadAnimTexture_Strict(s\ImgPath, 1, 1024, 768, 0, 2, DeleteAllTextures)
			;[End Block]
		Case cs_009_warning
			;[Block]
			s\Texture = LoadAnimTexture_Strict(s\ImgPath, 1, 1024, 768, 0, 5, DeleteAllTextures)
			;[End Block]
		Case cs_logo, cs_ue
			;[Block]
			s\Texture = LoadAnimTexture_Strict(s\ImgPath, 1, 1024, 768, 0, 5, DeleteAllTextures)
			;[End Block]
		Case cs_warheads_alpha, cs_warheads_omega
			;[Block]
			s\Texture = LoadAnimTexture_Strict(s\ImgPath, 1, 1024, 768, 0, 4, DeleteAllTextures)
			;[End Block]
		Default
			;[Block]
			s\Texture = LoadTexture_Strict(s\ImgPath, 1, DeleteAllTextures)
			;[End Block]
	End Select
	EntityTexture(s\OBJ, s\Texture, 0)
	UpdateEntityMaterial(s\OBJ)
End Function

Function UpdateScreens%()
	Local s.Screens, e.Events
	Local CurrentFrame%, LeverID%, BaseFrame%
	
	opttimer\ScreensTimer = opttimer\ScreensTimer - fps\Factor[0]
	If opttimer\ScreensTimer <= 0.0
		For s.Screens = Each Screens
			s\Nearby = (EntityDistanceSquared(s\OBJ, me\Collider) <= (fog\FarDist * LightVolume) * (fog\FarDist * LightVolume))
		Next
		opttimer\ScreensTimer = 70.0
	EndIf
	
	For s.Screens = Each Screens
		If s\room = Null Lor s\room\VisibleFromPlayer
			If SecondaryLightOn > 0.1
				If s\Nearby
					Select s\ScreenEventID
						Case cs_clickable
							;[Block]
							If s\State > 0.0
								s\State = s\State - fps\Factor[0]
								If s\State < 70.0 * 6.0
									If s\CurrScreenID <> 3
										EntityTexture(s\OBJ, mon_I\MonitorOverlayID[MONITOR_096_OVERLAY])
										UpdateEntityMaterial(s\OBJ)
										s\CurrScreenID = 3
									EndIf
									If EntityInView(s\OBJ, Camera) And EntityVisible(s\OBJ, Camera)
										If wi\SCRAMBLE = 0
											If (Not EntityHidden(wi\SCRAMBLESpriteScreen)) Then HideEntity(wi\SCRAMBLESpriteScreen)
											If (me\BlinkTimer < -16.0 Lor me\BlinkTimer > -6.0) And I_1025\FineState[5] = 0.0 And (Not wi\IsNVGBlinking) And (Not chs\NoTarget)
												If n_I\Curr096\State < 2.0
													PlaySound_Strict(LoadTempSound("SFX\SCP\096\Triggered.ogg"), True)
													
													S2IMapErase(UnlockedAchievements, "096")
													
													me\CurrCameraZoom = 10.0
													
													If n_I\Curr096\Frame >= 422.0 Then SetNPCFrame(n_I\Curr096, 677.0)
													
													StopStream_Strict(n_I\Curr096\SoundCHN) : n_I\Curr096\SoundCHN = 0 : n_I\Curr096\SoundCHN_IsStream = False
													n_I\Curr096\Sound = 0
													
													n_I\Curr096\State = 2.0
												EndIf
											EndIf
										Else
											If wi\NVGPower > 0
												SCRAMBLECHN = LoopSoundLocal(snd_I\SCRAMBLESFX, SCRAMBLECHN)
												If EntityHidden(wi\SCRAMBLESpriteScreen) Then ShowEntity(wi\SCRAMBLESpriteScreen)
												ScaleSprite(wi\SCRAMBLESpriteScreen, Rnd(0.04, 0.05), Rnd(0.05, 0.06))
												PositionEntity(wi\SCRAMBLESpriteScreen, EntityX(s\OBJ, True) + Rnd(-0.025, 0.025), EntityY(s\OBJ, True) + Rnd(-0.025, 0.025) + 0.05, EntityZ(s\OBJ, True) + Rnd(-0.025, 0.025), True)
											Else
												If (Not EntityHidden(wi\SCRAMBLESpriteScreen)) Then HideEntity(wi\SCRAMBLESpriteScreen)
												If ChannelPlaying(SCRAMBLECHN) Then StopChannel(SCRAMBLECHN) : SCRAMBLECHN = 0
											EndIf
										EndIf
									Else
										If (Not EntityHidden(wi\SCRAMBLESpriteScreen)) Then HideEntity(wi\SCRAMBLESpriteScreen)
										If ChannelPlaying(SCRAMBLECHN) Then StopChannel(SCRAMBLECHN) : SCRAMBLECHN = 0
									EndIf
								ElseIf Rand(20) < 3
									If s\CurrScreenID <> 1
										EntityTexture(s\OBJ, s\Texture)
										UpdateEntityMaterial(s\OBJ)
										s\CurrScreenID = 1
									EndIf
								Else
									If s\CurrScreenID <> 2
										s\FrameTimer = (s\FrameTimer + 1) Mod 6
										EntityTexture(s\OBJ, mon_I\MonitorOverlayID[MONITOR_079_OVERLAYS_3], s\FrameTimer)
										UpdateEntityMaterial(s\OBJ, -1, s\FrameTimer)
										s\CurrScreenID = 2
									EndIf
								EndIf
								Continue
							Else
								If (Not EntityHidden(wi\SCRAMBLESpriteScreen)) Then HideEntity(wi\SCRAMBLESpriteScreen)
								If ChannelPlaying(SCRAMBLECHN) Then StopChannel(SCRAMBLECHN) : SCRAMBLECHN = 0
								If s\CurrScreenID <> 1
									EntityTexture(s\OBJ, s\Texture)
									UpdateEntityMaterial(s\OBJ)
									s\CurrScreenID = 1
								EndIf
								s\State2 = Max(s\State2 - fps\Factor[0], 0.0)
								If Rand(3000 - (1200 * (Not RemoteDoorOn)) - (1200 * SelectedDifficulty\AggressiveNPCs)) = 1 And s\State2 <= 0.0
									If s\Display096
										If EntityInView(s\OBJ, Camera) And EntityVisible(s\OBJ, Camera)
											PlaySound_Strict(LoadTempSound("SFX\SCP\079\Broadcast" + Rand(0, 2) + ".ogg"))
											s\State = 70.0 * Rnd(8.0, 8.8)
											s\State2 = 70.0 * 6.0
										EndIf
									EndIf
								EndIf
								If InteractObject(s\OBJ, 1.0, 2)
									SelectedScreen = s
									s\Img = ResizeImageEx(LoadImage_Strict(s\ImgPath), MenuScale, MenuScale)
									PlaySound_Strict(ButtonSFX[Rand(0, 2)])
									mo\MouseUp1 = False
									SelectedItem = Null
									Exit
								EndIf
							EndIf
							;[End Block]
						Case cs_attention, cs_error, cs_427, cs_500, cs_714, cs_860, cs_1025, cs_1499
							;[Block]
							If (MilliSec Mod 1500) < 800
								If s\CurrScreenID <> 1
									EntityTexture(s\OBJ, s\Texture, 0)
									UpdateEntityMaterial(s\OBJ, -1, 0)
									s\CurrScreenID = 1
								EndIf
							Else
								If s\CurrScreenID <> 2
									EntityTexture(s\OBJ, s\Texture, 1)
									UpdateEntityMaterial(s\OBJ, -1, 1)
									PlaySoundEx(LoadTempSound("SFX\Alarm\AlarmShort.ogg"), Camera, s\OBJ, 1.5, 0.1)
									s\CurrScreenID = 2
								EndIf
							EndIf
							;[End Block]
						Case cs_009_warning
							;[Block]
							For e.Events = Each Events
								If e\room = s\room
									If e\EventState = 0.0
										If s\CurrScreenID <> 1
											EntityTexture(s\OBJ, s\Texture, 0)
											UpdateEntityMaterial(s\OBJ, -1, 0)
											s\CurrScreenID = 1
										EndIf
									ElseIf e\EventState > 70.0 * 30.0
										If s\CurrScreenID <> 2
											EntityTexture(s\OBJ, s\Texture, 1)
											UpdateEntityMaterial(s\OBJ, -1, 1)
											s\CurrScreenID = 2
										EndIf
									ElseIf e\EventState > 70.0 * 10.0
										If s\CurrScreenID <> 3
											EntityTexture(s\OBJ, s\Texture, 2)
											UpdateEntityMaterial(s\OBJ, -1, 2)
											s\CurrScreenID = 3
										EndIf
									ElseIf e\EventState > 70.0
										If s\CurrScreenID <> 4
											EntityTexture(s\OBJ, s\Texture, 3)
											UpdateEntityMaterial(s\OBJ, -1, 3)
											s\CurrScreenID = 4
										EndIf
									ElseIf e\EventState = 66.0
										If s\CurrScreenID <> 5
											EntityTexture(s\OBJ, s\Texture, 4)
											UpdateEntityMaterial(s\OBJ, -1, 4)
											s\CurrScreenID = 5
										EndIf
									EndIf
									Exit
								EndIf
							Next
							;[End Block]
						Case cs_logo, cs_ue
							;[Block]
							s\CurrScreenID = 1
							
							s\State = s\State + fps\Factor[0]
							If s\State > 70.0 * 2.0
								s\FrameTimer = (s\FrameTimer + 1) Mod 8
								
								If (s\FrameTimer Mod 2) = 0
									CurrentFrame = 0
								Else
									CurrentFrame = (s\FrameTimer + 1) / 2
								EndIf
								
								EntityTexture(s\OBJ, s\Texture, CurrentFrame)
								UpdateEntityMaterial(s\OBJ, -1, CurrentFrame)
								s\State = 0.0
							EndIf
							;[End Block]
						Case cs_reminder
							;[Block]
							If (MilliSec Mod 1000) < 500
								If s\CurrScreenID <> 1
									EntityTexture(s\OBJ, s\Texture, 0)
									UpdateEntityMaterial(s\OBJ, -1, 0)
									s\CurrScreenID = 1
								EndIf
							Else
								If s\CurrScreenID <> 2
									EntityTexture(s\OBJ, s\Texture, 1)
									UpdateEntityMaterial(s\OBJ, -1, 1)
									s\CurrScreenID = 2
								EndIf
							EndIf
							;[End Block]
						Case cs_warheads_alpha, cs_warheads_omega
							;[Block]
							If s\ScreenEventID = cs_warheads_alpha
								LeverID = 0
							Else
								LeverID = 1
							EndIf
							
							BaseFrame = 0
							If EntityPitch(s\room\RoomLevers[LeverID]\OBJ, True) > 0.0 Then BaseFrame = 2
							
							If (MilliSec Mod 1500) < 800
								CurrentFrame = BaseFrame
							Else
								CurrentFrame = BaseFrame + 1
							EndIf
							
							If s\CurrScreenID <> CurrentFrame + 1
								EntityTexture(s\OBJ, s\Texture, CurrentFrame)
								UpdateEntityMaterial(s\OBJ, -1, CurrentFrame)
								s\CurrScreenID = CurrentFrame + 1
							EndIf
							;[End Block]
						Case cs_not_clickable
							;[Block]
							; ~ Cannot interact with
							If s\CurrScreenID <> 1
								EntityTexture(s\OBJ, s\Texture)
								UpdateEntityMaterial(s\OBJ)
								s\CurrScreenID = 1
							EndIf
							;[End Block]
					End Select
				EndIf
			Else
				If s\CurrScreenID <> 0
					DeselectScreen()
					EntityTexture(s\OBJ, mon_I\MonitorOverlayID[MONITOR_LOCKDOWN_2_OVERLAY], 0)
					UpdateEntityMaterial(s\OBJ)
					s\CurrScreenID = 0
				EndIf
			EndIf
		EndIf
	Next
End Function

Function DeselectScreen%()
	If SelectedScreen <> Null
		FreeImage(SelectedScreen\Img) : SelectedScreen\Img = 0
		SelectedScreen = Null
	EndIf
	mo\MouseUp1 = False
End Function

Function RemoveScreen%(s.Screens)
	FreeEntity(s\OBJ) : s\OBJ = 0
	DeleteSingleTextureEntryFromCache(s\Texture) : s\Texture = 0
	If s\Img <> 0 Then FreeImage(s\Img) : s\Img = 0
	If s\light <> Null Then RemoveLight(s\light)
	Delete(s)
End Function

Type Levers
	Field OBJ%, BaseOBJ%
	Field room.Rooms
End Type

Function CreateLever.Levers(room.Rooms, x#, y#, z#, Rotation# = 0.0, TurnedOn% = False)
	Local lvr.Levers
	
	lvr.Levers = New Levers
	
	lvr\room = room
	
	lvr\BaseOBJ = CopyEntity(lvr_I\LeverModelID[LEVER_BASE_MODEL])
	ScaleEntity(lvr\BaseOBJ, 0.036, 0.036, 0.036)
	PositionEntity(lvr\BaseOBJ, x, y, z, True)
	EntityParent(lvr\BaseOBJ, room\OBJ)
	RotateEntity(lvr\BaseOBJ, 0.0, Rotation, 0.0)
	
	lvr\OBJ = CopyEntity(lvr_I\LeverModelID[LEVER_HANDLE_MODEL])
	ScaleEntity(lvr\OBJ, 0.036, 0.036, 0.036)
	PositionEntity(lvr\OBJ, x, y, z, True)
	EntityParent(lvr\OBJ, room\OBJ)
	RotateEntity(lvr\OBJ, 80.0 + (-160.0 * TurnedOn), Rotation - 180.0, 0.0)
	EntityRadius(lvr\OBJ, 0.1)
	EntityPickMode(lvr\OBJ, True, False)
	
	Return(lvr)
End Function

Function UpdateLever%(OBJ%, Locked% = False, MaxValue# = 80.0, MinValue# = -80.0)
	Local MidValue# = (MaxValue + MinValue) * 0.5
	Local RefValue#
	Local Dist# = EntityDistanceSquared(Camera, OBJ)
	
	If Dist < 4.0
		Local PrevValue# = EntityPitch(OBJ)
		
		If Dist <= 0.64 And (Not Locked)
			If EntityPick(Camera, 0.8) = OBJ
				If EntityVisible(Camera, OBJ)
					HandEntity = OBJ
					If mo\MouseHit1 Lor mo\MouseDown1 Then GrabbedEntity = OBJ
				EndIf
			EndIf
			
			If GrabbedEntity = OBJ
				HandEntity = OBJ
				RotateEntity(GrabbedEntity, Clamp(EntityPitch(OBJ) + Clamp(mo\Mouse_Y_Speed_1 * 8.0, -30.0, 30.0), MinValue, MaxValue), EntityYaw(OBJ), 0.0)
				DrawArrowIcon[0] = True
				DrawArrowIcon[2] = True
			EndIf
		Else
			GrabbedEntity = 0
		EndIf
		If GrabbedEntity = 0 Lor Dist > 0.64
			Local Temp% = (EntityPitch(OBJ, True) > MidValue)
			
			RotateEntity(OBJ, CurveValue(MaxValue * Temp + MinValue * (Not Temp), EntityPitch(OBJ), 10.0), EntityYaw(OBJ), 0.0)
		EndIf
		RefValue = EntityPitch(OBJ, True)
		
		Local HiThresh# = MaxValue - 5.0
		Local LoThresh# = MinValue + 5.0
		
		If RefValue > HiThresh
			If PrevValue <= HiThresh Then PlaySoundEx(snd_I\LeverSFX, Camera, OBJ, 2.0)
		ElseIf RefValue < LoThresh
			If PrevValue >= LoThresh Then PlaySoundEx(snd_I\LeverSFX, Camera, OBJ, 2.0)
		EndIf
	Else
		RefValue = EntityPitch(OBJ, True)
	EndIf
	
	Return(Not (RefValue > MidValue))
End Function

Function RemoveLever(lvr.Levers)
	FreeEntity(lvr\OBJ) : lvr\OBJ = 0
	FreeEntity(lvr\BaseOBJ) : lvr\BaseOBJ = 0
	Delete(lvr)
End Function

Function UpdateRedLight%(l.Lights, Value1#, Value2#)
	If (MilliSec Mod Value1) < Value2
		If EntityHidden(l\OBJ) Then ShowEntity(l\OBJ)
	ElseIf (Not EntityHidden(l\OBJ))
		HideEntity(l\OBJ)
	EndIf
End Function

Function CreateCustomCenter%(room.Rooms, x#, z#)
	room\RoomCenter = CreatePivot()
	PositionEntity(room\RoomCenter, x, 0.0, z)
	EntityParent(room\RoomCenter, room\OBJ)
End Function

Include "Source Code\Map_Rooms_Core.bb"

Function ResetRender%()
	Local it.Items, n.NPCs
	
	opttimer\LightsTimer = 0.0
	opttimer\RoomsTimer = 0.0
	opttimer\DoorsTimer = 0.0
	opttimer\ItemsTimer = 0.0
	opttimer\ScreensTimer = 0.0
	opttimer\CoolerTimer = 0.0
	
	UpdateLightVolume()
	UpdateLights()
	UpdateDoors()
	UpdateDecals()
	UpdateRooms()
	If PlayerRoom <> Null
		If (Not (PlayerRoom\RoomTemplate\RoomID = r_dimension_1499 Lor PlayerRoom\RoomTemplate\RoomID = r_dimension_106 Lor IsInsideForest Lor PlayerRoom\RoomTemplate\RoomID = r_cont1_173_intro Lor IsPlayerOutsideFacility()))
			UpdateRoomAdjacency()
		EndIf
	EndIf
	UpdateRoomsVisibilityFromPlayer()
	For it.Items = Each Items
		it\DropSpeed = 0.0
		it\RaycastTimer = 15.0
		it\room = Null
	Next
	UpdateItems()
	For n.NPCs = Each NPCs
		n\AnimTimer = 0.0
		n\DropSpeed = 0.0
	Next
	UpdateNPCs()
	me\DropSpeed = 0.0
	ShouldEntitiesFall = False
End Function

Function TeleportToRoom%(r.Rooms)
	PlayerRoom = r
	ResetRender()
End Function

Function HideRoomsNoColl%(room.Rooms)
	Local p.Props, d.Doors, sc.SecurityCams, lvr.Levers, s.Screens
	Local i%
	
	If (Not EntityHidden(room\OBJ))
		For p.Props = Each Props
			If p\room = room Then HideEntity(p\OBJ)
		Next
		
		For d.Doors = Each Doors
			If d\room = room
				HideEntity(d\OBJ)
				If d\OBJ2 <> 0 Then HideEntity(d\OBJ2)
				For i = 0 To 1
					If d\Buttons[i] <> 0 Then HideEntity(d\Buttons[i])
					If d\ElevatorPanel[i] <> 0 Then HideEntity(d\ElevatorPanel[i])
				Next
				HideEntity(d\FrameOBJ)
			EndIf
		Next
		
		For sc.SecurityCams = Each SecurityCams
			If sc\room = room
				If sc\MonitorOBJ <> 0
					If (Not sc\ScriptedMonitor) Then HideEntity(sc\MonitorOBJ)
				EndIf
				If (Not sc\ScriptedCamera)
					HideEntity(sc\CameraOBJ)
					HideEntity(sc\BaseOBJ)
				EndIf
			EndIf
		Next
		
		For lvr.Levers = Each Levers
			If lvr\room = room
				HideEntity(lvr\OBJ)
				HideEntity(lvr\BaseOBJ)
			EndIf
		Next
		
		For s.Screens = Each Screens
			If s\room = room Then HideEntity(s\OBJ)
		Next
		
		For i = 0 To MaxRoomObjects - 1
			If room\Objects[i] <> 0
				If (Not room\ScriptedObject[i]) Then HideEntity(room\Objects[i])
			EndIf
		Next
		
		If room\VariantOBJ <> 0 Then HideEntity(room\VariantOBJ)
		HideEntity(room\OBJ)
		Return(True)
	EndIf
	Return(False)
End Function

Function ShowRoomsNoColl%(room.Rooms)
	Local i%
	Local p.Props, d.Doors, sc.SecurityCams, lvr.Levers, s.Screens
	
	If EntityHidden(room\OBJ)
		For p.Props = Each Props
			If p\room = room Then ShowEntity(p\OBJ)
		Next
		
		For d.Doors = Each Doors
			If d\room = room
				ShowEntity(d\OBJ)
				If d\OBJ2 <> 0 Then ShowEntity(d\OBJ2)
				For i = 0 To 1
					If d\Buttons[i] <> 0 Then ShowEntity(d\Buttons[i])
					If d\ElevatorPanel[i] <> 0 Then ShowEntity(d\ElevatorPanel[i])
				Next
				ShowEntity(d\FrameOBJ)
			EndIf
		Next
		
		For sc.SecurityCams = Each SecurityCams
			If sc\room = room
				If sc\MonitorOBJ <> 0
					If (Not sc\ScriptedMonitor) Then ShowEntity(sc\MonitorOBJ)
				EndIf
				If (Not sc\ScriptedCamera)
					ShowEntity(sc\CameraOBJ)
					ShowEntity(sc\BaseOBJ)
				EndIf
			EndIf
		Next
		
		For lvr.Levers = Each Levers
			If lvr\room = room
				ShowEntity(lvr\OBJ)
				ShowEntity(lvr\BaseOBJ)
			EndIf
		Next
		
		For s.Screens = Each Screens
			If s\room = room Then ShowEntity(s\OBJ)
		Next
		
		For i = 0 To MaxRoomObjects - 1
			If room\Objects[i] <> 0
				If (Not room\ScriptedObject[i]) Then ShowEntity(room\Objects[i])
			EndIf
		Next
		
		ShowEntity(room\OBJ)
		If room\VariantOBJ <> 0 Then ShowEntity(room\VariantOBJ)
		Return(True)
	EndIf
	Return(False)
End Function

Function HideRoomsColl%(room.Rooms)
	Local i%
	Local p.Props, d.Doors, sc.SecurityCams, lvr.Levers, s.Screens
	
	If (Not room\HiddenAlpha)
		For p.Props = Each Props
			If p\room = room Then EntityAlpha(p\OBJ, 0.0)
		Next
		
		For d.Doors = Each Doors
			If d\room = room Then SetDoorVisibility(d, 0.0)
		Next
		
		; ~ Hide it anyway because the player/NPC cannot interact with it
		For sc.SecurityCams = Each SecurityCams
			If sc\room = room
				If sc\MonitorOBJ <> 0
					If (Not sc\ScriptedMonitor)
						HideEntity(sc\MonitorOBJ)
						EntityAlpha(sc\MonitorOBJ, 0.0)
						EntityAlpha(sc\ScrOBJ, 0.0)
						EntityAlpha(sc\ScrOverlay, 0.0)
					EndIf
				EndIf
				If (Not sc\ScriptedCamera)
					HideEntity(sc\CameraOBJ)
					HideEntity(sc\BaseOBJ)
					EntityAlpha(sc\CameraOBJ, 0.0)
					EntityAlpha(sc\BaseOBJ, 0.0)
				EndIf
			EndIf
		Next
		
		; ~ Hide it anyway because the player/NPC cannot interact with it
		For lvr.Levers = Each Levers
			If lvr\room = room
				HideEntity(lvr\OBJ)
				HideEntity(lvr\BaseOBJ)
				EntityAlpha(lvr\OBJ, 0.0)
				EntityAlpha(lvr\BaseOBJ, 0.0)
			EndIf
		Next
		
		; ~ Hide it anyway because the player/NPC cannot interact with it
		For s.Screens = Each Screens
			If s\room = room
				HideEntity(s\OBJ)
				EntityAlpha(s\OBJ, 0.0)
			EndIf
		Next
		
		; ~ Hide it anyway because the player/NPC cannot interact with it
		For i = 0 To MaxRoomObjects - 1
			If room\Objects[i] <> 0
				If (Not room\ScriptedObject[i])
					HideEntity(room\Objects[i])
					If EntityClass(room\Objects[i]) <> "Pivot"
						room\PrevObjectAlpha[i] = GetEntityAlpha(room\Objects[i])
						room\PrevObjectAlphaActivated[i] = True
						EntityAlpha(room\Objects[i], 0.0)
					EndIf
				EndIf
			EndIf
		Next
		
		If room\VariantOBJ <> 0 Then EntityAlpha(GetChild(room\VariantOBJ, 2), 0.0)
		EntityAlpha(GetChild(room\OBJ, 2), 0.0)
		room\HiddenAlpha = True
		Return(True)
	EndIf
	Return(False)
End Function

Function ShowRoomsColl%(room.Rooms)
	Local i%
	Local p.Props, d.Doors, sc.SecurityCams, lvr.Levers, s.Screens
	
	If room\HiddenAlpha
		For p.Props = Each Props
			If p\room = room Then EntityAlpha(p\OBJ, 1.0)
		Next
		
		For d.Doors = Each Doors
			If d\room = room Then SetDoorVisibility(d, 1.0)
		Next
		
		For sc.SecurityCams = Each SecurityCams
			If sc\room = room
				If sc\MonitorOBJ <> 0
					If (Not sc\ScriptedMonitor)
						ShowEntity(sc\MonitorOBJ)
						EntityAlpha(sc\MonitorOBJ, 1.0)
						EntityAlpha(sc\ScrOBJ, 1.0)
						EntityAlpha(sc\ScrOverlay, 1.0)
					EndIf
				EndIf
				If (Not sc\ScriptedCamera)
					ShowEntity(sc\CameraOBJ)
					ShowEntity(sc\BaseOBJ)
					EntityAlpha(sc\CameraOBJ, 1.0)
					EntityAlpha(sc\BaseOBJ, 1.0)
				EndIf
			EndIf
		Next
		
		For lvr.Levers = Each Levers
			If lvr\room = room
				ShowEntity(lvr\OBJ)
				ShowEntity(lvr\BaseOBJ)
				EntityAlpha(lvr\OBJ, 1.0)
				EntityAlpha(lvr\BaseOBJ, 1.0)
			EndIf
		Next
		
		For s.Screens = Each Screens
			If s\room = room
				ShowEntity(s\OBJ)
				EntityAlpha(s\OBJ, 1.0)
			EndIf
		Next
		
		For i = 0 To MaxRoomObjects - 1
			If room\Objects[i] <> 0
				If (Not room\ScriptedObject[i]) 
					ShowEntity(room\Objects[i])
					If room\PrevObjectAlphaActivated[i] And EntityClass(room\Objects[i]) <> "Pivot" Then EntityAlpha(room\Objects[i], room\PrevObjectAlpha[i])
				EndIf
			EndIf
		Next
		
		If room\VariantOBJ <> 0 Then EntityAlpha(GetChild(room\VariantOBJ, 2), 1.0)
		CaptureEntity(room\OBJ)
		EntityAlpha(GetChild(room\OBJ, 2), 1.0)
		room\HiddenAlpha = False
		Return(True)
	EndIf
	Return(False)
End Function

Function ShowRoomDoors%(room.Rooms)
	Local i%
	
	For i = 0 To MaxRoomAdjacents - 1
		If room\AdjDoor[i] <> Null Then SetDoorVisibility(room\AdjDoor[i], 1.0)
	Next
End Function

Function HideRoomDoors%(room.Rooms)
	Local i%
	
	For i = 0 To MaxRoomAdjacents - 1
		If room\AdjDoor[i] <> Null Then SetDoorVisibility(room\AdjDoor[i], 0.0)
	Next
End Function

Function SetDoorVisibility%(d.Doors, Alpha#)
	If IsEqual(GetEntityAlpha(d\OBJ), Alpha, 0.001) Then Return
	
	Local i%
	
	EntityAlpha(d\OBJ, Alpha)
	If d\OBJ2 <> 0 Then EntityAlpha(d\OBJ2, Alpha)
	For i = 0 To 1
		If d\Buttons[i] <> 0 And (Not d\HasOneSide)
			EntityAlpha(d\Buttons[i], Alpha)
			If Alpha > 0.0
				ShowEntityChildren(d\Buttons[i])
			Else
				HideEntityChildren(d\Buttons[i])
			EndIf
		EndIf
		If d\ElevatorPanel[i] <> 0 Then EntityAlpha(d\ElevatorPanel[i], Alpha)
	Next
	If d\DoorType <> FENCE_DOOR Then EntityAlpha(d\FrameOBJ, Alpha)
End Function

Function IsRoomVisible%(r.Rooms)
	Return(Not (EntityHidden(r\OBJ) Lor r\HiddenAlpha))
End Function

Function UpdateRooms%()
	If InFacility <> NullFloor Then Return
	
	CatchErrors("UpdateRooms()")
	
	Local i%, r.Rooms
	Local PlayerX# = EntityX(me\Collider, True)
	Local PlayerY# = EntityY(me\Collider, True)
	Local PlayerZ# = EntityZ(me\Collider, True)
	
	; ~ The reason why it is like this:
	; ~ When the map gets spawned by a seed, it starts from LCZ to HCZ to EZ (bottom to top)
	; ~ A map loaded by the map creator starts from EZ to HCZ to LCZ (top to bottom) and that's why this little code thing with the (SelectedCustomMap = Null) needs to be there - ENDSHN
	Local ZoneTransition0% = I_Zone\Transition[0] - 1; - (SelectedCustomMap = Null)
	Local ZoneTransition1% = I_Zone\Transition[1] - 1; - (SelectedCustomMap = Null)
	Local TransitionVal# = PlayerZ / RoomSpacing
	
	CurrentZone = 0
	If TransitionVal < ZoneTransition1
		CurrentZone = 2
	ElseIf TransitionVal >= ZoneTransition1 And TransitionVal < ZoneTransition0
		CurrentZone = 1
	EndIf
	
	opttimer\RoomsTimer = opttimer\RoomsTimer - fps\Factor[0]
	If opttimer\RoomsTimer <= 0.0
		For r.Rooms = Each Rooms
			r\Dist = Max(Max(Abs(r\x - PlayerX), Abs(r\z - PlayerZ)), Abs(r\y - PlayerY))
			
			If IsInsideBox(me\Collider, r\BoundingBox) Then PlayerRoom = r
			
			Local Hide% = True
			
			If r = PlayerRoom Lor IsRoomAdjacent(PlayerRoom, r) Then Hide = False
			If Hide
				For i = 0 To MaxRoomAdjacents - 1
					If IsRoomAdjacent(PlayerRoom\Adjacent[i], r)
						Hide = False
						Exit
					EndIf
				Next
			EndIf
			
			If Hide
				HideRoomsNoColl(r)
			Else
				ShowRoomsNoColl(r)
			EndIf
		Next
		opttimer\RoomsTimer = 17.5
	EndIf
	
	CurrMapGrid\Found[Floor(EntityX(PlayerRoom\OBJ) / RoomSpacing) + (Floor(EntityZ(PlayerRoom\OBJ) / RoomSpacing) * MapGridSize)] = MapGrid_Tile
	PlayerRoom\Found = True
	
	CatchErrors("Uncaught: UpdateRooms()")
End Function

Global AdjList.Rooms[16]
Global VisibleRooms.Rooms[8]
Global VisibleCount% = 0

Function UpdateRoomsVisibilityFromPlayer%()
	Local r.Rooms
	
	For r.Rooms = Each Rooms
		If EntityHidden(r\OBJ)
			r\VisibleFromPlayer = False
		Else
			r\VisibleFromPlayer = IsVisibleFromRoom(r, PlayerRoom)
		EndIf
	Next
End Function

Function UpdateRoomAdjacency%()
	If InFacility <> NullFloor Then Return
	
	Local IsInside% = IsInsideBox(me\Collider, PlayerRoom\BoundingBox)
	Local PlayerY# = EntityY(me\Collider, True)
	Local i%, j%
	
	VisibleCount = 0
	AddRoomToList(PlayerRoom)
	
	For i = 0 To MaxRoomAdjacents - 1
		Local neighbor.Rooms = PlayerRoom\Adjacent[i]
		Local door.Doors = PlayerRoom\AdjDoor[i]
		
		If neighbor <> Null And (door = Null Lor (door\OpenState > 0.0 And (EntityInView(door\FrameOBJ, Camera) Lor (Not IsInside)) And PlayerY > -8.0 And PlayerY < 8.0))
			AddRoomToList(neighbor)
			
			Local dX# = neighbor\x - PlayerRoom\x
			Local dY# = neighbor\y - PlayerRoom\y
			
			For j = 0 To MaxRoomAdjacents - 1
				Local farRoom.Rooms = neighbor\Adjacent[j]
				Local farDoor.Doors = neighbor\AdjDoor[j]
				
				If farRoom <> Null And farRoom <> PlayerRoom
					If (IsEqual(farRoom\x, neighbor\x + dX, 0.001) And IsEqual(farRoom\y, neighbor\y + dY, 0.001)) Lor neighbor\RoomTemplate\SpecialClip
						If farDoor = Null Lor (farDoor\OpenState > 0.0 And EntityInView(farDoor\FrameOBJ, Camera)) Then AddRoomToList(farRoom)
					EndIf
				EndIf
			Next
		EndIf
	Next
	
	Local Adjacents% = GetAdjacentList(PlayerRoom)
	
	For i = 0 To Adjacents - 1 ; ~ Hide
		If (Not IsRoomInList(AdjList[i]))
			If HideRoomsColl(AdjList[i])
				opttimer\DecalsTimer = 0.0
				opttimer\LightsTimer = 8.0
			EndIf
			HideRoomDoors(AdjList[i])
		EndIf
	Next
	
	For i = 0 To Adjacents - 1 ; ~ Show
		If IsRoomInList(AdjList[i])
			If ShowRoomsColl(AdjList[i])
				opttimer\DecalsTimer = 0.0
				opttimer\LightsTimer = 8.0
			EndIf
			ShowRoomDoors(AdjList[i])
		EndIf
	Next
	
	ShowRoomsNoColl(PlayerRoom)
	ShowRoomsColl(PlayerRoom)
	ShowRoomDoors(PlayerRoom)
End Function

Function GetAdjacentList%(room.Rooms)
	Local Count% = 0
	Local i%, j%
	
	For i = 0 To MaxRoomAdjacents - 1
		Local neighbor.Rooms = room\Adjacent[i]
		
		If neighbor <> Null
			AdjList[Count] = neighbor
			Count += 1
			If Count = 16 Then Return(Count)
			
			For j = 0 To MaxRoomAdjacents - 1
				neighbor.Rooms = room\Adjacent[i]\Adjacent[j]
				If neighbor <> Null
					AdjList[Count] = neighbor
					Count += 1
					If Count = 16 Then Return(Count)
				EndIf
			Next
		EndIf
	Next
	Return(Count)
End Function

Function IsRoomInList%(room.Rooms)
	Local i%
	
	For i = 0 To VisibleCount - 1
		If VisibleRooms[i] = room Then Return(True)
	Next
	Return(False)
End Function

Function AddRoomToList%(room.Rooms)
	If VisibleCount >= 8 Then Return
	
	Local i%
	
	For i = 0 To VisibleCount - 1
		If VisibleRooms[i] = room Then Return
	Next
	
	VisibleRooms[VisibleCount] = room
	VisibleCount += 1
End Function

Function IsRoomAdjacent%(this.Rooms, that.Rooms)
	If this = Null Lor that = Null Then Return(False)
	If this = that Then Return(True)
	
	Local i%
	
	For i = 0 To MaxRoomAdjacents - 1
		If that = this\Adjacent[i] Then Return(True)
	Next
	Return(False)
End Function

Function IsVisibleFromRoom(this.Rooms, that.Rooms)
	If this = that Lor this = Null Lor that = Null Then Return(True)
	
	Local i%, j%
	
	For i = 0 To MaxRoomAdjacents - 1
		Local thatadj.Rooms = that\Adjacent[i]
		
		If thatadj <> Null
			If thatadj = this And IsRoomVisible(thatadj) Then Return(True)
			For j = 0 To MaxRoomAdjacents - 1
				If thatadj\Adjacent[j] = this And IsRoomVisible(thatadj\Adjacent[j]) Then Return(True)
			Next
		EndIf
	Next
	Return(False)
End Function

Function FindEntityRoom.Rooms(Entity%, Full% = False)
	Local r.Rooms
	
	If Full
		For r.Rooms = Each Rooms
			If IsInsideBox(Entity, r\BoundingBoxFull) Then Return(r)
		Next
	Else
		For r.Rooms = Each Rooms
			If IsInsideBox(Entity, r\BoundingBox) Then Return(r)
		Next
	EndIf
	Return(Null)
End Function

Function IsEntityInRoom%(r.Rooms, Entity%, Full% = False)
	Local Box% = r\BoundingBox
	
	If Full Then Box = r\BoundingBoxFull
	Return(IsInsideBox(Entity, Box))
End Function

Function IsRoomAdjacentVisible%(this.Rooms, that.Rooms)
	If this = that Lor this = Null Lor that = Null Then Return(True)
	
	Local i%, j%
	
	For i = 0 To MaxRoomAdjacents - 1
		Local thatadj.Rooms = that\Adjacent[i]
		
		If thatadj.Rooms <> Null
			If thatadj.Rooms = this Then Return(True)
			For j = 0 To MaxRoomAdjacents - 1
				If thatadj.Rooms\Adjacent[j] = this Then Return(True)
			Next
		EndIf
	Next
	Return(False)
End Function

Dim MapRoom$(0, 0)
Dim RoomAmount%(0, 0)

Function SetRoom%(RoomZone%, RoomType%, RoomName$, RoomPosWeight# = 0.0) ; ~ Place a room without overwriting others
	Local Zone%
	Local MinPos% = 0
	
	For Zone = 0 To RoomZone - 1
		MinPos += RoomAmount(RoomType, Zone)
	Next
	
	Local MaxPos% = MinPos + RoomAmount(RoomType, RoomZone) - 1
	
	If MaxPos < MinPos Then Return(False)
	
	RoomPosWeight = Clamp(RoomPosWeight, 0.0, 1.0)
	
	Local RoomPos% = MinPos + Floor(RoomPosWeight * (MaxPos - MinPos))
	
	If MapRoom(RoomType, RoomPos) = ""
		MapRoom(RoomType, RoomPos) = RoomName
		Return(True)
	EndIf
	
	Local ArraySize% = Max(MaxPos - RoomPos, RoomPos - MinPos)
	Local Offset%
	
	For Offset = 1 To ArraySize	
		If RoomPos + Offset <= MaxPos And MapRoom(RoomType, RoomPos + Offset) = ""
			MapRoom(RoomType, RoomPos + Offset) = RoomName
			Return(True)
		EndIf
		If RoomPos - Offset >= MinPos And MapRoom(RoomType, RoomPos - Offset) = ""
			MapRoom(RoomType, RoomPos - Offset) = RoomName
			Return(True)
		EndIf
	Next
	
	Return(False)
End Function

Function PreventRoomOverlap%(r.Rooms)
	If r\RoomTemplate\DisableOverlapCheck Then Return(False)
	
	Local RID% = r\RoomTemplate\RoomID
	
	; ~ Just skip it when it would try to check for the checkpoints
	If RID = r_room2_checkpoint_lcz_hcz Lor RID = r_room2_checkpoint_hcz_ez Then Return(False)
	
	Local r2.Rooms, r3.Rooms
	Local IsIntersecting% = False
	
	; ~ First, check if the room is actually intersecting at all
	For r2.Rooms = Each Rooms
		If r2 <> r And (Not r2\RoomTemplate\DisableOverlapCheck)
			If CheckRoomOverlap(r, r2)
				IsIntersecting = True
				Exit
			EndIf
		EndIf
	Next
	
	; ~ If not, then simply return it as False
	If (Not IsIntersecting) Then Return(False)
	
	; ~ Room is interseting: First, check if the given room is a ROOM2, so we could potentially just turn it by 180.0 degrees
	IsIntersecting = False
	
	Local x# = r\x / RoomSpacing
	Local z# = r\z / RoomSpacing
	
	If r\RoomTemplate\Shape = ROOM2
		; ~ Room is a ROOM2, let's check if turning it 180.0 degrees fixes the overlapping issue
		r\Angle = r\Angle + 180.0
		RotateEntity(r\OBJ, 0.0, r\Angle, 0.0)
		CalculateRoomExtents(r)
		
		For r2.Rooms = Each Rooms
			If r2 <> r And (Not r2\RoomTemplate\DisableOverlapCheck)
				If CheckRoomOverlap(r, r2)
					; ~ If didn't work then rotate the room back and move to the next step
					IsIntersecting = True
					r\Angle = r\Angle - 180.0
					RotateEntity(r\OBJ, 0.0, r\Angle, 0.0)
					CalculateRoomExtents(r)
					Exit
				EndIf
			EndIf
		Next
	Else
		IsIntersecting = True
	EndIf
	
	; ~ Room is ROOM2 and was able to be turned by 180.0 degrees
	If (Not IsIntersecting) Then Return(True)
	
	; ~ Room is either not a ROOM2 or the ROOM2 is still intersecting, now trying to swap the room with another of the same type
	Local x2#, z2#, Rot#, Rot2#
	
	For r2.Rooms = Each Rooms
		If r2 <> r And (Not r2\RoomTemplate\DisableOverlapCheck)
			RID = r2\RoomTemplate\RoomID
			
			If r\RoomTemplate\Shape = r2\RoomTemplate\Shape And r\Zone = r2\Zone And (RID <> r_room2_checkpoint_lcz_hcz And RID <> r_room2_checkpoint_hcz_ez And RID <> r_cont1_173)
				x = r\x / RoomSpacing
				z = r\z / RoomSpacing
				Rot = r\Angle
				
				x2 = r2\x / RoomSpacing
				z2 = r2\z / RoomSpacing
				Rot2 = r2\Angle
				
				IsIntersecting = False
				
				r\x = x2 * RoomSpacing
				r\z = z2 * RoomSpacing
				r\Angle = Rot2
				PositionEntity(r\OBJ, r\x, r\y, r\z)
				RotateEntity(r\OBJ, 0.0, r\Angle, 0.0)
				CalculateRoomExtents(r)
				
				r2\x = x * RoomSpacing
				r2\z = z * RoomSpacing
				r2\Angle = Rot
				PositionEntity(r2\OBJ, r2\x, r2\y, r2\z)
				RotateEntity(r2\OBJ, 0.0, r2\Angle, 0.0)
				CalculateRoomExtents(r2)
				
				; ~ Make sure neither room overlaps with anything after the swap
				For r3.Rooms = Each Rooms
					If (Not r3\RoomTemplate\DisableOverlapCheck)
						If r3 <> r
							If CheckRoomOverlap(r, r3)
								IsIntersecting = True
								Exit
							EndIf
						EndIf
						If r3 <> r2
							If CheckRoomOverlap(r2, r3)
								IsIntersecting = True
								Exit
							EndIf
						EndIf
					EndIf
				Next
				
				; ~ Either the original room or the "reposition" room is intersecting, reset the position of each room to their original one
				If IsIntersecting
					r\x = x * RoomSpacing
					r\z = z * RoomSpacing
					r\Angle = Rot
					PositionEntity(r\OBJ, r\x, r\y, r\z)
					RotateEntity(r\OBJ, 0.0, r\Angle, 0.0)
					CalculateRoomExtents(r)
					
					r2\x = x2 * RoomSpacing
					r2\z = z2 * RoomSpacing
					r2\Angle = Rot2
					PositionEntity(r2\OBJ, r2\x, r2\y, r2\z)
					RotateEntity(r2\OBJ, 0.0, r2\Angle, 0.0)
					CalculateRoomExtents(r2)
				Else
					Return(True)
				EndIf
			EndIf
		EndIf
	Next
	
	Return(False)
End Function

Const MapGridSize% = 21
Const RoomSpacing# = 8.0

Type MapGrid
	Field Grid%[PowTwo(MapGridSize + 1)]
	Field Angle%[PowTwo(MapGridSize + 1)]
	Field Found%[PowTwo(MapGridSize + 1)]
	Field RoomName$[PowTwo(MapGridSize)]
	Field RoomID%[ROOM4 + 1]
End Type

Global CurrMapGrid.MapGrid

; ~ Map Grid Tile ID Constants
;[Block]
Const MapGrid_NoTile% = 0
Const MapGrid_Tile% = 1
Const MapGrid_CheckpointTile% = 255
;[End Block]

Type MapZones
	Field Transition%[2]
	Field HasCustomForest%
End Type

Global I_Zone.MapZones

Function PlaceDoors%()
	Local x%, y%, Zone%
	Local r.Rooms
	Local ShouldSpawnDoor% = False
	
	; ~ Create the doors between rooms
	For y = MapGridSize To 0 Step -1
		If y < I_Zone\Transition[1] - 1; - (SelectedCustomMap = Null)
			Zone = 3
		ElseIf y >= I_Zone\Transition[1] - 1 And y < I_Zone\Transition[0] - 1 ;y >= I_Zone\Transition[1] - (SelectedCustomMap = Null) And y < I_Zone\Transition[0] - (SelectedCustomMap = Null)
			Zone = 2
		Else
			Zone = 1
		EndIf
		For x = MapGridSize To 0 Step -1
			If CurrMapGrid\Grid[x + (y * MapGridSize)] > MapGrid_NoTile
				Local FloatX# = Float(x) * RoomSpacing
				Local FloatY# = Float(y) * RoomSpacing
				Local DoorType% = ((Zone - 1) Mod 2) * 2
				
				For r.Rooms = Each Rooms
					r\Angle = WrapAngle(r\Angle)
					If Int(r\x / RoomSpacing) = x And Int(r\z / RoomSpacing) = y
						Select r\RoomTemplate\Shape
							Case ROOM1
								;[Block]
								ShouldSpawnDoor = (r\Angle = 90.0)
								;[End Block]
							Case ROOM2
								;[Block]
								ShouldSpawnDoor = (r\Angle = 90.0 Lor r\Angle = 270.0)
								;[End Block]
							Case ROOM2C
								;[Block]
								ShouldSpawnDoor = (r\Angle = 0.0 Lor r\Angle = 90.0)
								;[End Block]
							Case ROOM3
								;[Block]
								ShouldSpawnDoor = (r\Angle = 0.0 Lor r\Angle = 180.0 Lor r\Angle = 90.0)
								;[End Block]
							Default
								;[Block]
								ShouldSpawnDoor = True
								;[End Block]
						End Select
						If ShouldSpawnDoor
							If x + 1 < MapGridSize + 1
								If CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] > MapGrid_NoTile Then r\AdjDoor[0] = CreateDoor(r, FloatX + (RoomSpacing / 2.0), 0.0, FloatY, 90.0, Max(Rand(-3, 1), 0), DoorType)
							EndIf
						EndIf
						
						Select r\RoomTemplate\Shape
							Case ROOM1
								;[Block]
								ShouldSpawnDoor = (r\Angle = 180.0)
								;[End Block]
							Case ROOM2
								;[Block]
								ShouldSpawnDoor = (r\Angle = 0.0 Lor r\Angle = 180.0)
								;[End Block]
							Case ROOM2C
								;[Block]
								ShouldSpawnDoor = (r\Angle = 180.0 Lor r\Angle = 90.0)
								;[End Block]
							Case ROOM3
								;[Block]
								ShouldSpawnDoor = (r\Angle = 180.0 Lor r\Angle = 90.0 Lor r\Angle = 270.0)
								;[End Block]
							Default
								;[Block]
								ShouldSpawnDoor = True
								;[End Block]
						End Select
						If ShouldSpawnDoor
							If y + 1 < MapGridSize + 1
								If CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] > MapGrid_NoTile Then r\AdjDoor[3] = CreateDoor(r, FloatX, 0.0, FloatY + (RoomSpacing / 2.0), 0.0, Max(Rand(-3, 1), 0), DoorType)
							EndIf
						EndIf
						Exit
					EndIf
				Next
			EndIf
		Next
	Next
End Function

Function CreateMap%()
	Local r.Rooms, r2.Rooms
	Local x%, y%, Temp%
	Local i%, x2%, y2%
	Local Width%, Height%, TempHeight%, yHallways%
	Local Zone%
	Local RoomID%
	
	I_Zone\Transition[0] = Floor(MapGridSize * (2.0 / 3.0)) + 1
	I_Zone\Transition[1] = Floor(MapGridSize * (1.0 / 3.0)) + 1
	I_Zone\HasCustomForest = False
	
	SeedRnd(GenerateSeedNumber(RandomSeed))
	
	Delete(CurrMapGrid)
	CurrMapGrid = New MapGrid
	
	x = MapGridSize / 2
	y = MapGridSize - 2
	
	For i = y To MapGridSize - 1
		CurrMapGrid\Grid[x + (i * MapGridSize)] = MapGrid_Tile
	Next
	
	Repeat
		x2 = Floor(MapGridSize * 0.6)
		Width = Rand(x2, Floor(MapGridSize * 0.85))
		
		If x > x2
			Width = -Width
		ElseIf x > Floor(MapGridSize * 0.4)
			x -= (Width / 2)
		EndIf
		
		; ~ Make sure the hallway doesn't go outside the array
		If x + Width > MapGridSize - 3
			Width = MapGridSize - 3 - x
		ElseIf x + Width < 2
			Width = (-x) + 2
		EndIf
		
		x = Min(x, x + Width)
		Width = Abs(Width)
		For i = x To x + Width
			CurrMapGrid\Grid[Min(i, MapGridSize) + (y * MapGridSize)] = MapGrid_Tile
		Next
		
		Height = Rand(3, 4)
		If y - Height < 1 Then Height = y - 1
		
		yHallways = Rand(4, 5)
		
		If GetZone(y - Height) <> GetZone(y - Height + 1) Then Height -= 1
		
		For i = 1 To yHallways
			x2 = Clamp(Rand(x, x + Width - 1), 2, MapGridSize - 2)
			While CurrMapGrid\Grid[x2 + ((y - 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x2 - 1) + ((y - 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x2 + 1) + ((y - 1) * MapGridSize)]
				x2 += 1
			Wend
			
			If x2 < x + Width
				If i = 1
					TempHeight = Height
					If Rand(2) = 1
						x2 = x
					Else
						x2 = x + Width
					EndIf
				Else
					TempHeight = Rand(Height)
				EndIf
				
				For y2 = y - TempHeight To y
					If GetZone(y2) <> GetZone(y2 + 1) ; ~ A room leading from zone to another
						CurrMapGrid\Grid[x2 + (y2 * MapGridSize)] = MapGrid_CheckpointTile
					Else
						CurrMapGrid\Grid[x2 + (y2 * MapGridSize)] = MapGrid_Tile
					EndIf
				Next
				If TempHeight = Height Then Temp = x2
			EndIf
		Next
		x = Temp
		y -= Height
	Until y < 2
	
	Dim RoomAmount%(ROOM4 + 1, ZONEAMOUNT)
	
	; ~ Count the amount of rooms
	For y = 1 To MapGridSize - 1
		Zone = GetZone(y)
		For x = 1 To MapGridSize - 1
			If CurrMapGrid\Grid[x + (y * MapGridSize)] > MapGrid_NoTile
				Temp = 0
				Temp = Min(CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)], 1) + Min(CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)], 1) + Min(CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)], 1) + Min(CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)], 1)
				If CurrMapGrid\Grid[x + (y * MapGridSize)] <> MapGrid_CheckpointTile Then CurrMapGrid\Grid[x + (y * MapGridSize)] = Temp
				Select CurrMapGrid\Grid[x + (y * MapGridSize)]
					Case 1
						;[Block]
						RoomAmount(ROOM1, Zone) = RoomAmount(ROOM1, Zone) + 1
						;[End Block]
					Case 2
						;[Block]
						If Min(CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)], 1) + Min(CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)], 1) = 2
							RoomAmount(ROOM2, Zone) = RoomAmount(ROOM2, Zone) + 1
						ElseIf Min(CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)], 1) + Min(CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)], 1) = 2
							RoomAmount(ROOM2, Zone) = RoomAmount(ROOM2, Zone) + 1
						Else
							RoomAmount(ROOM2C, Zone) = RoomAmount(ROOM2C, Zone) + 1
						EndIf
						;[End Block]
					Case 3
						;[Block]
						RoomAmount(ROOM3, Zone) = RoomAmount(ROOM3, Zone) + 1
						;[End Block]
					Case 4
						;[Block]
						RoomAmount(ROOM4, Zone) = RoomAmount(ROOM4, Zone) + 1
						;[End Block]
				End Select
			EndIf
		Next
	Next
	
	Local Placed%
	Local y_min%, y_max%, x_min%, x_max%
	
	; ~ Force more ROOM1 (if needed)
	For i = 0 To 2
		; ~ Need more rooms if there are less than 5 of them
		Temp = (-RoomAmount(ROOM1, i)) + 5
		If Temp > 0
			If i = 2
				y_min = 1
			Else
				y_min = I_Zone\Transition[i]
			EndIf
			If i = 0
				y_max = MapGridSize - 2
			Else
				y_max = I_Zone\Transition[i - 1] - 1
			EndIf
			x_min = 1
			x_max = MapGridSize - 2
			
			For y = y_min To y_max
				For x = x_min To x_max
					If CurrMapGrid\Grid[x + (y * MapGridSize)] = MapGrid_NoTile
						If (Min(CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)], 1) + Min(CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)], 1) + Min(CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)], 1) + Min(CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)], 1)) = 1
							If CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)]
								x2 = x + 1 : y2 = y
							ElseIf CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)]
								x2 = x - 1 : y2 = y
							ElseIf CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)]
								x2 = x : y2 = y + 1
							ElseIf CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)]
								x2 = x : y2 = y - 1
							EndIf
							
							Placed = False
							If CurrMapGrid\Grid[x2 + (y2 * MapGridSize)] > 1 And CurrMapGrid\Grid[x2 + (y2 * MapGridSize)] < 4 And (y < y_max Lor y2 < y Lor i = 0)
								Select CurrMapGrid\Grid[x2 + (y2 * MapGridSize)]
									Case 2
										;[Block]
										If Min(CurrMapGrid\Grid[(x2 + 1) + (y2 * MapGridSize)], 1) + Min(CurrMapGrid\Grid[(x2 - 1) + (y2 * MapGridSize)], 1) = 2
											RoomAmount(ROOM2, i) = RoomAmount(ROOM2, i) - 1
											RoomAmount(ROOM3, i) = RoomAmount(ROOM3, i) + 1
											Placed = True
										ElseIf Min(CurrMapGrid\Grid[x2 + ((y2 + 1) * MapGridSize)], 1) + Min(CurrMapGrid\Grid[x2 + ((y2 - 1) * MapGridSize)], 1) = 2
											RoomAmount(ROOM2, i) = RoomAmount(ROOM2, i) - 1
											RoomAmount(ROOM3, i) = RoomAmount(ROOM3, i) + 1
											Placed = True
										EndIf
										;[End Block]
									Case 3
										;[Block]
										RoomAmount(ROOM3, i) = RoomAmount(ROOM3, i) - 1
										RoomAmount(ROOM4, i) = RoomAmount(ROOM4, i) + 1
										Placed = True
										;[End Block]
								End Select
								
								If Placed
									CurrMapGrid\Grid[x2 + (y2 * MapGridSize)] = CurrMapGrid\Grid[x2 + (y2 * MapGridSize)] + 1
									
									CurrMapGrid\Grid[x + (y * MapGridSize)] = MapGrid_Tile
									RoomAmount(ROOM1, i) = RoomAmount(ROOM1, i) + 1
									
									Temp -= 1
								EndIf
							EndIf
						EndIf
					EndIf
					If Temp = 0 Then Exit
				Next
				If Temp = 0 Then Exit
			Next
		EndIf
	Next
	
	; ~ Force more ROOM4 and ROOM2C
	For i = 0 To 2
		If i = 2
			y_min = 2
		Else
			y_min = I_Zone\Transition[i]
		EndIf
		If i = 0
			y_max = MapGridSize - 2
		Else
			y_max = I_Zone\Transition[i - 1] - 2
		EndIf
		x_min = 1
		x_max = MapGridSize - 2
		
		If RoomAmount(ROOM4, i) < 2 ; ~ We want at least two ROOM4
			Temp = 0
			For y = y_min To y_max
				For x = x_min To x_max
					If CurrMapGrid\Grid[x + (y * MapGridSize)] = 3
						Select False ; ~ See if adding a ROOM1 is possible
							Case (CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] Lor CurrMapGrid\Grid[(x + 1) + ((y + 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x + 1) + ((y - 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x + 2) + (y * MapGridSize)] Lor x = x_max)
								;[Block]
								CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] = 1
								Temp = 1
								;[End Block]
							Case (CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] Lor CurrMapGrid\Grid[(x - 1) + ((y + 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x - 1) + ((y - 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x - 2) + (y * MapGridSize)] Lor x = x_min)
								;[Block]
								CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] = 1
								Temp = 1
								;[End Block]
							Case (CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x + 1) + ((y + 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x - 1) + ((y + 1) * MapGridSize)] Lor CurrMapGrid\Grid[x + ((y + 2) * MapGridSize)] Lor (i = 0 And y = y_max))
								;[Block]
								CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] = 1
								Temp = 1
								;[End Block]
							Case (CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x + 1) + ((y - 1) * MapGridSize)] Lor CurrMapGrid\Grid[(x - 1) + ((y - 1) * MapGridSize)] Lor CurrMapGrid\Grid[x + ((y - 2) * MapGridSize)] Lor (i < 2 And y = y_min))
								;[Block]
								CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)] = 1
								Temp = 1
								;[End Block]
						End Select
						If Temp = 1
							CurrMapGrid\Grid[x + (y * MapGridSize)] = 4 ; ~ Turn this room into a ROOM4
							RoomAmount(ROOM4, i) = RoomAmount(ROOM4, i) + 1
							RoomAmount(ROOM3, i) = RoomAmount(ROOM3, i) - 1
							RoomAmount(ROOM1, i) = RoomAmount(ROOM1, i) + 1
						EndIf
					EndIf
					If Temp = 1 Then Exit
				Next
				If Temp = 1 Then Exit
			Next
		EndIf
		
		If RoomAmount(ROOM2C, i) < 2 ; ~ We want at least two ROOM2C
			Temp = 0
			For y = y_max To y_min Step -1
				For x = x_min To x_max
					If CurrMapGrid\Grid[x + (y * MapGridSize)] = MapGrid_Tile
						Select True ; ~ See if adding some rooms is possible
							Case CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] > MapGrid_NoTile
								;[Block]
								If (CurrMapGrid\Grid[(x + 1) + ((y - 1) * MapGridSize)] + CurrMapGrid\Grid[(x + 1) + ((y + 1) * MapGridSize)] + CurrMapGrid\Grid[(x + 2) + (y * MapGridSize)]) = 0 And x < x_max
									If (CurrMapGrid\Grid[(x + 1) + ((y - 2) * MapGridSize)] + CurrMapGrid\Grid[(x + 2) + ((y - 1) * MapGridSize)]) = 0 And (y > y_min Lor i = 2)
										CurrMapGrid\Grid[x + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[(x + 1) + ((y - 1) * MapGridSize)] = 1
										Temp = 1
									ElseIf (CurrMapGrid\Grid[(x + 1) + ((y + 2) * MapGridSize)] + CurrMapGrid\Grid[(x + 2) + ((y + 1) * MapGridSize)]) = 0 And (y < y_max Lor i > 0)
										CurrMapGrid\Grid[x + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[(x + 1) + ((y + 1) * MapGridSize)] = 1
										Temp = 1
									EndIf
								EndIf
								;[End Block]
							Case CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] > MapGrid_NoTile
								;[Block]
								If (CurrMapGrid\Grid[(x - 1) + ((y - 1) * MapGridSize)] + CurrMapGrid\Grid[(x - 1) + ((y + 1) * MapGridSize)] + CurrMapGrid\Grid[(x - 2) + (y * MapGridSize)]) = 0 And x > x_min
									If (CurrMapGrid\Grid[(x - 1) + ((y - 2) * MapGridSize)] + CurrMapGrid\Grid[(x - 2) + ((y - 1) * MapGridSize)]) = 0 And (y > y_min Lor i = 2)
										CurrMapGrid\Grid[x + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[(x - 1) + ((y - 1) * MapGridSize)] = 1
										Temp = 1
									ElseIf (CurrMapGrid\Grid[(x - 1) + ((y + 2) * MapGridSize)] + CurrMapGrid\Grid[(x - 2) + ((y + 1) * MapGridSize)]) = 0 And (y < y_max Lor i > 0)
										CurrMapGrid\Grid[x + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[(x - 1) + ((y + 1) * MapGridSize)] = 1
										Temp = 1
									EndIf
								EndIf
								;[End Block]
							Case CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)] > MapGrid_NoTile
								;[Block]
								If (CurrMapGrid\Grid[(x - 1) + ((y + 1) * MapGridSize)] + CurrMapGrid\Grid[(x + 1) + ((y + 1) * MapGridSize)] + CurrMapGrid\Grid[x + ((y + 2) * MapGridSize)]) = 0 And (y < y_max Lor i > 0)
									If (CurrMapGrid\Grid[(x - 2) + ((y + 1) * MapGridSize)] + CurrMapGrid\Grid[(x - 1) + ((y + 2) * MapGridSize)]) = 0 And x > x_min
										CurrMapGrid\Grid[x + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] = 2
										CurrMapGrid\Grid[(x - 1) + ((y + 1) * MapGridSize)] = 1
										Temp = 1
									ElseIf (CurrMapGrid\Grid[(x + 2) + ((y + 1) * MapGridSize)] + CurrMapGrid\Grid[(x + 1) + ((y + 2) * MapGridSize)]) = 0 And x < x_max
										CurrMapGrid\Grid[x + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] = 2
										CurrMapGrid\Grid[(x + 1) + ((y + 1) * MapGridSize)] = 1
										Temp = 1
									EndIf
								EndIf
								;[End Block]
							Case CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] > MapGrid_NoTile
								;[Block]
								If (CurrMapGrid\Grid[(x - 1) + ((y - 1) * MapGridSize)] + CurrMapGrid\Grid[(x + 1) + ((y - 1) * MapGridSize)] + CurrMapGrid\Grid[x + ((y - 2) * MapGridSize)]) = 0 And (y > y_min Lor i = 2)
									If (CurrMapGrid\Grid[(x - 2) + ((y - 1) * MapGridSize)] + CurrMapGrid\Grid[(x - 1) + ((y - 2) * MapGridSize)]) = 0 And x > x_min
										CurrMapGrid\Grid[x + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)] = 2
										CurrMapGrid\Grid[(x - 1) + ((y - 1) * MapGridSize)] = 1
										Temp = 1
									ElseIf (CurrMapGrid\Grid[(x + 2) + ((y - 1) * MapGridSize)] + CurrMapGrid\Grid[(x + 1) + ((y - 2) * MapGridSize)]) = 0 And x < x_max
										CurrMapGrid\Grid[x + (y * MapGridSize)] = 2
										CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)] = 2
										CurrMapGrid\Grid[(x + 1) + ((y - 1) * MapGridSize)] = 1
										Temp = 1
									EndIf
								EndIf
								;[End Block]
						End Select
						If Temp = 1
							RoomAmount(ROOM2C, i) = RoomAmount(ROOM2C, i) + 1
							RoomAmount(ROOM2, i) = RoomAmount(ROOM2, i) + 1
						EndIf
					EndIf
					If Temp = 1 Then Exit
				Next
				If Temp = 1 Then Exit
			Next
		EndIf
	Next
	
	Local MaxRooms% = RoomAmount(ROOM1, 0) + RoomAmount(ROOM1, 1) + RoomAmount(ROOM1, 2)
	
	MaxRooms = Max(MaxRooms, RoomAmount(ROOM2, 0) + RoomAmount(ROOM2, 1) + RoomAmount(ROOM2, 2))
	MaxRooms = Max(MaxRooms, RoomAmount(ROOM2C, 0) + RoomAmount(ROOM2C, 1) + RoomAmount(ROOM2C, 2))
	MaxRooms = Max(MaxRooms, RoomAmount(ROOM3, 0) + RoomAmount(ROOM3, 1) + RoomAmount(ROOM3, 2))
	MaxRooms = Max(MaxRooms, RoomAmount(ROOM4, 0) + RoomAmount(ROOM4, 1) + RoomAmount(ROOM4, 2))
	
	Dim MapRoom$(ROOM4 + 1, MaxRooms)
	
	; ~ Forced room assignments
	; ~ Earlier SetRoom calls in each block take priority, so set important rooms first!
	
	; ~ [LIGHT CONTAINMENT ZONE]
	;[Block]
	SetRoom(0, ROOM1, "cont1_173", 0.0)
	SetRoom(0, ROOM1, "cont1_005", 0.15)
	SetRoom(0, ROOM1, "room1_storage", 0.35)
	SetRoom(0, ROOM1, "cont1_914", 0.5)
	SetRoom(0, ROOM1, "cont1_205", 0.65)
	
	SetRoom(0, ROOM2, "room2_closets", 0.0)
	SetRoom(0, ROOM2, "room2_test_lcz", 0.1)
	SetRoom(0, ROOM2, "cont2_427_714_860_1025", 0.2)
	SetRoom(0, ROOM2, "room2_storage", 0.3)
	SetRoom(0, ROOM2, "room2_gw_2", 0.4)
	SetRoom(0, ROOM2, "cont2_012", 0.5)
	SetRoom(0, ROOM2, "room2_sl", 0.55)
	SetRoom(0, ROOM2, "cont2_500_1499", 0.6)
	SetRoom(0, ROOM2, "room2_closets_2", 0.675)
	SetRoom(0, ROOM2, "cont2_1123", 0.75)
	SetRoom(0, ROOM2, "room2_js", 0.85)
	SetRoom(0, ROOM2, "room2_elevator", 0.9)
	
	SetRoom(0, ROOM2C, "cont2c_066_1162_arc", 0.0)
	SetRoom(0, ROOM2C, "room2c_gw_lcz", 0.5)
	
	Select Rand(3)
		Case 1
			;[Block]
			SetRoom(0, ROOM3, "room3_storage", 0.2)
			SetRoom(0, ROOM3, "cont3_513", 0.5)
			SetRoom(0, ROOM3, "cont3_372", 0.8)
			;[End Block]
		Case 2
			;[Block]
			SetRoom(0, ROOM3, "cont3_372", 0.2)
			SetRoom(0, ROOM3, "cont3_513", 0.5)
			SetRoom(0, ROOM3, "room3_storage", 0.8)
			;[End Block]
		Case 3
			;[Block]
			SetRoom(0, ROOM3, "cont3_372", 0.2)
			SetRoom(0, ROOM3, "room3_storage", 0.5)
			SetRoom(0, ROOM3, "cont3_513", 0.8)
			;[End Block]
	End Select
	
	SetRoom(0, ROOM4, "room4_ic", 0.3)
	;[End Block]
	
	; ~ [HEAVY CONTAINMENT ZONE]
	;[Block]
	SetRoom(1, ROOM1, "cont1_079", 0.15)
	SetRoom(1, ROOM1, "cont1_106", 0.3)
	SetRoom(1, ROOM1, "cont1_035", 0.45)
	SetRoom(1, ROOM1, "cont1_895", 0.7)
	
	SetRoom(1, ROOM2, "room2_nuke", 0.1)
	SetRoom(1, ROOM2, "cont2_409", 0.15)
	SetRoom(1, ROOM2, "room2_mt", 0.25)
	SetRoom(1, ROOM2, "cont2_008", 0.35)
	SetRoom(1, ROOM2, "room2_tesla_2_hcz", 0.45)
	SetRoom(1, ROOM2, "room2_shaft", 0.5)
	SetRoom(1, ROOM2, "cont2_049", 0.6)
	SetRoom(1, ROOM2, "room2_test_hcz", 0.7)
	SetRoom(1, ROOM2, "room2_servers_hcz", 0.9)
	
	SetRoom(1, ROOM2C, "cont2c_096", 0.5)
	
	SetRoom(1, ROOM3, "cont3_009", 0.2)
	SetRoom(1, ROOM3, "cont3_966", 0.8)
	
	SetRoom(1, ROOM4, "room4_gw", 0.3)
	;[End Block]
	
	; ~ [ENTRANCE ZONE]
	;[Block]
	SetRoom(2, ROOM1, "gate_b_entrance", 1.0)
	SetRoom(2, ROOM1, "gate_a_entrance", 1.0)
	SetRoom(2, ROOM1, "room1_cmr", 1.0)
	SetRoom(2, ROOM1, "room1_lifts", 0.0)
	SetRoom(2, ROOM1, "room1_scientists", 1.0)
	
	SetRoom(2, ROOM2, "room2_scientists", 0.1)
	SetRoom(2, ROOM2, "room2_cafeteria", 0.2)
	SetRoom(2, ROOM2, "room2_6_ez", 0.25)
	SetRoom(2, ROOM2, "room2_scientists_4", 0.3)
	SetRoom(2, ROOM2, "room2_servers_ez", 0.4)
	SetRoom(2, ROOM2, "room2_office", 0.5)
	SetRoom(2, ROOM2, "room2_office_2", 0.55)
	SetRoom(2, ROOM2, "cont2_860_1", 0.6)
	SetRoom(2, ROOM2, "room2_medibay", 0.7)
	SetRoom(2, ROOM2, "room2_scientists_2", 0.8)
	SetRoom(2, ROOM2, "room2_scientists_3", 0.85)
	SetRoom(2, ROOM2, "room2_ic", 0.9)
	
	SetRoom(2, ROOM2C, "room2c_ec", 0.0)
	SetRoom(2, ROOM2C, "room2c_research", 0.0)
	
	SetRoom(2, ROOM3, "room3_2_ez", 0.3)
	SetRoom(2, ROOM3, "room3_office", 0.5)
	SetRoom(2, ROOM3, "room3_3_ez", 0.7)
	;[End Block]
	
	Temp = 0
	For y = MapGridSize - 1 To 1 Step -1
		If y < (MapGridSize / 3) + 1
			Zone = 3
		ElseIf y < MapGridSize * (2.0 / 3.0)
			Zone = 2
		Else
			Zone = 1
		EndIf
		For x = 1 To MapGridSize - 2
			If CurrMapGrid\Grid[x + (y * MapGridSize)] = MapGrid_CheckpointTile
				If y > MapGridSize / 2
					RoomID = r_room2_checkpoint_lcz_hcz
				Else
					RoomID = r_room2_checkpoint_hcz_ez
				EndIf
				r.Rooms = CreateRoom(Zone, ROOM2, x * RoomSpacing, 0.0, y * RoomSpacing, RoomID)
				CurrMapGrid\RoomName[x + (y * MapGridSize)] = r\RoomTemplate\Name
			ElseIf CurrMapGrid\Grid[x + (y * MapGridSize)] > MapGrid_NoTile
				RoomID = -1
				Temp = Min(CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)], 1) + Min(CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)], 1) + Min(CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)], 1) + Min(CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)], 1)
				Select Temp
					Case 1 ; ~ Generate ROOM1
						;[Block]
						If CurrMapGrid\RoomID[ROOM1] < MaxRooms
							If MapRoom(ROOM1, CurrMapGrid\RoomID[ROOM1]) <> "" Then RoomID = FindRoomID(MapRoom(ROOM1, CurrMapGrid\RoomID[ROOM1]))
						EndIf
						
						If CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)]
							CurrMapGrid\Angle[x + (y * MapGridSize)] = 2
						ElseIf CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)]
							CurrMapGrid\Angle[x + (y * MapGridSize)] = 3
						ElseIf CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)]
							CurrMapGrid\Angle[x + (y * MapGridSize)] = 1
						Else
							CurrMapGrid\Angle[x + (y * MapGridSize)] = 0
						EndIf
						r.Rooms = CreateRoom(Zone, ROOM1, x * RoomSpacing, 0.0, y * RoomSpacing, RoomID, CurrMapGrid\Angle[x + (y * MapGridSize)] * 90.0)
						CurrMapGrid\RoomName[x + (y * MapGridSize)] = r\RoomTemplate\Name
						CurrMapGrid\RoomID[ROOM1] = CurrMapGrid\RoomID[ROOM1] + 1
						;[End Block]
					Case 2 ; ~ Generate ROOM2
						;[Block]
						If CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] > MapGrid_NoTile And CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] > MapGrid_NoTile
							If CurrMapGrid\RoomID[ROOM2] < MaxRooms
								If MapRoom(ROOM2, CurrMapGrid\RoomID[ROOM2]) <> "" Then RoomID = FindRoomID(MapRoom(ROOM2, CurrMapGrid\RoomID[ROOM2]))
							EndIf
							If Rand(2) = 1
								CurrMapGrid\Angle[x + (y * MapGridSize)] = 1
							Else
								CurrMapGrid\Angle[x + (y * MapGridSize)] = 3
							EndIf
							r.Rooms = CreateRoom(Zone, ROOM2, x * RoomSpacing, 0.0, y * RoomSpacing, RoomID, CurrMapGrid\Angle[x + (y * MapGridSize)] * 90.0)
							CurrMapGrid\RoomName[x + (y * MapGridSize)] = r\RoomTemplate\Name
							CurrMapGrid\RoomID[ROOM2] = CurrMapGrid\RoomID[ROOM2] + 1
						ElseIf CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)] > MapGrid_NoTile And CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] > MapGrid_NoTile
							If CurrMapGrid\RoomID[ROOM2] < MaxRooms
								If MapRoom(ROOM2, CurrMapGrid\RoomID[ROOM2]) <> "" Then RoomID = FindRoomID(MapRoom(ROOM2, CurrMapGrid\RoomID[ROOM2]))
							EndIf
							If Rand(2) = 1
								CurrMapGrid\Angle[x + (y * MapGridSize)] = 2
							Else
								CurrMapGrid\Angle[x + (y * MapGridSize)] = 0
							EndIf
							r.Rooms = CreateRoom(Zone, ROOM2, x * RoomSpacing, 0.0, y * RoomSpacing, RoomID, CurrMapGrid\Angle[x + (y * MapGridSize)] * 90.0)
							CurrMapGrid\RoomName[x + (y * MapGridSize)] = r\RoomTemplate\Name
							CurrMapGrid\RoomID[ROOM2] = CurrMapGrid\RoomID[ROOM2] + 1
						Else
							If CurrMapGrid\RoomID[ROOM2C] < MaxRooms
								If MapRoom(ROOM2C, CurrMapGrid\RoomID[ROOM2C]) <> "" Then RoomID = FindRoomID(MapRoom(ROOM2C, CurrMapGrid\RoomID[ROOM2C]))
							EndIf
							If CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] > MapGrid_NoTile And CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] > MapGrid_NoTile
								CurrMapGrid\Angle[x + (y * MapGridSize)] = 2
							ElseIf CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] > MapGrid_NoTile And CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] > MapGrid_NoTile
								CurrMapGrid\Angle[x + (y * MapGridSize)] = 1
							ElseIf CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] > MapGrid_NoTile And CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)] > MapGrid_NoTile
								CurrMapGrid\Angle[x + (y * MapGridSize)] = 3
							Else
								CurrMapGrid\Angle[x + (y * MapGridSize)] = 0
							EndIf
							r.Rooms = CreateRoom(Zone, ROOM2C, x * RoomSpacing, 0.0, y * RoomSpacing, RoomID, CurrMapGrid\Angle[x + (y * MapGridSize)] * 90.0)
							CurrMapGrid\RoomName[x + (y * MapGridSize)] = r\RoomTemplate\Name
							CurrMapGrid\RoomID[ROOM2C] = CurrMapGrid\RoomID[ROOM2C] + 1
						EndIf
						;[End Block]
					Case 3 ; ~ Generate ROOM3
						;[Block]
						If CurrMapGrid\RoomID[ROOM3] < MaxRooms
							If MapRoom(ROOM3, CurrMapGrid\RoomID[ROOM3]) <> "" Then RoomID = FindRoomID(MapRoom(ROOM3, CurrMapGrid\RoomID[ROOM3]))
						EndIf
						If (Not CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)])
							CurrMapGrid\Angle[x + (y * MapGridSize)] = 2
						ElseIf (Not CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)])
							CurrMapGrid\Angle[x + (y * MapGridSize)] = 1
						ElseIf (Not CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)])
							CurrMapGrid\Angle[x + (y * MapGridSize)] = 3
						Else
							CurrMapGrid\Angle[x + (y * MapGridSize)] = 0
						EndIf
						r.Rooms = CreateRoom(Zone, ROOM3, x * RoomSpacing, 0.0, y * RoomSpacing, RoomID, CurrMapGrid\Angle[x + (y * MapGridSize)] * 90.0)
						CurrMapGrid\RoomName[x + (y * MapGridSize)] = r\RoomTemplate\Name
						CurrMapGrid\RoomID[ROOM3] = CurrMapGrid\RoomID[ROOM3] + 1
						;[End Block]
					Case 4 ; ~ Generate ROOM4
						;[Block]
						If CurrMapGrid\RoomID[ROOM4] < MaxRooms
							If MapRoom(ROOM4, CurrMapGrid\RoomID[ROOM4]) <> "" Then RoomID = FindRoomID(MapRoom(ROOM4, CurrMapGrid\RoomID[ROOM4]))
						EndIf
						CurrMapGrid\Angle[x + (y * MapGridSize)] = Rand(4)
						r.Rooms = CreateRoom(Zone, ROOM4, x * RoomSpacing, 0.0, y * RoomSpacing, RoomID, CurrMapGrid\Angle[x + (y * MapGridSize)] * 90.0)
						CurrMapGrid\RoomName[x + (y * MapGridSize)] = r\RoomTemplate\Name
						CurrMapGrid\RoomID[ROOM4] = CurrMapGrid\RoomID[ROOM4] + 1
						;[End Block]
				End Select
			EndIf
		Next
	Next
	
	; ~ Spawn some rooms outside the map
	r.Rooms = CreateRoom(0, ROOM1, (MapGridSize - 1) * RoomSpacing, 500.0, RoomSpacing * RoomSpacing * 2.0, r_gate_b)
	
	r.Rooms = CreateRoom(0, ROOM1, (MapGridSize - 1) * RoomSpacing, 500.0, RoomSpacing * RoomSpacing, r_gate_a)
	
	r.Rooms = CreateRoom(0, ROOM1, (MapGridSize - 1) * RoomSpacing, 0.0, (MapGridSize - 1) * RoomSpacing, r_dimension_106)
	
	If opt\IntroEnabled Then r.Rooms = CreateRoom(0, ROOM1, RoomSpacing, 250.0, (MapGridSize - 1) * RoomSpacing, r_cont1_173_intro)
	
	r.Rooms = CreateRoom(0, ROOM1, RoomSpacing, 800.0, 0.0, r_dimension_1499)
	
	; ~ Prevent room overlaps 10 times
	For i = 1 To 10
		Local Overlapped% = False
		
		For r.Rooms = Each Rooms
			If PreventRoomOverlap(r) Then Overlapped = True
		Next
		If (Not Overlapped) Then Exit
	Next
	
	AssignRoomVariants()
	
	If opt\DebugMode
		Repeat
			ShowPointer()
			Cls()
			
			MousePosX = MouseX()
			MousePosY = MouseY()
			
			i = MapGridSize - 1
			For x = 0 To MapGridSize - 1
				For y = 0 To MapGridSize - 1
					If CurrMapGrid\Grid[x + (y * MapGridSize)] = MapGrid_NoTile
						Zone = GetZone(y)
						
						Local Clr% = 50 + (50 * Zone)
						
						Color(Clr, Clr, Clr)
						Rect((i * 32) * MenuScale, (y * 32) * MenuScale, 30 * MenuScale, 30 * MenuScale)
					Else
						Select CurrMapGrid\Grid[x + (y * MapGridSize)]
							Case MapGrid_CheckpointTile
								;[Block]
								Color(0, 200, 0)
								;[End Block]
							Case 4
								;[Block]
								Color(50, 50, 255)
								;[End Block]
							Case 3
								;[Block]
								Color(50, 255, 255)
								;[End Block]
							Case 2
								;[Block]
								If (CurrMapGrid\Grid[(x - 1) + (y * MapGridSize)] > MapGrid_NoTile And CurrMapGrid\Grid[(x + 1) + (y * MapGridSize)] > MapGrid_NoTile) Lor (CurrMapGrid\Grid[x + ((y - 1) * MapGridSize)] > MapGrid_NoTile And CurrMapGrid\Grid[x + ((y + 1) * MapGridSize)] > MapGrid_NoTile)
									Color(255, 255, 50) ; ~ ROOM2
								Else
									Color(255, 140, 0) ; ~ ROOM2C
								EndIf
								;[End Bloc
							Case 1
								;[Block]
								Color(255, 255, 255)
								;[End Block]
						End Select
						Rect((i * 32) * MenuScale, (y * 32) * MenuScale, 30 * MenuScale, 30 * MenuScale)
						If MouseOn((i * 32) * MenuScale, (y * 32) * MenuScale, 32 * MenuScale, 32 * MenuScale)
							Color(255, 0, 0)
							TextEx(((i * 32) + 2) * MenuScale, ((y * 32) + 2) * MenuScale, CurrMapGrid\Grid[x + (y * MapGridSize)] + " " + CurrMapGrid\RoomName[x + (y * MapGridSize)])
						EndIf
					EndIf
				Next
				i -= 1
			Next
			
			Color(255, 255, 255)
			TextEx(6 * MenuScale, 12 * MenuScale, CurrMapGrid\RoomID[ROOM1])
			Color(255, 255, 50)
			TextEx(6 * MenuScale, 44 * MenuScale, CurrMapGrid\RoomID[ROOM2])
			Color(255, 140, 0)
			TextEx(6 * MenuScale, 76 * MenuScale, CurrMapGrid\RoomID[ROOM2C])
			Color(50, 255, 255)
			TextEx(6 * MenuScale, 108 * MenuScale, CurrMapGrid\RoomID[ROOM3])
			Color(50, 50, 255)
			TextEx(6 * MenuScale, 140 * MenuScale, CurrMapGrid\RoomID[ROOM4])
			
			Color(255, 255, 255)
			TextEx(mo\Viewport_Center_X, opt\GraphicHeight - (15 * MenuScale), Format(GetLocalString("menu", "new.seed2"), RandomSeed), True, True)
			RenderLoadingText(mo\Viewport_Center_X, opt\GraphicHeight - (35 * MenuScale), GetLocalString("menu", "anykey"), True, True)
			
			Flip()
			RenderCursor()
		Until (GetKey() <> 0 Lor MouseHit(1))
	EndIf
	
	For y = 0 To MapGridSize
		For x = 0 To MapGridSize
			CurrMapGrid\Grid[x + (y * MapGridSize)] = Min(CurrMapGrid\Grid[x + (y * MapGridSize)], 1)
		Next
	Next
	
	PlaceDoors()
	
	For r.Rooms = Each Rooms
		r\Angle = WrapAngle(r\Angle)
		For i = 0 To MaxRoomAdjacents - 1
			r\Adjacent[i] = Null
		Next
		For r2.Rooms = Each Rooms
			If r <> r2 And IsEqual(r\y, r2\y, 0.001)
				If r2\z = r\z
					If r2\x = r\x + 8.0
						r\Adjacent[0] = r2
						If r\AdjDoor[0] = Null Then r\AdjDoor[0] = r2\AdjDoor[2]
					ElseIf r2\x = r\x - 8.0
						r\Adjacent[2] = r2
						If r\AdjDoor[2] = Null Then r\AdjDoor[2] = r2\AdjDoor[0]
					EndIf
				ElseIf r2\x = r\x
					If r2\z = r\z - 8.0
						r\Adjacent[1] = r2
						If r\AdjDoor[1] = Null Then r\AdjDoor[1] = r2\AdjDoor[3]
					ElseIf r2\z = r\z + 8.0
						r\Adjacent[3] = r2
						If r\AdjDoor[3] = Null Then r\AdjDoor[3] = r2\AdjDoor[1]
					EndIf
				EndIf
			EndIf
			If r\Adjacent[0] <> Null And r\Adjacent[1] <> Null And r\Adjacent[2] <> Null And r\Adjacent[3] <> Null Then Exit
		Next
		If Rand(8 - (2 * (SelectedDifficulty\OtherFactors > DIFFICULTY_FACTOR_NORMAL))) = 1 And r\AdjDoor[0] <> Null Then AffectDecayDoor(r\AdjDoor[0])
	Next
End Function

Function LoadTerrain%(HeightMap%, yScale# = 0.7, Tex1%, Tex2%, Mask%)
	; ~ Load the HeightMap
	If HeightMap = 0 Then RuntimeErrorEx(Format(GetLocalString("runerr", "heightmap"), HeightMap))
	; ~ Load texture and lightmaps
	If Tex1 = 0 Then RuntimeErrorEx(Format(GetLocalString("runerr", "tex_1"), Tex1))
	If Tex2 = 0 Then RuntimeErrorEx(Format(GetLocalString("runerr", "tex_2"), Tex2))
	If Mask = 0 Then RuntimeErrorEx(Format(GetLocalString("runerr", "mask"), Mask))
	
	; ~ Store HeightMap dimensions
	Local HeightMapWidth% = TextureWidth(HeightMap) - 1
	Local HeightMapHeight% = TextureHeight(HeightMap) - 1
	Local PosX%, PosY%, VertexIndex%
	
	; ~ Scale the textures to the right size
	ScaleTexture(Tex1, HeightMapWidth / 4.0, HeightMapHeight / 4.0)
	ScaleTexture(Tex2, HeightMapWidth / 4.0, HeightMapHeight / 4.0)
	ScaleTexture(Mask, HeightMapWidth, HeightMapHeight)
	
	; ~ Start building the terrain
	Local Mesh% = CreateMesh()
	Local Surf% = CreateSurface(Mesh)
	
	; ~ Create some verts for the terrain
	For PosY = 0 To HeightMapHeight
		For PosX = 0 To HeightMapWidth
			AddVertex(Surf, PosX, 0.0, PosY, 1.0 / PosX, 1.0 / PosY)
		Next
	Next
	
	Local HeightMapWidth2% = HeightMapWidth + 1
	
	; ~ Connect the verts with faces
	For PosY = 0 To HeightMapHeight - 1
		For PosX = 0 To HeightMapWidth - 1
			Local Shift% = PosX + (HeightMapWidth2 * PosY)
			
			AddTriangle(Surf, Shift, Shift + HeightMapWidth2, Shift + 1)
			AddTriangle(Surf, Shift + 1, Shift + HeightMapWidth2, Shift + HeightMapWidth2 + 1)
		Next
	Next
	
	; ~ Position the terrain to center 0.0, 0.0, 0.0
	Local Mesh2% = CopyMesh(Mesh, Mesh)
	Local Surf2% = GetSurface(Mesh2, 1)
	
	PositionMesh(Mesh, (-HeightMapWidth) / 2.0, 0.0, (-HeightMapHeight) / 2.0)
	PositionMesh(Mesh2, (-HeightMapWidth) / 2.0, 0.0, (-HeightMapHeight) / 2.0)
	
	Local HeightMapBuffer% = TextureBuffer(HeightMap)
	Local MaskBuffer% = TextureBuffer(Mask)
	Local MaskWidth% = TextureWidth(Mask)
	Local MaskHeight% = TextureHeight(Mask)
	
	; ~ Alter vertice height to match the heightmap red channel
	LockBuffer(HeightMapBuffer)
	LockBuffer(MaskBuffer)
	
	For PosX = 0 To HeightMapWidth
		For PosY = 0 To HeightMapHeight
			; ~ Using vertex alpha and two meshes
			; ~ It doesn't look perfect but it does the job
			; ~ You might get better results by downscaling the mask to the same size as the heightmap
			Local MaskX# = Min(PosX * Float(MaskWidth) / Float(HeightMapWidth2), MaskWidth - 1)
			Local MaskY# = MaskHeight - Min(PosY * Float(MaskHeight) / Float(HeightMapHeight + 1), MaskHeight - 1)
			Local RGB%, RED%
			
			RGB = ReadPixelFast(Min(PosX, HeightMapWidth - 1), HeightMapHeight - Min(PosY, HeightMapHeight - 1), HeightMapBuffer)
			RED = (RGB And $FF0000) Shr 16 ; ~ Separate out the red
			
			Local X0% = Max(MaskX - 5.0, 5.0)
			Local X1% = Min(MaskX + 5.0, MaskWidth - 5.0)
			Local Y0% = Max(MaskY - 5.0, 5.0)
			Local Y1% = Min(MaskY + 5.0, MaskHeight - 5.0)
			
			Local P00% = (ReadPixelFast(X0, Y0, MaskBuffer) Shr 24) And $FF
			Local P11% = (ReadPixelFast(X1, Y1, MaskBuffer) Shr 24) And $FF
			Local P01% = (ReadPixelFast(X0, Y1, MaskBuffer) Shr 24) And $FF
			Local P10% = (ReadPixelFast(X1, Y0, MaskBuffer) Shr 24) And $FF
			
			Local Alpha# = Sqr((Float(P00 + P11 + P01 + P10) * 0.25) / 255.0)
			
			Alpha += (((ReadPixelFast(Min(MaskX + 5.0, MaskWidth - 5.0), Min(MaskY + 5.0, MaskHeight - 5.0), MaskBuffer) And $FF000000) Shr 24) / $FF)
			Alpha += (((ReadPixelFast(Max(MaskX - 5.0, 5.0), Min(MaskY + 5.0, MaskHeight - 5.0), MaskBuffer) And $FF000000) Shr 24) / $FF)
			Alpha += (((ReadPixelFast(Min(MaskX + 5.0, MaskWidth - 5.0), Max(MaskY - 5.0, 5.0), MaskBuffer) And $FF000000) Shr 24) / $FF)
			Alpha *= 0.25
			Alpha = Sqr(Alpha)
			
			VertexIndex = PosX + (HeightMapWidth2 * PosY)
			VertexCoords(Surf, VertexIndex , VertexX(Surf, VertexIndex), RED * yScale, VertexZ(Surf, VertexIndex))
			VertexCoords(Surf2, VertexIndex , VertexX(Surf2, VertexIndex), RED * yScale, VertexZ(Surf2, VertexIndex))
			VertexColor(Surf2, VertexIndex, 255.0, 255.0, 255.0, Alpha)
			; ~ Set the terrain texture coordinates
			VertexTexCoords(Surf, VertexIndex, PosX, -PosY)
			VertexTexCoords(Surf2, VertexIndex, PosX, -PosY) 
		Next
	Next
	UnlockBuffer(MaskBuffer)
	UnlockBuffer(HeightMapBuffer)
	
	UpdateNormals(Mesh)
	UpdateNormals(Mesh2)
	
	EntityTexture(Mesh, Tex1, 0, 0)
	EntityTexture(Mesh2, Tex2, 0, 0)
	
	EntityFX(Mesh, 1)
	EntityFX(Mesh2, 1 + 2 + 32)
	
	SetDeferredEntity(Mesh, False, DEFERRED_FULLBRIGHT)
	SetDeferredEntity(Mesh2, False, DEFERRED_TRANSPARENT Or DEFERRED_FULLBRIGHT)
	
	Return(Mesh)
End Function

RenderLoading(60, GetLocalString("loading", "core.sky"))

Include "Source Code\Sky_Core.bb"

Const MaxChunkData% = 4096

Global CHUNKDATA%[MaxChunkData]
Global SCP1499Chunks%, SCP1499ChunksDoc%

Function SetChunkDataValues%()
	Local StrTemp$, i%, j%
	Local ChunkArray% = JsonGetArraySize(SCP1499Chunks)
	
	StrTemp = ""
	SeedRnd(GenerateSeedNumber(RandomSeed))
	
	For i = 0 To 63
		For j = 0 To 63
			CHUNKDATA[i + (j * 64)] = Rand(0, ChunkArray - 1)
		Next
	Next
	
	SeedRnd(MilliSecs())
End Function

Const MaxChunksAmount% = 128

Type ChunkPart
	Field Amount%
	Field OBJ%[MaxChunksAmount]
	Field RandomYaw#[MaxChunksAmount]
	Field ID%
End Type

Function CreateChunkParts%(r.Rooms)
	Local chp.ChunkPart, chp2.ChunkPart
	Local i%, j%
	Local ReadingChunk%
	Local ArraySize% = JsonGetArraySize(SCP1499Chunks)
	
	SeedRnd(GenerateSeedNumber(RandomSeed))
	
	For i = 0 To ArraySize - 1
		ReadingChunk = JsonGetArray(JsonGetValue(JsonGetArrayValue(SCP1499Chunks, i), "objects"))
		chp.ChunkPart = New ChunkPart
		chp\Amount = JsonGetArraySize(ReadingChunk)
		For j = 0 To chp\Amount - 1
			Local OBJ_ID% = JsonGetInt(JsonGetValue(JsonGetArrayValue(ReadingChunk, j), "id"))
			Local x$ = JsonGetInt(JsonGetValue(JsonGetArrayValue(ReadingChunk, j), "x"))
			Local z$ = JsonGetInt(JsonGetValue(JsonGetArrayValue(ReadingChunk, j), "z"))
			Local Yaw$ = JsonGetValue(JsonGetArrayValue(ReadingChunk, j), "yaw")
			
			chp\OBJ[j] = CopyEntity(r\Objects[OBJ_ID])
			If JsonIsNull(Yaw)
				chp\RandomYaw[j] = Rnd(360.0)
				RotateEntity(chp\OBJ[j], 0.0, chp\RandomYaw[j], 0.0)
			Else
				RotateEntity(chp\OBJ[j], 0.0, JsonGetFloat(Yaw), 0.0)
			EndIf
			PositionEntity(chp\OBJ[j], Float(x), 0.0, Float(z))
			ScaleEntity(chp\OBJ[j], RoomScale, RoomScale, RoomScale)
			EntityType(chp\OBJ[j], HIT_MAP)
			EntityPickMode(chp\OBJ[j], True)
			HideEntity(chp\OBJ[j])
		Next
		chp2 = Before(chp)
		If chp2 <> Null Then chp\ID = chp2\ID + 1
	Next
	
	SeedRnd(MilliSecs())
End Function

Type Chunk
	Field OBJ%[MaxChunksAmount]
	Field x#, z#, y#
	Field Amount%
	Field IsSpawnChunk%
	Field ChunkPivot%
	Field PlatForm%
End Type

Function CreateChunk.Chunk(OBJ%, x#, y#, z#, IsSpawnChunk% = False)
	Local ch.Chunk, chp.ChunkPart
	Local i%
	
	ch.Chunk = New Chunk
	ch\ChunkPivot = CreatePivot()
	PositionEntity(ch\ChunkPivot, x + 20.0, y, z + 20.0, True)
	ch\x = x
	ch\y = y
	ch\z = z
	
	ch\IsSpawnChunk = IsSpawnChunk
	
	If OBJ > -1
		ch\Amount = JsonGetArraySize(JsonGetArray(JsonGetValue(JsonGetArrayValue(SCP1499Chunks, OBJ), "objects")))
		For chp.ChunkPart = Each ChunkPart
			If chp\ID = OBJ
				For i = 0 To ch\Amount - 1
					ch\OBJ[i] = CopyEntity(chp\OBJ[i], ch\ChunkPivot)
				Next
			EndIf
		Next
	EndIf
	
	ch\PlatForm = CopyEntity(PlayerRoom\Objects[0], ch\ChunkPivot)
	EntityType(ch\PlatForm, HIT_MAP)
	EntityPickMode(ch\PlatForm, True)
	
	Return(ch)
End Function

Const ChunkMaxDistance# = 120.0

Function UpdateChunks%(ChunkPartAmount%, SpawnNPCs% = True)
	Local ch.Chunk, ch2.Chunk, n.NPCs
	Local PlayerPosX# = EntityX(me\Collider)
	Local y# = EntityY(PlayerRoom\OBJ)
	Local PlayerPosZ# = EntityZ(me\Collider)
	Local ChunkX# = Int(PlayerPosX / 40.0) * 40.0
	Local ChunkZ# = Int(PlayerPosZ / 40.0) * 40.0
	Local PlayerRoomY# = y + 0.35
	Local x# = (-ChunkMaxDistance) + ChunkX
	Local z# = (-ChunkMaxDistance) + ChunkZ
	Local ChunkMaxDistEx# = ChunkMaxDistance * ChunkMaxDistance
	Local CurrChunkData% = 0, MaxChunks% = JsonGetArraySize(SCP1499Chunks)
	
	Repeat
		Local ChunkFound% = False
		
		For ch.Chunk = Each Chunk
			If ch\x = x And ch\z = z
				ChunkFound = True
				Exit
			EndIf
		Next
		If (Not ChunkFound)
			CurrChunkData = CHUNKDATA[Abs(((x + 32) / 40) Mod 64) + Abs((((z + 32) / 40) Mod 64) * 64)]
			ch2.Chunk = CreateChunk(CurrChunkData, x, y, z)
		EndIf
		x += 40.0
		If x > ChunkMaxDistance + ChunkX
			z += 40.0
			x = (-ChunkMaxDistance) + ChunkX
		EndIf
	Until z > ChunkMaxDistance + ChunkZ
	
	For ch.Chunk = Each Chunk
		If (Not ch\IsSpawnChunk)
			If (Not IsEqual(ChunkX, ch\x, ChunkMaxDistance)) Lor (Not IsEqual(ChunkZ, ch\z, ChunkMaxDistance)) Then RemoveChunk(ch)
		EndIf
	Next
	
	Local CurrNPCNumber% = 0
	
	For n.NPCs = Each NPCs
		If n\NPCType = NPCType1499_1 Then CurrNPCNumber += 1
	Next
	
	Local MaxNPCs% = 32 ; ~ The maximum amount of NPCs in dimension_1499
	Local e.Events
	
	For e.Events = Each Events
		If e\room = PlayerRoom
			If e\room\NPC[0] <> Null
				MaxNPCs = 16
				Exit
			EndIf
		EndIf
	Next
	
	If CurrNPCNumber < MaxNPCs
		Select Rand(8)
			Case 1
				;[Block]
				n.NPCs = CreateNPC(NPCType1499_1, PlayerPosX + Rnd(40.0, 80.0), PlayerRoomY, PlayerPosZ + Rnd(40.0, 80.0))
				;[End Block]
			Case 2
				;[Block]
				n.NPCs = CreateNPC(NPCType1499_1, PlayerPosX + Rnd(40.0, 80.0), PlayerRoomY, PlayerPosZ + Rnd(-40.0, 40.0))
				;[End Block]
			Case 3
				;[Block]
				n.NPCs = CreateNPC(NPCType1499_1, PlayerPosX + Rnd(40.0, 80.0), PlayerRoomY, PlayerPosZ + Rnd(-40.0, -80.0))
				;[End Block]
			Case 4
				;[Block]
				n.NPCs = CreateNPC(NPCType1499_1, PlayerPosX + Rnd(-40.0, 40.0), PlayerRoomY, PlayerPosZ + Rnd(-40.0, -80.0))
				;[End Block]
			Case 5
				;[Block]
				n.NPCs = CreateNPC(NPCType1499_1, PlayerPosX + Rnd(-40.0, -80.0), PlayerRoomY, PlayerPosZ + Rnd(-40.0, -80.0))
				;[End Block]
			Case 6
				;[Block]
				n.NPCs = CreateNPC(NPCType1499_1, PlayerPosX + Rnd(-40.0, -80.0), PlayerRoomY, PlayerPosZ + Rnd(-40.0, 40.0))
				;[End Block]
			Case 7
				;[Block]
				n.NPCs = CreateNPC(NPCType1499_1, PlayerPosX + Rnd(-40.0, -80.0), PlayerRoomY, PlayerPosZ + Rnd(40.0, 80.0))
				;[End Block]
			Case 8
				;[Block]
				n.NPCs = CreateNPC(NPCType1499_1, PlayerPosX + Rnd(-40.0, 40.0), PlayerRoomY, PlayerPosZ + Rnd(40.0, 80.0))
				;[End Block]
		End Select
		If Rand(2) = 1 Then n\State2 = 500.0 * 3.0
		n\Angle = Rnd(360.0)
	Else
		For n.NPCs = Each NPCs
			If n\NPCType = NPCType1499_1
				If n\PrevState = 0
					; ~ This will be updated like this so that new NPCs can spawn for the player
					If EntityDistanceSquared(n\Collider, me\Collider) > ChunkMaxDistEx Lor EntityY(n\Collider) < y - 5.0 Then RemoveNPC(n)
				EndIf
			EndIf
		Next
	EndIf
	
End Function

Function HideChunks%()
	Local ch.Chunk
	
	For ch.Chunk = Each Chunk
		If (Not ch\IsSpawnChunk) Then RemoveChunk(ch)
	Next
End Function

Function RemoveChunk%(ch.Chunk)
	Local i%
	
	For i = 0 To MaxChunksAmount - 1
		If ch\OBJ[i] <> 0 Then FreeEntity(ch\OBJ[i]) : ch\OBJ[i] = 0
	Next
	FreeEntity(ch\PlatForm) : ch\PlatForm = 0
	FreeEntity(ch\ChunkPivot) : ch\ChunkPivot = 0
	Delete(ch)
End Function

Function RemoveChunkPart%(chp.ChunkPart)
	Local i%
	
	For i = 0 To MaxChunksAmount - 1
		If chp\OBJ[i] <> 0 Then FreeEntity(chp\OBJ[i]) : chp\OBJ[i] = 0
	Next
	Delete(chp)
End Function



;~IDEal Editor Parameters:
;~C#Blitz3D TSS