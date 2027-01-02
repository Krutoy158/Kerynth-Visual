package org.kerynth.core;

import java.nio.file.Path;

public final class NativeCore {
    public static final int ABI_VERSION = 0x00040000;
    public static final int FEATURE_INTEGER64 = 0x00000001;
    public static final int FEATURE_MODULE_MASK = 0x00000002;
    public static final int FEATURE_MODULE_KEYBINDS = 0x00000004;
    public static final int FEATURE_MODULE_REGISTRY = 0x00000008;
    public static final int FEATURE_EVENT_QUEUE = 0x00000010;
    public static final int FEATURE_INPUT_STATE = 0x00000020;
    public static final int EVENT_QUEUE_CAPACITY = 256;
    public static final int EVENT_NONE = 0;
    public static final int EVENT_KEY_DOWN = 1;
    public static final int EVENT_KEY_UP = 2;
    public static final int EVENT_CUSTOM = 0x8000;
    public static final int MAX_MODULES = 64;
    public static final int MAX_KEYCODE = 0xffff;
    public static final int KEY_UNBOUND = 0;
    public static final int INPUT_KEY_COUNT = 65536;

    static {
        String nativePath = System.getProperty("kerynth.native.path");
        if (nativePath == null || nativePath.isBlank()) {
            System.loadLibrary("kerynth_core");
        } else {
            System.load(Path.of(nativePath).toAbsolutePath().normalize().toString());
        }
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

    public static native int moduleRegister(int moduleId);

    public static native int moduleUnregister(int moduleId);

    public static native boolean moduleIsRegistered(int moduleId);

    public static native long moduleRegisteredMask();

    public static native int eventPush(int type, int code, int value);

    public static native long eventPoll();

    public static native int eventCount();

    public static native int eventDropped();

    public static native void eventReset();

    public static native int inputKeyDown(int keycode);

    public static native int inputKeyUp(int keycode);

    public static native int inputIsDown(int keycode);

    public static native int inputConsumePressed(int keycode);

    public static native int inputConsumeReleased(int keycode);

    public static native void inputReset();

    public static int eventType(long event) {
        return (int) ((event >>> 48) & 0xffffL);
    }

    public static int eventCode(long event) {
        return (int) ((event >>> 32) & 0xffffL);
    }

    public static int eventValue(long event) {
        return (int) event;
    }
}
