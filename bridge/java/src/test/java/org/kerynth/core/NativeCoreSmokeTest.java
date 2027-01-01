package org.kerynth.core;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

public final class NativeCoreSmokeTest {
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void testArithmetic() {
        require(NativeCore.abiVersion() == NativeCore.ABI_VERSION, "ABI version");
        require(NativeCore.featureFlags() == (NativeCore.FEATURE_INTEGER64 | NativeCore.FEATURE_MODULE_MASK), "feature flags");
        require(NativeCore.addU64(2L, 3L) == 5L, "addition");
        require(NativeCore.addU64(-1L, 1L) == 0L, "addition wraparound");
        require(NativeCore.subU64(7L, 2L) == 5L, "subtraction");
        require(NativeCore.subU64(0L, 1L) == -1L, "subtraction wraparound");
        require(NativeCore.mulU64(6L, 7L) == 42L, "multiplication");
        require(NativeCore.mulU64(-1L, 2L) == -2L, "multiplication low word");
        require(NativeCore.compareU64(1L, 2L) == -1, "unsigned less-than");
        require(NativeCore.compareU64(2L, 2L) == 0, "unsigned equality");
        require(NativeCore.compareU64(-1L, 0L) == 1, "unsigned greater-than");

        SplittableRandom random = new SplittableRandom(0x4B4552594E54484CL);
        for (int i = 0; i < 4096; i++) {
            long left = random.nextLong();
            long right = random.nextLong();
            require(NativeCore.addU64(left, right) == left + right, "random addition");
            require(NativeCore.subU64(left, right) == left - right, "random subtraction");
            require(NativeCore.mulU64(left, right) == left * right, "random multiplication");
            require(Integer.signum(NativeCore.compareU64(left, right)) == Long.compareUnsigned(left, right), "random unsigned comparison");
        }
    }

    private static void testModuleMask() throws InterruptedException {
        NativeCore.resetModules();
        require(NativeCore.moduleEnabledMask() == 0L, "reset mask");
        require(NativeCore.moduleSetEnabled(0, true) == 0, "enable module zero");
        require(NativeCore.moduleSetEnabled(63, true) == 0, "enable module 63");
        require(NativeCore.moduleIsEnabled(0), "module zero enabled");
        require(NativeCore.moduleIsEnabled(63), "module 63 enabled");
        require(NativeCore.moduleEnabledMask() == Long.MIN_VALUE + 1L, "module mask");
        require(NativeCore.moduleSetEnabled(0, false) == 0, "disable module zero");
        require(!NativeCore.moduleIsEnabled(0), "module zero disabled");
        require(NativeCore.moduleSetEnabled(64, true) == -1, "reject invalid module");
        require(!NativeCore.moduleIsEnabled(64), "invalid module is disabled");

        NativeCore.resetModules();
        List<Thread> workers = new ArrayList<>();
        for (int moduleId = 0; moduleId < NativeCore.MAX_MODULES; moduleId++) {
            final int id = moduleId;
            workers.add(new Thread(() -> require(NativeCore.moduleSetEnabled(id, true) == 0, "concurrent enable")));
        }
        for (Thread worker : workers) {
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
        require(NativeCore.moduleEnabledMask() == -1L, "concurrent enable mask");

        workers.clear();
        for (int moduleId = 0; moduleId < NativeCore.MAX_MODULES; moduleId++) {
            final int id = moduleId;
            workers.add(new Thread(() -> require(NativeCore.moduleSetEnabled(id, false) == 0, "concurrent disable")));
        }
        for (Thread worker : workers) {
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
        require(NativeCore.moduleEnabledMask() == 0L, "concurrent disable mask");
        NativeCore.resetModules();
    }

    public static void main(String[] args) throws InterruptedException {
        testArithmetic();
        testModuleMask();
        System.out.println("Kerynth JNI bridge tests passed");
    }
}
