Const SavePath$ = "Saves\"
Const ChallengeSavePrefix$ = "challenge:"

Function SavedChallenge%(DifficultyLabel$)
	Local i%
	For i = 1 To Challenge_Count
		If DifficultyLabel = ChallengeSavePrefix + i Then Return(i)
	Next
	Return(0)
End Function

Function SaveGame%(File$)
	If me\Zombie Lor me\Terminated Then Return ; ~ Don't save if the player is not alive
	
	If me\DropSpeed > 0.02 * fps\Factor[1] Lor me\DropSpeed < (-0.02) * fps\Factor[1] Then Return
	
	CatchErrors("SaveGame(" + File + ")")
	
	File = SavePath + File
	
	CreateDir(File)
	
	Local f% = WriteFile(File + "\save.cb")
	
	If f = 0 Then Return
	
	Local n.NPCs, r.Rooms, d.Doors, emit.Emitter
	Local x%, y%, i%, Temp%
	
	GameSaved = True
	RemoveFilteredChallengeItems()
	
	WriteString(f, CurrentTime())
	WriteString(f, CurrentDate())
	
	WriteString(f, VersionNumber)
	
;	If SelectedCustomMap = Null
		WriteByte(f, 0)
		WriteString(f, RandomSeed)
;	Else
;		WriteByte(f, 1)
;		WriteString(f, SelectedCustomMap\Name)
;	EndIf
	If ActiveChallenge <> 0
		WriteString(f, ChallengeSavePrefix + ActiveChallenge)
	Else
		WriteString(f, SelectedDifficulty\Name)
	EndIf
	
	WriteString(f, CurrSave\RealName)
	
	WriteInt(f, CODE_DR_MAYNARD)
	WriteInt(f, CODE_CMR)
	WriteInt(f, CODE_MAINTENANCE_TUNNELS)
	WriteInt(f, CODE_DR_GEARS)
	
	WriteFloat(f, EntityX(me\Collider))
	WriteFloat(f, EntityY(me\Collider))
	WriteFloat(f, EntityZ(me\Collider))
	
	WriteFloat(f, EntityX(me\Head))
	WriteFloat(f, EntityY(me\Head))
	WriteFloat(f, EntityZ(me\Head))
	
	WriteFloat(f, EntityPitch(me\Collider))
	WriteFloat(f, EntityYaw(me\Collider))
	
	WriteFloat(f, CameraPitch)
	WriteFloat(f, EntityYaw(Camera))
	WriteFloat(f, EntityRoll(Camera))
	
	WriteFloat(f, me\BlinkTimer)
	WriteFloat(f, me\BLINKFREQ)
	WriteFloat(f, me\BlinkEffect)
	WriteFloat(f, me\BlinkEffectTimer)
	
	WriteFloat(f, me\BlurTimer)
	WriteFloat(f, me\HealTimer)
	
	WriteByte(f, me\Crouch)
	
	WriteFloat(f, me\Stamina)
	WriteFloat(f, me\StaminaEffect)
	WriteFloat(f, me\StaminaEffectTimer)
	
	WriteFloat(f, me\EyeStuck)
	WriteFloat(f, me\EyeIrritation)
	
	WriteFloat(f, me\Injuries)
	WriteFloat(f, me\Bloodloss)
	
	WriteFloat(f, me\PrevInjuries)
	WriteFloat(f, me\PrevBloodloss)
	
	WriteString(f, msg\DeathMsg)
	
	WriteInt(f, me\CurrFunds)
	WriteByte(f, me\UsedMastercard)
	
	WriteFloat(f, me\VomitTimer)
	WriteByte(f, me\Vomit)
	WriteFloat(f, me\CameraShakeTimer)
	
	WriteFloat(f, me\CameraShake)
	WriteFloat(f, me\BigCameraShake)
	
	WriteFloat(f, me\LightBlink)
	WriteFloat(f, me\LightFlash)
	
	WriteFloat(f, me\Sanity)
	
	WriteByte(f, me\Deaf)
	WriteFloat(f, me\DeafTimer)
	
	WriteInt(f, me\RefinedItems)
	
	WriteFloat(f, wi\Remove714Timer)
	WriteFloat(f, wi\RemoveHazmatTimer)
	WriteFloat(f, wi\GasMaskFogTimer)
	
	WriteByte(f, wi\GasMask)
	WriteByte(f, wi\BallisticVest)
	WriteByte(f, wi\BallisticHelmet)
	WriteByte(f, wi\HazmatSuit)
	WriteByte(f, wi\NightVision)
	WriteByte(f, wi\SCRAMBLE)
	WriteByte(f, wi\Headphones)
	
	WriteByte(f, I_005\ChanceToSpawn)
	
	WriteFloat(f, I_008\Timer)
	WriteByte(f, I_008\Revert)
	
	WriteFloat(f, I_009\Timer)
	WriteByte(f, I_009\Revert)
	
	WriteByte(f, I_035\Sad)
	
	WriteByte(f, I_268\Using)
	WriteFloat(f, I_268\Timer)
	WriteFloat(f, I_268\PauseCharge)
	
	WriteByte(f, I_294\Using)
	
	WriteFloat(f, I_409\Timer)
	WriteByte(f, I_409\Revert)
	
	WriteByte(f, I_427\Using)
	WriteFloat(f, I_427\Timer)
	
	WriteByte(f, I_420_J\TripActive)
	WriteFloat(f, I_420_J\TripTimer)
	WriteFloat(f, I_420_J\TripFade)
	
	WriteByte(f, I_714\Using)
	
	WriteFloat(f, I_966\HasInsomnia)
	WriteFloat(f, I_966\InsomniaEffectTimer)
	
	For i = 0 To 6
		WriteFloat(f, I_1025\State[i])
	Next
	For i = 0 To 5
		WriteFloat(f, I_1025\FineState[i])
	Next
	
	WriteFloat(f, I_1048A\EarGrowTimer)
	WriteByte(f, I_1048A\Revert)
	
	WriteByte(f, I_1499\Using)
	WriteFloat(f, I_1499\PrevX)
	WriteFloat(f, I_1499\PrevY)
	WriteFloat(f, I_1499\PrevZ)
	WriteFloat(f, I_1499\x)
	WriteFloat(f, I_1499\y)
	WriteFloat(f, I_1499\z)
	If I_1499\PrevRoom <> Null
		WriteFloat(f, I_1499\PrevRoom\x)
		WriteFloat(f, I_1499\PrevRoom\z)
	Else
		WriteFloat(f, 0.0)
		WriteFloat(f, 0.0)
	EndIf
	
	WriteFloat(f, I_2022\Used)
	WriteFloat(f, I_2022\HealTimer)
	
	For i = DIFFICULTY_SAFE To DIFFICULTY_ESOTERIC
		If SelectedDifficulty = difficulties[i] Or (ActiveChallenge <> 0 And i = DIFFICULTY_ESOTERIC)
			WriteByte(f, i)
			
			If i = DIFFICULTY_ESOTERIC
				WriteByte(f, SelectedDifficulty\AggressiveNPCs)
				WriteByte(f, SelectedDifficulty\SaveType)
				WriteByte(f, SelectedDifficulty\OtherFactors)
				WriteByte(f, SelectedDifficulty\InventorySlots)
			EndIf
		EndIf
	Next
	
	WriteString(f, RandomSeed)
	
	WriteFloat(f, SecondaryLightOn)
	WriteFloat(f, LightVolume)
	WriteByte(f, IsBlackOut)
	WriteByte(f, PrevIsBlackOut)
	
	WriteByte(f, RemoteDoorOn)
	
	WriteByte(f, SoundTransmission)
	
	WriteByte(f, KEY2_SPAWNRATE)
	
	For i = 0 To 1
		WriteByte(f, mon_I\UpdateCheckpoint[i])
	Next
	
	Local Achievements% = JsonGetArray(JsonGetValue(AchievementsArray, "achievements"))
	Local ArraySize% = JsonGetArraySize(Achievements)
	
	For i = 0 To ArraySize - 1
		Local ID$ = JsonGetString(JsonGetValue(JsonGetArrayValue(Achievements, i), "id"))
		
		If S2IMapContains(UnlockedAchievements, ID) Then WriteString(f, ID)
	Next
	WriteString(f, "EOA") ; ~ End of achievements
	
	WriteByte(f, UsedConsole)
	
	WriteFloat(f, MTFTimer)
	
	For x = 0 To MapGridSize
		For y = 0 To MapGridSize
			WriteByte(f, CurrMapGrid\Grid[x + (y * MapGridSize)])
			WriteByte(f, CurrMapGrid\Found[x + (y * MapGridSize)])
		Next
	Next
	
	WriteByte(f, 1)
	
	Temp = 0
	For n.NPCs = Each NPCs
		Temp += 1
	Next
	
	WriteInt(f, Temp)
	For n.NPCs = Each NPCs
		WriteByte(f, n\NPCType)
		WriteFloat(f, EntityX(n\Collider, True))
		WriteFloat(f, EntityY(n\Collider, True))
		WriteFloat(f, EntityZ(n\Collider, True))
		
		WriteFloat(f, EntityPitch(n\Collider))
		WriteFloat(f, EntityYaw(n\Collider))
		WriteFloat(f, EntityRoll(n\Collider))
		
		WriteFloat(f, n\State)
		WriteFloat(f, n\State2)
		WriteFloat(f, n\State3)
		WriteFloat(f, n\TempState)
		WriteInt(f, n\PrevState)
		
		WriteByte(f, n\Idle)
		WriteFloat(f, n\LastSeen)
		WriteFloat(f, n\CurrSpeed)
		WriteFloat(f, n\Angle)
		WriteFloat(f, n\Reload)
		
		WriteFloat(f, n\IceTimer)
		
		WriteInt(f, n\ID)
		If n\Target <> Null
			WriteInt(f, n\Target\ID)
		Else
			WriteInt(f, 0)
		EndIf
		
		WriteFloat(f, n\EnemyX)
		WriteFloat(f, n\EnemyY)
		WriteFloat(f, n\EnemyZ)
		
		WriteFloat(f, n\GravityMult)
		WriteFloat(f, n\GravityUpdateTimer)
		WriteFloat(f, n\MaxGravity)
		
		WriteString(f, n\Texture)
		
		WriteByte(f, n\HasAsset)
		If n\HasAsset Then WriteInt(f, n\AssetID)
		
		WriteByte(f, n\HasAnim)
		If n\HasAnim Then WriteFloat(f, AnimTime(n\OBJ))
		
		WriteByte(f, n\Contained)
		
		WriteByte(f, n\IsDead)
		WriteInt(f, n\HP)
		
		WriteFloat(f, n\ModelScale)
		WriteByte(f, n\TextureID)
		WriteByte(f, n\HideFromNVG)
		WriteByte(f, n\TeslaHit)
		If n\NPCType = NPCTypeMTF Then WriteByte(f, (2 * (n_I\MTFLeader = n)) + (n_I\MTFCoLeader = n))
	Next
	
	WriteByte(f, 2)
	
	WriteByte(f, I_Zone\Transition[0])
	WriteByte(f, I_Zone\Transition[1])
	WriteByte(f, I_Zone\HasCustomForest)
	
	Temp = 0
	For r.Rooms = Each Rooms
		Temp += 1
	Next
	WriteInt(f, Temp)
	For r.Rooms = Each Rooms
		WriteInt(f, r\RoomTemplate\ID)
		WriteString(f, r\VariantPath)
		WriteInt(f, r\Angle)
		WriteFloat(f, r\x)
		WriteFloat(f, r\y)
		WriteFloat(f, r\z)
		
		WriteByte(f, r\Found)
		WriteInt(f, r\Zone)
		
		WriteByte(f, PlayerRoom = r)
		
		For i = 0 To MaxRoomNPCs - 1
			If r\NPC[i] = Null
				WriteInt(f, 0)
			Else
				WriteInt(f, r\NPC[i]\ID)
			EndIf
		Next
		
		For i = 0 To MaxRoomLevers - 1
			If r\RoomLevers[i] = Null
				WriteByte(f, 2)
			Else
				WriteByte(f, EntityPitch(r\RoomLevers[i]\OBJ, True) =< 0.0)
			EndIf
		Next
		
		If r\fr = Null ; ~ This room doesn't have a forest
			WriteByte(f, 0)
		Else ; ~ This room has a forest
			If I_Zone\HasCustomForest
				WriteByte(f, 2)
			Else
				WriteByte(f, 1)
			EndIf
			For y = 0 To ForestGridSize - 1
				For x = 0 To ForestGridSize - 1
					WriteByte(f, r\fr\Grid[x + (y * ForestGridSize)])
				Next
			Next
			WriteFloat(f, EntityX(r\fr\Forest_Pivot, True))
			WriteFloat(f, EntityY(r\fr\Forest_Pivot, True))
			WriteFloat(f, EntityZ(r\fr\Forest_Pivot, True))
		EndIf
	Next
	
	WriteByte(f, 3)
	
	Temp = 0
	For emit.Emitter = Each Emitter
		Temp += 1
	Next
	WriteInt(f, Temp)
	For emit.Emitter = Each Emitter
		WriteFloat(f, EntityX(emit\Owner, True))
		WriteFloat(f, EntityY(emit\Owner, True))
		WriteFloat(f, EntityZ(emit\Owner, True))
		
		WriteInt(f, emit\ParticleID)
		WriteByte(f, emit\State)
		
		WriteInt(f, emit\EmitterID)
	Next
	
	For r.Rooms = Each Rooms
		For i = 0 To MaxRoomEmitters - 1
			If r\RoomEmitters[i] = Null
				WriteInt(f, 0)
			Else
				WriteInt(f, r\RoomEmitters[i]\EmitterID)
			EndIf
		Next
	Next
	For n.NPCs = Each NPCs
		For i = 0 To MaxNPCEmitters - 1
			If n\NPCEmitter[i] = Null
				WriteInt(f, 0)
			Else
				WriteInt(f, n\NPCEmitter[i]\EmitterID)
			EndIf
		Next
	Next
	
	Temp = 0
	For d.Doors = Each Doors
		Temp += 1
	Next
	WriteInt(f, Temp)
	For d.Doors = Each Doors
		WriteFloat(f, EntityX(d\FrameOBJ, True))
		WriteFloat(f, EntityY(d\FrameOBJ, True))
		WriteFloat(f, EntityZ(d\FrameOBJ, True))
		WriteByte(f, d\Open)
		WriteFloat(f, d\OpenState)
		WriteByte(f, d\Locked)
		WriteByte(f, d\AutoClose)
		
		WriteFloat(f, EntityX(d\OBJ, True))
		WriteFloat(f, EntityZ(d\OBJ, True))
		WriteFloat(f, EntityPitch(d\OBJ, True))
		WriteFloat(f, EntityYaw(d\OBJ, True))
		WriteFloat(f, EntityRoll(d\OBJ, True))
		
		If d\OBJ2 <> 0
			WriteFloat(f, EntityX(d\OBJ2, True))
			WriteFloat(f, EntityZ(d\OBJ2, True))
			WriteFloat(f, EntityPitch(d\OBJ2, True))
			WriteFloat(f, EntityYaw(d\OBJ2, True))
			WriteFloat(f, EntityRoll(d\OBJ2, True))
		Else
			WriteFloat(f, 0.0)
			WriteFloat(f, 0.0)
			WriteFloat(f, 0.0)
			WriteFloat(f, 0.0)
			WriteFloat(f, 0.0)
		EndIf
		
		WriteFloat(f, d\Timer)
		WriteFloat(f, d\TimerState)
		
		WriteByte(f, d\IsElevatorDoor)
		WriteByte(f, d\MTFClose)
		
		WriteByte(f, d\IsAffected)
		WriteByte(f, d\IsBreak)
		WriteByte(f, d\BreakDirection)
	Next
	
	WriteByte(f, 4)
	
	Local de.Decals
	
	Temp = 0
	For de.Decals = Each Decals
		Temp += 1
	Next
	WriteInt(f, Temp)
	For de.Decals = Each Decals
		WriteInt(f, de\ID)
		
		WriteFloat(f, EntityX(de\OBJ, True))
		WriteFloat(f, EntityY(de\OBJ, True))
		WriteFloat(f, EntityZ(de\OBJ, True))
		
		WriteFloat(f, EntityPitch(de\OBJ, True))
		WriteFloat(f, EntityYaw(de\OBJ, True))
		WriteFloat(f, EntityRoll(de\OBJ, True))
		
		WriteFloat(f, de\Size)
		WriteFloat(f, de\MaxSize)
		WriteFloat(f, de\Alpha)
		WriteByte(f, de\FX)
		WriteByte(f, de\BlendMode)
		WriteByte(f, de\R) : WriteByte(f, de\G) : WriteByte(f, de\B)
		
		WriteFloat(f, de\Timer)
		WriteFloat(f, de\LifeTime)
		WriteFloat(f, de\SizeChange)
		WriteFloat(f, de\AlphaChange)
		
		WriteByte(f, SCP914Decal = de)
	Next
	
	Local e.Events
	
	Temp = 0
	For e.Events = Each Events
		Temp += 1
	Next
	WriteInt(f, Temp)
	For e.Events = Each Events
		WriteByte(f, e\EventID)
		WriteFloat(f, e\EventState)
		WriteFloat(f, e\EventState2)
		WriteFloat(f, e\EventState3)
		WriteFloat(f, e\EventState4)
		WriteFloat(f, EntityX(e\room\OBJ))
		WriteFloat(f, EntityZ(e\room\OBJ))
		WriteString(f, e\EventStr)
	Next
	
	Local it.Items
	
	Temp = 0
	For it.Items = Each Items
		Temp += 1
	Next
	WriteInt(f, Temp)
	For it.Items = Each Items
		WriteString(f, it\ItemTemplate\Name)
		WriteInt(f, it\ItemTemplate\ID)
		
		WriteString(f, it\Name)
		WriteString(f, it\DisplayName)
		
		WriteFloat(f, EntityX(it\Collider, True))
		WriteFloat(f, EntityY(it\Collider, True))
		WriteFloat(f, EntityZ(it\Collider, True))
		
		WriteByte(f, it\R)
		WriteByte(f, it\G)
		WriteByte(f, it\B)
		WriteFloat(f, it\Alpha)
		
		WriteFloat(f, EntityPitch(it\Collider))
		WriteFloat(f, EntityYaw(it\Collider))
		
		WriteFloat(f, it\State)
		WriteFloat(f, it\State2)
		WriteFloat(f, it\State3)
		WriteFloat(f, it\UsageTimer)
		WriteByte(f, it\Picked)
		
		WriteFloat(f, it\ExplodeTimer)
		WriteByte(f, it\Burned)
		
		WriteByte(f, SelectedItem = it)
		
		Local ItemFound% = False
		
		For i = 0 To MaxItemAmount - 1
			If Inventory(i) = it
				ItemFound = True
				Exit
			EndIf
		Next
		If ItemFound
			WriteByte(f, i)
		Else
			WriteByte(f, 66)
		EndIf
		
		If it\ItemTemplate\IsAnim Then WriteFloat(f, AnimTime(it\OBJ))
		WriteByte(f, it\InvSlots)
		WriteInt(f, it\ID)
		WriteByte(f, it\ItemTemplate\InvImg <> it\InvImg)
	Next
	
	Temp = 0
	For it.Items = Each Items
		If it\InvSlots > 0 Then Temp += 1
	Next
	WriteInt(f, Temp)
	For it.Items = Each Items
		If it\InvSlots > 0
			WriteInt(f, it\ID)
			For i = 0 To it\InvSlots - 1
				If it\SecondInv[i] <> Null
					WriteInt(f, it\SecondInv[i]\ID)
				Else
					WriteInt(f, -1)
				EndIf
			Next
		EndIf
	Next
	
	For it.Items = Each Items
		If it\ItemTemplate\ID = it_e_reader Lor it\ItemTemplate\ID = it_e_reader20 Lor it\ItemTemplate\ID = it_e_readerulti
			WriteByte(f, it\EReaderPageAmount)
			For i = 1 To it\EReaderPageAmount
				WriteString(f, it\EReaderPage[i]\Name)
			Next
		EndIf
	Next
	
	Local itt.ItemTemplates
	
	For itt.ItemTemplates = Each ItemTemplates
		WriteByte(f, itt\Found)
	Next
	
	For emit.Emitter = Each Emitter
		For r.Rooms = Each Rooms
			WriteByte(f, emit\room = r)
		Next
	Next
	
	WriteInt(f, EscapeTimer)
	WriteInt(f, BreachTime)
	
	Local sc.SecurityCams
	
	For sc.SecurityCams = Each SecurityCams
		WriteByte(f, sc\CoffinEffect)
		WriteInt(f, sc\PlayerState)
	Next
	
	Local s.Screens
	
	For s.Screens = Each Screens
		WriteByte(f, s\Display096)
		WriteFloat(f, s\State)
	Next
	
	If ActiveChallenge = Challenge_30_Minutes Then WriteInt(f, OmegaCountdownTicks)
	CloseFile(f)
	
	If SelectedDifficulty\SaveType = DIFFICULTY_SAVE_TYPE_SAVE_ON_SCREENS
		PlaySound_Strict(LoadTempSound("SFX\General\Save1.ogg"))
	Else
		PlaySound_Strict(LoadTempSound("SFX\General\Save0.ogg"))
		as\Timer = 70.0 * 120.0
	EndIf
	CreateHintMsg(GetLocalString("save", "saved"))
	
	CatchErrors("Uncaught: SaveGame(" + File + ")")
