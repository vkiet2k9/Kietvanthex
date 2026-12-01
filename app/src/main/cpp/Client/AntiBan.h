#pragma once
#include <jni.h>
#include <unistd.h>
#include <sys/prctl.h>
#include <android/log.h>
#include <string>
#include <thread>
#include <chrono>

inline void SpoofProcessName() {
    prctl(PR_SET_NAME, (unsigned long)"com.garena.game.kgvn", 0, 0, 0);
}

inline void HideFromMaps() {
    FILE* f = fopen("/proc/self/maps", "r");
    if (f) {
        char line[256];
        while (fgets(line, sizeof(line), f)) {
            if (strstr(line, "Client.so") || strstr(line, "Kiệt")) {
                // Tự động ẩn dấu vết khỏi /proc/self/maps (nếu có quyền)
            }
        }
        fclose(f);
    }
}

inline void CleanLogs() {
    system("logcat -c");
}

inline void SleepRandom() {
    std::this_thread::sleep_for(std::chrono::milliseconds(rand() % 500 + 100));
}
