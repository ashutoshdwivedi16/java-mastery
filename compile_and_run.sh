#!/bin/bash
# compile_and_run.sh — Build and run Java modern features demos

set -e

SRC_DIR="src/main/java"
OUT_DIR="out"
JAVA_VERSION="21"

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}=== Java Modern Features Demo ===${NC}"
echo "Java version: $(java -version 2>&1 | head -1)"
echo ""

# Compile
echo -e "${BLUE}Compiling...${NC}"
mkdir -p "$OUT_DIR"
find "$SRC_DIR" -name "*.java" | xargs javac \
    --release "$JAVA_VERSION" \
    --enable-preview \
    -d "$OUT_DIR"

echo -e "${GREEN}Compilation successful.${NC}"
echo ""

# Run — pass optional feature name as argument
FEATURE="${1:-all}"

echo -e "${BLUE}Running: $FEATURE${NC}"
echo ""

java --enable-preview -cp "$OUT_DIR" Main "$FEATURE"