End Function

Function LoadGame%(File$)
	CatchErrors("LoadGame(" + File + ")")
	
	Local r.Rooms, n.NPCs, d.Doors, emit.Emitter, rt.RoomTemplates
	Local x#, y#, z#, i%, j%, Temp% = 0, Temp2% = 0, StrTemp$ = "", Tex%, ID%
	Local f% = ReadFile_Strict(SavePath + File + "\save.cb")
	
	me\DropSpeed = 0.0
	
	GameSaved = True
	
	ReadString(f)
	ReadString(f)
	
	StrTemp = ReadString(f)
	If StrTemp <> VersionNumber Then RuntimeErrorEx(Format(Format(GetLocalString("save", "imcompatible"), StrTemp, "{0}"), VersionNumber, "{1}"))
	
	ReadByte(f)
	ReadString(f)
	SetActiveChallenge(SavedChallenge(ReadString(f)))
	
	CurrSave\RealName = ReadString(f)
	
	CODE_DR_MAYNARD = ReadInt(f)
	CODE_CMR = ReadInt(f)
	CODE_MAINTENANCE_TUNNELS = ReadInt(f)
	CODE_DR_GEARS = ReadInt(f)
	
	x = ReadFloat(f)
	y = ReadFloat(f)
	z = ReadFloat(f)
	PositionEntity(me\Collider, x, y + 0.15, z)
	
	ResetEntity(me\Collider)
	ShowEntity(me\Collider)
	
	x = ReadFloat(f)
	y = ReadFloat(f)
	z = ReadFloat(f)
	PositionEntity(me\Head, x, y + 0.15, z)
	ResetEntity(me\Head)
	
	x = ReadFloat(f)
	y = ReadFloat(f)
	RotateEntity(me\Collider, x, y, 0.0)
	
	CameraPitch = ReadFloat(f)
	y = ReadFloat(f)
	z = ReadFloat(f)
	RotateEntity(Camera, CameraPitch, y, z)
	
	me\BlinkTimer = ReadFloat(f)
	me\BLINKFREQ = ReadFloat(f)
	me\BlinkEffect = ReadFloat(f)
	me\BlinkEffectTimer = ReadFloat(f)
	
	me\BlurTimer = ReadFloat(f)
	me\HealTimer = ReadFloat(f)
	
	me\Crouch = ReadByte(f)
	
	me\Stamina = ReadFloat(f)
	me\StaminaEffect = ReadFloat(f)
	me\StaminaEffectTimer = ReadFloat(f)
	
	me\EyeStuck = ReadFloat(f)
	me\EyeIrritation = ReadFloat(f)
	
	me\Injuries = ReadFloat(f)
	me\Bloodloss = ReadFloat(f)
	
	me\PrevInjuries = ReadFloat(f)
	me\PrevBloodloss = ReadFloat(f)
	
	msg\DeathMsg = ReadString(f)
	
	me\CurrFunds = ReadInt(f)
	me\UsedMastercard = ReadByte(f)
	
	me\VomitTimer = ReadFloat(f)
	me\Vomit = ReadByte(f)
	me\CameraShakeTimer = ReadFloat(f)
	
	me\CameraShake = ReadFloat(f)
	me\BigCameraShake = ReadFloat(f)
	
	me\LightBlink = ReadFloat(f)
	me\LightFlash = ReadFloat(f)
	
	me\Sanity = ReadFloat(f)
	
	me\Deaf = ReadByte(f)
	me\DeafTimer = ReadFloat(f)
	
	me\RefinedItems = ReadInt(f)
	
	wi\Remove714Timer = ReadFloat(f)
	wi\RemoveHazmatTimer = ReadFloat(f)
	wi\GasMaskFogTimer = ReadFloat(f)
	
	wi\GasMask = ReadByte(f)
	wi\BallisticVest = ReadByte(f)
	wi\BallisticHelmet = ReadByte(f)
	wi\HazmatSuit = ReadByte(f)
	wi\NightVision = ReadByte(f)
	wi\SCRAMBLE = ReadByte(f)
	wi\Headphones = ReadByte(f)
	
	I_005\ChanceToSpawn = ReadByte(f)
	
	I_008\Timer = ReadFloat(f)
	I_008\Revert = ReadByte(f)
	
	I_009\Timer = ReadFloat(f)
	I_009\Revert = ReadByte(f)
	
	I_035\Sad = ReadByte(f)
	
	I_268\Using = ReadByte(f)
	I_268\Timer = ReadFloat(f)
	I_268\PauseCharge = ReadFloat(f)
	
	I_294\Using = ReadByte(f)
	
	I_409\Timer = ReadFloat(f)
	I_409\Revert = ReadByte(f)
	
	I_420_J\TripActive = ReadByte(f)
	I_420_J\TripTimer = ReadFloat(f)
	I_420_J\TripFade = ReadFloat(f)
	
	I_427\Using = ReadByte(f)
	I_427\Timer = ReadFloat(f)
	
	I_714\Using = ReadByte(f)
	
	I_966\HasInsomnia = ReadFloat(f)
	I_966\InsomniaEffectTimer = ReadFloat(f)
	
	For i = 0 To 6
		I_1025\State[i] = ReadFloat(f)
	Next
	For i = 0 To 5
		I_1025\FineState[i] = ReadFloat(f)
	Next
	
	I_1048A\EarGrowTimer = ReadFloat(f)
	I_1048A\Revert = ReadByte(f)
	
	I_1499\Using = ReadByte(f)
	I_1499\PrevX = ReadFloat(f)
	I_1499\PrevY = ReadFloat(f)
	I_1499\PrevZ = ReadFloat(f)
	I_1499\x = ReadFloat(f)
	I_1499\y = ReadFloat(f)
	I_1499\z = ReadFloat(f)
	
	Local r1499_x# = ReadFloat(f)
	Local r1499_z# = ReadFloat(f)
	
	I_2022\Used = ReadFloat(f)
