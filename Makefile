NASM ?= nasm
LD ?= ld
CC ?= cc
MINGW_LD ?= x86_64-w64-mingw32-ld
MINGW_OBJDUMP ?= x86_64-w64-mingw32-objdump
PYTHON ?= python3
JAVAC ?= javac
JAVA ?= java

LINUX_BUILD_DIR := build/linux-x86_64
WINDOWS_BUILD_DIR := build/windows-x86_64
JAVA_BUILD_DIR := build/java-test

LINUX_CORE_SOURCE := core/arch/x86_64/sysv/core.asm
LINUX_JNI_SOURCE := core/bridge/jni/linux_x86_64.asm
WINDOWS_CORE_SOURCE := core/arch/x86_64/win64/core.asm
WINDOWS_JNI_SOURCE := core/bridge/jni/win64.asm
WINDOWS_DEF_SOURCE := core/bridge/jni/win64/kerynth_core.def

LINUX_CORE_OBJECT := $(LINUX_BUILD_DIR)/core.o
LINUX_JNI_OBJECT := $(LINUX_BUILD_DIR)/jni.o
LINUX_LIBRARY := $(LINUX_BUILD_DIR)/libkerynth_core.so

WINDOWS_CORE_OBJECT := $(WINDOWS_BUILD_DIR)/core.obj
WINDOWS_JNI_OBJECT := $(WINDOWS_BUILD_DIR)/jni.obj
WINDOWS_LIBRARY := $(WINDOWS_BUILD_DIR)/kerynth_core.dll

JAVA_SOURCES := \
	bridge/java/src/main/java/org/kerynth/core/NativeCore.java \
	bridge/java/src/main/java/org/kerynth/config/ModuleConfigStore.java \
	bridge/java/src/test/java/org/kerynth/core/NativeCoreSmokeTest.java \
	bridge/java/src/test/java/org/kerynth/config/ModuleConfigStoreTest.java
JAVA_COMPILE_STAMP := $(JAVA_BUILD_DIR)/.compiled
JAVA_TEST_CLASS := $(JAVA_BUILD_DIR)/org/kerynth/core/NativeCoreSmokeTest.class
JAVA_CONFIG_TEST_CLASS := $(JAVA_BUILD_DIR)/org/kerynth/config/ModuleConfigStoreTest.class
ASM_TEST_SOURCE := tests/native/test_core.asm
ASM_TEST_OBJECT := $(LINUX_BUILD_DIR)/test_core.o
ASM_TEST_BINARY := $(LINUX_BUILD_DIR)/test_core

.PHONY: all all-platforms linux-native windows-native native-test python-test java-test java-config-test windows-java-test test check-exports check-windows clean

all: linux-native

all-platforms: linux-native windows-native

linux-native: $(LINUX_LIBRARY)

windows-native: $(WINDOWS_LIBRARY)

$(LINUX_BUILD_DIR):
	mkdir -p $(LINUX_BUILD_DIR)

$(WINDOWS_BUILD_DIR):
	mkdir -p $(WINDOWS_BUILD_DIR)

$(JAVA_BUILD_DIR):
	mkdir -p $(JAVA_BUILD_DIR)

$(LINUX_CORE_OBJECT): $(LINUX_CORE_SOURCE) | $(LINUX_BUILD_DIR)
	$(NASM) -f elf64 -o $@ $<

$(LINUX_JNI_OBJECT): $(LINUX_JNI_SOURCE) | $(LINUX_BUILD_DIR)
	$(NASM) -f elf64 -o $@ $<

$(LINUX_LIBRARY): $(LINUX_CORE_OBJECT) $(LINUX_JNI_OBJECT)
	$(LD) -shared -z noexecstack -soname libkerynth_core.so -o $@ $^

$(ASM_TEST_OBJECT): $(ASM_TEST_SOURCE) | $(LINUX_BUILD_DIR)
	$(NASM) -f elf64 -o $@ $<

$(ASM_TEST_BINARY): $(ASM_TEST_OBJECT) $(LINUX_LIBRARY)
	$(CC) -no-pie -o $@ $(ASM_TEST_OBJECT) -L$(LINUX_BUILD_DIR) -lkerynth_core -Wl,-rpath,'$$ORIGIN'

$(WINDOWS_CORE_OBJECT): $(WINDOWS_CORE_SOURCE) | $(WINDOWS_BUILD_DIR)
	$(NASM) -f win64 -o $@ $<

$(WINDOWS_JNI_OBJECT): $(WINDOWS_JNI_SOURCE) | $(WINDOWS_BUILD_DIR)
	$(NASM) -f win64 -o $@ $<

$(WINDOWS_LIBRARY): $(WINDOWS_CORE_OBJECT) $(WINDOWS_JNI_OBJECT) $(WINDOWS_DEF_SOURCE)
	$(MINGW_LD) -shared --entry 0 --dynamicbase --nxcompat -o $@ $(WINDOWS_CORE_OBJECT) $(WINDOWS_JNI_OBJECT) $(WINDOWS_DEF_SOURCE)

$(JAVA_COMPILE_STAMP): $(JAVA_SOURCES) | $(JAVA_BUILD_DIR)
	$(JAVAC) --release 17 -d $(JAVA_BUILD_DIR) $(JAVA_SOURCES)
	touch $@

$(JAVA_TEST_CLASS) $(JAVA_CONFIG_TEST_CLASS): $(JAVA_COMPILE_STAMP)

native-test: $(ASM_TEST_BINARY)
	$(ASM_TEST_BINARY)

python-test: $(LINUX_LIBRARY)
	$(PYTHON) tests/test_core.py $(LINUX_LIBRARY)

java-test: $(LINUX_LIBRARY) $(JAVA_TEST_CLASS)
	$(JAVA) -Djava.library.path=$(LINUX_BUILD_DIR) -cp $(JAVA_BUILD_DIR) org.kerynth.core.NativeCoreSmokeTest

java-config-test: $(JAVA_CONFIG_TEST_CLASS)
	$(JAVA) -cp $(JAVA_BUILD_DIR) org.kerynth.config.ModuleConfigStoreTest

windows-java-test: $(WINDOWS_LIBRARY) $(JAVA_TEST_CLASS) $(JAVA_CONFIG_TEST_CLASS)
	$(JAVA) -Djava.library.path=$(WINDOWS_BUILD_DIR) -cp $(JAVA_BUILD_DIR) org.kerynth.core.NativeCoreSmokeTest
	$(JAVA) -cp $(JAVA_BUILD_DIR) org.kerynth.config.ModuleConfigStoreTest

check-exports: $(LINUX_LIBRARY)
	sh scripts/check-exports.sh $(LINUX_LIBRARY)

check-windows: $(WINDOWS_LIBRARY)
	sh scripts/check-exports-win.sh $(WINDOWS_LIBRARY) $(MINGW_OBJDUMP)

test: native-test python-test java-test java-config-test check-exports

clean:
	rm -rf build
