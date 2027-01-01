NASM ?= nasm
LD ?= ld
PYTHON ?= python3
BUILD_DIR := build/linux-x86_64
ASM_SOURCE := core/arch/x86_64/sysv/core.asm
ASM_OBJECT := $(BUILD_DIR)/core.o
SHARED_LIBRARY := $(BUILD_DIR)/libkerynth_core.so

.PHONY: all test clean

all: $(SHARED_LIBRARY)

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

$(ASM_OBJECT): $(ASM_SOURCE) | $(BUILD_DIR)
	$(NASM) -f elf64 -Wall -Werror -o $@ $<

$(SHARED_LIBRARY): $(ASM_OBJECT)
	$(LD) -shared -z noexecstack -soname libkerynth_core.so -o $@ $<

test: $(SHARED_LIBRARY)
	$(PYTHON) tests/test_core.py $(SHARED_LIBRARY)

clean:
	rm -rf build