;	SetPlayerModelFX((I_2022\Used > 2.0))
	I_2022\HealTimer = ReadFloat(f)
	
	Local DifficultyIndex% = ReadByte(f)
	
	If ActiveChallenge <> 0
		SelectedDifficulty = ChallengeRunDifficulty
	Else
		SelectedDifficulty = difficulties[DifficultyIndex]
	EndIf
	If DifficultyIndex = DIFFICULTY_ESOTERIC
		SelectedDifficulty\AggressiveNPCs = ReadByte(f)
		SelectedDifficulty\SaveType = ReadByte(f)
		SelectedDifficulty\OtherFactors = ReadByte(f)
		SelectedDifficulty\InventorySlots = ReadByte(f)
	EndIf
	
	MaxItemAmount = SelectedDifficulty\InventorySlots + (2 * (I_1025\FineState[0] > 0.0))
	Dim Inventory.Items(SelectedDifficulty\InventorySlots + 2)
	
	RandomSeed = ReadString(f)
	
	SecondaryLightOn = ReadFloat(f)
	LightVolume = ReadFloat(f)
	IsBlackOut = ReadByte(f)
	PrevIsBlackOut = ReadByte(f)
	
	RemoteDoorOn = ReadByte(f)
	
	SoundTransmission = ReadByte(f)
	
	KEY2_SPAWNRATE = ReadByte(f)
	
	For i = 0 To 1
		mon_I\UpdateCheckpoint[i] = ReadByte(f)
	Next
	
	Repeat
		Local Achv$ = ReadString(f)
		
		If Achv = "EOA" Then Exit
		S2IMapSet(UnlockedAchievements, Achv, True)
	Forever
	
	UsedConsole = ReadByte(f)
	
	MTFTimer = ReadFloat(f)
	
	CurrMapGrid.MapGrid = New MapGrid
	For x = 0 To MapGridSize
		For y = 0 To MapGridSize
			CurrMapGrid\Grid[x + (y * MapGridSize)] = ReadByte(f)
			CurrMapGrid\Found[x + (y * MapGridSize)] = ReadByte(f)
		Next
	Next
	
	If ReadByte(f) <> 1 Then RuntimeErrorEx(GetLocalString("save", "corrupted_1"))
	
	For n.NPCs = Each NPCs
		RemoveNPC(n)
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		Local NPCType% = ReadByte(f)
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		n.NPCs = CreateNPC(NPCType, x, y, z)
		Select NPCType
			Case NPCType173
				;[Block]
				n_I\Curr173 = n
				;[End Block]
			Case NPCType106
				;[Block]
				n_I\Curr106 = n
				;[End Block]
			Case NPCType096
				;[Block]
				n_I\Curr096 = n
				;[End Block]
			Case NPCType513_1
				;[Block]
				n_I\Curr513_1 = n
				;[End Block]
			Case NPCType049
				;[Block]
				n_I\Curr049 = n
				;[End Block]
			Case NPCType066
				;[Block]
				n_I\Curr066 = n
				;[End Block]
			Case NPCType457
				;[Block]
				n_I\Curr457 = n
				;[End Block]
			Case NPCType999
				;[Block]
				n_I\Curr999 = n
				;[End Block]
		End Select
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		RotateEntity(n\Collider, x, y, z)
		
		n\State = ReadFloat(f)
		n\State2 = ReadFloat(f)
		n\State3 = ReadFloat(f)
		n\TempState = ReadFloat(f)
		n\PrevState = ReadInt(f)
		
		n\Idle = ReadByte(f)
		n\LastSeen = ReadFloat(f)
		
		n\CurrSpeed = ReadFloat(f)
		n\Angle = ReadFloat(f)
		n\Reload = ReadFloat(f)
		
		n\IceTimer = ReadFloat(f)
		
		ForceSetNPCID(n, ReadInt(f))
		n\TargetID = ReadInt(f)
		
		n\EnemyX = ReadFloat(f)
		n\EnemyY = ReadFloat(f)
		n\EnemyZ = ReadFloat(f)
		
		n\GravityMult = ReadFloat(f)
		n\GravityUpdateTimer = ReadFloat(f)
		n\MaxGravity = ReadFloat(f)
		
		n\Texture = ReadString(f)
		If n\Texture <> ""
			Tex = LoadTexture_Strict(n\Texture)
			EntityTexture(n\OBJ, Tex)
			DeleteSingleTextureEntryFromCache(Tex) : Tex = 0
		EndIf
		
		n\HasAsset = ReadByte(f)
		If n\HasAsset
			n\AssetID = ReadInt(f)
			CreateNPCAsset(n, n\AssetID)
		EndIf
		
		n\HasAnim = ReadByte(f)
		If n\HasAnim
			n\Frame = ReadFloat(f)
			SetAnimTime(n\OBJ, n\Frame)
		EndIf
		
		n\Contained = ReadByte(f)
		
		n\IsDead = ReadByte(f)
		If n\IsDead > NPC_IS_NOT_DEAD Then EntityType(n\Collider, HIT_DEAD)
		n\HP = ReadInt(f)
		
		n\ModelScale = ReadFloat(f)
		If n\ModelScale > 0.0 Then ScaleEntity(n\OBJ, n\ModelScale, n\ModelScale, n\ModelScale)
		n\TextureID = ReadByte(f)
		If n\TextureID > 0 Then ChangeNPCTextureID(n, n\TextureID - 1)
		n\HideFromNVG = ReadByte(f)
		n\TeslaHit = ReadByte(f)
		
		If n\IceTimer > 0.0
			EntityColor(n\OBJ, 255.0, Max(100.0, 255.0 - (n\IceTimer * 0.1)), Max(100.0, 255.0 - (n\IceTimer * 0.1)))
			If n\IceTimer > 70.0 * 29.9 Then EntityShininess(n\OBJ, 1.0, 0.5)
		ElseIf n\TeslaHit
			EntityColor(n\OBJ, 40.0, 40.0, 40.0)
			If n\NPCType = NPCType173 Then EntityColor(n\OBJ2, 40.0, 40.0, 40.0)
		EndIf
		Select n\NPCType
			Case NPCTypeMTF
				;[Block]
				ID = ReadByte(f)
				If ID = 1
					n_I\MTFCoLeader = n
				ElseIf ID = 2
					n_I\MTFLeader = n
				EndIf
				;[End Block]
			Case NPCType1499_1
				;[Block]
				If n\LastSeen = 1.0 Then EntityColor(n\OBJ, 255.0, 204.0, 140.0) ; ~ I'm the king
				;[End Block]
			Case NPCType999
				;[Block]
				If n\State3 > 1 ; ~ I'm glowing!
					EntityColor(n\OBJ, 255.0, 255.0, 140.0)
					EntityFX(n\OBJ, 1)
				EndIf
				;[End Block]
		End Select
	Next
	
	For n.NPCs = Each NPCs
		If n\TargetID <> 0
			Local n2.NPCs
			
			For n2.NPCs = Each NPCs
				If n2 <> n
					If n2\ID = n\TargetID Then n\Target = n2
				EndIf
			Next
		EndIf
	Next
	
	If ReadByte(f) <> 2 Then RuntimeErrorEx(GetLocalString("save", "corrupted_2"))
	
	I_Zone\Transition[0] = ReadByte(f)
	I_Zone\Transition[1] = ReadByte(f)
	I_Zone\HasCustomForest = ReadByte(f)
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		Local RoomTemplateID% = ReadInt(f)
		Local VariantPath$ = ReadString(f)
		Local Angle% = ReadInt(f)
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		Local Found% = ReadByte(f)
		Local Level% = ReadInt(f)
		
		Temp2 = ReadByte(f)
		
		Angle = WrapAngle(Angle)
		
		For rt.RoomTemplates = Each RoomTemplates
			If rt\ID = RoomTemplateID
				r.Rooms = CreateRoom(Level, rt\Shape, x, y, z, rt\RoomID, Angle)
				r\Found = Found
				r\VariantAssigned = True
				LoadRoomVariant(r, VariantPath)
				Exit
			EndIf
		Next
		
		If Temp2 = 1 Then PlayerRoom = r
		
		For j = 0 To MaxRoomNPCs - 1
			ID = ReadInt(f)
			If ID > 0
				For n.NPCs = Each NPCs
					If n\ID = ID
						r\NPC[j] = n
						Exit
					EndIf
				Next
			EndIf
		Next
		
		For j = 0 To MaxRoomLevers - 1
			ID = ReadByte(f)
			If ID = 0
				RotateEntity(r\RoomLevers[j]\OBJ, 80.0, EntityYaw(r\RoomLevers[j]\OBJ), 0.0)
			ElseIf ID = 1
				RotateEntity(r\RoomLevers[j]\OBJ, -80.0, EntityYaw(r\RoomLevers[j]\OBJ), 0.0)
			EndIf
		Next
		
		Local HasForest% = ReadByte(f)
		
		If HasForest > 0 ; ~ This room has a forest
			If r\fr <> Null ; ~ Remove the old forest
				DestroyForest(r\fr)
			Else
				r\fr.Forest = New Forest
			EndIf
			For y = 0 To ForestGridSize - 1
				For x = 0 To ForestGridSize - 1
					r\fr\Grid[x + (y * ForestGridSize)] = ReadByte(f)
				Next
			Next
			
			Local lX# = ReadFloat(f)
			Local lY# = ReadFloat(f)
			Local lZ# = ReadFloat(f)
			
			If HasForest = 1
				PlaceForest(r\fr, lX, lY, lZ, r)
			Else
				PlaceMapCreatorForest(r\fr, lX, lY, lZ, r)
			EndIf
		ElseIf r\fr <> Null ; ~ Remove the old forest
			DestroyForest(r\fr)
			Delete(r\fr)
		EndIf
	Next
	For r.Rooms = Each Rooms
		If r\x = r1499_x And r\z = r1499_z
			I_1499\PrevRoom = r
			Exit
		EndIf
	Next
	
	For n.NPCs = Each NPCs
		For r.Rooms = Each Rooms
			If IsInsideBox(n\Collider, r\BoundingBox)
				n\CurrentRoom = r
				Exit
			EndIf
		Next
	Next
	
	If ReadByte(f) <> 3 Then RuntimeErrorEx(GetLocalString("save", "corrupted_3"))
	
	For emit.Emitter = Each Emitter
		FreeEmitter(emit, True)
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		ID = ReadInt(f)
		
		Temp2 = ReadByte(f)
		
		emit.Emitter = SetEmitter(Null, x, y, z, ID)
		emit\State = Temp2
		If emit\State = 6
			EntityTexture(emit\Ent, p_I\ParticleTextureID[PARTICLE_FIRE])
			EntityFX(emit\Ent, 1 + 2 + 8 + 32)
			EntityBlend(emit\Ent, 3)
		EndIf
		ForceSetEmitterID(emit, ReadInt(f))
	Next
	
	For r.Rooms = Each Rooms
		For j = 0 To MaxRoomEmitters - 1
			ID = ReadInt(f)
			If ID > 0
				For emit.Emitter = Each Emitter
					If emit\EmitterID = ID
						r\RoomEmitters[j] = emit
						Exit
					EndIf
				Next
			EndIf
		Next
	Next
	For n.NPCs = Each NPCs
		For j = 0 To MaxNPCEmitters - 1
			ID = ReadInt(f)
			If ID > 0
				For emit.Emitter = Each Emitter
					If emit\EmitterID = ID
						n\NPCEmitter[j] = emit
						If n\Bones[j] <> 0
							EntityParent(n\NPCEmitter[j]\Owner, 0)
							PositionEntity(n\NPCEmitter[j]\Owner, EntityX(n\Bones[j], True), EntityY(n\Bones[j], True), EntityZ(n\Bones[j], True), True)
							EntityParent(n\NPCEmitter[j]\Owner, n\Bones[j])
						EndIf
						Exit
					EndIf
				Next
			EndIf
		Next
	Next
	
	PlaceDoors()
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		Local Open% = ReadByte(f)
		Local OpenState# = ReadFloat(f)
		Local Locked% = ReadByte(f)
		Local AutoClose% = ReadByte(f)
		
		Local OBJX# = ReadFloat(f)
		Local OBJZ# = ReadFloat(f)
		Local OBJPitch# = ReadFloat(f)
		Local OBJYaw# = ReadFloat(f)
		Local OBJRoll# = ReadFloat(f)
		
		Local OBJ2X# = ReadFloat(f)
		Local OBJ2Z# = ReadFloat(f)
		Local OBJ2Pitch# = ReadFloat(f)
		Local OBJ2Yaw# = ReadFloat(f)
		Local OBJ2Roll# = ReadFloat(f)
		
		Local Timer# = ReadFloat(f)
		Local TimerState# = ReadFloat(f)
		
		Local IsElevDoor% = ReadByte(f)
		Local MTFClose% = ReadByte(f)
		
		Local IsAffected% = ReadByte(f)
		Local IsBreak% = ReadByte(f)
		Local BreakDirection% = ReadByte(f)
		
		For d.Doors = Each Doors
			If EntityX(d\FrameOBJ, True) = x And EntityY(d\FrameOBJ, True) = y And EntityZ(d\FrameOBJ, True) = z
				d\Open = Open
				d\OpenState = OpenState
				d\Locked = Locked
				d\AutoClose = AutoClose
				d\Timer = Timer
				d\TimerState = TimerState
				d\IsElevatorDoor = IsElevDoor
				d\MTFClose = MTFClose
				
				PositionEntity(d\OBJ, OBJX, y, OBJZ, True)
				RotateEntity(d\OBJ, OBJPitch, OBJYaw, OBJRoll, True)
				If d\OBJ2 <> 0
					PositionEntity(d\OBJ2, OBJ2X, y, OBJ2Z, True)
					RotateEntity(d\OBJ2, OBJ2Pitch, OBJ2Yaw, OBJ2Roll, True)
				EndIf
				
				If IsAffected Then AffectDecayDoor(d)
				d\IsBreak = IsBreak
				d\BreakDirection = BreakDirection
				Exit
			EndIf
		Next
	Next
	
	If ReadByte(f) <> 4 Then RuntimeErrorEx(GetLocalString("save", "corrupted_4"))
	
	Local de.Decals
	
	For de.Decals = Each Decals
		RemoveDecal(de)
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		ID = ReadInt(f)
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		Local Pitch# = ReadFloat(f)
		Local Yaw# = ReadFloat(f)
		Local Roll# = ReadFloat(f)
		
		de.Decals = CreateDecal(ID, x, y, z, Pitch, Yaw, Roll)
		
		de\Size = ReadFloat(f)
		ScaleEntity(de\OBJ, de\Size, de\Size, 1.0, True)
		
		de\MaxSize = ReadFloat(f)
		
		de\Alpha = ReadFloat(f)
		EntityAlpha(de\OBJ, de\Alpha)
		
		de\FX = ReadByte(f)
		EntityFX(de\OBJ, de\FX)
		
		de\BlendMode = ReadByte(f)
		EntityBlend(de\OBJ, de\BlendMode)
		
		de\R = ReadByte(f)
		de\G = ReadByte(f)
		de\B = ReadByte(f)
		If de\R <> 0 Lor de\G <> 0 Lor de\B <> 0 Then EntityColor(de\OBJ, de\R, de\G, de\B)
		
		de\Timer = ReadFloat(f)
		de\LifeTime = ReadFloat(f)
		de\SizeChange = ReadFloat(f)
		de\AlphaChange = ReadFloat(f)
		
		Temp2 = ReadByte(f)
		If Temp2 = 1 Then SCP914Decal = de
	Next
	
	Local e.Events, ch.Chunk, chp.ChunkPart, p.Props, du.Dummy1499_1
	
	For e.Events = Each Events
		RemoveEvent(e)
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		e.Events = New Events
		e\EventID = ReadByte(f)
		e\EventState = ReadFloat(f)
		e\EventState2 = ReadFloat(f)
		e\EventState3 = ReadFloat(f)
		e\EventState4 = ReadFloat(f)
		x = ReadFloat(f)
		z = ReadFloat(f)
		For r.Rooms = Each Rooms
			If EntityX(r\OBJ) = x And EntityZ(r\OBJ) = z
				e\room = r
				Exit
			EndIf
		Next
		e\EventStr = ReadString(f)
		FindEventVariable(e)
	Next
	For e.Events = Each Events
		Select e\EventID
			Case e_dimension_1499
				;[Block]
				If e\EventState > 0.0
					HideChunks()
					For ch.Chunk = Each Chunk
						RemoveChunk(ch)
					Next
					For chp.ChunkPart = Each ChunkPart
						RemoveChunkPart(chp)
					Next
					FreeEntity(I_1499\Sky) : I_1499\Sky = 0
					For n.NPCs = Each NPCs
						If n\NPCType = NPCType1499_1
							If n\InFacility = Floor1499 Then RemoveNPC(n)
						EndIf
					Next
					
					For du.Dummy1499_1 = Each Dummy1499_1
						RemoveDummy1499_1(du)
					Next
					
					e\EventStr = ""
					e\EventState = 0.0
				EndIf
				;[End Block]
			Case e_cont1_205
				;[Block]
				e\EventStr = ""
				;[End Block]
			Case e_cont1_106
				;[Block]
				If e\EventState2 = 0.0 Then PositionEntity(e\room\Objects[1], EntityX(e\room\Objects[1], True), (-1280.0) * RoomScale, EntityZ(e\room\Objects[1], True), True)
				If e\room\NPC[1] <> Null
					HideEntity(e\room\NPC[1]\Collider)
					HideEntity(e\room\NPC[1]\OBJ)
				EndIf
				;[End Block]
			Case e_cont2_008
				;[Block]
				RotateEntity(e\room\Objects[0], 85.0, EntityYaw(e\room\Objects[0], True), 0.0, True)
				;[End Block]
			Case e_brownout
				;[Block]
				If e\EventState3 = 2.0
					For p.Props = Each Props
						If p\room = e\room
							If p\Name = "tank2.b3d"
								Tex = LoadTexture_Strict("GFX\Map\Textures\tank2_damaged.png")
								EntityTexture(p\OBJ, Tex)
								EntityInstance(p\OBJ, 0)
								UpdateEntityMaterial(p\OBJ)
								DeleteSingleTextureEntryFromCache(Tex) : Tex = 0
								Exit
							EndIf
						EndIf
					Next
				EndIf
				;[End Block]
			Case e_cont2_409
				;[Block]
				If e\EventState3 > 0.0 And e\EventState3 < 70.0 * 7.0
					EntityAlpha(e\room\Objects[5], 1.0)
					EntityAlpha(e\room\Objects[6], 1.0)
					ShowEntity(e\room\Objects[0])
					ShowEntity(e\room\Objects[1])
				Else
					EntityAlpha(e\room\Objects[5], 0.0)
					EntityAlpha(e\room\Objects[6], 0.0)
					HideEntity(e\room\Objects[0])
					HideEntity(e\room\Objects[1])
				EndIf
				;[End Block]
		End Select
	Next
	
	Local it.Items, itt.ItemTemplates
	
	For it.Items = Each Items
		RemoveItem(it)
	Next
	ItemAmount = 0
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		Local IttName$ = ReadString(f)
		
		ID = ReadInt(f)
		
		Local Name$ = ReadString(f)
		Local DisplayName$ = ReadString(f)
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		Local Red% = ReadByte(f)
		Local Green% = ReadByte(f)
		Local Blue% = ReadByte(f)
		
		Local Alpha# = ReadFloat(f)
		
		it.Items = CreateItem(IttName, ID, x, y, z, Red, Green, Blue, Alpha, 0, True)
		it\Name = Name
		it\DisplayName = DisplayName
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		RotateEntity(it\Collider, x, y, 0.0)
		
		it\State = ReadFloat(f)
		it\State2 = ReadFloat(f)
		it\State3 = ReadFloat(f)
		it\UsageTimer = ReadFloat(f)
		
		it\Picked = ReadByte(f)
		If it\Picked Then HideEntity(it\Collider)
		
		it\ExplodeTimer = ReadFloat(f)
		it\Burned = ReadByte(f)
		If it\Burned Then EntityColor(it\OBJ, 100.0, 100.0, 100.0)
		
		Local nt% = ReadByte(f)
		
		If nt = True Then SelectedItem = it
		
		nt = ReadByte(f)
		If nt < 66
			Inventory(nt) = it
			ItemAmount += 1
		EndIf
		
		For itt.ItemTemplates = Each ItemTemplates
			If itt\ID = ID And itt\Name = IttName; And itt\DisplayName = DisplayName ; ~ Not sure about that
				If itt\IsAnim Then SetAnimTime(it\OBJ, ReadFloat(f))
				Exit
			EndIf
		Next
		it\InvSlots = ReadByte(f)
		it\ID = ReadInt(f)
		
		If it\ID > LastItemID Then LastItemID = it\ID
		
		If ReadByte(f) = 0
			it\InvImg = it\ItemTemplate\InvImg
		Else
			it\InvImg = it\ItemTemplate\InvImg2
		EndIf
	Next
	
	Local ij.Items
	Local o_i%
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		o_i = ReadInt(f)
		
		For ij.Items = Each Items
			If ij\ID = o_i
				it.Items = ij
				Exit
			EndIf
		Next
		For j = 0 To it\InvSlots - 1
			o_i = ReadInt(f)
			If o_i <> -1
				For ij.Items = Each Items
					If ij\ID = o_i
						it\SecondInv[j] = ij
						Exit
					EndIf
				Next
			EndIf
		Next
	Next
	
	For it.Items = Each Items
		If it\ItemTemplate\ID = it_e_reader Lor it\ItemTemplate\ID = it_e_reader20 Lor it\ItemTemplate\ID = it_e_readerulti
			it\EReaderPageAmount = ReadByte(f)
			For o_i = 1 To it\EReaderPageAmount
				Name = ReadString(f)
				For itt.ItemTemplates = Each ItemTemplates
					If itt\Name = Name
						it\EReaderPage[o_i] = itt
						Exit
					EndIf
				Next
			Next
		EndIf
	Next
	
	For itt.ItemTemplates = Each ItemTemplates
		itt\Found = ReadByte(f)
	Next
	
	For emit.Emitter = Each Emitter
		For r.Rooms = Each Rooms
			ID = ReadByte(f)
			If ID = 1
				emit\room = r
				EntityParent(emit\Owner, r\OBJ)
			EndIf
		Next
	Next
	
	EscapeTimer = ReadInt(f)
	BreachTime = ReadInt(f)
	
	Local sc.SecurityCams
	
	For sc.SecurityCams = Each SecurityCams
		sc\CoffinEffect = ReadByte(f)
		sc\PlayerState = ReadInt(f)
	Next
	
	Local s.Screens
	
	For s.Screens = Each Screens
		s\Display096 = ReadByte(f)
		s\State = ReadFloat(f)
	Next
	
	ResetOmegaCountdown()
	If ActiveChallenge = Challenge_30_Minutes And (Not Eof(f))
		OmegaCountdownTicks = Clamp(ReadInt(f), 1 - OmegaExplosionDelay, OmegaCountdownStart)
	EndIf
	CloseFile(f)
	
	If wi\NightVision > 0
		fog\FarDist = 12.0
	ElseIf wi\SCRAMBLE > 0
		fog\FarDist = 9.0
	Else
		fog\FarDist = 6.0
	EndIf
	
	For r.Rooms = Each Rooms
		For i = 0 To MaxRoomAdjacents - 1
			r\Adjacent[i] = Null
		Next
		
		Local r2.Rooms
		
		For r2.Rooms = Each Rooms
			If r <> r2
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
		
		For d.Doors = Each Doors
			If d\KeyCard = 0 And d\Code = 0
				If EntityZ(d\FrameOBJ, True) = r\z
					If EntityX(d\FrameOBJ, True) = r\x + 4.0
						r\AdjDoor[0] = d
					ElseIf EntityX(d\FrameOBJ, True) = r\x - 4.0
						r\AdjDoor[2] = d
					EndIf
				ElseIf EntityX(d\FrameOBJ, True) = r\x
					If EntityZ(d\FrameOBJ, True) = r\z + 4.0
						r\AdjDoor[3] = d
					ElseIf EntityZ(d\FrameOBJ, True) = r\z - 4.0
						r\AdjDoor[1] = d
					EndIf
				EndIf
			EndIf
		Next
	Next
	
	If PlayerRoom\RoomTemplate\RoomID = r_dimension_1499
		me\BlinkTimer = -1.0
		TeleportToRoom(I_1499\PrevRoom)
	EndIf
	
	; ~ Reset "burn overlay" alpha because it's controlled by NPC which may not exist
	EntityAlpha(t\OverlayID[OVERLAY_BURN], 0.0)
	
	; ~ Reset player body texture
