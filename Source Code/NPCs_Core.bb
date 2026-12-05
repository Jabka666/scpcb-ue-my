Include "Source Code\NPCs_AI_Core.bb"

; ~ NPC ID Constants
;[Block]
Const NPCType008_1% = 0, NPCType008_1_Surgeon% = 1, NPCType035_Tentacle% = 2, NPCType049% = 3, NPCType049_2% = 4, NPCType066% = 5, NPCType096% = 6
Const NPCType106% = 7, NPCType173% = 8, NPCType372% = 9, NPCType457% = 10, NPCType513_1% = 11, NPCType860_2% = 12, NPCType939% = 13
Const NPCType966% = 14, NPCType999% = 15, NPCType1048% = 16, NPCType1048_A% = 17, NPCType1499_1% = 18

Const NPCTypeApache% = 19, NPCTypeClerk% = 20, NPCTypeCockroach% = 21, NPCTypeD% = 22, NPCTypeGuard% = 23, NPCTypeMTF% = 24
;[End Block]

Const MaxPathLocations% = 21
Const PathLocationDist# = 0.04
Const MaxNPCEmitters% = 18

Type NPCs
	Field NPCType%, ID%
	Field OBJ%, OBJ2%, OBJ3%, Collider%
	Field CollRadiusW#, CollRadiusH#, CollRadiusCenter#
	Field DropSpeed#, FallingPickDistance#
	Field State#, State2#, State3#, TempState#, PrevState%
	Field Frame#, Angle#, AnimTimer#
	Field Sound%, SoundCHN%
	Field Sound2%, SoundCHN2%
	Field SoundCHN_IsStream%, SoundCHN2_IsStream%
	Field Speed#, CurrSpeed#
	Field Texture$
	Field Idle#, IdleTimer#
	Field Reload#
	Field LastSeen#
	Field PrevX#, PrevY#, PrevZ#
	Field Target.NPCs, TargetID%
	Field EnemyX#, EnemyY#, EnemyZ#
	Field Path.WayPoints[MaxPathLocations], PathStatus%, PathTimer#, PathLocation%
	Field HideFromNVG%
	Field NVGX#, NVGY#, NVGZ#, NVGName$
	Field GravityMult#, MaxGravity#, GravityUpdateTimer#
	Field IsDead%
	Field BlinkTimer# = 1.0
	Field BonePitch#, BoneYaw#, BoneRoll#
	Field InFacility%
	Field HP%
	Field ModelScale#
	Field TextureID% = -1
	Field HasAsset% = False
	Field AssetID%
	Field HasAnim%
	Field Contained% = False
	Field CurrentRoom.Rooms
	Field TargetUpdateTimer#
	Field IceTimer#
	Field TeslaHit% = False
	Field NPCEmitter.Emitter[MaxNPCEmitters]
	Field Bones%[MaxNPCEmitters]
	Field ShootLight%
	Field Nearby%
End Type

Const NPCsFile$ = "Data\NPCs.ini"

Global ForestNPC%, ForestNPCTex%, ForestNPCData#[3]

