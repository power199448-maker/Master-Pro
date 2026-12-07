#include <jni.h>
#include <whisper.h>
#include <memory>
#include <vector>
#include <string>
struct Cancel { JavaVM *vm; jobject flag; jmethodID get; };
static bool cancelled(void *data) {
    auto *c = static_cast<Cancel *>(data);
    JNIEnv *env = nullptr;
    bool attached = false;
    if (c->vm->GetEnv(reinterpret_cast<void **>(&env), JNI_VERSION_1_6) != JNI_OK) {
        if (c->vm->AttachCurrentThread(&env, nullptr) != JNI_OK) return true;
        attached = true;
    }
    bool result = env->CallBooleanMethod(c->flag, c->get);
    if (env->ExceptionCheck()) { env->ExceptionClear(); result = true; }
    if (attached) c->vm->DetachCurrentThread();
    return result;
}
static void quiet(enum ggml_log_level, const char *, void *) {}
extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_masterpro_app_MagicVoiceText491_nativeDecode(JNIEnv *env, jclass, jstring path, jfloatArray samples, jint threads, jobject flag) {
    try {
        if (!path || !samples || !flag) return nullptr;
        const auto n = env->GetArrayLength(samples);
        if (n < 1 || n > 16000 * 185) return nullptr;
        Cancel c{}; env->GetJavaVM(&c.vm);
        c.flag = env->NewGlobalRef(flag);
        if (!c.flag) return nullptr;
        struct Ref { JNIEnv *env; jobject obj; ~Ref(){env->DeleteGlobalRef(obj);} } guard{env,c.flag};
        jclass cls = env->GetObjectClass(flag); c.get = env->GetMethodID(cls,"get","()Z"); env->DeleteLocalRef(cls);
        if (!c.get || cancelled(&c)) return nullptr;
        std::vector<float> pcm(n);
        env->GetFloatArrayRegion(samples,0,n,pcm.data());
        if (env->ExceptionCheck()) return nullptr;
        const char *raw = env->GetStringUTFChars(path,nullptr); if (!raw) return nullptr;
        std::string model(raw); env->ReleaseStringUTFChars(path,raw);
        whisper_log_set(quiet,nullptr);
        auto cp=whisper_context_default_params(); cp.use_gpu=false; cp.flash_attn=false;
        std::unique_ptr<whisper_context,decltype(&whisper_free)> ctx(whisper_init_from_file_with_params(model.c_str(),cp),whisper_free);
        if (!ctx || cancelled(&c)) return nullptr;
        auto p=whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
        p.n_threads=threads; p.language="ru"; p.translate=false; p.no_context=true;
        p.print_progress=false; p.print_realtime=false; p.print_timestamps=false; p.print_special=false;
        p.abort_callback=cancelled; p.abort_callback_user_data=&c;
        if (whisper_full(ctx.get(),p,pcm.data(),n)!=0 || cancelled(&c)) return nullptr;
        std::string result;
        for (int i=0;i<whisper_full_n_segments(ctx.get());++i) {
            const char *segment=whisper_full_get_segment_text(ctx.get(),i);
            if(segment) result+=segment;
            if(result.size()>65536) return nullptr;
        }
        jbyteArray out=env->NewByteArray(static_cast<jsize>(result.size()));
        if(out&&!result.empty())env->SetByteArrayRegion(out,0,static_cast<jsize>(result.size()),reinterpret_cast<const jbyte *>(result.data()));
        return out;
    } catch (...) { return nullptr; }
}