;	If wi\HazmatSuit = 1 Lor wi\HazmatSuit = 3
;		ChangePlayerBodyTexture(PLAYER_BODY_HAZMAT_SUIT_TEX)
;	ElseIf wi\HazmatSuit = 2
;		ChangePlayerBodyTexture(PLAYER_BODY_FIRE_SUIT_TEX)
;	ElseIf wi\HazmatSuit = 4
;		ChangePlayerBodyTexture(PLAYER_BODY_HAZMAT_SUIT_HEAVY_TEX)
;	ElseIf wi\BallisticVest > 0
;		ChangePlayerBodyTexture(PLAYER_BODY_VEST_TEX)
;	Else
;		ChangePlayerBodyTexture(PLAYER_BODY_NORMAL_TEX)
;	EndIf
;	SetPlayerModelColor(255.0, 255.0, 255.0)
	
	CurrSave\Name = CurrSave\RealName
	
	CatchErrors("Uncaught: LoadGame(" + File + ")")
End Function

Function LoadGameQuick%(File$)
	CatchErrors("LoadGameQuick(" + File + ")")
	Stop420JTrip()
	
	Local r.Rooms, n.NPCs, d.Doors, emit.Emitter
	Local x#, y#, z#, i%, j%, Temp% = 0, Temp2% = 0, StrTemp$ = "", ID%, Tex%
	Local f% = ReadFile_Strict(SavePath + File + "\save.cb")
	
	GameSaved = True
	msg\Txt = ""
	msg\Timer = 0.0
	msg\HintTxt = ""
	msg\HintTimer = 0.0
	me\Zombie = False
	me\Playable = 2
	me\SelectedEnding = -1
	
	ReadString(f)
	ReadString(f)
	
	StrTemp = ReadString(f)
	If StrTemp <> VersionNumber Then RuntimeErrorEx(Format(Format(GetLocalString("save", "imcompatible"), StrTemp, "{0}"), VersionNumber, "{1}"))
	
	ReadByte(f)
	ReadString(f)
	SetActiveChallenge(SavedChallenge(ReadString(f)))
	
	CurrSave\RealName = ReadString(f)
	
	me\DropSpeed = -0.1
	me\HeadDropSpeed = 0.0
	me\CurrSpeed = 0.0
	me\Shake = 0.0
	me\HeartBeatVolume = 0.0
	
	me\StopHidingTimer = 0.0
	
	me\Terminated = False
	me\DeathTimer = 0.0
	me\FallTimer = 0.0
	MenuOpen = False
	
	ClearConsole()
	ClearCheats()
	WireFrameState = 0
	WireFrame(0)
	
	ReadInt(f)
	ReadInt(f)
	ReadInt(f)
	ReadInt(f)
	
	x = ReadFloat(f)
	y = ReadFloat(f)
	z = ReadFloat(f)
	PositionEntity(me\Collider, x, y + 0.15, z)
	
	ResetEntity(me\Collider)
	ShowEntity(me\Collider)
	
	x = ReadFloat(f)
	y = ReadFloat(f)
	z = ReadFloat(f)
	PositionEntity(me\Head, x, y + 0.15, z)
	ResetEntity(me\Head)
	
	x = ReadFloat(f)
	y = ReadFloat(f)
	RotateEntity(me\Collider, x, y, 0.0)
	
	CameraPitch = ReadFloat(f)
	y = ReadFloat(f)
	z = ReadFloat(f)
	RotateEntity(Camera, CameraPitch, y, z)
	
	me\BlinkTimer = ReadFloat(f)
	me\BLINKFREQ = ReadFloat(f)
	me\BlinkEffect = ReadFloat(f)
	me\BlinkEffectTimer = ReadFloat(f)
	
	me\BlurTimer = ReadFloat(f)
	me\HealTimer = ReadFloat(f)
	
	me\Crouch = ReadByte(f)
	
	me\Stamina = ReadFloat(f)
	me\StaminaEffect = ReadFloat(f)
	me\StaminaEffectTimer = ReadFloat(f)
	
	me\EyeStuck = ReadFloat(f)
	me\EyeIrritation = ReadFloat(f)
	
	me\Injuries = ReadFloat(f)
	me\Bloodloss = ReadFloat(f)
	
	me\PrevInjuries = ReadFloat(f)
	me\PrevBloodloss = ReadFloat(f)
	
	msg\DeathMsg = ReadString(f)
	
	me\CurrFunds = ReadInt(f)
	me\UsedMastercard = ReadByte(f)
	
	me\VomitTimer = ReadFloat(f)
	me\Vomit = ReadByte(f)
	me\CameraShakeTimer = ReadFloat(f)
	
	me\CameraShake = ReadFloat(f)
	me\BigCameraShake = ReadFloat(f)
	
	me\LightBlink = ReadFloat(f)
	me\LightFlash = ReadFloat(f)
	
	me\Sanity = ReadFloat(f)
	
	me\Deaf = ReadByte(f)
	me\DeafTimer = ReadFloat(f)
	
	me\RefinedItems = ReadInt(f)
	
	wi\Remove714Timer = ReadFloat(f)
	wi\RemoveHazmatTimer = ReadFloat(f)
	wi\GasMaskFogTimer = ReadFloat(f)
	
	wi\GasMask = ReadByte(f)
	wi\BallisticVest = ReadByte(f)
	wi\BallisticHelmet = ReadByte(f)
	wi\HazmatSuit = ReadByte(f)
	wi\NightVision = ReadByte(f)
	wi\SCRAMBLE = ReadByte(f)
	wi\Headphones = ReadByte(f)
	
	I_005\ChanceToSpawn = ReadByte(f)
	
	I_008\Timer = ReadFloat(f)
	I_008\Revert = ReadByte(f)
	
	I_009\Timer = ReadFloat(f)
	I_009\Revert = ReadByte(f)
	
	I_035\Sad = ReadByte(f)
	
	I_268\Using = ReadByte(f)
	I_268\Timer = ReadFloat(f)
	I_268\PauseCharge = ReadFloat(f)
	
	I_294\Using = ReadByte(f)
	
	I_409\Timer = ReadFloat(f)
	I_409\Revert = ReadByte(f)
	
	I_420_J\TripActive = ReadByte(f)
	I_420_J\TripTimer = ReadFloat(f)
	I_420_J\TripFade = ReadFloat(f)
	
	I_427\Using = ReadByte(f)
	I_427\Timer = ReadFloat(f)
	
	I_714\Using = ReadByte(f)
	
	I_966\HasInsomnia = ReadFloat(f)
	I_966\InsomniaEffectTimer = ReadFloat(f)
	
	For i = 0 To 6
		I_1025\State[i] = ReadFloat(f)
	Next
	For i = 0 To 5
		I_1025\FineState[i] = ReadFloat(f)
	Next
	
	I_1048A\EarGrowTimer = ReadFloat(f)
	I_1048A\Revert = ReadByte(f)
	
	I_1499\Using = ReadByte(f)
	I_1499\PrevX = ReadFloat(f)
	I_1499\PrevY = ReadFloat(f)
	I_1499\PrevZ = ReadFloat(f)
	I_1499\x = ReadFloat(f)
	I_1499\y = ReadFloat(f)
	I_1499\z = ReadFloat(f)
	
	Local r1499_x# = ReadFloat(f)
	Local r1499_z# = ReadFloat(f)
	
	I_2022\Used = ReadFloat(f)