Function CreateNPC.NPCs(NPCType%, x#, y#, z#)
	CatchErrors("CreateNPC(" + NPCType + ", " + x + ", " + y + ", " + z)
	
	Local n.NPCs, n2.NPCs
	Local Temp#, i%, Tex%
	Local MeshW#, MeshH#, MeshD#
	
	n.NPCs = New NPCs
	n\NPCType = NPCType
	n\GravityMult = 1.0
	n\MaxGravity = -0.2
	n\CollRadiusW = 0.2
	n\CollRadiusCenter = -0.15
	n\FallingPickDistance = 10.0
	n\HasAnim = True
	Select NPCType
		Case NPCType008_1_Surgeon
			;[Block]
			n\NVGName = GetLocalString("npc", "human")
			n\CollRadiusH = 0.4
			n\Speed = 0.016
			n\HP = 100
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_008_1_SURGEON_MODEL])
			Temp = 0.5 / MeshWidth(n\OBJ)
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			MeshW = MeshWidth(n\OBJ) : MeshH = MeshHeight(n\OBJ) : MeshD = MeshDepth(n\OBJ)
			MeshCullBox(n\OBJ, -MeshW * 1.5, -MeshH * 1.5, -MeshD * 1.5, MeshW * 3.0, MeshH * 3.0, MeshD * 3.0)
			SetNPCFrame(n, 11.0)
			
			If NPCSound[SOUND_NPC_008_1_BREATH] = 0 Then NPCSound[SOUND_NPC_008_1_BREATH] = LoadSound_Strict("SFX\SCP\008_1\Breath.ogg")
			;[End Block]
		Case NPCType008_1
			;[Block]
			n\NVGName = GetLocalString("npc", "human")
			n\CollRadiusH = 0.4
			n\Speed = 0.016
			n\HP = 100
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_008_1_MODEL])
			Temp = 0.51 / MeshWidth(n\OBJ)
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			MeshW = MeshWidth(n\OBJ) : MeshH = MeshHeight(n\OBJ) : MeshD = MeshDepth(n\OBJ)
			MeshCullBox(n\OBJ, -MeshW * 1.5, -MeshH * 1.5, -MeshD * 1.5, MeshW * 3.0, MeshH * 3.0, MeshD * 3.0)
			SetNPCFrame(n, 11.0)
			
			If NPCSound[SOUND_NPC_008_1_BREATH] = 0 Then NPCSound[SOUND_NPC_008_1_BREATH] = LoadSound_Strict("SFX\SCP\008_1\Breath.ogg")
			;[End Block]
		Case NPCType035_Tentacle
			;[Block]
			n\NVGName = GetLocalString("npc", "undefine")
			n\CollRadiusW = 0.16
			n\CollRadiusH = 0.32
			n\HP = 400
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_035_TENTACLE_MODEL])
			Temp = 0.055
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			SetNPCFrame(n, 283.0)
			
			If NPCSound[SOUND_NPC_035_TENTACLE_IDLE] = 0 Then NPCSound[SOUND_NPC_035_TENTACLE_IDLE] = LoadSound_Strict("SFX\SCP\035_Tentacle\TentacleIdle.ogg")
			;[End Block]
		Case NPCType049
			;[Block]
			n\NVGName = "SCP-049"
			n\CollRadiusH = 0.4
			n\Speed = 0.017
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_049_MODEL])
			Temp = 1.2
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			
			If NPCSound[SOUND_NPC_049_BREATH] = 0 Then NPCSound[SOUND_NPC_049_BREATH] = LoadSound_Strict("SFX\SCP\049\Breath.ogg")
			;[End Block]
		Case NPCType049_2
			;[Block]
			n\NVGName = GetLocalString("npc", "human")
			n\CollRadiusH = 0.4
			n\Speed = 0.01
			n\HP = 150
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_049_2_MODEL])
			Temp = 0.116
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			MeshW = MeshWidth(n\OBJ) : MeshH = MeshHeight(n\OBJ) : MeshD = MeshDepth(n\OBJ)
			MeshCullBox(n\OBJ, -MeshW, -MeshH, -MeshD, MeshW * 2.0, MeshH * 2.0, MeshD * 2.0)
			
			If NPCSound[SOUND_NPC_049_2_BREATH] = 0 Then NPCSound[SOUND_NPC_049_2_BREATH] = LoadSound_Strict("SFX\SCP\049_2\Breath.ogg")
			If NPCSound[SOUND_NPC_049_2_RESTING] = 0 Then NPCSound[SOUND_NPC_049_2_RESTING] = LoadSound_Strict("SFX\SCP\049_2\Resting.ogg")
			;[End Block]
		Case NPCType066
			;[Block]
			n\NVGName = "SCP-066"
			n\CollRadiusW = 0.14
			n\CollRadiusCenter = -0.04
			n\Speed = 0.02
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_066_MODEL])
			Temp = 0.068
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			;[End Block]
		Case NPCType096
			;[Block]
			n\NVGName = "SCP-096"
			n\CollRadiusW = 0.23
			n\CollRadiusH = 0.46
			n\Speed = 0.06
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_096_MODEL])
			Temp = 0.2
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			MeshW = MeshWidth(n\OBJ) * 2.0 : MeshH = MeshHeight(n\OBJ) * 2.0 : MeshD = MeshDepth(n\OBJ) * 2.0
			MeshCullBox(n\OBJ, -MeshW, -MeshH, -MeshD, MeshW, MeshH * 2.0, MeshD * 2.0)
			
			n\OBJ2 = CreateSprite(FindChild(n\OBJ, "Reyelid"))
			ScaleSprite(n\OBJ2, 0.07, 0.08)
			EntityOrder(n\OBJ2, -5)
			EntityTexture(n\OBJ2, t\OverlayTextureID[2])
			HideEntity(n\OBJ2)
			;[End Block]
		Case NPCType106
			;[Block]
			n\NVGName = "SCP-106"
			n\Speed = 0.014
			n\GravityMult = 0.0
			n\MaxGravity = 0.0
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_106_MODEL])
			n\ModelScale = 0.1136
			ScaleEntity(n\OBJ, n\ModelScale, n\ModelScale, n\ModelScale)
			;[End Block]
		Case NPCType173
			;[Block]
			n\NVGName = "SCP-173"
			n\CollRadiusH = 0.4
			n\HasAnim = False
			n\Speed = 0.38
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_173_MODEL])
			n\OBJ2 = CopyEntity(n_I\NPCModelID[NPC_173_HEAD_MODEL])
			
			; ~ Set a fastive texture
			Select Left(CurrentDate(), 7)
				Case "31 Oct "
					;[Block]
					n_I\IsHalloween = True
					Tex = LoadTexture_Strict("GFX\NPCs\scp_173_H.png")
					;[End Block]
				Case "01 Jan "
					;[Block]
					n_I\IsNewYear = True
					Tex = LoadTexture_Strict("GFX\NPCs\scp_173_NY.png")
					;[End Block]
				Case "01 Apr "
					;[Block]
					n_I\IsAprilFools = True
					Tex = LoadTexture_Strict("GFX\NPCs\scp_173_J.png")
					;[End Block]
			End Select
			If Tex <> 0
				EntityTexture(n\OBJ, Tex)
				EntityTexture(n\OBJ2, Tex)
				DeleteSingleTextureEntryFromCache(Tex) : Tex = 0
			EndIf
			Temp = 0.3 / MeshDepth(n\OBJ)
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			ScaleEntity(n\OBJ2, Temp, Temp, Temp)
			
			n\OBJ3 = CopyEntity(n_I\NPCModelID[NPC_173_BOX_MODEL])
			ScaleEntity(n\OBJ3, RoomScale, RoomScale, RoomScale)
			HideEntity(n\OBJ3)
			;[End Block]
		Case NPCType372
			;[Block]
			n\NVGName = "SCP-372"
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_372_MODEL])
			Temp = 0.50 / MeshWidth(n\OBJ)
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			HideEntity(n\OBJ)
			;[End Block]
		Case NPCType457
			;[Block]
			n\NVGName = "SCP-457"
			n\CollRadiusW = 0.14
			n\CollRadiusH = 0.28
			n\Speed = 0.025
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ2 = CreateLight(DEFERRED_LIGHT_POINT, n\Collider)
			LightRange(n\OBJ2, 4.0)
			LightColor(n\OBJ2, 255.0, 140.0, 50.0)
			LightCastShadows(n\OBJ2, True)
			LightScattering(n\OBJ2, 1.0)
			LightIntensity(n\OBJ2, 2.0)
			MoveEntity(n\OBJ2, 0.0, n\CollRadiusW * 2.0, 0.0)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_CLASS_D_MODEL])
			Temp = 0.51 / MeshWidth(n\OBJ)
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			EntityAlpha(n\OBJ, 0.0)
			
			Local BoneName$
			
			For i = 0 To 13
				Select i
					Case 0
						;[Block]
						BoneName = "Bip01_R_Finger0"
						;[End Block]
					Case 1
						;[Block]
						BoneName = "Bip01_R_Forearm"
						;[End Block]
					Case 2
						;[Block]
						BoneName = "Bip01_R_UpperArm"
						;[End Block]
					Case 3
						;[Block]
						BoneName = "Bip01_L_UpperArm"
						;[End Block]
					Case 4
						;[Block]
						BoneName = "Bip01_L_Forearm"
						;[End Block]
					Case 5
						;[Block]
						BoneName = "Bip01_L_Finger0"
						;[End Block]
					Case 6
						;[Block]
						BoneName = "Bip01_L_Foot"
						;[End Block]
					Case 7
						;[Block]
						BoneName = "Bip01_L_Calf"
						;[End Block]
					Case 8
						;[Block]
						BoneName = "Bip01_R_Foot"
						;[End Block]
					Case 9
						;[Block]
						BoneName = "Bip01_R_Calf"
						;[End Block]
					Case 10
						;[Block]
						BoneName = "Bip01_Head"
						;[End Block]
					Case 11
						;[Block]
						BoneName = "Bip01_Pelvis"
						;[End Block]
					Case 12
						;[Block]
						BoneName = "Bip01_Spine1"
						;[End Block]
					Case 13
						;[Block]
						BoneName = "Bip01_Neck"
						;[End Block]
				End Select
				
				n\Bones[i] = FindChild(n\OBJ, BoneName)
				n\NPCEmitter.Emitter[i] = SetEmitter(Null, EntityX(n\Bones[i], True), EntityY(n\Bones[i], True), EntityZ(n\Bones[i], True), 36)
				EntityParent(n\NPCEmitter[i]\Owner, n\Bones[i])
			Next
			
			If NPCSound[SOUND_NPC_457_SIGHTING] = 0 Then NPCSound[SOUND_NPC_457_SIGHTING] = LoadSound_Strict("SFX\SCP\457\Sighting.ogg")
			If NPCSound[SOUND_NPC_457_FIRE] = 0 Then NPCSound[SOUND_NPC_457_FIRE] = LoadSound_Strict("SFX\SCP\457\FireLoop.ogg")
			;[End Block]
		Case NPCType513_1
			;[Block]
			n\NVGName = "SCP-513-1"
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_513_1_MODEL])
			HideEntity(n\OBJ)
			n\OBJ2 = CopyEntity(n\OBJ)
			EntityAlpha(n\OBJ2, 0.6)
			HideEntity(n\OBJ2)
			n\MaxGravity = 0.0
			
			Temp = 1.8 / MeshWidth(n\OBJ)
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			ScaleEntity(n\OBJ2, Temp, Temp, Temp)
			;[End Block]
		Case NPCType860_2
			;[Block]
			n\NVGName = GetLocalString("npc", "undefine")
			n\CollRadiusW = 0.45
			n\Speed = 0.08
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_860_2_MODEL])
			Temp = 0.025
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			MeshW = MeshWidth(n\OBJ) * 2.0 : MeshH = MeshHeight(n\OBJ) * 2.0 : MeshD = MeshDepth(n\OBJ) * 2.0
			MeshCullBox(n\OBJ, -MeshW, -MeshH, -MeshD, MeshW, MeshH * 2.0, MeshD * 2.0)
			EntityFX(n\OBJ, 1)
			
			n\OBJ2 = CreateSprite()
			ScaleSprite(n\OBJ2, 0.1, 0.1)
			Tex = LoadTexture_Strict("GFX\NPCs\scp_860_2_eyes.png", 1 + 2)
			EntityTexture(n\OBJ2, Tex)
			DeleteSingleTextureEntryFromCache(Tex) : Tex = 0
			EntityFX(n\OBJ2, 1 + 8)
			EntityBlend(n\OBJ2, 3)
			SpriteViewMode(n\OBJ2, 2)
			HideEntity(n\OBJ2)
			
			If ForestNPC = 0
				ForestNPC = CreateSprite()
				ScaleSprite(ForestNPC, 0.75 * (140.0 / 410.0), 0.75)
				SpriteViewMode(ForestNPC, 4)
				EntityFX(ForestNPC, 1 + 8)
				ForestNPCTex = LoadAnimTexture_Strict("GFX\NPCs\AgentIJ.AIJ", 1 + 2, 140, 410, 0, 4, DeleteAllTextures)
				ForestNPCData[0] = 0.0
				EntityTexture(ForestNPC, ForestNPCTex, ForestNPCData[0])
				ForestNPCData[1] = 0.0
				ForestNPCData[2] = 0.0
				HideEntity(ForestNPC)
			EndIf
			;[End Block]
		Case NPCType939
			;[Block]
			i = 1
			For n2.NPCs = Each NPCs
				If n <> n2
					If n\NPCType = n2\NPCType Then i += 1
				EndIf
			Next
			n\NVGName = "SCP-939-" + i
			n\CollRadiusW = 0.34
			n\Speed = 0.04
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_939_MODEL])
			Temp = 0.6
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			;[End Block]
		Case NPCType966
			;[Block]
			i = 1
			For n2.NPCs = Each NPCs
				If n <> n2
					If n\NPCType = n2\NPCType Then i += 1
				EndIf
			Next
			n\NVGName = "SCP-966-" + i
			n\CollRadiusW = 0.16
			n\CollRadiusH = 0.32
			n\Speed = 0.01
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_966_MODEL])
			Temp = 0.0115 * Rnd(0.875, 1.0)
			n\ModelScale = Temp
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			SetNPCFrame(n, 15.0)
			;[End Block]
		Case NPCType999
			;[Block]
			n\NVGName = "SCP-999"
			n\CollRadiusW = 0.14
			n\CollRadiusCenter = -0.04
			n\Speed = 0.009
			n\State2 = 1.0
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_999_MODEL])
			Temp = 0.0035
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			;[End Block]
		Case NPCType1048
			;[Block]
			n\NVGName = "SCP-1048"
			n\CollRadiusW = 0.07
			n\CollRadiusH = 0.2
			n\CollRadiusCenter = -0.05
			n\GravityMult = 0.0
			n\MaxGravity = 0.0
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_1048_MODEL])
			EntityPickMode(n\OBJ, True) ; ~ We can use that because SCP-1048 is a fully scripted NPC
			Temp = 0.05
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			;[End Block]
		Case NPCType1048_A
			;[Block]
			n\NVGName = GetLocalString("npc", "undefine")
			n\CollRadiusW = 0.07
			n\CollRadiusH = 0.16
			n\CollRadiusCenter = -0.01
			n\Speed = 0.01
			n\HP = 60
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_1048_A_MODEL])
			Temp = 0.05 * Rnd(0.9, 1.1)
			n\ModelScale = Temp
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			;[End Block]
		Case NPCType1499_1
			;[Block]
			n\NVGName = GetLocalString("npc", "undefine")
			n\CollRadiusW = 0.26
			n\Speed = 0.015 * Rnd(0.9, 1.1)
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_1499_1_MODEL])
			Temp = 0.02 * Rnd(0.8, 1.0)
			n\ModelScale = Temp
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			EntityFX(n\OBJ, 1)
			EntityAutoFade(n\OBJ, 37.5, 44.25)
			;[End Block]
		Case NPCTypeApache
			;[Block]
			n\NVGName = GetLocalString("npc", "apache")
			n\CollRadiusW = 3.0
			n\GravityMult = 0.0
			n\CollRadiusCenter = 0.0
			n\MaxGravity = 0.0
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityType(n\Collider, HIT_APACHE)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_APACHE_MODEL])
			
			n\OBJ2 = CopyEntity(n_I\NPCModelID[NPC_APACHE_ROTOR_1_MODEL])
			EntityParent(n\OBJ2, n\OBJ)
			
			For i = -1 To 1 Step 2
				Local Rotor2% = CopyEntity(n\OBJ2, n\OBJ2)
				
				RotateEntity(Rotor2, 0.0, 4.0 * i, 0.0)
				EntityAlpha(Rotor2, 0.5)
			Next
			
			n\OBJ3 = CopyEntity(n_I\NPCModelID[NPC_APACHE_ROTOR_2_MODEL])
			EntityParent(n\OBJ3, n\OBJ)
			PositionEntity(n\OBJ3, 0.0, 2.15, -5.48)
			
			For i = -1 To 1 Step 2
				Local Light1% = CreateLight(3, n\OBJ)
				
				LightRange(Light1, 4300.0 * RoomScale)
				LightColor(Light1, 255.0, 255.0, 255.0)
				LightCastShadows(Light1, True)
				LightFOV(Light1, 75.0)
				PositionEntity(Light1, 1.5 * i, 0.57, -0.25)
				RotateEntity(Light1, 90.0, 0.0, 0.0)
				
				Local LightSprite% = CreateSprite(Light1)
				
				ScaleSprite(LightSprite, 0.13, 0.13)
				EntityTexture(LightSprite, misc_I\LightSpriteID[LIGHT_SPRITE_DEFAULT])
				EntityBlend(LightSprite, 3)
				EntityFX(LightSprite, 1 + 8)
			Next
			Temp = 0.7
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			
			If NPCSound[SOUND_NPC_APACHE_PROPELLER] = 0 Then NPCSound[SOUND_NPC_APACHE_PROPELLER] = LoadSound_Strict("SFX\Character\Apache\Propeller.ogg")
			;[End Block]
		Case NPCTypeD, NPCTypeClerk
			;[Block]
			Local Name$ = "Class D"
			Local ModelID% = NPC_CLASS_D_MODEL
			
			If n\NPCType = NPCTypeClerk
				Name = "Clerk"
				ModelID = NPC_CLERK_MODEL
			EndIf
			
			n\NVGName = GetLocalString("npc", "human")
			n\CollRadiusH = 0.4
			n\Speed = 0.02
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[ModelID])
			Temp = 0.51 / MeshWidth(n\OBJ)
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			MeshW = MeshWidth(n\OBJ) : MeshH = MeshHeight(n\OBJ) : MeshD = MeshDepth(n\OBJ)
			MeshCullBox(n\OBJ, -MeshW * 1.5, -MeshH * 1.5, -MeshD * 1.5, MeshW * 3.0, MeshH * 3.0, MeshD * 3.0)
			;[End Block]
		Case NPCTypeCockroach
			;[Block]
			n\NVGName = "Cockroach"
			n\CollRadiusW = 0.05
			n\CollRadiusCenter = 0.0
			n\Speed = 0.02
			n\GravityMult = 0.0
			n\MaxGravity = 0.0
			n\HP = 1
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW)
			EntityType(n\Collider, 0)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_COCKROACH_MODEL])
			n\ModelScale = 0.024 * Rnd(0.9, 1.1)
			ScaleEntity(n\OBJ, n\ModelScale, n\ModelScale, n\ModelScale)
			;[End Block]
		Case NPCTypeGuard
			;[Block]
			n\NVGName = GetLocalString("npc", "human")
			n\CollRadiusH = 0.4
			n\Speed = 0.02
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_GUARD_MODEL])
			Temp = 0.116
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			MeshW = MeshWidth(n\OBJ) : MeshH = MeshHeight(n\OBJ) : MeshD = MeshDepth(n\OBJ)
			MeshCullBox(n\OBJ, -MeshW, -MeshH, -MeshD, MeshW * 2.0, MeshH * 2.0, MeshD * 2.0)
			
			n\ShootLight = CreateLight(DEFERRED_LIGHT_POINT)
			LightRange(n\ShootLight, 700.0 * LightRangeScale)
			LightColor(n\ShootLight, 255.0, 200.0, 100.0)
			LightCastShadows(n\ShootLight, True)
			LightScattering(n\ShootLight, 2.0)
			PositionEntity(n\ShootLight, x, y, z)
			HideEntity(n\ShootLight)
			;[End Block]
		Case NPCTypeMTF
			;[Block]
			n\NVGName = GetLocalString("npc", "human")
			n\CollRadiusH = 0.4
			n\Speed = 0.022
			n\MaxGravity = -0.03
			n\HP = 100
			
			n\Collider = CreatePivot()
			EntityRadius(n\Collider, n\CollRadiusW, n\CollRadiusH)
			EntityCenter(n\Collider, 0.0, n\CollRadiusCenter, 0.0)
			EntityType(n\Collider, HIT_PLAYER)
			
			n\OBJ = CopyEntity(n_I\NPCModelID[NPC_MTF_MODEL])
			Temp = 0.12
			ScaleEntity(n\OBJ, Temp, Temp, Temp)
			MeshW = MeshWidth(n\OBJ) : MeshH = MeshHeight(n\OBJ) : MeshD = MeshDepth(n\OBJ)
			MeshCullBox(n\OBJ, -MeshW, -MeshH, -MeshD, MeshW * 2.0, MeshH * 2.0, MeshD * 2.0) 
			
			n\ShootLight = CreateLight(DEFERRED_LIGHT_POINT)
			LightRange(n\ShootLight, 700.0 * LightRangeScale)
			LightColor(n\ShootLight, 255.0, 200.0, 100.0)
			LightCastShadows(n\ShootLight, True)
			LightScattering(n\ShootLight, 2.0)
			PositionEntity(n\ShootLight, x, y, z)
			HideEntity(n\ShootLight)
			
			If NPCSound[SOUND_NPC_MTF_BEEP] = 0 Then NPCSound[SOUND_NPC_MTF_BEEP] = LoadSound_Strict("SFX\Character\MTF\Beep.ogg")
			If NPCSound[SOUND_NPC_MTF_BREATH] = 0 Then NPCSound[SOUND_NPC_MTF_BREATH] = LoadSound_Strict("SFX\Character\MTF\Breath.ogg")
			;[End Block]
	End Select
	PositionEntity(n\Collider, x, y, z, True)
	ResetEntity(n\Collider)
	
	PositionEntity(n\OBJ, x, y, z, True)
	SetDeferredEntity(n\OBJ, opt\LightingQuality = 4)
	If n\OBJ2 <> 0 Then SetDeferredEntity(n\OBJ2, opt\LightingQuality = 4)
	If n\OBJ3 <> 0 Then SetDeferredEntity(n\OBJ3, opt\LightingQuality = 4)
	
	n\ID = 0
	n\ID = FindFreeNPCID()
	
	If n\CollRadiusH = 0.0 Then n\CollRadiusH = n\CollRadiusW
	
	NPCSpeedChange(n)
	
	CatchErrors("Uncaught: CreateNPC(" + NPCType + ", " + x + ", " + y + ", " + z)
	
	Return(n)
