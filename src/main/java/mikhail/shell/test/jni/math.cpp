#include <mikhail_shell_test_jni_MathLibrary.h>

JNIEXPORT jfloat JNICALL Java_mikhail_shell_test_jni_MathLibrary_sum
  (JNIEnv *, jobject, jfloat a, jfloat b) {
    return a + b;
  }