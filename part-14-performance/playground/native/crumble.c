#include <jni.h>
#include <stdlib.h>

static int read_price(const int *shelf) {
    return shelf[4];                    // with address 0, this reads address 16
}

JNIEXPORT jint JNICALL
Java_com_androidaccelerator_p14_ch06_Crumble_readPrice(JNIEnv *env, jobject self, jlong address) {
    return read_price((const int *) address);
}

JNIEXPORT void JNICALL
Java_com_androidaccelerator_p14_ch06_Crumble_giveUp(JNIEnv *env, jobject self) {
    abort();
}
