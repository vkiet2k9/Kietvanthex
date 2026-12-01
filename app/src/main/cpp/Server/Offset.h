#ifndef OFFSET_H
#define OFFSET_H

#include <cstdint>

typedef unsigned long DWORD;

struct FieldOffsets {
    uintptr_t InitBase = 0xA342EFC;
    uintptr_t StaticClass = 0x5C;
    uintptr_t CurrentMatch = 0x50;
    uintptr_t MatchStatus = 0x8C;
    uintptr_t LocalPlayer = 0x94;
    uintptr_t DictionaryEntities = 0x68;
    uintptr_t Camera = 0x18;
    uintptr_t Player_Data = 0x48;
    uintptr_t Player_ShadowBase = 0x14A0;
    uintptr_t XPose = 0x78;
    uintptr_t CurrentObserver = 0xB4;
    uintptr_t ObserverPlayer = 0x28;
    uintptr_t Player_IsDead = 0x50;
    uintptr_t Player_Name = 0x31C;
    uintptr_t MainCameraTransform = 0x28C;
    uintptr_t ViewMatrix = 0xE8;
    uintptr_t FollowCamera = 0x494;
    uintptr_t AvatarManager = 0x504;
    uintptr_t Avatar = 0xA8;
    uintptr_t Avatar_Data = 0x14;
    uintptr_t Avatar_IsVisible = 0x95;
    uintptr_t HeadCollider = 0x4E8;
    uintptr_t Weapon = 0x434;
    uintptr_t WeaponData = 0x58;
    uintptr_t NoReload = 0xC1;
    uintptr_t IsFiring = 0x58C;
    uintptr_t SilentFiring = 0x6C0;
    uintptr_t SilentHit = 0x7D0;
};
FieldOffsets Field;

typedef struct {
    uintptr_t LogReportCheat = 0x1A62218;
    uintptr_t DetectAndroidApplications = 0x12A0B28;
    uintptr_t LogAndroidApplicationDetection = 0x1A64D0C;
} AntiBanOffsets;
AntiBanOffsets AntiBan;

#endif
