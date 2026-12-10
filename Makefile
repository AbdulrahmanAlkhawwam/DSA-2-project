# Tree Lab — build with nothing but a JDK (21 or newer).
#   make run          start the app
#   make test         run the tests
#   make jar          build build/tree-lab.jar
#   make screenshots  regenerate docs/screenshots/*.png (needs a display)

JAVAC ?= javac
JAVA  ?= java
JAR   ?= jar
JFLAGS = --release 21 -encoding UTF-8 -Xlint:all

MAIN_SOURCES := $(shell find src/main/java -name '*.java')
TEST_SOURCES := $(shell find src/test/java -name '*.java')

.PHONY: all build run test jar screenshots clean

all: test jar

build: build/classes.stamp

build/classes.stamp: $(MAIN_SOURCES)
	@rm -rf build/classes && mkdir -p build/classes
	$(JAVAC) $(JFLAGS) -d build/classes $(MAIN_SOURCES)
	@touch $@

build/test-classes.stamp: build/classes.stamp $(TEST_SOURCES)
	@rm -rf build/test-classes && mkdir -p build/test-classes
	$(JAVAC) $(JFLAGS) -cp build/classes -d build/test-classes $(TEST_SOURCES)
	@touch $@

run: build
	$(JAVA) -cp build/classes dsa.Main

test: build/test-classes.stamp
	$(JAVA) -cp build/classes:build/test-classes dsa.AllTests

jar: build
	$(JAR) --create --file build/tree-lab.jar --main-class dsa.Main -C build/classes .
	@echo "Built build/tree-lab.jar — run it with: java -jar build/tree-lab.jar"

screenshots: build/test-classes.stamp
	$(JAVA) -cp build/classes:build/test-classes dsa.Screenshots docs/screenshots

clean:
	rm -rf build