;	SetPlayerModelFX((I_2022\Used > 2.0))
	I_2022\HealTimer = ReadFloat(f)
	
	Local DifficultyIndex% = ReadByte(f)
	
	If ActiveChallenge <> 0
		SelectedDifficulty = ChallengeRunDifficulty
	Else
		SelectedDifficulty = difficulties[DifficultyIndex]
	EndIf
	If DifficultyIndex = DIFFICULTY_ESOTERIC
		SelectedDifficulty\AggressiveNPCs = ReadByte(f)
		SelectedDifficulty\SaveType = ReadByte(f)
		SelectedDifficulty\OtherFactors = ReadByte(f)
		SelectedDifficulty\InventorySlots = ReadByte(f)
	EndIf
	
	MaxItemAmount = SelectedDifficulty\InventorySlots + (2 * (I_1025\FineState[0] > 0.0))
	Dim Inventory.Items(SelectedDifficulty\InventorySlots + 2)
	
	RandomSeed = ReadString(f)
	
	SecondaryLightOn = ReadFloat(f)
	LightVolume = ReadFloat(f)
	IsBlackOut = ReadByte(f)
	PrevIsBlackOut = ReadByte(f)
	
	RemoteDoorOn = ReadByte(f)
	
	SoundTransmission = ReadByte(f)
	
	KEY2_SPAWNRATE = ReadByte(f)
	
	For i = 0 To 1
		mon_I\UpdateCheckpoint[i] = ReadByte(f)
	Next
	
	ClearS2IMap(UnlockedAchievements)
	Repeat
		Local Achv$ = ReadString(f)
		
		If Achv = "EOA" Then Exit
		S2IMapSet(UnlockedAchievements, Achv, True)
	Forever
	
	UsedConsole = ReadByte(f)
	
	MTFTimer = ReadFloat(f)
	
	For x = 0 To MapGridSize
		For y = 0 To MapGridSize
			CurrMapGrid\Grid[x + (y * MapGridSize)] = ReadByte(f)
			CurrMapGrid\Found[x + (y * MapGridSize)] = ReadByte(f)
		Next
	Next
	
	; ~ Unparent all emitters before deleting parent objects
	For emit.Emitter = Each Emitter
		EntityParent(emit\Owner, 0)
	Next
	
	If ReadByte(f) <> 1 Then RuntimeErrorEx(GetLocalString("save", "corrupted_1"))
	
	For n.NPCs = Each NPCs
		RemoveNPC(n)
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		Local NPCType% = ReadByte(f)
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		n.NPCs = CreateNPC(NPCType, x, y, z)
		Select NPCType
			Case NPCType173
				;[Block]
				n_I\Curr173 = n
				;[End Block]
			Case NPCType106
				;[Block]
				n_I\Curr106 = n
				;[End Block]
			Case NPCType096
				;[Block]
				n_I\Curr096 = n
				;[End Block]
			Case NPCType513_1
				;[Block]
				n_I\Curr513_1 = n
				;[End Block]
			Case NPCType049
				;[Block]
				n_I\Curr049 = n
				;[End Block]
			Case NPCType066
				;[Block]
				n_I\Curr066 = n
				;[End Block]
			Case NPCType457
				;[Block]
				n_I\Curr457 = n
				;[End Block]
			Case NPCType999
				;[Block]
				n_I\Curr999 = n
				;[End Block]
		End Select
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		RotateEntity(n\Collider, x, y, z)
		
		n\State = ReadFloat(f)
		n\State2 = ReadFloat(f)
		n\State3 = ReadFloat(f)
		n\TempState = ReadFloat(f)
		n\PrevState = ReadInt(f)
		
		n\Idle = ReadByte(f)
		n\LastSeen = ReadFloat(f)
		
		n\CurrSpeed = ReadFloat(f)
		n\Angle = ReadFloat(f)
		n\Reload = ReadFloat(f)
		
		n\IceTimer = ReadFloat(f)
		
		ForceSetNPCID(n, ReadInt(f))
		n\TargetID = ReadInt(f)
		
		n\EnemyX = ReadFloat(f)
		n\EnemyY = ReadFloat(f)
		n\EnemyZ = ReadFloat(f)
		
		n\GravityMult = ReadFloat(f)
		n\GravityUpdateTimer = ReadFloat(f)
		n\MaxGravity = ReadFloat(f)
		
		n\Texture = ReadString(f)
		If n\Texture <> ""
			Tex = LoadTexture_Strict(n\Texture)
			EntityTexture(n\OBJ, Tex)
			DeleteSingleTextureEntryFromCache(Tex) : Tex = 0
		EndIf
		
		n\HasAsset = ReadByte(f)
		If n\HasAsset
			n\AssetID = ReadInt(f)
			CreateNPCAsset(n, n\AssetID)
		EndIf
		
		n\HasAnim = ReadByte(f)
		If n\HasAnim
			n\Frame = ReadFloat(f)
			SetAnimTime(n\OBJ, n\Frame)
		EndIf
		
		n\Contained = ReadByte(f)
		
		n\IsDead = ReadByte(f)
		If n\IsDead > NPC_IS_NOT_DEAD Then EntityType(n\Collider, HIT_DEAD)
		n\HP = ReadInt(f)
		
		n\ModelScale = ReadFloat(f)
		If n\ModelScale > 0.0 Then ScaleEntity(n\OBJ, n\ModelScale, n\ModelScale, n\ModelScale)
		n\TextureID = ReadByte(f)
		If n\TextureID > 0 Then ChangeNPCTextureID(n, n\TextureID - 1)
		n\HideFromNVG = ReadByte(f)
		n\TeslaHit = ReadByte(f)
		
		If n\IceTimer > 0.0
			EntityColor(n\OBJ, 255.0, Max(100.0, 255.0 - (n\IceTimer * 0.1)), Max(100.0, 255.0 - (n\IceTimer * 0.1)))
			If n\IceTimer > 70.0 * 29.9 Then EntityShininess(n\OBJ, 1.0, 0.5)
		ElseIf n\TeslaHit
			EntityColor(n\OBJ, 40.0, 40.0, 40.0)
			If n\NPCType = NPCType173 Then EntityColor(n\OBJ2, 40.0, 40.0, 40.0)
		EndIf
		Select n\NPCType
			Case NPCTypeMTF
				;[Block]
				ID = ReadByte(f)
				If ID = 1
					n_I\MTFCoLeader = n
				ElseIf ID = 2
					n_I\MTFLeader = n
				EndIf
				;[End Block]
			Case NPCType1499_1
				;[Block]
				If n\LastSeen = 1.0 Then EntityColor(n\OBJ, 255.0, 204.0, 140.0) ; ~ I'm the king
				;[End Block]
			Case NPCType999
				;[Block]
				If n\State3 > 1 ; ~ I'm glowing!
					EntityColor(n\OBJ, 255.0, 255.0, 140.0)
					EntityFX(n\OBJ, 1)
				EndIf
				;[End Block]
		End Select
	Next
	
	For n.NPCs = Each NPCs
		If n\TargetID <> 0
			Local n2.NPCs
			
			For n2.NPCs = Each NPCs
				If n2 <> n
					If n2\ID = n\TargetID Then n\Target = n2
				EndIf
			Next
		EndIf
	Next
	
	If ReadByte(f) <> 2 Then RuntimeErrorEx(GetLocalString("save", "corrupted_2"))
	
	I_Zone\Transition[0] = ReadByte(f)
	I_Zone\Transition[1] = ReadByte(f)
	I_Zone\HasCustomForest = ReadByte(f)
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		ReadInt(f)
		
		Local VariantPath$ = ReadString(f)
		Local Angle% = ReadInt(f)
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		Local Found% = ReadByte(f)
		
		ReadInt(f)
		
		Temp2 = ReadByte(f)
		
		If Angle >= 360.0 Then Angle -= 360.0
		
		For r.Rooms = Each Rooms
			If r\x = x And r\z = z
				r\Found = Found
				If r\VariantPath <> VariantPath Then LoadRoomVariant(r, VariantPath)
				Exit
			EndIf
		Next
		
		If Temp2 = 1 Then PlayerRoom = r
		
		For j = 0 To MaxRoomNPCs - 1
			ID = ReadInt(f)
			If ID > 0
				For n.NPCs = Each NPCs
					If n\ID = ID
						r\NPC[j] = n
						Exit
					EndIf
				Next
			EndIf
		Next
		
		For j = 0 To MaxRoomLevers - 1
			ID = ReadByte(f)
			If ID = 0
				RotateEntity(r\RoomLevers[j]\OBJ, 80.0, EntityYaw(r\RoomLevers[j]\OBJ), 0.0)
			ElseIf ID = 1
				RotateEntity(r\RoomLevers[j]\OBJ, -80.0, EntityYaw(r\RoomLevers[j]\OBJ), 0.0)
			EndIf
		Next
		
		If ReadByte(f) > 0 ; ~ This room has a forest
			For y = 0 To ForestGridSize - 1
				For x = 0 To ForestGridSize - 1
					ReadByte(f)
				Next
			Next
			
			ReadFloat(f)
			ReadFloat(f)
			ReadFloat(f)
		ElseIf r\fr <> Null ; ~ Remove the old forest
			DestroyForest(r\fr)
			Delete(r\fr)
		EndIf
	Next
	For r.Rooms = Each Rooms
		If r\x = r1499_x And r\z = r1499_z
			I_1499\PrevRoom = r
			Exit
		EndIf
	Next
	
	For n.NPCs = Each NPCs
		For r.Rooms = Each Rooms
			If IsInsideBox(n\Collider, r\BoundingBox)
				n\CurrentRoom = r
				Exit
			EndIf
		Next
	Next
	
	If ReadByte(f) <> 3 Then RuntimeErrorEx(GetLocalString("save", "corrupted_3"))
	
	For emit.Emitter = Each Emitter
		FreeEmitter(emit, True)
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		ID = ReadInt(f)
		
		Temp2 = ReadByte(f)
		
		emit.Emitter = SetEmitter(Null, x, y, z, ID)
		emit\State = Temp2
		If emit\State = 6
			EntityTexture(emit\Ent, p_I\ParticleTextureID[PARTICLE_FIRE])
			EntityFX(emit\Ent, 1 + 2 + 8 + 32)
			EntityBlend(emit\Ent, 3)
		EndIf
		ForceSetEmitterID(emit, ReadInt(f))
	Next
	For r.Rooms = Each Rooms
		For j = 0 To MaxRoomEmitters - 1
			ID = ReadInt(f)
			If ID > 0
				For emit.Emitter = Each Emitter
					If emit\EmitterID = ID
						r\RoomEmitters[j] = emit
						Exit
					EndIf
				Next
			EndIf
		Next
	Next
	For n.NPCs = Each NPCs
		For j = 0 To MaxNPCEmitters - 1
			ID = ReadInt(f)
			If ID > 0
				For emit.Emitter = Each Emitter
					If emit\EmitterID = ID
						n\NPCEmitter[j] = emit
						If n\Bones[j] <> 0
							EntityParent(n\NPCEmitter[j]\Owner, 0)
							PositionEntity(n\NPCEmitter[j]\Owner, EntityX(n\Bones[j], True), EntityY(n\Bones[j], True), EntityZ(n\Bones[j], True), True)
							EntityParent(n\NPCEmitter[j]\Owner, n\Bones[j])
						EndIf
						Exit
					EndIf
				Next
			EndIf
		Next
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		Local Open% = ReadByte(f)
		Local OpenState# = ReadFloat(f)
		Local Locked% = ReadByte(f)
		Local AutoClose% = ReadByte(f)
		
		Local OBJX# = ReadFloat(f)
		Local OBJZ# = ReadFloat(f)
		Local OBJPitch# = ReadFloat(f)
		Local OBJYaw# = ReadFloat(f)
		Local OBJRoll# = ReadFloat(f)
		
		Local OBJ2X# = ReadFloat(f)
		Local OBJ2Z# = ReadFloat(f)
		Local OBJ2Pitch# = ReadFloat(f)
		Local OBJ2Yaw# = ReadFloat(f)
		Local OBJ2Roll# = ReadFloat(f)
		
		Local Timer# = ReadFloat(f)
		Local TimerState# = ReadFloat(f)
		
		Local IsElevDoor% = ReadByte(f)
		Local MTFClose% = ReadByte(f)
		
		Local IsAffected% = ReadByte(f)
		Local IsBreak% = ReadByte(f)
		Local BreakDirection% = ReadByte(f)
		
		For d.Doors = Each Doors
			If EntityX(d\FrameOBJ, True) = x And EntityY(d\FrameOBJ, True) = y And EntityZ(d\FrameOBJ, True) = z
				d\Open = Open
				d\OpenState = OpenState
				d\Locked = Locked
				d\AutoClose = AutoClose
				d\Timer = Timer
				d\TimerState = TimerState
				d\IsElevatorDoor = IsElevDoor
				d\MTFClose = MTFClose
				
				PositionEntity(d\OBJ, OBJX, y, OBJZ, True)
				RotateEntity(d\OBJ, OBJPitch, OBJYaw, OBJRoll, True)
				If d\OBJ2 <> 0
					PositionEntity(d\OBJ2, OBJ2X, y, OBJ2Z, True)
					RotateEntity(d\OBJ2, OBJ2Pitch, OBJ2Yaw, OBJ2Roll, True)
				EndIf
				
				If IsAffected Then AffectDecayDoor(d)
				d\IsBreak = IsBreak
				d\BreakDirection = BreakDirection
				Exit
			EndIf
		Next
	Next
	
	If ReadByte(f) <> 4 Then RuntimeErrorEx(GetLocalString("save", "corrupted_4"))
	
	Local de.Decals
	
	For de.Decals = Each Decals
		RemoveDecal(de)
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		ID = ReadInt(f)
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		Local Pitch# = ReadFloat(f)
		Local Yaw# = ReadFloat(f)
		Local Roll# = ReadFloat(f)
		
		de.Decals = CreateDecal(ID, x, y, z, Pitch, Yaw, Roll)
		
		de\Size = ReadFloat(f)
		ScaleEntity(de\OBJ, de\Size, de\Size, 1.0, True)
		
		de\MaxSize = ReadFloat(f)
		
		de\Alpha = ReadFloat(f)
		EntityAlpha(de\OBJ, de\Alpha)
		
		de\FX = ReadByte(f)
		EntityFX(de\OBJ, de\FX)
		
		de\BlendMode = ReadByte(f)
		EntityBlend(de\OBJ, de\BlendMode)
		
		de\R = ReadByte(f)
		de\G = ReadByte(f)
		de\B = ReadByte(f)
		If de\R <> 0 Lor de\G <> 0 Lor de\B <> 0 Then EntityColor(de\OBJ, de\R, de\G, de\B)
		
		de\Timer = ReadFloat(f)
		de\LifeTime = ReadFloat(f)
		de\SizeChange = ReadFloat(f)
		de\AlphaChange = ReadFloat(f)
		
		Temp2 = ReadByte(f)
		If Temp2 = 1 Then SCP914Decal = de
	Next
	
	Local e.Events, ch.Chunk, chp.ChunkPart, p.Props, du.Dummy1499_1, s.Screens
	
	For e.Events = Each Events
		RemoveEvent(e)
	Next
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		e.Events = New Events
		e\EventID = ReadByte(f)
		e\EventState = ReadFloat(f)
		e\EventState2 = ReadFloat(f)
		e\EventState3 = ReadFloat(f)
		e\EventState4 = ReadFloat(f)
		x = ReadFloat(f)
		z = ReadFloat(f)
		For r.Rooms = Each Rooms
			If EntityX(r\OBJ) = x And EntityZ(r\OBJ) = z
				e\room = r
				Exit
			EndIf
		Next
		e\EventStr = ReadString(f)
		FindEventVariable(e)
	Next
	For e.Events = Each Events
		Select e\EventID
			Case e_cont1_173
				;[Block]
				; ~ A hacky fix for the case that the intro objects aren't loaded when they should
				; ~ Altough I'm too lazy to add those objects there because at the time where you can save, those objects are already in the ground anyway -- ENDSHN
				For i = 0 To 1
					If e\room\Objects[i] = 0 Then e\room\Objects[i] = CreatePivot()
				Next
				;[End Block]
			Case e_dimension_1499
				;[Block]
				If e\EventState = 1.0
					HideChunks()
					For ch.Chunk = Each Chunk
						RemoveChunk(ch)
					Next
					For chp.ChunkPart = Each ChunkPart
						RemoveChunkPart(chp)
					Next
					FreeEntity(I_1499\Sky) : I_1499\Sky = 0
					For n.NPCs = Each NPCs
						If n\NPCType = NPCType1499_1
							If n\InFacility = Floor1499 Then RemoveNPC(n)
						EndIf
					Next
					
					For du.Dummy1499_1 = Each Dummy1499_1
						RemoveDummy1499_1(du)
					Next
					
					e\EventStr = ""
					e\EventState = 0.0
				EndIf
				;[End Block]
			Case e_dimension_106
				;[Block]
				For i = 9 To 10
					PositionEntity(e\room\Objects[i], 0.0, -500.0, 0.0, True)
				Next
				;[End Block]
			Case e_cont2_860_1
				;[Block]
				If e\EventState = 1.0 Then ShowEntity(e\room\fr\Forest_Pivot)
				;[End Block]
			Case e_cont2_008
				;[Block]
				RotateEntity(e\room\Objects[0], 85.0, EntityYaw(e\room\Objects[0], True), 0.0, True)
				;[End Block]
			Case e_brownout
				;[Block]
				If e\EventState3 = 2.0
					For p.Props = Each Props
						If p\room = e\room
							If p\Name = "tank2.b3d"
								Tex = LoadTexture_Strict("GFX\Map\Textures\tank2_damaged.png")
								EntityInstance(p\OBJ, 0)
								EntityTexture(p\OBJ, Tex)
								UpdateEntityMaterial(p\OBJ)
								DeleteSingleTextureEntryFromCache(Tex) : Tex = 0
								Exit
							EndIf
						EndIf
					Next
				EndIf
				;[End Block]
			Case e_cont2_1123
				;[Block]
				For i = 0 To 2
					ChangeDoorYPositon(e\room\RoomDoors[i], e\room\y)
				Next
				For i = 7 To 8
					If e\room\Objects[i] <> 0 Then FreeEntity(e\room\Objects[i]) : e\room\Objects[i] = 0
				Next
				If e\room\RoomDoors[8] <> Null Then RemoveDoor(e\room\RoomDoors[8])
				;[End Block]
			Case e_cont2_012
				;[Block]
				; ~ Reset SCP-012's texture
				If e\EventState2 < 70.0 * 31.0
					Tex = LoadTexture_Strict("GFX\Map\Textures\scp_012(1).png")
					EntityTexture(e\room\Objects[2], Tex)
					DeleteSingleTextureEntryFromCache(Tex) : Tex = 0
				EndIf
				If e\EventState4 < 2.0
					RotateEntity(e\room\Objects[3], 89.0, EntityYaw(e\room\Objects[3]), 0.0)
					For s.Screens = Each Screens
						If s\room = e\room
							DeleteSingleTextureEntryFromCache(s\Texture) : s\Texture = 0
							s\ImgPath = "GFX\Map\Screens\chatscreen_012_pause.png"
							SetScreenTexture(s)
							Exit
						EndIf
					Next
				Else
					RotateEntity(e\room\Objects[3], 0.0, EntityYaw(e\room\Objects[3]), 0.0)
					For s.Screens = Each Screens
						If s\room = e\room
							DeleteSingleTextureEntryFromCache(s\Texture) : s\Texture = 0
							s\ImgPath = "GFX\Map\Screens\chatscreen_012_play.png"
							SetScreenTexture(s)
							Exit
						EndIf
					Next
				EndIf
				;[End Block]
			Case e_cont1_079
				;[Block]
				If e\EventState = 1.0
					HideEntity(e\room\Objects[1])
					HideEntity(e\room\Objects[2])
				EndIf
				;[End Block]
			Case e_cont1_106
				;[Block]
				SetAnimTime(e\room\Objects[3], 1.0 + 119.0 * (e\EventState <> 0.0))
				If e\room\NPC[1] <> Null
					HideEntity(e\room\NPC[1]\Collider)
					HideEntity(e\room\NPC[1]\OBJ)
				EndIf
				;[End Block]
			Case e_toilets_789_j
				;[Block]
				SetAnimTime(e\room\Objects[0], 1.0 + 239.0 * (e\EventState = 2.0))
				;[End Block]
			Case e_gate_a ; ~ Erase ending stuff
				;[Block]
				If e\room\Objects[0] <> 0 Then FreeEntity(e\room\Objects[0]) : e\room\Objects[0] = 0
				If e\room\Objects[4] <> 0 Then FreeEntity(e\room\Objects[4]) : e\room\Objects[4] = 0
				If e\room\Objects[5] <> 0 Then FreeEntity(e\room\Objects[5]) : e\room\Objects[5] = 0
				If e\room\Objects[8] <> 0 Then FreeEntity(e\room\Objects[8]) : e\room\Objects[8] = 0
				If e\room\Objects[7] <> 0 Then FreeEntity(e\room\Objects[7]) : e\room\Objects[7] = 0
				If e\room\Objects[9] <> 0 Then FreeEntity(e\room\Objects[9]) : e\room\Objects[9] = 0
				If e\room\Objects[10] <> 0 Then FreeEntity(e\room\Objects[10]) : e\room\Objects[10] = 0
				If e\room\Objects[11] <> 0 Then FreeEntity(e\room\Objects[11]) : e\room\Objects[11] = 0
				If e\room\Objects[12] <> 0 Then FreeEntity(e\room\Objects[12]) : e\room\Objects[12] = 0
				;[End Block]
			Case e_gate_b ; ~ Erase ending stuff
				;[Block]
				If e\room\Objects[0] <> 0 Then FreeEntity(e\room\Objects[0]) : e\room\Objects[0] = 0
				If e\room\Objects[6] <> 0 Then FreeEntity(e\room\Objects[6]) : e\room\Objects[6] = 0
				;[End Block]
			Case e_cont3_009
				;[Block]
				If e\EventState <> 66.0
					EntityPickMode(e\room\Objects[1], True)
					EntityType(e\room\Objects[1], HIT_MAP)
				Else
					EntityPickMode(e\room\Objects[1], False)
					EntityType(e\room\Objects[1], 0)
				EndIf
				;[End Block]
			Case e_room2_nuke
				;[Block]
				If e\EventState4 < 70.0 * 13.1
					For i = 0 To 1
						RotateEntity(e\room\Objects[i], 90.0, e\room\Angle + 180.0 * (i = 3), 0.0, True)
					Next
				EndIf
				;[End Block]
			Case e_room2_7_hcz_173
				;[Block]
				If e\EventState =< 30.0
					PositionEntity(e\room\Objects[0], e\room\x, e\room\y + 440.0 * RoomScale, e\room\z, True)
					RotateEntity(e\room\Objects[0], 0.0, 0.0, 0.0, True)
					EntityType(e\room\Objects[0], 0)
				EndIf
				;[End Block]
			Case e_cont2_409
				;[Block]
				If e\EventState3 > 0.0 And e\EventState3 < 70.0 * 7.0
					EntityAlpha(e\room\Objects[5], 1.0)
					EntityAlpha(e\room\Objects[6], 1.0)
				Else
					EntityAlpha(e\room\Objects[5], 0.0)
					EntityAlpha(e\room\Objects[6], 0.0)
				EndIf
				;[End Block]
		End Select
	Next
	
	Local it.Items, itt.ItemTemplates
	
	For it.Items = Each Items
		RemoveItem(it)
	Next
	ItemAmount = 0
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		Local IttName$ = ReadString(f)
		
		ID = ReadInt(f)
		
		Local Name$ = ReadString(f)
		Local DisplayName$ = ReadString(f)
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		z = ReadFloat(f)
		
		Local Red% = ReadByte(f)
		Local Green% = ReadByte(f)
		Local Blue% = ReadByte(f)
		
		Local Alpha# = ReadFloat(f)
		
		it.Items = CreateItem(IttName, ID, x, y, z, Red, Green, Blue, Alpha, 0, True)
		it\Name = Name
		it\DisplayName = DisplayName
		
		x = ReadFloat(f)
		y = ReadFloat(f)
		RotateEntity(it\Collider, x, y, 0.0)
		
		it\State = ReadFloat(f)
		it\State2 = ReadFloat(f)
		it\State3 = ReadFloat(f)
		it\UsageTimer = ReadFloat(f)
		
		it\Picked = ReadByte(f)
		If it\Picked Then HideEntity(it\Collider)
		
		it\ExplodeTimer = ReadFloat(f)
		it\Burned = ReadByte(f)
		If it\Burned Then EntityColor(it\OBJ, 100.0, 100.0, 100.0)
		
		Local nt% = ReadByte(f)
		
		If nt = True Then SelectedItem = it
		
		nt = ReadByte(f)
		If nt < 66
			Inventory(nt) = it
			ItemAmount += 1
		EndIf
		
		For itt.ItemTemplates = Each ItemTemplates
			If itt\ID = ID And itt\Name = IttName; And itt\DisplayName = DisplayName ; ~ Not sure about that
				If itt\IsAnim Then SetAnimTime(it\OBJ, ReadFloat(f))
				Exit
			EndIf
		Next
		it\InvSlots = ReadByte(f)
		it\ID = ReadInt(f)
		
		If it\ID > LastItemID Then LastItemID = it\ID
		
		SwapItemIcons(it, ReadByte(f) <> 0)
	Next
	
	Local ij.Items
	Local o_i%
	
	Temp = ReadInt(f)
	For i = 1 To Temp
		o_i = ReadInt(f)
		
		For ij.Items = Each Items
			If ij\ID = o_i
				it.Items = ij
				Exit
			EndIf
		Next
		For j = 0 To it\InvSlots - 1
			o_i = ReadInt(f)
			If o_i <> -1
				For ij.Items = Each Items
					If ij\ID = o_i
						it\SecondInv[j] = ij
						Exit
					EndIf
				Next
			EndIf
		Next
	Next
	
	For it.Items = Each Items
		If it\ItemTemplate\ID = it_e_reader Lor it\ItemTemplate\ID = it_e_reader20 Lor it\ItemTemplate\ID = it_e_readerulti
			it\EReaderPageAmount = ReadByte(f)
			For o_i = 1 To it\EReaderPageAmount
				Name = ReadString(f)
				For itt.ItemTemplates = Each ItemTemplates
					If itt\Name = Name
						it\EReaderPage[o_i] = itt
						Exit
					EndIf
				Next
			Next
		EndIf
	Next
	
	For itt.ItemTemplates = Each ItemTemplates
		itt\Found = ReadByte(f)
	Next
	
	For emit.Emitter = Each Emitter
		For r.Rooms = Each Rooms
			ID = ReadByte(f)
			If ID = 1
				emit\room = r
				EntityParent(emit\Owner, r\OBJ)
			EndIf
		Next
	Next
	
	ReadInt(f) ; ~ Skip escape timer
	BreachTime = ReadInt(f)
	
	; ~ This will hopefully fix the SCP-895 crash bug after the player died by it's sanity effect and then quickloaded the game -- ENDSHN
	Local sc.SecurityCams
	
	For sc.SecurityCams = Each SecurityCams
		sc\CoffinEffect = ReadByte(f)
		sc\PlayerState = ReadInt(f)
	Next
	
	For s.Screens = Each Screens
		s\Display096 = ReadByte(f)
		s\State = ReadFloat(f)
	Next
	
	ResetOmegaCountdown()
	If ActiveChallenge = Challenge_30_Minutes And (Not Eof(f))
		OmegaCountdownTicks = Clamp(ReadInt(f), 1 - OmegaExplosionDelay, OmegaCountdownStart)
	EndIf
	CloseFile(f)
	
	; ~ Reset lamp pitch
	Local pl.PropLamps
	
	If me\BigCameraShake = 0.0
		For pl.PropLamps = Each PropLamps
			RotateEntity(pl\OBJ, 0.0, EntityYaw(pl\OBJ, True), EntityRoll(pl\OBJ, True), True)
		Next
	EndIf
	
	ClearFogColor()
	
	For i = 0 To MaxHandIcons - 1
		Delete(HandIcon[i])
	Next
	
	OverlayBurnAlpha = 0.0
	OverlayBurnTimer = 0.0
	OverlayBurnFrame = 0
	
	fog\HideDistance = 15.0
	
	If wi\NightVision > 0
		fog\FarDist = 12.0
	ElseIf wi\SCRAMBLE > 0
		fog\FarDist = 9.0
	Else
		fog\FarDist = 6.0
	EndIf
	
	; ~ Free some entities that could potentially cause memory leaks (for the endings)
	; ~ This is only required for the LoadGameQuick function, as the other one is from the menu where everything is already deleted anyways
	If Sky <> 0 Then FreeEntity(Sky) : Sky = 0
	If Sky106 <> 0 Then FreeEntity(Sky106) : Sky106 = 0
	For r.Rooms = Each Rooms
		Select r\RoomTemplate\RoomID
			Case r_cont1_035
				;[Block]
				Update035Label(r\Objects[4])
				;[End Block]
			Case r_cont2_008
				;[Block]
				If r\Objects[7] <> 0 Then FreeEntity(r\Objects[7]) : r\Objects[7] = 0
				;[End Block]
		End Select
	Next
	
	; ~ Reset player body texture
