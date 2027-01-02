package org.kerynth.core;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicInteger;

public final class NativeCoreSmokeTest {
    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void testArithmetic() {
        require(NativeCore.abiVersion() == NativeCore.ABI_VERSION, "ABI version");
        require(NativeCore.featureFlags() == 63, "feature flags");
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

    private static void testNativeRegistry() {
        NativeCore.resetModules();
        require(NativeCore.moduleRegisteredMask() == 0L, "empty registry");
        require(NativeCore.moduleRegister(0) == 0, "register module zero");
        require(NativeCore.moduleRegister(63) == 0, "register module 63");
        require(NativeCore.moduleRegister(0) == -2, "reject duplicate registration");
        require(NativeCore.moduleIsRegistered(0), "module zero registered");
        require(NativeCore.moduleIsRegistered(63), "module 63 registered");
        require(NativeCore.moduleRegisteredMask() == Long.MIN_VALUE + 1L, "registered mask");
        require(NativeCore.moduleRegister(64) == -1, "reject invalid registration");
        require(NativeCore.moduleSetEnabled(0, true) == 0, "enable module before unregister");
        require(NativeCore.moduleSetKeybind(0, 87) == 0, "set keybind before unregister");
        require(NativeCore.moduleUnregister(1) == -2, "reject missing module");
        require(NativeCore.moduleUnregister(0) == 0, "unregister module zero");
        require(!NativeCore.moduleIsRegistered(0), "module zero unregistered");
        require(!NativeCore.moduleIsEnabled(0), "unregister clears enabled state");
        require(NativeCore.moduleGetKeybind(0) == NativeCore.KEY_UNBOUND, "unregister clears keybind");
        require(NativeCore.moduleRegisteredMask() == Long.MIN_VALUE, "remaining registered mask");
        require(NativeCore.moduleUnregister(63) == 0, "unregister module 63");
        require(NativeCore.moduleRegisteredMask() == 0L, "empty registry after unregister");
        require(NativeCore.moduleSetKeybind(7, 55) == 0, "set keybind before reset");
        NativeCore.resetModules();
        require(NativeCore.moduleGetKeybind(7) == NativeCore.KEY_UNBOUND, "reset clears keybind table");
    }

    private static void testEventQueue() throws InterruptedException {
        NativeCore.eventReset();
        require(NativeCore.eventCount() == 0, "empty event queue");
        require(NativeCore.eventDropped() == 0, "empty event overflow count");
        require(NativeCore.eventPush(NativeCore.EVENT_NONE, 1, 1) == -1, "reject empty event type");
        require(NativeCore.eventPush(NativeCore.EVENT_KEY_DOWN, 65536, 1) == -1, "reject oversized event code");

        for (int index = 0; index < NativeCore.EVENT_QUEUE_CAPACITY; index++) {
            require(NativeCore.eventPush(NativeCore.EVENT_KEY_DOWN, index, index * 3) == 0, "enqueue event");
        }
        require(NativeCore.eventCount() == NativeCore.EVENT_QUEUE_CAPACITY, "full event queue");
        require(NativeCore.eventPush(NativeCore.EVENT_KEY_UP, 7, 9) == -2, "reject event overflow");
        require(NativeCore.eventDropped() == 1, "count event overflow");

        for (int index = 0; index < NativeCore.EVENT_QUEUE_CAPACITY; index++) {
            long event = NativeCore.eventPoll();
            require(NativeCore.eventType(event) == NativeCore.EVENT_KEY_DOWN, "event type");
            require(NativeCore.eventCode(event) == index, "FIFO event code");
            require(NativeCore.eventValue(event) == index * 3, "event payload");
        }
        require(NativeCore.eventPoll() == 0L, "empty event sentinel");

        for (int index = 0; index < 192; index++) {
            require(NativeCore.eventPush(NativeCore.EVENT_KEY_UP, index, -index) == 0, "enqueue wraparound setup");
        }
        for (int index = 0; index < 128; index++) {
            long event = NativeCore.eventPoll();
            require(NativeCore.eventCode(event) == index, "wraparound initial dequeue");
        }
        for (int index = 0; index < 128; index++) {
            require(NativeCore.eventPush(NativeCore.EVENT_CUSTOM, index, index + 1000) == 0, "enqueue wraparound tail");
        }
        require(NativeCore.eventCount() == 192, "wraparound queue count");
        for (int index = 128; index < 192; index++) {
            long event = NativeCore.eventPoll();
            require(NativeCore.eventType(event) == NativeCore.EVENT_KEY_UP, "wraparound retained event type");
            require(NativeCore.eventCode(event) == index, "wraparound retained event order");
        }
        for (int index = 0; index < 128; index++) {
            long event = NativeCore.eventPoll();
            require(NativeCore.eventType(event) == NativeCore.EVENT_CUSTOM, "wraparound new event type");
            require(NativeCore.eventCode(event) == index, "wraparound new event order");
        }
        require(NativeCore.eventCount() == 0, "drained event queue");

        NativeCore.eventReset();
        List<Thread> workers = new ArrayList<>();
        for (int index = 0; index < 64; index++) {
            final int eventCode = index;
            workers.add(new Thread(() ->
                    require(NativeCore.eventPush(NativeCore.EVENT_CUSTOM, eventCode, eventCode + 10) == 0,
                            "concurrent event enqueue")));
        }
        for (Thread worker : workers) {
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
        require(NativeCore.eventCount() == 64, "concurrent event count");
        boolean[] seen = new boolean[64];
        for (int index = 0; index < 64; index++) {
            long event = NativeCore.eventPoll();
            int code = NativeCore.eventCode(event);
            require(NativeCore.eventType(event) == NativeCore.EVENT_CUSTOM, "concurrent event type");
            require(code >= 0 && code < seen.length && !seen[code], "concurrent event uniqueness");
            require(NativeCore.eventValue(event) == code + 10, "concurrent event payload");
            seen[code] = true;
        }
        for (boolean value : seen) {
            require(value, "concurrent event coverage");
        }
        NativeCore.eventReset();
        require(NativeCore.eventDropped() == 0, "event reset clears overflow count");
    }

    private static void testInputState() throws InterruptedException {
        NativeCore.inputReset();
        require(NativeCore.inputKeyDown(0) == -1, "reject unbound key down");
        require(NativeCore.inputKeyUp(0) == -1, "reject unbound key up");
        require(NativeCore.inputIsDown(0) == -1, "reject unbound key state");
        require(NativeCore.inputConsumePressed(0) == -1, "reject unbound pressed query");
        require(NativeCore.inputConsumeReleased(0) == -1, "reject unbound released query");
        require(NativeCore.inputKeyDown(NativeCore.INPUT_KEY_COUNT) == -1, "reject oversized key down");
        require(NativeCore.inputKeyUp(NativeCore.INPUT_KEY_COUNT) == -1, "reject oversized key up");

        int keycode = NativeCore.MAX_KEYCODE;
        require(NativeCore.inputIsDown(keycode) == 0, "key starts up");
        require(NativeCore.inputKeyDown(keycode) == 1, "key down transition");
        require(NativeCore.inputIsDown(keycode) == 1, "key down state");
        require(NativeCore.inputKeyDown(keycode) == 0, "repeated key down");
        require(NativeCore.inputConsumePressed(keycode) == 1, "consume pressed edge");
        require(NativeCore.inputConsumePressed(keycode) == 0, "pressed edge consumed once");
        require(NativeCore.inputKeyUp(keycode) == 1, "key up transition");
        require(NativeCore.inputIsDown(keycode) == 0, "key up state");
        require(NativeCore.inputKeyUp(keycode) == 0, "repeated key up");
        require(NativeCore.inputConsumeReleased(keycode) == 1, "consume released edge");
        require(NativeCore.inputConsumeReleased(keycode) == 0, "released edge consumed once");

        require(NativeCore.inputKeyDown(91) == 1, "set key state before reset");
        NativeCore.inputReset();
        require(NativeCore.inputIsDown(91) == 0, "input reset clears down state");
        require(NativeCore.inputConsumePressed(91) == 0, "input reset clears pressed state");
        require(NativeCore.inputConsumeReleased(91) == 0, "input reset clears released state");

        AtomicInteger downTransitions = new AtomicInteger();
        List<Thread> downWorkers = new ArrayList<>();
        for (int index = 0; index < 64; index++) {
            downWorkers.add(new Thread(() -> {
                if (NativeCore.inputKeyDown(320) == 1) {
                    downTransitions.incrementAndGet();
                }
            }));
        }
        for (Thread worker : downWorkers) {
            worker.start();
        }
        for (Thread worker : downWorkers) {
            worker.join();
        }
        require(downTransitions.get() == 1, "single concurrent key down transition");
        require(NativeCore.inputIsDown(320) == 1, "concurrent key state");
        require(NativeCore.inputConsumePressed(320) == 1, "concurrent pressed edge");

        AtomicInteger upTransitions = new AtomicInteger();
        List<Thread> upWorkers = new ArrayList<>();
        for (int index = 0; index < 64; index++) {
            upWorkers.add(new Thread(() -> {
                if (NativeCore.inputKeyUp(320) == 1) {
                    upTransitions.incrementAndGet();
                }
            }));
        }
        for (Thread worker : upWorkers) {
            worker.start();
        }
        for (Thread worker : upWorkers) {
            worker.join();
        }
        require(upTransitions.get() == 1, "single concurrent key up transition");
        require(NativeCore.inputIsDown(320) == 0, "concurrent key release state");
        require(NativeCore.inputConsumeReleased(320) == 1, "concurrent released edge");
        NativeCore.inputReset();
    }

    private static void testKeybinds() throws InterruptedException {
        for (int id = 0; id < NativeCore.MAX_MODULES; id++) {
            require(NativeCore.moduleSetKeybind(id, NativeCore.KEY_UNBOUND) == 0, "clear keybind");
        }
        require(NativeCore.moduleSetKeybind(0, 87) == 0, "set W key");
        require(NativeCore.moduleSetKeybind(1, 88) == 0, "set X key");
        require(NativeCore.moduleGetKeybind(0) == 87, "get W key");
        require(NativeCore.moduleFindByKeybind(87) == 0, "find W key");
        require(NativeCore.moduleFindByKeybind(88) == 1, "find X key");
        require(NativeCore.moduleSetKeybind(2, 87) == 0, "duplicate key binding");
        require(NativeCore.moduleFindByKeybind(87) == 0, "lowest duplicate ID wins");
        require(NativeCore.moduleSetKeybind(0, NativeCore.KEY_UNBOUND) == 0, "unbind W key");
        require(NativeCore.moduleFindByKeybind(87) == 2, "find remaining duplicate");
        require(NativeCore.moduleFindByKeybind(0) == -1, "unbound key lookup");
        require(NativeCore.moduleSetKeybind(64, 1) == -1, "invalid module ID");
        require(NativeCore.moduleSetKeybind(0, 65536) == -1, "invalid keycode");
        require(NativeCore.moduleGetKeybind(64) == -1, "invalid module lookup");

        List<Thread> workers = new ArrayList<>();
        for (int moduleId = 0; moduleId < NativeCore.MAX_MODULES; moduleId++) {
            final int id = moduleId;
            workers.add(new Thread(() -> require(NativeCore.moduleSetKeybind(id, 0x100 + id) == 0, "concurrent keybind write")));
        }
        for (Thread worker : workers) {
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
        for (int moduleId = 0; moduleId < NativeCore.MAX_MODULES; moduleId++) {
            require(NativeCore.moduleGetKeybind(moduleId) == 0x100 + moduleId, "concurrent keybind value");
            require(NativeCore.moduleFindByKeybind(0x100 + moduleId) == moduleId, "concurrent keybind lookup");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        testArithmetic();
        testModuleMask();
        testNativeRegistry();
        testEventQueue();
        testInputState();
        testKeybinds();
        System.out.println("Kerynth JNI bridge tests passed");
    }
}
