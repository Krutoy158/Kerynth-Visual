NASM ?= nasm
LD ?= ld
PYTHON ?= python3
JAVAC ?= javac
JAVA ?= java
BUILD_DIR := build/linux-x86_64
JAVA_BUILD_DIR := build/java-test
CORE_ASM_SOURCE := core/arch/x86_64/sysv/core.asm
JNI_ASM_SOURCE := core/bridge/jni/linux_x86_64.asm
CORE_OBJECT := $(BUILD_DIR)/core.o
JNI_OBJECT := $(BUILD_DIR)/jni.o
SHARED_LIBRARY := $(BUILD_DIR)/libkerynth_core.so
JAVA_SOURCES := \
	bridge/java/src/main/java/org/kerynth/core/NativeCore.java \
	bridge/java/src/test/java/org/kerynth/core/NativeCoreSmokeTest.java
JAVA_TEST_CLASS := $(JAVA_BUILD_DIR)/org/kerynth/core/NativeCoreSmokeTest.class

.PHONY: all native-test java-test test check-exports clean

all: $(SHARED_LIBRARY)

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

$(JAVA_BUILD_DIR):
	mkdir -p $(JAVA_BUILD_DIR)

$(CORE_OBJECT): $(CORE_ASM_SOURCE) | $(BUILD_DIR)
	$(NASM) -f elf64 -o $@ $<

$(JNI_OBJECT): $(JNI_ASM_SOURCE) | $(BUILD_DIR)
	$(NASM) -f elf64 -o $@ $<

$(SHARED_LIBRARY): $(CORE_OBJECT) $(JNI_OBJECT)
	$(LD) -shared -z noexecstack -soname libkerynth_core.so -o $@ $^

$(JAVA_TEST_CLASS): $(JAVA_SOURCES) | $(JAVA_BUILD_DIR)
	$(JAVAC) --release 17 -d $(JAVA_BUILD_DIR) $(JAVA_SOURCES)

native-test: $(SHARED_LIBRARY)
	$(PYTHON) tests/test_core.py $(SHARED_LIBRARY)

java-test: $(SHARED_LIBRARY) $(JAVA_TEST_CLASS)
	$(JAVA) -Djava.library.path=$(BUILD_DIR) -cp $(JAVA_BUILD_DIR) org.kerynth.core.NativeCoreSmokeTest

check-exports: $(SHARED_LIBRARY)
	sh scripts/check-exports.sh $(SHARED_LIBRARY)

test: native-test java-test check-exports

clean:
	rm -rf build