End Function

Function CreateNPCAsset%(n.NPCs, AssetID% = 0)
	Local Temp#, i%, BoneName$
	Local PrevYaw#, PrevFrame#, PrevX#, PrevY#, PrevZ#
	
	Select n\NPCType
		Case NPCTypeD
			;[Block]
			Select AssetID
				Case 0
					;[Block]
					If n\OBJ2 <> 0
						EntityParent(n\OBJ2, 0)
						FreeEntity(n\OBJ2) : n\OBJ2 = 0
					EndIf
					
					; ~ Save model parameters
					PrevYaw = EntityYaw(n\OBJ)
					PrevX = EntityX(n\OBJ)
					PrevY = EntityY(n\OBJ)
					PrevZ = EntityZ(n\OBJ)
					PrevFrame = AnimTime(n\OBJ)
					
					; ~ Reset parameters
					RotateEntity(n\OBJ, 0.0, 0.0, 0.0)
					PositionEntity(n\OBJ, 0.0, 0.0, 0.0)
					SetNPCFrame(n, 1.0)
					
					; ~ Load the mask and apply to model
					If I_035\Sad
						n\OBJ2 = LoadMesh_Strict("GFX\NPCs\scp_035_sad.b3d")
					Else
						n\OBJ2 = LoadMesh_Strict("GFX\NPCs\scp_035_smile.b3d")
					EndIf
					Temp = 0.51 / MeshWidth(n\OBJ)
					ScaleEntity(n\OBJ2, Temp, Temp, Temp, True)
					PositionEntity(n\OBJ2, 0.0, 0.86, -0.094, True)
					RotateEntity(n\OBJ2, 0.0, EntityYaw(n\OBJ, True), 0.0, True)
					EntityParent(n\OBJ2, FindChild(n\OBJ, "Bip01_Head"))
					
					; ~ Bring back the model
					RotateEntity(n\OBJ, 0.0, PrevYaw, 0.0)
					PositionEntity(n\OBJ, PrevX, PrevY, PrevZ)
					SetNPCFrame(n, PrevFrame)
					;[End Block]
				Case 1
					;[Block]
					For i = 0 To 11
						Select i
							Case 0
								;[Block]
								BoneName = "Bip01_R_Forearm"
								;[End Block]
							Case 1
								;[Block]
								BoneName = "Bip01_R_UpperArm"
								;[End Block]
							Case 2
								;[Block]
								BoneName = "Bip01_L_UpperArm"
								;[End Block]
							Case 3
								;[Block]
								BoneName = "Bip01_L_Forearm"
								;[End Block]
							Case 4
								;[Block]
								BoneName = "Bip01_L_Foot"
								;[End Block]
							Case 5
								;[Block]
								BoneName = "Bip01_L_Calf"
								;[End Block]
							Case 6
								;[Block]
								BoneName = "Bip01_R_Foot"
								;[End Block]
							Case 7
								;[Block]
								BoneName = "Bip01_R_Calf"
								;[End Block]
							Case 8
								;[Block]
								BoneName = "Bip01_Head"
								;[End Block]
							Case 9
								;[Block]
								BoneName = "Bip01_Pelvis"
								;[End Block]
							Case 10
								;[Block]
								BoneName = "Bip01_Spine1"
								;[End Block]
							Case 11
								;[Block]
								BoneName = "Bip01_Neck"
								;[End Block]
						End Select
						
						n\Bones[i] = FindChild(n\OBJ, BoneName)
						n\NPCEmitter.Emitter[i] = SetEmitter(Null, EntityX(n\Bones[i], True), EntityY(n\Bones[i], True), EntityZ(n\Bones[i], True), 41)
						If i = 10 Then n\NPCEmitter[i]\State = 4
						EntityParent(n\NPCEmitter[i]\Owner, n\Bones[i])
					Next
					
					n\OBJ2 = CreateLight(DEFERRED_LIGHT_POINT, n\Collider)
					LightRange(n\OBJ2, 2.0)
					LightColor(n\OBJ2, 255.0, 140.0, 50.0)
					LightCastShadows(n\OBJ2, False)
					LightScattering(n\OBJ2, 0.0)
					MoveEntity(n\OBJ2, 0.0, n\CollRadiusW * 2.0, 0.0)
					;[End Block]
				Case 2
					;[Block]
					For i = 0 To 2
						Select i
							Case 0
								;[Block]
								BoneName = "Bip01_Spine"
								;[End Block]
							Case 1
								;[Block]
								BoneName = "Bip01_Spine1"
								;[End Block]
							Case 2
								;[Block]
								BoneName = "Bip01_Spine2"
								;[End Block]
						End Select
						n\Bones[i] = FindChild(n\OBJ, BoneName)
						n\NPCEmitter.Emitter[i] = SetEmitter(Null, EntityX(n\Bones[i], True), EntityY(n\Bones[i], True), EntityZ(n\Bones[i], True), 41)
						If i = 1 Then n\NPCEmitter[i]\State = 4
						EntityParent(n\NPCEmitter[i]\Owner, n\Bones[i])
					Next
					
					n\OBJ2 = CreateLight(DEFERRED_LIGHT_POINT, n\Collider)
					LightRange(n\OBJ2, 2.0)
					LightColor(n\OBJ2, 255.0, 140.0, 50.0)
					LightCastShadows(n\OBJ2, False)
					LightScattering(n\OBJ2, 0.0)
					MoveEntity(n\OBJ2, 0.0, n\CollRadiusW * 2.0, 0.0)
					;[End Block]
				Case 3
					;[Block]
					If NPCSound[SOUND_NPC_VEHICLE_IDLE] = 0 Then NPCSound[SOUND_NPC_VEHICLE_IDLE] = LoadSound_Strict("SFX\Character\Vehicle\Idle.ogg")
					If NPCSound[SOUND_NPC_VEHICLE_MOVING] = 0 Then NPCSound[SOUND_NPC_VEHICLE_MOVING] = LoadSound_Strict("SFX\Character\Vehicle\Move.ogg")
					
					PrevYaw = EntityYaw(n\OBJ)
					PrevX = EntityX(n\OBJ)
					PrevY = EntityY(n\OBJ)
					PrevZ = EntityZ(n\OBJ)
					
					n\OBJ2 = CopyEntity(n_I\NPCModelID[NPC_VEHICLE_MODEL])
					Temp = 1.796 / MeshWidth(n\OBJ2)
					ScaleEntity(n\OBJ2, Temp, Temp, Temp)
					
					HideEntity(n\OBJ2)
					PositionEntity(n\OBJ2, PrevX - 0.42, PrevY - 0.5, PrevZ + 1.75)
					RotateEntity(n\OBJ2, 0.0, PrevYaw + 180.0, 0.0)
					EntityParent(n\OBJ2, n\OBJ)
					;[End Block]
			End Select
			;[End Block]
		Case NPCTypeGuard
			;[Block]
			Select AssetID
				Case 0
					;[Block]
					If NPCSound[SOUND_NPC_VEHICLE_IDLE] = 0 Then NPCSound[SOUND_NPC_VEHICLE_IDLE] = LoadSound_Strict("SFX\Character\Vehicle\Idle.ogg")
					If NPCSound[SOUND_NPC_VEHICLE_MOVING] = 0 Then NPCSound[SOUND_NPC_VEHICLE_MOVING] = LoadSound_Strict("SFX\Character\Vehicle\Move.ogg")
					
					PrevYaw = EntityYaw(n\OBJ)
					PrevX = EntityX(n\OBJ)
					PrevY = EntityY(n\OBJ)
					PrevZ = EntityZ(n\OBJ)
					
					RotateEntity(n\OBJ, 0.0, -180.0, 0.0)
					PositionEntity(n\OBJ, 0.0, 0.0, 0.0)
					
					n\OBJ2 = CopyEntity(n_I\NPCModelID[NPC_VEHICLE_MODEL])
					Temp = 0.116
					Temp = (Temp + 1.68) / MeshWidth(n\OBJ2)
					ScaleEntity(n\OBJ2, Temp, Temp, Temp)
					
					PositionEntity(n\OBJ, -0.42, 0.3, 1.75, True)
					RotateEntity(n\OBJ, 0.0, EntityYaw(n\OBJ2, True) + 180.0, 0.0, True)
					EntityParent(n\OBJ, n\OBJ2)
					HideEntity(n\OBJ2)
					
					PositionEntity(n\OBJ2, PrevX, PrevY, PrevZ)
					RotateEntity(n\OBJ2, 0.0, PrevYaw + 180.0, 0.0)
					;[End Block]
			End Select
			;[End Block]
	End Select
	If n\OBJ2 <> 0 Then SetDeferredEntity(n\OBJ2, opt\LightingQuality = 4)
	
	n\AssetID = AssetID
	n\HasAsset = True
