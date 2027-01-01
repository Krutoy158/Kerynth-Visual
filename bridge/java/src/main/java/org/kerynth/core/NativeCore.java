package org.kerynth.core;

public final class NativeCore {
    public static final int ABI_VERSION = 0x00010000;
    public static final int FEATURE_INTEGER64 = 0x00000001;
    public static final int FEATURE_MODULE_MASK = 0x00000002;
    public static final int FEATURE_MODULE_KEYBINDS = 0x00000004;
    public static final int MAX_MODULES = 64;
    public static final int MAX_KEYCODE = 0xffff;
    public static final int KEY_UNBOUND = 0;

    static {
        System.loadLibrary("kerynth_core");
    }

    private NativeCore() {
    }

    public static native int abiVersion();

    public static native int featureFlags();

    public static native long addU64(long left, long right);

    public static native long subU64(long left, long right);

    public static native long mulU64(long left, long right);

    public static native int compareU64(long left, long right);

    public static native int moduleSetEnabled(int moduleId, boolean enabled);

    public static native boolean moduleIsEnabled(int moduleId);

    public static native long moduleEnabledMask();

    public static native void resetModules();

    public static native int moduleSetKeybind(int moduleId, int keycode);

    public static native int moduleGetKeybind(int moduleId);

    public static native int moduleFindByKeybind(int keycode);
}