;	If wi\HazmatSuit = 1 Lor wi\HazmatSuit = 3
;		ChangePlayerBodyTexture(PLAYER_BODY_HAZMAT_SUIT_TEX)
;	ElseIf wi\HazmatSuit = 2
;		ChangePlayerBodyTexture(PLAYER_BODY_FIRE_SUIT_TEX)
;	ElseIf wi\HazmatSuit = 4
;		ChangePlayerBodyTexture(PLAYER_BODY_HAZMAT_SUIT_HEAVY_TEX)
;	ElseIf wi\BallisticVest > 0
;		ChangePlayerBodyTexture(PLAYER_BODY_VEST_TEX)
;	Else
;		ChangePlayerBodyTexture(PLAYER_BODY_NORMAL_TEX)
;	EndIf
;	SetPlayerModelColor(255.0, 255.0, 255.0)

	ResetCont2_049JokeDoor()
	
	CatchErrors("Uncaught: LoadGameQuick(" + File + ")")
End Function

Global GameSaved%
Global CanSave%

Function UpdateSaveState%()
	If SelectedDifficulty\SaveType <> DIFFICULTY_SAVE_TYPE_NO_SAVES
		CanSave = 3
		If QuickLoadPercent > -1 Lor me\FallTimer < 0.0 Lor me\Playable < 2 Then CanSave = 0
	EndIf