End Function

Function RemoveNPC%(n.NPCs)
	If n = Null Then Return
	
	CatchErrors("RemoveNPC()")
	
	Local i%
	
	n\Target = Null
	If n\SoundCHN_IsStream
		If n\SoundCHN <> 0 Then StopStream_Strict(n\SoundCHN) : n\SoundCHN_IsStream = False
	Else
		StopChannel(n\SoundCHN)
	EndIf
	n\SoundCHN = 0
	If n\SoundCHN2_IsStream
		If n\SoundCHN2 <> 0 Then StopStream_Strict(n\SoundCHN2) : n\SoundCHN2_IsStream = False
	Else
		StopChannel(n\SoundCHN2)
	EndIf
	n\SoundCHN2 = 0
	If n\Sound <> 0 Then FreeSound_Strict(n\Sound) : n\Sound = 0
	If n\Sound2 <> 0 Then FreeSound_Strict(n\Sound2) : n\Sound2 = 0
	
	For i = 0 To MaxNPCEmitters - 1
		If n\NPCEmitter[i] <> Null Then FreeEmitter(n\NPCEmitter[i], True)
		n\Bones[i] = 0 ; ~ Bone entities belong to the NPC model and are freed with it.
	Next
	
	EntityParent(n\OBJ, 0)
	If n\OBJ2 <> 0 Then FreeEntity(n\OBJ2) : n\OBJ2 = 0
	If n\OBJ3 <> 0 Then FreeEntity(n\OBJ3) : n\OBJ3 = 0
	FreeEntity(n\Collider) : n\Collider = 0
	FreeEntity(n\OBJ) : n\OBJ = 0
	
	Delete(n)
	
	CatchErrors("Uncaught: RemoveNPC()")
End Function

Function UpdateNPCs%()
	CatchErrors("UpdateNPCs()")
	
	Local n.NPCs
	Local GravitySpeed# = 0.005 * fps\Factor[0]
	
	For n.NPCs = Each NPCs
		; ~ A variable to determine if the NPC is in the facility or not
		n\InFacility = IsInFacility(EntityY(n\Collider))
		
		Select n\NPCType ; ~ TODO: Rewrite and organize all AI
			Case NPCType008_1_Surgeon
				;[Block]
				UpdateNPCType008_1_Surgeon(n)
				;[End Block]
			Case NPCType008_1
				;[Block]
				UpdateNPCType008_1(n)
				;[End Block]
			Case NPCType035_Tentacle
				;[Block]
				UpdateNPCType035_Tentacle(n)
				;[End Block]
			Case NPCType049
				;[Block]
				UpdateNPCType049(n)
				;[End Block]
			Case NPCType049_2
				;[Block]
				UpdateNPCType049_2(n)
				;[End Block]
			Case NPCType066
				;[Block]
				UpdateNPCType066(n)
				;[End Block]
			Case NPCType096
				;[Block]
				UpdateNPCType096(n)
				;[End Block]
			Case NPCType106
				;[Block]
				UpdateNPCType106(n)
				;[End Block]
			Case NPCType173
				;[Block]
				UpdateNPCType173(n)
				;[End Block]
			Case NPCType372
				;[Block]
				UpdateNPCType372(n)
				;[End Block]
			Case NPCType457
				;[Block]
				UpdateNPCType457(n)
				;[End Block]
			Case NPCType513_1
				;[Block]
				UpdateNPCType513_1(n)
				;[End Block]
			Case NPCType860_2
				;[Block]
				UpdateNPCType860_2(n)
				;[End Block]
			Case NPCType939
				;[Block]
				UpdateNPCType939(n)
				;[End Block]
			Case NPCType966
				;[Block]
				UpdateNPCType966(n)
				;[End Block]
			Case NPCType999
				;[Block]
				UpdateNPCType999(n)
				;[End Block]
			Case NPCType1048
				;[Block]
				UpdateNPCType1048(n)
				;[End Block]
			Case NPCType1048_A
				;[Block]
				UpdateNPCType1048_A(n)
				;[End Block]
			Case NPCType1499_1
				;[Block]
				UpdateNPCType1499_1(n)
				;[End Block]
			Case NPCTypeD, NPCTypeClerk
				;[Block]
				UpdateNPCTypeD_Clerk(n)
				;[End Block]
			Case NPCTypeCockroach
				;[Block]
				UpdateNPCTypeCockroach(n)
				;[End Block]
			Case NPCTypeApache
				;[Block]
				UpdateNPCTypeApache(n)
				;[End Block]
			Case NPCTypeGuard
				;[Block]
				UpdateNPCTypeGuard(n)
				;[End Block]
			Case NPCTypeMTF
				;[Block]
				UpdateNPCTypeMTF(n)
				;[End Block]
		End Select
		
		Local i%
		
		If wi\NVGPower > 0 And wi\NightVision = 2 And wi\NVGTimer <= 0.0
			n\NVGX = EntityX(n\Collider, True)
			n\NVGY = EntityY(n\Collider, True)
			n\NVGZ = EntityZ(n\Collider, True)
		EndIf
		
		UpdateNPCIsDeadParameter(n)
		
		n\Nearby = (DistanceSquared(EntityX(me\Collider), EntityX(n\Collider), EntityZ(me\Collider), EntityZ(n\Collider)) < 225.0)
		If n\IsDead = NPC_IS_NOT_DEAD Lor n\GravityUpdateTimer > 0.0
			; ~ NPCs can fall
			If n\Nearby Lor n\InFacility = FloorOther Lor n\InFacility = Floor1499
				If n\InFacility = InFacility
					n\GravityUpdateTimer = Max(0.0, n\GravityUpdateTimer - fps\Factor[0])
					
					Local CollidedFloor% = False
					Local CollCount% = CountCollisions(n\Collider)
					Local NPCPosY# = EntityY(n\Collider)
					
					For i = 1 To CollCount
						If CollisionY(n\Collider, i) < NPCPosY - 0.01
							CollidedFloor = True
							Exit
						EndIf
					Next
					
					If CollidedFloor
						n\DropSpeed = 0.0
					Else
						If ShouldEntitiesFall
							Local UpdateGravity% = False
							
							If n\InFacility = NullFloor
								n\CurrentRoom = FindEntityRoom(n\Collider)
								If n\CurrentRoom <> Null
									If n\CurrentRoom = PlayerRoom Lor IsRoomAdjacent(n\CurrentRoom, PlayerRoom) Then UpdateGravity = True
									If (Not UpdateGravity)
										For i = 0 To MaxRoomAdjacents - 1
											If IsRoomAdjacent(n\CurrentRoom, PlayerRoom\Adjacent[i])
												UpdateGravity = True
												Exit
											EndIf
										Next
									EndIf
								EndIf
								If IsInsideForest Then UpdateGravity = True
							Else
								UpdateGravity = True
							EndIf
							
							If UpdateGravity
								n\DropSpeed = Max(n\DropSpeed - GravitySpeed * n\GravityMult, n\MaxGravity)
								TranslateEntity(n\Collider, 0.0, n\DropSpeed, 0.0)
							Else
								If n\FallingPickDistance > 0.0
									n\DropSpeed = 0.0
								Else
									n\DropSpeed = Max(n\DropSpeed - GravitySpeed * n\GravityMult, n\MaxGravity)
									TranslateEntity(n\Collider, 0.0, n\DropSpeed, 0.0)
								EndIf
							EndIf
						Else
							n\DropSpeed = 0.0
						EndIf
					EndIf
				Else
					n\DropSpeed = 0.0
				EndIf
			Else
				n\DropSpeed = 0.0
			EndIf
		EndIf
		
		UpdateNPCIce(n)
		
		If n <> Null
			CatchErrors("Uncaught: UpdateNPCs(NPC Name: " + Chr(34) + n\NVGName + Chr(34) + ", ID: " + n\NPCType + ")")
		Else
			CatchErrors("Uncaught: UpdateNPCs(Deleted NPC!")
		EndIf
	Next
	
	UpdateCameraCheck()
End Function

; ~ Is Dead Constants
;[Block]
Const NPC_IS_NOT_DEAD% = 0
Const NPC_IS_DEAD_PRE% = 1
Const NPC_IS_DEAD% = 2
Const NPC_IS_DEAD_DONE% = 3
;[End Block]

Function NPCIsDead%(n.NPCs, State%)
	Select State
		Case NPC_IS_DEAD_PRE
			;[Block]
			EntityType(n\Collider, HIT_DEAD)
			n\GravityUpdateTimer = 0.0
			n\MaxGravity = 0.0
			n\GravityMult = 0.0
			
			If n\NPCType = NPCTypeGuard
				n\OBJ3 = CreatePivot(FindChild(n\OBJ, "Thumb01.R.001"))
				EntityRadius(n\OBJ3, 0.35)
				EntityPickMode(n\OBJ3, True, False)
			EndIf
			n\IsDead = NPC_IS_DEAD_PRE
			;[End Block]
		Case NPC_IS_DEAD
			;[Block]
			EntityType(n\Collider, HIT_DEAD)
			n\IsDead = NPC_IS_DEAD
			;[End Block]
	End Select
End Function

