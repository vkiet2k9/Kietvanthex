#include <jni.h>
#include <string>
#include <android/log.h>
#include <unistd.h>
#include <pthread.h>

#include "Substrate/CydiaSubstrate.h"
#include "KittyMemory/KittyMemory.h"
#include "KittyMemory/MemoryPatch.h"
#include "KittyMemory/KittyScanner.h"

#include "../Socket/SocketServer.h"
#include "../Unity/Unity.h"
#include "../Unity/Vector3.hpp"
#include "FeatureState.h"
#include "Offset.h"
#include "FunctionAndHook.h"
#include "../ClientServerCommon/ClientServerCommon.h"

#define LOG_TAG "Debug"
#define LOGD(...)  __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)

static void CreateDataList(Response& response);
static uintptr_t il2cppBase = 0;
static uintptr_t currentMatch = 0;

uintptr_t ReadPtr(uintptr_t base, uintptr_t offset) {
    if (!base) return 0;
    return *(uintptr_t*)(base + offset);
}

bool StartServer() {
    InitAntiBanHooks();

    il2cppBase = getLibraryBase("libil2cpp.so");
    if (il2cppBase == 0) {
        LOGD("Server: Cannot find libil2cpp.so");
        return false;
    }
    LOGD("Server: il2cppBase = %p", (void*)il2cppBase);

    currentMatch = ReadPtr(il2cppBase, Field.InitBase);
    if (currentMatch) {
        currentMatch = ReadPtr(currentMatch, Field.CurrentMatch);
    }
    LOGD("Server: currentMatch = %p", (void*)currentMatch);

    if (!server.Create()) {
        LOGD("Server: Failed to create server (-1)");
        return false;
    }
    setsockopt(server.listenfd, SOL_SOCKET, SO_REUSEADDR, reinterpret_cast<const void *>(1), sizeof(int));
    if (!server.Bind()) { LOGD("Server: Bind failed"); return false; }
    if (!server.Listen()) { LOGD("Server: Listen failed"); return false; }
    return true;
}

void *CreateServer(void *) {
    if (StartServer()) {
        if (server.Accept()) {
            Request request{};
            Response response{};
            while (server.receive((void*)&request) > 0) {
                if (request.FeatureNumber == FeatureMap.STOP_SERVER) {
                    response.Success = true;
                    server.send((void*)&response, sizeof(Response));
                    server.Close();
                    pthread_exit(NULL);
                }
                DoTaskForRequest(request, response);
                server.send((void*)&response, sizeof(response));
            }
        }
    }
    return NULL;
}

void DoTaskForRequest(Request& request, Response& response) {
    if (request.FeatureNumber == FeatureMap.CHECK_SERVER) {
        response.Success = true;
        return;
    }
    if (request.FeatureNumber == FeatureMap.AIMBOT) {
        FeatureState.AIMBOT = (bool)request.FeatureValue;
        response.Success = true;
        return;
    }
    if (request.FeatureNumber == FeatureMap.ESP) {
        FeatureState.ESP = (int)request.FeatureValue;
        if (FeatureState.ESP) {
            CreateDataList(response);
            response.Success = true;
            return;
        }
        response.Success = false;
        return;
    }
}

static void CreateDataList(Response& response) {
    response.Success = true;
    response.PlayerCount = 0;
    response.PlayerCount = 1;
    response.Players[0].HeadLocation = Vector3(500, 500, 0);
    response.Players[0].Distance = 10.0f;
    response.Players[0].IsDieing = false;
}

/** --------------- Finished: Socket Server -------------- */