End Function

Type AutoSave
	Field Amount%
	Field Timer#
End Type

Global as.AutoSave

Function UpdateAutoSave%()
	If (Not opt\AutoSaveEnabled) Lor SelectedDifficulty\SaveType <> DIFFICULTY_SAVE_TYPE_SAVE_ANYWHERE Lor me\Terminated Lor CanSave < 3 Lor me\Playable < 2 Lor me\Zombie
		If as\Timer <= 70.0 * 5.0 Then CancelAutoSave()
		Return
	EndIf
	
	If as\Timer <= 0.0
		as\Amount = as\Amount + 1
		If as\Amount >= 4 Then as\Amount = 0
		SaveGame(CurrSave\RealName + "_" + as\Amount)
	Else
		as\Timer = as\Timer - fps\Factor[0]
		If as\Timer <= 70.0 * 5.0 Then CreateHintMsg(Format(GetLocalString("save", "autosave.in"), Int(Ceil(as\Timer) / 70.0)))
	EndIf
End Function

Function CancelAutoSave%()
	CreateHintMsg(GetLocalString("save", "autosave.canceled"))
	as\Timer = 70.0 * 120.0
End Function

Function SaveAchievementsFile%()
	Local File$
	
	File = WriteFile(AppDataPath + "\scpcb-ue\Data\Does the Black Moon howl.cb")
	WriteByte(File, S2IMapContains(UnlockedAchievements, "keter"))
	WriteByte(File, S2IMapContains(UnlockedAchievements, "apollyon"))
	WriteByte(File, S2IMapContains(UnlockedAchievements, "explorer"))
	WriteByte(File, S2IMapContains(UnlockedAchievements, "archivist"))
	WriteByte(File, S2IMapContains(UnlockedAchievements, "idcollector"))
	CloseFile(File)
End Function

Function LoadAchievementsFile%()
	; ~ Go out of function immediately if the file doesn't exist!
	If FileType(AppDataPath + "\scpcb-ue\Data\Does the Black Moon howl.cb") <> 1 Then Return
	
	Local File$
	
	File = OpenFile(AppDataPath + "\scpcb-ue\Data\Does the Black Moon howl.cb")
	If ReadByte(File) Then S2IMapSet(UnlockedAchievements, "keter", True)
	If ReadByte(File) Then S2IMapSet(UnlockedAchievements, "apollyon", True)
	If ReadByte(File) Then S2IMapSet(UnlockedAchievements, "explorer", True)
	If ReadByte(File) Then S2IMapSet(UnlockedAchievements, "archivist", True)
	If ReadByte(File) Then S2IMapSet(UnlockedAchievements, "idcollector", True)
	CloseFile(File)
End Function

Type Save
	Field Name$, RealName$
	Field Time$
	Field Date$
	Field Version$
	Field Seed$
	Field Difficulty$
	Field Challenge%
End Type

Global CurrSave.Save
Global DelSave.Save
Global SavedGamesAmount%