Function UpdateNPCIsDeadParameter%(n.NPCs)
	Local de.Decals
	Local x#, y#, z#
	Local i%, Pvt%
	
	Select n\IsDead
		Case NPC_IS_NOT_DEAD
			;[Block]
			Return
			;[End Block]
		Case NPC_IS_DEAD_PRE, NPC_IS_DEAD_DONE
			;[Block]
			Select n\NPCType
				Case NPCTypeGuard
					;[Block]
					If n\OBJ3 <> 0
						If EntityDistanceSquared(n\OBJ3, me\Collider) < 1.44
							If EntityPick(Camera, 1.0) = n\OBJ3
								HandEntity = n\OBJ3
								If mo\MouseHit1
									Local RandomChance% = Rand(5)
									
									; ~ Special message for suicide guy
									If PlayerRoom\RoomTemplate\ID = r_room2_6_hcz Then RandomChance = 6
									
									CreateMsg(GetLocalString("msg", "pickup.wpn_" + RandomChance))
									; ~ Remove the pivot for optimization. Do not allow the player pick up this weapon again. Can be restored by reloading the game, it's normal
									HandEntity = 0
									FreeEntity(n\OBJ3) : n\OBJ3 = 0
								EndIf
							EndIf
						EndIf
					EndIf
					;[End Block]
			End Select
			;[End Block]
		Case NPC_IS_DEAD
			;[Block]
			Local RemoveOtherStuff% = False
			
			Select n\NPCType
				Case NPCType035_Tentacle
					;[Block]
					If n\Frame > 548.9
						Pvt = GetDummyPivot(EntityX(n\Collider), EntityY(n\Collider), EntityZ(n\Collider))
						TurnEntity(Pvt, 90.0, 0.0, 0.0)
						If EntityPick(Pvt, 0.5)
							de.Decals = CreateDecal(DECAL_CORROSIVE_2, EntityX(n\Collider), PickedY() + 0.005, EntityZ(n\Collider), 90.0, Rnd(360.0), 0.0, 0.5, 1.0)
							de\SizeChange = 0.0005 : de\MaxSize = 0.2 : de\SizeChange = -0.0001
						EndIf
						PlaySoundEx(LoadTempSound("SFX\Room\PocketDimension\Impact.ogg"), Camera, n\Collider, 4.0, 0.8)
						
						n\HideFromNVG = True
						
						; ~ TODO: Try to use RemoveNPC somehow (crashes if we use it here)
						PositionEntity(n\Collider, 0.0, -500.0, 0.0, True)
						HideEntity(n\Collider)
						HideEntity(n\OBJ)
						
						RemoveOtherStuff = True
					EndIf
					;[End Block]
				Case NPCTypeGuard
					;[Block]
					n\OBJ3 = CreatePivot(FindChild(n\OBJ, "Thumb01.R.001"))
					EntityRadius(n\OBJ3, 0.35)
					EntityPickMode(n\OBJ3, True, False)
					
					RemoveOtherStuff = True
					;[End Block]
				Case NPCType1048_A
					;[Block]
					; ~ TODO: Try to use RemoveNPC somehow (crashes if we use it here)
					PlaySoundEx(LoadTempSound("SFX\SCP\1048A\Explode.ogg"), Camera, n\Collider, 8.0)
					
					x = EntityX(n\Collider) : y = EntityY(n\Collider) : z = EntityZ(n\Collider)
					For i = 0 To 1
						SetEmitter(Null, x, y, z, 15)
						SetEmitter(Null, x, y, z, 21)
					Next
					SetEmitter(Null, x, y, z, 49)
					
					Pvt = GetDummyPivot(x + Rnd(-0.05, 0.05), y - 0.05, z + Rnd(-0.05, 0.05))
					TurnEntity(Pvt, 90.0, 0.0, 0.0)
					If EntityPick(Pvt, 0.3)
						de.Decals = CreateDecal(Rand(DECAL_BLOOD_DROP_1, DECAL_BLOOD_DROP_2), PickedX(), PickedY() + 0.005, PickedZ(), 90.0, Rnd(360.0), 0.0, Rnd(0.3, 0.5))
						de\SizeChange = Rnd(0.001, 0.0015) : de\MaxSize = de\Size + Rnd(0.008, 0.009) : de\AlphaChange = -0.0001
					EndIf
					
					PositionEntity(n\Collider, 0.0, -500.0, 0.0, True)
					HideEntity(n\Collider)
					HideEntity(n\OBJ)
					n\HideFromNVG = True
					
					RemoveOtherStuff = True
					;[End Block]
				Case NPCTypeCockroach
					;[Block]
					; ~ TODO: Try to use RemoveNPC somehow (crashes if we use it here)
					PlaySoundEx(snd_I\DripSFX[Rand(0, 3)], Camera, n\Collider, 2.0, 0.25)
					
					Pvt = GetDummyPivot(EntityX(n\Collider) + Rnd(-0.05, 0.05), EntityY(n\Collider) - 0.05, EntityZ(n\Collider) + Rnd(-0.05, 0.05))
					TurnEntity(Pvt, 90.0, 0.0, 0.0)
					If EntityPick(Pvt, 0.3)
						de.Decals = CreateDecal(Rand(DECAL_BLOOD_DROP_1, DECAL_BLOOD_DROP_2), PickedX(), PickedY() + 0.005, PickedZ(), 90.0, Rnd(360.0), 0.0, Rnd(0.02, 0.03))
						de\SizeChange = Rnd(0.001, 0.0015) : de\MaxSize = de\Size + Rnd(0.008, 0.009) : de\AlphaChange = -0.0001
					EndIf
					
					PositionEntity(n\Collider, 0.0, -500.0, 0.0, True)
					HideEntity(n\Collider)
					HideEntity(n\OBJ)
					n\HideFromNVG = True
					
					RemoveOtherStuff = True
					;[End Block]
				Default
					;[Block]
					RemoveOtherStuff = True
					;[End Block]
			End Select
			If RemoveOtherStuff
				If ChannelPlaying(n\SoundCHN) Then StopChannel(n\SoundCHN) : n\SoundCHN = 0
				If n\Sound <> 0 Then FreeSound_Strict(n\Sound) : n\Sound = 0
				If ChannelPlaying(n\SoundCHN2) Then StopChannel(n\SoundCHN2) : n\SoundCHN2 = 0
				If n\Sound2 <> 0 Then FreeSound_Strict(n\Sound2) : n\Sound2 = 0
				
				ErasePath(n)
				n\Target = Null
				n\BlinkTimer = -1.0
			EndIf
			n\GravityUpdateTimer = 70.0 * 3.0
			n\IsDead = NPC_IS_DEAD_DONE
			;[End Block]
	End Select
End Function

Function UpdateNPCIce%(n.NPCs)
	If n\IceTimer <= 0.0 Then Return
	
	If n\IceTimer < 70.0 * 30.0
		n\IceTimer = n\IceTimer + fps\Factor[0]
		
		Local Clr# = Max(100.0, 255.0 - (n\IceTimer * 0.1))
		
		EntityColor(n\OBJ, 255.0, Clr, Clr)
		If n\NPCType <> NPCType096
			If n\IceTimer > 70.0 * 29.9
				EntityShininess(n\OBJ, 1.0, 0.5)
				PlaySoundEx(LoadTempSound("SFX\SCP\009\IceCracking.ogg"), Camera, n\Collider, 5.0, 0.4)
				GiveAchievement("frostbite")
				SetNPCFrame(n, n\Frame)
				NPCIsDead(n, NPC_IS_DEAD)
				
				n\State = 66.0
				n\IceTimer = 70.0 * 30.0
			EndIf
		EndIf
	EndIf
	If EntityDistanceSquared(me\Collider, n\Collider) < (n\CollRadiusW * 1.3)
		If I_009\Timer = 0.0 And wi\HazmatSuit = 0 Then I_009\Timer = 0.001
	EndIf
	If n\NPCType <> NPCType096 Then n\Speed = Max(n\Speed - (fps\Factor[0] * 0.000005), 0.0)
End Function

Function TeleportCloser%(n.NPCs)
	If (Not PlayerInReachableRoom()) Lor n\IceTimer > 20.0 Then Return
	
	Local ClosestDist# = 0.0
	Local ClosestWaypoint.WayPoints
	Local w.WayPoints
	Local Dist#
	Local Dist2# = PowTwo(16.0 - (8.0 * SelectedDifficulty\AggressiveNPCs))
	
	For w.WayPoints = Each WayPoints
		If w\door <> Null Then Continue
		If w\room\RoomTemplate\RoomID = r_cont3_009 Then Continue
		
		Dist = DistanceSquared(EntityX(w\OBJ, True), EntityX(n\Collider, True), EntityZ(w\OBJ, True), EntityZ(n\Collider, True))
		If Dist > 1.0 And Dist < 100.0
			Local NewDist# = EntityDistanceSquared(me\Collider, w\OBJ)
			
			If NewDist > Dist2
				; ~ Teleports to the nearby waypoint that takes it closest to the player
				If NewDist < ClosestDist Lor ClosestWaypoint = Null
					ClosestDist = NewDist
					ClosestWaypoint = w
				EndIf
			EndIf
		EndIf
	Next
	
	If ClosestWaypoint <> Null
		Local ShouldTeleport% = (EntityY(ClosestWaypoint\OBJ, True) <= 6.0 And EntityY(ClosestWaypoint\OBJ, True) >= -6.0) Lor SelectedDifficulty\AggressiveNPCs
		
		If ShouldTeleport
			TeleportEntity(n\Collider, EntityX(ClosestWaypoint\OBJ, True), EntityY(ClosestWaypoint\OBJ, True) + n\CollRadiusH, EntityZ(ClosestWaypoint\OBJ, True), n\CollRadiusH, True, 4.0)
			n\CurrentRoom = ClosestWaypoint\room
			n\CurrSpeed = 0.0
			ErasePath(n)
			n\PathTimer = 70.0 * 2.0
		EndIf
	EndIf
End Function

; ~ Path status constants
;[Block]
Const PATH_STATUS_NO_SEARCH% = 0
Const PATH_STATUS_FOUND% = 1
Const PATH_STATUS_NOT_FOUND% = 2
;[End Block]
; ~ Waypoint state constants
;[Block]
Const WAYPOINT_NOT_VISITED% = 0
Const WAYPOINT_IN_LIST% = 1
Const WAYPOINT_VISITED% = 2
;[End Block]

