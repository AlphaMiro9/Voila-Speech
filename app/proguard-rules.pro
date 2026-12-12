# JNI entry points are looked up by name from the Rust core (Java_app_voilaspeech_engine_NativeEngine_*).
-keepclasseswithmembernames,includedescriptorclasses class app.voilaspeech.engine.NativeEngine {
    native <methods>;
}
