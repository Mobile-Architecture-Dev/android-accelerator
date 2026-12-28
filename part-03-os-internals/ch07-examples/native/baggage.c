#include <jni.h>

static int bags = 0;      // writable, so the library has a data segment, too

JNIEXPORT jint JNICALL
Java_com_androidaccelerator_p03_ch07_Baggage_checkIn(JNIEnv *env, jobject self) {
    return ++bags;
}
