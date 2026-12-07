#include <jni.h>
#include <stdint.h>
#include <string.h>

#include "tinyasr.h"

static void throw_state(JNIEnv *env, const char *message) {
    jclass exception = (*env)->FindClass(env, "java/lang/IllegalStateException");
    if (exception != NULL) (*env)->ThrowNew(env, exception, message);
}

JNIEXPORT jlong JNICALL
Java_dev_brgr_outspoke_inference_TinyAsrNative_load(JNIEnv *env, jobject self,
                                                   jbyteArray model, jbyteArray vad) {
    (void)self;
    jsize model_len = (*env)->GetArrayLength(env, model);
    jsize vad_len = (*env)->GetArrayLength(env, vad);
    jbyte *model_bytes = (*env)->GetByteArrayElements(env, model, NULL);
    if (model_bytes == NULL) return 0;
    jbyte *vad_bytes = (*env)->GetByteArrayElements(env, vad, NULL);
    if (vad_bytes == NULL) {
        (*env)->ReleaseByteArrayElements(env, model, model_bytes, JNI_ABORT);
        return 0;
    }
    char error[512] = {0};
    tinyasr_models *models = tinyasr_load((const uint8_t *)model_bytes, (size_t)model_len,
                                        (const uint8_t *)vad_bytes, (size_t)vad_len,
                                        error, sizeof(error));
    (*env)->ReleaseByteArrayElements(env, vad, vad_bytes, JNI_ABORT);
    (*env)->ReleaseByteArrayElements(env, model, model_bytes, JNI_ABORT);
    if (models == NULL) throw_state(env, error[0] ? error : "TinyASR could not load the model");
    return (jlong)(intptr_t)models;
}

JNIEXPORT void JNICALL
Java_dev_brgr_outspoke_inference_TinyAsrNative_free(JNIEnv *env, jobject self, jlong models) {
    (void)env;
    (void)self;
    tinyasr_free((tinyasr_models *)(intptr_t)models);
}

JNIEXPORT jlong JNICALL
Java_dev_brgr_outspoke_inference_TinyAsrNative_openFile(JNIEnv *env, jobject self, jlong models,
                                                       jfloatArray pcm, jstring language) {
    (void)self;
    jsize sample_count = (*env)->GetArrayLength(env, pcm);
    jfloat *samples = (*env)->GetFloatArrayElements(env, pcm, NULL);
    if (samples == NULL) return 0;
    const char *languages = language == NULL ? NULL : (*env)->GetStringUTFChars(env, language, NULL);
    if (language != NULL && languages == NULL) {
        (*env)->ReleaseFloatArrayElements(env, pcm, samples, JNI_ABORT);
        return 0;
    }
    tinyasr_file *file = tinyasr_file_new((tinyasr_models *)(intptr_t)models, samples,
                                        (size_t)sample_count, languages, 1);
    (*env)->ReleaseFloatArrayElements(env, pcm, samples, JNI_ABORT);
    if (language != NULL) (*env)->ReleaseStringUTFChars(env, language, languages);
    if (file == NULL) throw_state(env, "TinyASR could not start transcribing");
    return (jlong)(intptr_t)file;
}

JNIEXPORT jbyteArray JNICALL
Java_dev_brgr_outspoke_inference_TinyAsrNative_next(JNIEnv *env, jobject self, jlong file) {
    (void)self;
    const char *json = tinyasr_file_next((tinyasr_file *)(intptr_t)file);
    if (json == NULL) return NULL;
    // TinyASR returns UTF-8, while JNI's NewStringUTF requires modified UTF-8.
    jsize length = (jsize)strlen(json);
    jbyteArray bytes = (*env)->NewByteArray(env, length);
    if (bytes != NULL) (*env)->SetByteArrayRegion(env, bytes, 0, length, (const jbyte *)json);
    return bytes;
}

JNIEXPORT jstring JNICALL
Java_dev_brgr_outspoke_inference_TinyAsrNative_language(JNIEnv *env, jobject self, jlong file) {
    (void)self;
    const char *language = tinyasr_file_lang((tinyasr_file *)(intptr_t)file);
    return language == NULL ? NULL : (*env)->NewStringUTF(env, language);
}

JNIEXPORT void JNICALL
Java_dev_brgr_outspoke_inference_TinyAsrNative_closeFile(JNIEnv *env, jobject self, jlong file) {
    (void)env;
    (void)self;
    tinyasr_file_free((tinyasr_file *)(intptr_t)file);
}