Function LoadSavedGames%()
	CatchErrors("LoadSaveGames()")
	
	Local sv.Save, newsv.Save
	
	For sv.Save = Each Save
		Delete(sv)
	Next
	SavedGamesAmount = 0
	
	If FileType(SavePath) = 1 Then RuntimeErrorEx(Format(GetLocalString("save", "cantcreatedir"), SavePath))
	If FileType(SavePath) = 0 Then CreateDir(SavePath)
	
	Local SaveDir% = ReadDir(SavePath)
	
	If SaveDir <> 0
		NextFile(SaveDir) : NextFile(SaveDir) ; ~ Skipping "." and ".."
		
		Local File$ = NextFile(SaveDir)
		
		While File <> ""
			If FileType(SavePath + File) = 2
				Local f% = ReadFile_Strict(SavePath + File + "\save.cb")
				
				newsv.Save = New Save
				newsv\Name = File
				
				newsv\Time = ReadString(f)
				newsv\Date = ReadString(f)
				newsv\Version = ReadString(f)
				If ReadByte(f) = 0
					newsv\Seed = ReadString(f)
				Else
					newsv\Seed = "mc_" + ReadString(f)
				EndIf
				newsv\Difficulty = ReadString(f)
				newsv\Challenge = SavedChallenge(newsv\Difficulty)
				
				CloseFile(f)
				SavedGamesAmount += 1
			EndIf
			File = NextFile(SaveDir)
		Wend
		CloseDir(SaveDir)
	EndIf
	
	CatchErrors("Uncaught: LoadSaveGames()")
End Function

Function DeleteGame%(sv.Save)
	sv\Name = SavePath + sv\Name + "\"
	
	Local DelDir% = ReadDir(sv\Name)
	
	If DelDir <> 0
		NextFile(DelDir) : NextFile(DelDir) ; ~ Skipping "." and ".."
		
		Local File$ = NextFile(DelDir)
		
		While File <> ""
			DeleteFile(sv\Name + File)
			File = NextFile(DelDir)
		Wend
		CloseDir(DelDir)
		DeleteDir(sv\Name)
		SavedGamesAmount -= 1
	EndIf
	Delete(sv)
End Function

;Const CustomMapsPath$ = "Map Creator\Maps\"
;
;Type CustomMaps
;	Field Name$
;	Field Author$
;End Type
;
;Global CurrCustomMap.CustomMaps
;Global DelCustomMap.CustomMaps
;Global SelectedCustomMap.CustomMaps
;Global CustomMapsAmount%
;
;Function LoadCustomMaps%()
;	CatchErrors("LoadCustomMaps()")
;	
;	Local cm.CustomMaps, newcm.CustomMaps
;	
;	For cm.CustomMaps = Each CustomMaps
;		Delete(cm)
;	Next
;	CustomMapsAmount = 0
;	
;	If FileType(CustomMapsPath) = 1 Then RuntimeErrorEx(Format(GetLocalString("save", "cantcreatedir"), CustomMapsPath))
;	If FileType(CustomMapsPath) = 0 Then CreateDir(CustomMapsPath)
;	
;	Local MapDir% = ReadDir(CustomMapsPath)
;	
;	NextFile(MapDir) : NextFile(MapDir) ; ~ Skipping "." and ".."
;	
;	Local File$ = NextFile(MapDir)
;	
;	While File <> ""
;		If FileType(CustomMapsPath + File) = 1
;			If Right(File, 6) = "cbmap2" Lor Right(File, 5) = "cbmap"
;				Local f% = ReadFile_Strict(CustomMapsPath + File)
;				
;				newcm.CustomMaps = New CustomMaps
;				newcm\Name = File
;				If Right(File, 6) = "cbmap2"
;					newcm\Author = ReadLine(f)
;				Else
;					newcm\Author = GetLocalString("creator", "unknown")
;				EndIf
;				CloseFile(f)
;				CustomMapsAmount = CustomMapsAmount + 1
;			EndIf
;		EndIf
;		File = NextFile(MapDir)
;	Wend
;	CloseDir(MapDir)
;	
;	CatchErrors("Uncaught: LoadCustomMaps()")
;End Function
;
;Function DeleteCustomMap%(cm.CustomMaps)
;	Local DelDir% = ReadDir(CustomMapsPath)
;	
;	If DelDir <> 0
;		NextFile(DelDir) : NextFile(DelDir) ; ~ Skipping "." and ".."
;		
;		Local File$ = NextFile(DelDir)
;		
;		While File <> ""
;			DeleteFile(CustomMapsPath + File)
;			File = NextFile(DelDir)
;		Wend
;		CloseDir(DelDir)
;		CustomMapsAmount = CustomMapsAmount - 1
;	EndIf
;	Delete(cm)
;End Function
;
;Function LoadMap%(File$)
;	CatchErrors("LoadMap(" + File + ")")
;	
;	Local r.Rooms, rt.RoomTemplates, e.Events
;	Local f%, x%, y%, Name$, ID%, Angle%, Prob#
;	Local RoomsAmount%, ForestPieceAmount%, i%
;	
;	f = ReadFile_Strict(File)
;	
;	Delete(CurrMapGrid)
;	CurrMapGrid = New MapGrid
;	
;	If Right(File, 6) = "cbmap2"
;		ReadLine(f)
;		ReadLine(f)
;		I_Zone\Transition[0] = ReadByte(f)
;		I_Zone\Transition[1] = ReadByte(f)
;		RoomsAmount = ReadInt(f)
;		ForestPieceAmount = ReadInt(f)
;		ReadInt(f)
;		
;		I_Zone\HasCustomForest = (ForestPieceAmount > 0)
;		
;		; ~ Facility rooms
;		For i = 0 To RoomsAmount - 1
;			x = ReadByte(f)
;			y = ReadByte(f)
;			Name = Lower(ReadString(f))
;			ID = FindRoomID(Name)
;			
;			Angle = ReadByte(f) * 90.0
;			
;			For rt.RoomTemplates = Each RoomTemplates
;				If rt\RoomID = ID
;					If Angle <> 90.0 And Angle <> 270.0 Then Angle = Angle + 180.0
;					Angle = WrapAngle(Angle)
;					r.Rooms = CreateRoom(0, rt\Shape, (MapGridSize - x) * RoomSpacing, 0.0, y * RoomSpacing, ID, Angle)
;					CurrMapGrid\Grid[(MapGridSize - x) + (y * MapGridSize)] = MapGrid_Tile
;					Exit
;				EndIf
;			Next
;			
;			Name = ReadString(f)
;			ID = FindEventID(Name)
;			Prob = ReadFloat(f)
;			
;			If r <> Null
;				If Prob > 0.0
;					If Rnd(0.0, 1.0) <= Prob
;						e.Events = New Events
;						e\EventID = ID
;						FindEventVariable(e)
;						e\room = r
;					EndIf
;				ElseIf Prob = 0.0 And Name <> ""
;					e.Events = New Events
;					e\EventID = ID
;					FindEventVariable(e)
;					e\room = r
;				EndIf
;			EndIf
;		Next
;		
;		Local ForestRoom.Rooms
;		
;		For r.Rooms = Each Rooms
;			If r\RoomTemplate\RoomID = r_cont2_860_1
;				ForestRoom = r
;				Exit
;			EndIf
;		Next
;		
;		Local fr.Forest
;		
;		If ForestRoom <> Null Then fr.Forest = New Forest
;		
;		; ~ Forest rooms
;		For i = 0 To ForestPieceAmount - 1
;			x = ReadByte(f)
;			y = ReadByte(f)
;			Name = ReadString(f)
;			
;			Angle = ReadByte(f)
;			If Angle <> 0.0 And Angle <> 2.0 Then Angle = Angle + 2.0
;			Angle = Angle + 1.0
;			If Angle > 3.0 Then Angle = (Angle Mod 4.0)
;			x = (ForestGridSize - 1) - x
;			
;			If fr <> Null
;				Select Name
;					; ~ 1, 2, 3, 4 = ROOM1
;					; ~ 5, 6, 7, 8 = ROOM2
;					; ~ 9, 10, 11, 12 = ROOM2C
;					; ~ 13, 14, 15, 16 = ROOM3
;					; ~ 17, 18, 19, 20 = ROOM4
;					; ~ 21, 22, 23, 24 = DOORROOM
;					Case "scp-860-1 endroom"
;						;[Block]
;						fr\Grid[(y * ForestGridSize) + x] = Angle + 1.0
;						;[End Block]
;					Case "scp-860-1 path"
;						;[Block]
;						fr\Grid[(y * ForestGridSize) + x] = Angle + 5.0
;						;[End Block]
;					Case "scp-860-1 corner"
;						;[Block]
;						fr\Grid[(y * ForestGridSize) + x] = Angle + 9.0
;						;[End Block]
;					Case "scp-860-1 t-shaped path"
;						;[Block]
;						fr\Grid[(y * ForestGridSize) + x] = Angle + 13.0
;						;[End Block]
;					Case "scp-860-1 4-way path"
;						;[Block]
;						fr\Grid[(y * ForestGridSize) + x] = Angle + 17.0
;						;[End Block]
;					Case "scp-860-1 door"
;						;[Block]
;						fr\Grid[(y * ForestGridSize) + x] = Angle + 21.0
;						;[End Block]
;				End Select
;			EndIf
;		Next
;		
;		If fr <> Null
;			ForestRoom\fr = fr
;			PlaceMapCreatorForest(ForestRoom\fr, ForestRoom\x, ForestRoom\y + 30.0, ForestRoom\z, ForestRoom)
;		EndIf
;	Else
;		I_Zone\Transition[0] = 14
;		I_Zone\Transition[1] = 7
;		I_Zone\HasCustomForest = False
;		While (Not Eof(f))
;			x = ReadByte(f)
;			y = ReadByte(f)
;			Name = Lower(ReadString(f))
;			ID = FindRoomID(Name)
;			
;			Angle = ReadByte(f) * 90.0
;			
;			For rt.RoomTemplates = Each RoomTemplates
;				If rt\RoomID = ID
;					If Angle <> 90.0 And Angle <> 270.0 Then Angle = Angle + 180.0
;					Angle = WrapAngle(Angle)
;					
;					r.Rooms = CreateRoom(0, rt\Shape, (MapGridSize - x) * RoomSpacing, 0.0, y * RoomSpacing, ID, Angle)
;					
;					CurrMapGrid\Grid[(MapGridSize - x) + (y * MapGridSize)] = MapGrid_Tile
;					Exit
;				EndIf
;			Next
;			
;			Name = ReadString(f)
;			ID = FindEventID(Name)
;			Prob = ReadFloat(f)
;			
;			If r <> Null
;				If Prob > 0.0
;					If Rnd(0.0, 1.0) <= Prob
;						e.Events = New Events
;						e\EventID = ID
;						FindEventVariable(e)
;						e\room = r
;					EndIf
;				ElseIf Prob = 0.0 And Name <> ""
;					e.Events = New Events
;					e\EventID = ID
;					FindEventVariable(e)
;					e\room = r
;				EndIf
;			EndIf
;		Wend
;	EndIf
;	
;	CloseFile(f)
;	
;	; ~ Spawn some rooms outside the map
;	r.Rooms = CreateRoom(0, ROOM1, 0.0, 500.0, -(RoomSpacing) * 10.0, r_gate_b)
;	CreateEvent(e_gate_b, r_gate_b, 0)
;	
;	r.Rooms = CreateRoom(0, ROOM1, 0.0, 500.0, -(RoomSpacing) * 2.0, r_gate_a)
;	CreateEvent(e_gate_a, r_gate_a, 0)
;	
;	r.Rooms = CreateRoom(0, ROOM1, (MapGridSize + 2) * RoomSpacing, 0.0, (MapGridSize + 2) * RoomSpacing, r_dimension_106)
;	CreateEvent(e_dimension_106, r_dimension_106, 0) 
;	
;	If opt\IntroEnabled
;		r.Rooms = CreateRoom(0, ROOM1, RoomSpacing, 250.0, (MapGridSize + 2) * RoomSpacing, r_cont1_173_intro)
;		CreateEvent(e_cont1_173_intro, r_cont1_173_intro, 0)
;	EndIf
;	
;	r.Rooms = CreateRoom(0, ROOM1, -(RoomSpacing) * 2.0, 800.0, 0.0, r_dimension_1499)
;	CreateEvent(e_dimension_1499, r_dimension_1499, 0)
;
;   PlaceDoors()
;   
;	For r.Rooms = Each Rooms
;		For i = 0 To MaxRoomAdjacents - 1
;			r\Adjacent[i] = Null
;		Next
;		
;		Local r2.Rooms
;		
;		For r2.Rooms = Each Rooms
;			If r <> r2
;				If r2\z = r\z
;					If r2\x = r\x + 8.0
;						r\Adjacent[0] = r2
;						If r\AdjDoor[0] = Null Then r\AdjDoor[0] = r2\AdjDoor[2]
;					ElseIf r2\x = r\x - 8.0
;						r\Adjacent[2] = r2
;						If r\AdjDoor[2] = Null Then r\AdjDoor[2] = r2\AdjDoor[0]
;					EndIf
;				ElseIf r2\x = r\x
;					If r2\z = r\z - 8.0
;						r\Adjacent[1] = r2
;						If r\AdjDoor[1] = Null Then r\AdjDoor[1] = r2\AdjDoor[3]
;					ElseIf r2\z = r\z + 8.0
;						r\Adjacent[3] = r2
;						If r\AdjDoor[3] = Null Then r\AdjDoor[3] = r2\AdjDoor[1]
;					EndIf
;				EndIf
;			EndIf
;			If r\Adjacent[0] <> Null And r\Adjacent[1] <> Null And r\Adjacent[2] <> Null And r\Adjacent[3] <> Null Then Exit
;		Next
;       If Rand(8 - (2 * (SelectedDifficulty\OtherFactors > DIFFICULTY_FACTOR_NORMAL))) = 1 And r\AdjDoor[0] <> Null Then AffectDecayDoor(r\AdjDoor[0])
;	Next
;	
;	CatchErrors("Uncaught: LoadMap(" + File + ")")
;End Function