Function FindPath%(n.NPCs, x#, y#, z#)
	Local w.WayPoints, StartPoint.WayPoints, EndPoint.WayPoints, Smallest.WayPoints
	Local Dist#, i%
	
	; ~ PathStatus = PATH_STATUS_NO_SEARCH, route hasn't been searched for yet
	; ~ PathStatus = PATH_STATUS_FOUND, route found
	; ~ PathStatus = PATH_STATUS_NOT_FOUND, route not found (target unreachable)
	
	ErasePath(n)
	
	Local StartPivot% = CreatePivot()
	
	PositionEntity(StartPivot, EntityX(n\Collider, True), EntityY(n\Collider, True), EntityZ(n\Collider, True), True)
	
	Local EndPivot% = CreatePivot()
	
	PositionEntity(EndPivot, x, y, z, True)
	
	Local StartDist# = 350.0
	Local EndDist# = 400.0
	
	; ~ Reset waypoint search data and find nearest start/end waypoints
	For w.WayPoints = Each WayPoints
		w\State = WAYPOINT_NOT_VISITED
		w\Fcost = 0.0
		w\Gcost = 0.0
		w\Hcost = 0.0
		w\parent = Null
		
		Dist = EntityDistanceSquared(w\OBJ, StartPivot)
		If Dist < StartDist
			; ~ Prefer waypoints that are visible
			If (Not EntityVisible(w\OBJ, StartPivot)) Then Dist *= 3.0
			If Dist < StartDist
				StartDist = Dist
				StartPoint = w
			EndIf
		EndIf
		
		Dist = EntityDistanceSquared(w\OBJ, EndPivot)
		If Dist < EndDist
			EndDist = Dist
			EndPoint = w
		EndIf
	Next
	
	FreeEntity(StartPivot) : StartPivot = 0
	FreeEntity(EndPivot) : EndPivot = 0
	
	If StartPoint = Null Lor EndPoint = Null Then Return(PATH_STATUS_NOT_FOUND)
	
	If EndPoint = StartPoint
		If EndDist < 0.4 Then Return(PATH_STATUS_NO_SEARCH)
		
		n\Path[0] = EndPoint
		Return(PATH_STATUS_FOUND)
	EndIf
	
	StartPoint\State = WAYPOINT_IN_LIST
	StartPoint\Gcost = 0.0
	StartPoint\Hcost = Distance(EntityX(StartPoint\OBJ, True), EntityX(EndPoint\OBJ, True), EntityZ(StartPoint\OBJ, True), EntityZ(EndPoint\OBJ, True))
	StartPoint\Fcost = StartPoint\Hcost
	StartPoint\parent = Null
	
	Local LowestFcost#
	
	Repeat
		Smallest = Null
		
		LowestFcost = 100000000.0
		; ~ Find waypoint with the lowest Fcost in the open list
		For w.WayPoints = Each WayPoints
			If w\State = WAYPOINT_IN_LIST
				If w\Fcost < LowestFcost
					LowestFcost = w\Fcost
					Smallest = w
				EndIf
			EndIf
		Next
		
		If Smallest = Null Then Exit
		
		Smallest\State = WAYPOINT_VISITED
		
		If Smallest = EndPoint Then Exit
		
		For i = 0 To MaxConnectedWaypoints - 1
			Local neighbor.WayPoints = Smallest\connected[i]
			
			If neighbor <> Null And neighbor\State < WAYPOINT_VISITED
				Local GcostEx# = Smallest\Gcost + Smallest\Dist[i] + (0.5 * (n\NPCType = NPCTypeMTF And Smallest\connected[i]\door = Null))
				
				If neighbor\State = WAYPOINT_IN_LIST
					; ~ Found a better route to this waypoint
					If GcostEx < neighbor\Gcost
						neighbor\Gcost = GcostEx
						neighbor\Fcost = neighbor\Gcost + neighbor\Hcost
						neighbor\parent = Smallest
					EndIf
				Else
					neighbor\Gcost = GcostEx
					neighbor\Hcost = Distance(EntityX(neighbor\OBJ, True), EntityX(EndPoint\OBJ, True), EntityZ(neighbor\OBJ, True), EntityZ(EndPoint\OBJ, True))
					neighbor\Fcost = neighbor\Gcost + neighbor\Hcost
					neighbor\parent = Smallest
					neighbor\State = WAYPOINT_IN_LIST
				EndIf
			EndIf
		Next
	Forever
	
	If EndPoint\State <> WAYPOINT_VISITED Then Return(PATH_STATUS_NOT_FOUND)
	
	Local Curr.WayPoints = EndPoint
	Local Length% = 0
	
	While Curr <> StartPoint And Curr <> Null
		Length += 1
		Curr = Curr\parent
	Wend
	
	If Curr = Null Then Return(PATH_STATUS_NOT_FOUND)
	
	Local Skip% = Max(0, Length - MaxPathLocations)
	Local temp.WayPoints[MaxPathLocations]
	
	Curr = EndPoint
	i = 0
	
	While Curr <> StartPoint And Curr <> Null
		If i >= Skip Then temp[i - Skip] = Curr
		i += 1
		Curr = Curr\parent
	Wend
	
	Local PathLength% = Min(Length - Skip, MaxPathLocations)
	
	For i = 0 To PathLength - 1
		n\Path[i] = temp[PathLength - 1 - i]
	Next
	
	Return(PATH_STATUS_FOUND)
End Function

Function ErasePath%(n.NPCs)
	Local i%
	
	n\PathStatus = PATH_STATUS_NO_SEARCH
	n\PathLocation = 0
	; ~ TODO: CHECK IF THIS NEEDED
	For i = 0 To MaxPathLocations - 1
		n\Path[i] = Null
	Next
End Function

Function NPCSeesNPC%(n.NPCs, n2.NPCs, Dist# = 36.0)
	If n = Null Lor n2 = Null Then Return(0)
	
	If EntityDistanceSquared(n\Collider, n2\Collider) < Dist
		If EntityVisible(n\Collider, n2\Collider) Then Return(1)
		If n = n_I\Curr173
			Local SoundVol173# = Clamp(Distance(EntityX(n_I\Curr173\Collider), n_I\Curr173\PrevX, EntityZ(n_I\Curr173\Collider), n_I\Curr173\PrevZ) * 2.5, 0.0, 1.0)
			
			If SoundVol173 > 0.0 Then Return(2)
		EndIf
	EndIf
	Return(0)
End Function

Function NPCSeesPlayer%(n.NPCs, Dist#, Angle# = 75.0)
	; ~ Return values:
	; ~ 0: Player is not detected anyhow
	; ~ 1: Player is detected by vision
	; ~ 2: Player is detected by emitting a sound
	; ~ 3: Player is detected by a camera (only for MTF Units!)
	
	If I_268\InvisibilityOn Lor chs\NoTarget
		n\State2 = 0.0
		Return(0)
	EndIf
	
	Local Dist2# = EntityDistanceSquared(me\Collider, n\Collider)
	
	If n\NPCType <> NPCTypeMTF
		If Dist2 > (Dist * Dist) Lor n\BlinkTimer <= 0.0
			Return(0)
		Else
			Local Visible% = EntityVisible(n\Collider, me\Collider)
			Local DeltaYawVal# = Abs(DeltaYaw(n\Collider, me\Collider))
			
			; ~ Spots the player if he's either in view or making a loud sound
			If ((me\SndVolume * me\SndVolume) > Dist2 Lor (DeltaYawVal < Angle)) And Visible
				Return(1)
			Else
				Return(0)
			EndIf
		EndIf
	Else
		Local ReturnState% = (3 * me\Detected)
		
		If Dist2 < (Dist * Dist)
			If (me\SndVolume * me\SndVolume) > Dist2 Then ReturnState = 2
			If EntityVisible(n\Collider, me\Collider) And Abs(DeltaYaw(n\Collider, me\Collider)) < Angle Then ReturnState = 1
		EndIf
		Return(ReturnState)
	EndIf
End Function

Function PlayerSees173%(n.NPCs)
	Return(Not ((Not chs\NoTarget) And (wi\IsNVGBlinking Lor (Not (EntityInView(n\OBJ, Camera) Lor EntityInView(n\OBJ2, Camera))) Lor (me\BlinkTimer > -16.0 And me\BlinkTimer < -6.0))))
End Function

Function UpdateNPCBlinking%(n.NPCs)
	If n\BlinkTimer =< 0.0 Then n\BlinkTimer = 70.0 * Rnd(5.0, 10.0)
	n\BlinkTimer = n\BlinkTimer - fps\Factor[0]
End Function

Function Shoot%(n.NPCs, x#, y#, z#, HitProb# = 1.0, Particles% = True, InstaKill% = False)
	Local de.Decals, emit.Emitter
	
	emit.Emitter = SetEmitter(Null, x, y, z, 13)
	EntityParent(emit\Owner, n\Collider)
	If n\ShootLight <> 0
		EntityParent(n\ShootLight, 0)
		PositionEntity(n\ShootLight, x, y, z)
		EntityParent(n\ShootLight, n\Collider)
	EndIf
	
	If InstaKill
		PlaySound_Strict(snd_I\BulletHitSFX)
		Kill(True)
		Return
	EndIf
	
	If Rnd(1.0) <= HitProb
		Local MsgRand% = Rand(17)
		Local ShotMessageUpdate$
		
		TurnEntity(Camera, Rnd(-3.0, 3.0), Rnd(-3.0, 3.0), 0.0)
		Select MsgRand
			Case 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 ; ~ Vest
				;[Block]
				If wi\BallisticVest <> 2 Then me\Stamina = me\Stamina - (Rnd(5.0) * (I_1025\FineState[4] = 0.0))
				InjurePlayer(Rnd(0.61, 0.72) * DifficultyDMGMult, 0.0, Rnd(150.0, 250.0), 0.43 * DifficultyDMGMult)
				If wi\BallisticVest > 0
					ShotMessageUpdate = GetLocalString("msg", "bullet.vest")
				Else
					ShotMessageUpdate = GetLocalString("msg", "bullet.body")
				EndIf
				;[End Block]
			Case 11 ; ~ Left Leg
				;[Block]
				me\Stamina = me\Stamina - (Rnd(10.0) * (I_1025\FineState[4] = 0.0))
				InjurePlayer(Rnd(0.44, 0.54) * DifficultyDMGMult, 0.0, Rnd(100.0, 200.0))
				ShotMessageUpdate = GetLocalString("msg", "bullet.leg.left")
				;[End Block]
			Case 12 ; ~ Right Leg
				;[Block]
				me\Stamina = me\Stamina - (Rnd(10.0) * (I_1025\FineState[4] = 0.0))
				InjurePlayer(Rnd(0.44, 0.54) * DifficultyDMGMult, 0.0, Rnd(100.0, 200.0))
				ShotMessageUpdate = GetLocalString("msg", "bullet.leg.right")
				;[End Block]
			Case 13 ; ~ Left Arm
				;[Block]
				InjurePlayer(Rnd(0.4, 0.5) * DifficultyDMGMult, 0.0, Rnd(100.0, 200.0))
				ShotMessageUpdate = GetLocalString("msg", "bullet.arm.left")
				;[End Block]
			Case 14 ; ~ Right Arm
				;[Block]
				InjurePlayer(Rnd(0.4, 0.5) * DifficultyDMGMult, 0.0, Rnd(100.0, 200.0))
				ShotMessageUpdate = GetLocalString("msg", "bullet.arm.right")
				;[End Block]
			Case 15 ; ~ Neck
				;[Block]
				InjurePlayer(Rnd(0.75, 0.9) * DifficultyDMGMult, 0.0, 500.0)
				ShotMessageUpdate = GetLocalString("msg", "bullet.neck")
				;[End Block]
			Case 16, 17 ; ~ Helmet, Face or Head
				;[Block]
				If wi\BallisticHelmet
					me\Injuries = me\Injuries + 0.1
				Else
					For n.NPCs = Each NPCs
						If n\NPCType = NPCTypeMTF Lor n\NPCType = NPCTypeApache Lor n\NPCType = NPCTypeGuard
							If EntityInView(n\OBJ, Camera)
								ShotMessageUpdate = GetLocalString("msg", "bullet.face")
							Else
								ShotMessageUpdate = GetLocalString("msg", "bullet.head")
							EndIf
							Kill(True)
						EndIf
					Next
				EndIf
				;[End Block]
		End Select
		If msg\Timer < 70.0 * 5.0 And I_1025\FineState[4] = 0.0 Then CreateMsg(ShotMessageUpdate)
		If me\Injuries >= 5.0 Then Kill(True)
		
		If MsgRand > 10 And MsgRand < 16 Then emit.Emitter = SetEmitter(Null, EntityX(me\Collider), EntityY(me\Collider), EntityZ(me\Collider), 15)
		
		PlaySound_Strict(snd_I\BulletHitSFX)
	ElseIf Particles And opt\ParticleAmount > 0
		Local Pvt% = GetDummyPivot(EntityX(me\Collider), (EntityY(me\Collider) + EntityY(Camera)) / 2.0, EntityZ(me\Collider))
		
		If emit <> Null Then PointEntity(Pvt, emit\Owner)
		TurnEntity(Pvt, 0.0, 180.0, 0.0)
		EntityPick(Pvt, 2.5)
		
		If PickedEntity() <> 0
			PlaySoundEx(snd_I\BulletMissSFX, Camera, Pvt, 0.4, Rnd(0.8, 1.0))
			
			If Particles
				Local PX# = PickedX()
				Local PY# = PickedY()
				Local PZ# = PickedZ()
				Local PvtYaw# = EntityYaw(Pvt)
				Local i%
				
				; ~ TODO: REPLACE WITH DEVIL PARTICLE SYSTEM!
;				p.Particles = CreateParticle(PARTICLE_BLACK_SMOKE, PX, PY, PZ, 0.03, 0.0, 80.0)
;				p\Speed = 0.001 : p\SizeChange = 0.003 : p\Alpha = 0.8 : p\AlphaChange = -0.01
;				RotateEntity(p\Pvt, EntityPitch(Pvt) - 180.0, EntityYaw(Pvt), 0)
;				EntityOrder(p\OBJ, -1)
;				
;				For i = 0 To Rand(2, 3)
;					p.Particles = CreateParticle(PARTICLE_BLACK_SMOKE, PX, PY, PZ, 0.006, 0.003, 80.0)
;					p\Speed = 0.02 : p\Alpha = 0.8 : p\AlphaChange = -0.01
;					RotateEntity(p\Pvt, EntityPitch(Pvt) + Rnd(170.0, 190.0), PvtYaw + Rnd(-10.0, 10.0), 0.0)
;					EntityOrder(p\OBJ, -1)
;				Next
				
				de.Decals = CreateDecal(Rand(DECAL_BULLET_HOLE_1, DECAL_BULLET_HOLE_2), PX, PY + Rnd(-0.05, 0.05), PZ, Rnd(-4.0, 4.0), Rnd(-4.0, 4.0), Rnd(-4.0, 4.0), Rnd(0.028, 0.034), 0.8)
				de\LifeTime = 70.0 * 20.0
				AlignToVector(de\OBJ, -PickedNX(), -PickedNY(), -PickedNZ(), 3)
				MoveEntity(de\OBJ, 0.0, 0.0, -0.001)
			EndIf
		EndIf
	EndIf
End Function

Function MoveToPocketDimension%()
	Local r.Rooms, e.Events
	
	For r.Rooms = Each Rooms
		If r\RoomTemplate\RoomID = r_dimension_106
			n_I\Curr106\State2 = Rnd(22000.0, 27000.0)
			n_I\Curr106\State = 0.0
			me\BlinkTimer = -10.0 : me\FallTimer = 0.0 : me\DropSpeed = 0.0 : me\Playable = 2
			me\Injuries = me\Injuries + 0.5
			me\BlurTimer = 1750.0
			HideEntity(me\Head)
			ShowEntity(me\Collider)
			PlaySound_Strict(LoadTempSound("SFX\SCP\914\PlayerUse.ogg"))
			PlaySound_Strict(LoadTempSound("SFX\Room\PocketDimension\Enter.ogg"))
			
			TeleportEntity(me\Collider, EntityX(r\OBJ), EntityY(r\OBJ) + 0.5, EntityZ(r\OBJ))
			TeleportToRoom(r)
			
			For e.Events = Each Events
				If r = e\room
					e\EventState2 = PD_StartRoom
					Exit
				EndIf
			Next
			Return
			Exit
		EndIf
	Next
End Function

Function FindFreeNPCID%()
	Local n2.NPCs
	Local ID% = 1
	
	While True
		Local Taken% = False
		
		For n2.NPCs = Each NPCs
			If n2\ID = ID
				Taken = True
				Exit
			EndIf
		Next
		If (Not Taken) Then Return(ID)
		ID += 1
	Wend
End Function

Function ForceSetNPCID%(n.NPCs, NewID%)
	Local n2.NPCs
	
	n\ID = NewID
	
	For n2.NPCs = Each NPCs
		If n2 <> n
			If n2\ID = NewID Then n2\ID = FindFreeNPCID()
		EndIf
	Next
End Function

Function ConsoleSpawnNPC%(Name$, NPCState$ = "")
	Local n.NPCs, e.Events
	Local ConsoleMsg$, Pvt%
	Local PlayerPosX#, PlayerPosY#, PlayerPosZ#
	
	Select Name 
		Case "008", "008-1", "infectedhuman", "scp008-1", "scp-008-1", "scp0081", "0081", "scp-0081", "008_1", "scp_008_1"
			;[Block]
			n.NPCs = CreateNPC(NPCType008_1, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			n\State = 1.0
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "008"))
			;[End Block]
		Case "008 surgeon", "008-1 surgeon", "surgeon", "infectedsurgeon", "scp008-1 surgeon", "scp-008-1 surgeon", "scp0081 surgeon", "0081 surgeon", "scp-0081 surgeon", "008_1 surgeon", "scp_008_1 surgeon"
			;[Block]
			n.NPCs = CreateNPC(NPCType008_1_Surgeon, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			n\State = 1.0
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "008"))
			;[End Block]
		Case "tentacle", "035tentacle", "scp035tentacle", "scp-035tentacle", "scp-035-tentacle", "scp035-tentacle"
			;[Block]
			PlayerPosX = EntityX(me\Collider) : PlayerPosY = EntityY(me\Collider) : PlayerPosZ = EntityZ(me\Collider)
			Pvt = GetDummyPivot(PlayerPosX, PlayerPosY, PlayerPosZ)
			TurnEntity(Pvt, 90.0, 0.0, 0.0)
			If EntityPick(Pvt, 10.0) Then PlayerPosX = PickedX() : PlayerPosY = PickedY() + 0.32 : PlayerPosZ = PickedZ()
			n.NPCs = CreateNPC(NPCType035_Tentacle, PlayerPosX, PlayerPosY, PlayerPosZ)
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "tentacle"))
			;[End Block]
		Case "049", "scp049", "scp-049", "plaguedoctor"
			;[Block]
			For e.Events = Each Events
				If e\EventID = e_room2_sl
					e\EventState2 = 8.0
					e\EventState3 = 0.0
					UpdateLever(e\room\RoomLevers[0]\OBJ)
					RotateEntity(e\room\RoomLevers[0]\OBJ, 80.0, EntityYaw(e\room\RoomLevers[0]\OBJ), 0.0)
					Exit
				EndIf
			Next
			mon_I\UpdateCheckpoint[0] = False
			n.NPCs = CreateNPC(NPCType049, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			n\State = 1.0
			n_I\Curr049 = n
			GiveAchievement("049")
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-049")
			;[End Block]
		Case "049-2", "0492", "scp-049-2", "scp049-2", "049zombie", "curedhuman", "scp0492", "scp-0492", "049_2", "scp_049_2"
			;[Block]
			n.NPCs = CreateNPC(NPCType049_2, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			n\State = 1.0
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-049-2")
			;[End Block]
		Case "066", "scp066", "scp-066", "eric"
			;[Block]
			n.NPCs = CreateNPC(NPCType066, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			n_I\Curr066 = n
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-066")
			;[End Block]
		Case "096", "scp096", "scp-096", "shyguy"
			;[Block]
			n.NPCs = CreateNPC(NPCType096, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			n\State = 1.0
			n_I\Curr096 = n
			GiveAchievement("096")
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-096")
			;[End Block]
		Case "106", "scp106", "scp-106", "larry", "oldman"
			;[Block]
			PlayerPosX = EntityX(me\Collider) : PlayerPosY = EntityY(me\Collider) : PlayerPosZ = EntityZ(me\Collider)
			n.NPCs = CreateNPC(NPCType106, PlayerPosX, PlayerPosY, PlayerPosZ)
			n\EnemyX = PlayerPosX : n\EnemyY = PlayerPosY : n\EnemyZ = PlayerPosZ
			n\State = 2.0
			GiveAchievement("106")
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-106")
			;[End Block]
		Case "173", "scp173", "scp-173", "statue", "sculpture"
			;[Block]
			n.NPCs = CreateNPC(NPCType173, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			n_I\Curr173 = n
			If n_I\Curr173\Idle = 3 Then n_I\Curr173\Idle = 0
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-173")
			;[End Block]
		Case "372", "scp372", "scp-372", "pj", "jumper"
			;[Block]
			n.NPCs = CreateNPC(NPCType372, EntityX(me\Collider), EntityY(me\Collider), EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-372")
			;[End Block]
		Case "457", "scp457", "scp-457", "burningman"
			;[Block]
			CreateConsoleMsg(Format(GetLocalString("console", "spawn.nope"), "SCP-457"), 255, 0, 0)
			;[End Block]
		Case "513-1", "5131", "scp513-1", "scp-513-1", "bll", "scp-5131", "scp5131"
			;[Block]
			n.NPCs = CreateNPC(NPCType513_1, EntityX(me\Collider), EntityY(me\Collider), EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-513-1")
			;[End Block]
		Case "860-2", "8602", "scp860-2", "scp-860-2", "forestmonster", "scp8602"
			;[Block]
			CreateConsoleMsg(Format(GetLocalString("console", "spawn.nope"), "SCP-860-2"), 255, 0, 0)
			;[End Block]
		Case "939", "scp939", "scp-939"
			;[Block]
			CreateConsoleMsg(Format(GetLocalString("console", "spawn.nope"), GetLocalString("npc", "939")), 255, 0, 0)
			;[End Block]
		Case "966", "scp966", "scp-966", "sleepkiller"
			;[Block]
			n.NPCs = CreateNPC(NPCType966, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "966"))
			;[End Block]
		Case "999", "scp999", "scp-999", "ticklemonster"
			;[Block]
			n.NPCs = CreateNPC(NPCType999, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-999")
			;[End Block]
		Case "1048a", "1048-a", "scp1048-a", "scp-1048-a", "scp1048a", "scp-1048a", "earbear"
			;[Block]
			n.NPCs = CreateNPC(NPCType1048_A, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-1048-A")
			;[End Block]
		Case "1048", "scp1048", "scp-1048", "bear", "builderbear"
			;[Block]
			n.NPCs = CreateNPC(NPCType1048, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-1048")
			;[End Block]
		Case "1499-1", "14991", "scp-1499-1", "scp1499-1", "scp-14991", "scp14991"
			;[Block]
			n.NPCs = CreateNPC(NPCType1499_1, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), "SCP-1499-1")
			;[End Block]
		Case "apache", "helicopter"
			;[Block]
			CreateConsoleMsg(Format(GetLocalString("console", "spawn.nope"), "Apache"), 255, 0, 0)
			;[End Block]
		Case "class-d", "classd", "d"
			;[Block]
			n.NPCs = CreateNPC(NPCTypeD, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "dclass"))
			;[End Block]
		Case "clerk", "woman"
			;[Block]
			n.NPCs = CreateNPC(NPCTypeClerk, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "clerk"))
			;[End Block]
		Case "cockroach", "bug"
			;[Block]
			PlayerPosX = EntityX(me\Collider) : PlayerPosY = EntityY(me\Collider) : PlayerPosZ = EntityZ(me\Collider)
			Pvt = GetDummyPivot(PlayerPosX, PlayerPosY, PlayerPosZ)
			TurnEntity(Pvt, 90.0, 0.0, 0.0)
			If EntityPick(Pvt, 10.0) Then PlayerPosX = PickedX() : PlayerPosY = PickedY() + 0.05 : PlayerPosZ = PickedZ()
			n.NPCs = CreateNPC(NPCTypeCockroach, PlayerPosX, PlayerPosY, PlayerPosZ)
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "cockroach"))
			;[End Block]
		Case "guard"
			;[Block]
			n.NPCs = CreateNPC(NPCTypeGuard, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "guard"))
			;[End Block]
		Case "mtf", "ntf"
			;[Block]
			n.NPCs = CreateNPC(NPCTypeMTF, EntityX(me\Collider), EntityY(me\Collider) + 0.2, EntityZ(me\Collider))
			n_I\MTFLeader = n
			ConsoleMsg = Format(GetLocalString("console", "spawn"), GetLocalString("npc", "mtf"))
			;[End Block]
		Default 
			;[Block]
			CreateConsoleMsg(GetLocalString("console", "spawn.notfound"), 255, 0, 0)
			Return
			;[End Block]
	End Select
	
	If n <> Null
		If NPCState <> ""
			n\State = Float(NPCState)
			ConsoleMsg += " (State = " + n\State + ")"
		EndIf
	EndIf
	
	CreateConsoleMsg(ConsoleMsg)
End Function

Function ManipulateNPCBones%(n.NPCs, BoneState%, TargetBone$)
	If TargetBone <> ""
		Local MaxValue#, MinValue#, Offset#, Smooth#, ToVal#
		Local Bone% = FindChild(n\OBJ, TargetBone)
		Local i%
		
		If Bone = 0 Then RuntimeErrorEx(Format(GetLocalString("runerr", "spawn.bone.notexist"), TargetBone))
		If BoneState = 0
			Local ArrayTo% = GetNPCManipulationValue("Guard", TargetBone, "controller_max", 1)
			
			For i = 1 To ArrayTo
				If GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i, 0) = "pitch"
					MaxValue = GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_max", 2)
					MinValue = GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_min", 2)
					Offset = GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_offset", 2)
					If GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_inverse", 3)
						ToVal = (-DeltaPitch(Bone, Camera)) + Offset
					Else
						ToVal = DeltaPitch(Bone, Camera) + Offset
					EndIf
					Smooth = GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_smoothing", 2)
					If Smooth > 0.0
						n\BonePitch = CurveAngle(ToVal, n\BonePitch, Smooth)
					Else
						n\BonePitch = ToVal
					EndIf
					n\BonePitch = ChangeAngleValueForCorrectBoneAssigning(n\BonePitch)
					n\BonePitch = Clamp(n\BonePitch, MinValue, MaxValue)
				ElseIf GetNPCManipulationValue("Guard", TargetBone, "controlleraxis1", 0) = "yaw"
					MaxValue = GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_max", 2)
					MinValue = GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_min", 2)
					Offset = GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_offset", 2)
					If GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_inverse", 3)
						ToVal = (-DeltaYaw(Bone, Camera)) + Offset
					Else
						ToVal = DeltaYaw(Bone, Camera) + Offset
					EndIf
					Smooth = GetNPCManipulationValue("Guard", TargetBone, "controlleraxis" + i + "_smoothing", 2)
					If Smooth > 0.0
						n\BoneYaw = CurveAngle(ToVal, n\BoneYaw, Smooth)
					Else
						n\BoneYaw = ToVal
					EndIf
					n\BoneYaw = ChangeAngleValueForCorrectBoneAssigning(n\BoneYaw)
					n\BoneYaw = Clamp(n\BoneYaw, MinValue, MaxValue)
				EndIf
			Next
			RotateEntity(Bone, EntityPitch(Bone) + n\BonePitch, EntityYaw(Bone) + n\BoneYaw, EntityRoll(Bone) + n\BoneRoll)
		EndIf
	EndIf
End Function

Function NPCSpeedChange%(n.NPCs)
	Select n\NPCType
		Case NPCType173, NPCType106, NPCType096, NPCType049, NPCType939, NPCType457
			Select SelectedDifficulty\OtherFactors
				Case DIFFICULTY_FACTOR_NORMAL
					;[Block]
					n\Speed = n\Speed * 1.1
					;[End Block]
				Case DIFFICULTY_FACTOR_HARD
					;[Block]
					n\Speed = n\Speed * 1.2
					;[End Block]
				Case DIFFICULTY_FACTOR_EXTREME
					;[Block]
					n\Speed = n\Speed * 1.3
					;[End Block]
			End Select
	End Select
End Function

Function IsPlayerOutsideFacility%()
	Return(PlayerRoom\RoomTemplate\RoomID = r_gate_a Lor PlayerRoom\RoomTemplate\RoomID = r_gate_b)
End Function

Function PlayerInReachableRoom%(Intro% = False)
	; ~ Player is in these rooms, returning false
	If PlayerRoom\RoomTemplate\RoomID = r_dimension_106 Lor PlayerRoom\RoomTemplate\RoomID = r_dimension_1499 Lor (PlayerRoom\RoomTemplate\RoomID = r_cont1_173_intro And (Not Intro)) Lor IsPlayerOutsideFacility() Then Return(False)
	; ~ Player is in SCP-860-1, returning false
	If IsInsideForest Then Return(False)
	; ~ Player is inside the fake world, returning false
	If skull_event <> Null
		If skull_event\EventState > 0.0 Then Return(False)
	EndIf
	
	; ~ Return true, this means player is in reachable room
	Return(True)
End Function

Function UseDoorNPC%(n.NPCs, PlaySFX% = True, PlayCautionSFX% = False)
	Local PathDoor.Doors
	
	If n\NPCType = NPCTypeMTF
		If n\Path[n\PathLocation] <> Null And n\Path[n\PathLocation]\door <> Null
			PathDoor.Doors = n\Path[n\PathLocation]\door
			If PathDoor\Open Lor (PathDoor\OpenState > 0.0 And PathDoor\OpenState < 180.0) Then Return(True) ; ~ Return True, just go through
			If PathDoor\HasOneSide Lor PathDoor\DoorType = ELEVATOR_DOOR Then Return(False) ; ~ Return False, the door is not operable
			
			OpenCloseDoor(PathDoor, PlaySFX, PlayCautionSFX)
			If PlaySFX Then PlaySoundEx(NPCSound[SOUND_NPC_MTF_BEEP], Camera, n\OBJ, 8.0)
			If PathDoor\MTFClose And (Not IsPlayerOutsideFacility()) Then PathDoor\TimerState = 70.0 * 5.0
			Return(True) ; ~ Return True, open the door
		Else
			Local d.Doors
			
			For d.Doors = Each Doors
				If d\room = n\CurrentRoom
					If d\HasOneSide Lor d\Open Lor (d\OpenState > 0.0 And d\OpenState < 180.0) Lor d\DoorType = ELEVATOR_DOOR Lor d\DisableWaypoint Then Return(False) ; ~ Return False, the door is not operable or waypoint is disabled
					If EntityDistanceSquared(n\Collider, d\FrameOBJ) < 1.0
						OpenCloseDoor(d, PlaySFX, PlayCautionSFX)
						If PlaySFX Then PlaySoundEx(NPCSound[SOUND_NPC_MTF_BEEP], Camera, n\OBJ, 8.0)
						If d\MTFClose And (Not IsPlayerOutsideFacility()) Then d\TimerState = 70.0 * 5.0
						Return(True) ; ~ Return True, open the door
						Exit
					EndIf
				EndIf
			Next
			Return(True) ; ~ Return True, just skip if there is no door on the pathway
		EndIf
	Else
		PathDoor.Doors = n\Path[n\PathLocation]\door
		If PathDoor\Open Lor (PathDoor\OpenState > 0.0 And PathDoor\OpenState < 180.0) Then Return(True) ; ~ Return True, just go through
		If n\NPCType = NPCType457
			If PathDoor\DoorType = ELEVATOR_DOOR Lor PathDoor\Locked > 0 Lor PathDoor\LinkedDoor <> Null Lor PathDoor\DisableWaypoint Then Return(False) ; ~ Return False, the door is not operable or waypoint is disabled
		Else
			If PathDoor\DoorType = ELEVATOR_DOOR Lor PathDoor\Locked > 0
				PlaySoundEx(ButtonLockedSFX[Rand(0, 2)], Camera, PathDoor\FrameOBJ, 2.0)
				Return(False) ; ~ Return False, the door is not operable
			EndIf
			If PathDoor\KeyCard <> 0
				PlaySoundEx(ButtonSFX[Rand(0, 2)], Camera, PathDoor\FrameOBJ, 2.0)
				Return(False) ; ~ Return False, the door is not operable
			EndIf
			If PathDoor\Code <> 0 Lor (PathDoor\Buttons[0] = 0 Lor PathDoor\Buttons[1] = 0) Lor PathDoor\DisableWaypoint Then Return(False) ; ~ Return False, the door is not operable or waypoint is disabled
		EndIf
		
		OpenCloseDoor(PathDoor, PlaySFX, PlayCautionSFX)
		PlaySoundEx(ButtonSFX[Rand(0, 2)], Camera, PathDoor\FrameOBJ, 2.0)
		Select n\NPCType
			Case NPCType049
				;[Block]
				PathDoor\TimerState = 70.0 * 2.5
				;[End Block]
			Case NPCType457
				;[Block]
				PathDoor\FastOpen = True
				PathDoor\Locked = 1
				PlaySoundEx(LoadTempSound("SFX\Interact\Explosion.ogg"), Camera, PathDoor\FrameOBJ, 10.0, 0.7)
				SetEmitter(Null, EntityX(PathDoor\FrameOBJ, True), EntityY(PathDoor\FrameOBJ, True), EntityZ(PathDoor\FrameOBJ, True), 44)
				If EntityDistanceSquared(me\Collider, n\Collider) < 36.0 Then me\BigCameraShake = 2.0
				;[End Block]
		End Select
		Return(True) ; ~ Return True, open the door
	EndIf
End Function

Function SetNPCFrame%(n.NPCs, Frame#)
	If IsEqual(n\Frame, Frame, 0.001) Then Return
	
	SetAnimTime(n\OBJ, Frame)
	n\Frame = Frame
End Function

Function AnimateNPC%(n.NPCs, FirstFrame#, LastFrame#, Speed#, Loop% = True)
	Local NewTime#
	
	If n\AnimTimer <= 0.0
		If Speed > 0.0
			NewTime = Clamp(n\Frame + Speed * fps\Factor[0], FirstFrame, LastFrame)
			
			If Loop And NewTime >= LastFrame Then NewTime = FirstFrame
		Else
			If FirstFrame < LastFrame
				Local Temp# = FirstFrame
				
				FirstFrame = LastFrame
				LastFrame = Temp
			EndIf
			
			If Loop
				NewTime = n\Frame + Speed * fps\Factor[0]
				
				If NewTime < LastFrame
					NewTime = FirstFrame
				ElseIf NewTime > FirstFrame
					NewTime = LastFrame
				EndIf
			Else
				NewTime = Clamp(n\Frame + Speed * fps\Factor[0], LastFrame, FirstFrame)
			EndIf
		EndIf
		SetNPCFrame(n, NewTime)
		n\AnimTimer = fps\Factor[0] * 6.0
	Else
		n\AnimTimer = n\AnimTimer - fps\Factor[0]
	EndIf
	If n\Nearby Then n\AnimTimer = 0.0
End Function

Function AnimateEx#(Entity%, Curr#, FirstFrame%, LastFrame%, Speed#, Loop% = True)
	Local NewTime#
	
	If Speed > 0.0
		NewTime = Clamp(Curr + Speed * fps\Factor[0], FirstFrame, LastFrame)
		
		If Loop And NewTime >= LastFrame Then NewTime = FirstFrame
	Else
		If FirstFrame < LastFrame
			Local Temp# = FirstFrame
			
			FirstFrame = LastFrame
			LastFrame = Temp
		EndIf
		
		If Loop
			NewTime = Curr + Speed * fps\Factor[0]
			
			If NewTime < LastFrame
				NewTime = FirstFrame
			ElseIf NewTime > FirstFrame
				NewTime = LastFrame
			EndIf
		Else
			NewTime = Clamp(Curr + Speed * fps\Factor[0], LastFrame, FirstFrame)
		EndIf
	EndIf
	
	SetAnimTime(Entity, NewTime)
	
	Return(NewTime)
End Function

Function FinishWalking%(n.NPCs, StartFrame#, EndFrame#, Speed#)
	If n <> Null
		Local CenterFrame# = (EndFrame - StartFrame) / 2.0
		
		If n\Frame >= CenterFrame
			AnimateNPC(n, StartFrame, EndFrame, Speed, False)
		Else
			AnimateNPC(n, EndFrame, StartFrame, -Speed, False)
		EndIf
	EndIf
End Function

Function ChangeNPCTextureID%(n.NPCs, TextureID%, MatState% = -1)
	If n = Null Then Return
	
	n\TextureID = TextureID + 1
	
	Local Tex% = LoadTexture_Strict("GFX\NPCs\" + n_I\NPCTextureName[TextureID] + ".png")
	
	EntityTexture(n\OBJ, Tex)
	If MatState <> -1 Then UpdateEntityMaterial(n\OBJ, MatState)
	If n\NPCType = NPCType173
		EntityTexture(n\OBJ2, Tex)
		If MatState <> -1 Then UpdateEntityMaterial(n\OBJ2, MatState)
	EndIf
	DeleteSingleTextureEntryFromCache(Tex) : Tex = 0
End Function

;Function ChangePlayerBodyTexture%(ID%)
;	Local Tex% = LoadTexture_Strict("GFX\NPCs\D_9341" + pm\BodyTextureName[ID] + ".png")
;	
;	EntityTexture(pm\OBJ, Tex)
;	DeleteSingleTextureEntryFromCache(Tex)
;End Function
