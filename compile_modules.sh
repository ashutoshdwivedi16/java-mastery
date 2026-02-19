#!/bin/bash
# compile_modules.sh — Build and run the JPMS multi-module demo

set -e

SRC_ROOT="src/main/java/modules"
OUT_ROOT="out-modules"

# Colors
BLUE='\033[0;34m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Java 9 Module System (JPMS) Demo${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Clean
echo -e "${BLUE}Cleaning output directory...${NC}"
rm -rf "$OUT_ROOT"
mkdir -p "$OUT_ROOT"

# Compile in dependency order
echo -e "${BLUE}Compiling modules in dependency order...${NC}"

# 1. util — no dependencies
echo -e "${YELLOW}[1/5] Compiling com.example.payment.util${NC}"
javac -d "$OUT_ROOT/com.example.payment.util" \
      "$SRC_ROOT/util/module-info.java" \
      "$SRC_ROOT/util/com/example/payment/util/ValidationUtil.java" \
      "$SRC_ROOT/util/com/example/payment/util/internal/SecretHasher.java"

# 2. api — depends on util (implicitly via transitive)
echo -e "${YELLOW}[2/5] Compiling com.example.payment.api${NC}"
javac --module-path "$OUT_ROOT" \
      -d "$OUT_ROOT/com.example.payment.api" \
      "$SRC_ROOT/api/module-info.java" \
      "$SRC_ROOT/api/com/example/payment/api/PaymentService.java" \
      "$SRC_ROOT/api/com/example/payment/api/PaymentException.java"

# 3. impl.stripe — depends on api and util
echo -e "${YELLOW}[3/5] Compiling com.example.payment.impl.stripe${NC}"
javac --module-path "$OUT_ROOT" \
      -d "$OUT_ROOT/com.example.payment.impl.stripe" \
      "$SRC_ROOT/impl.stripe/module-info.java" \
      "$SRC_ROOT/impl.stripe/com/example/payment/impl/stripe/StripePaymentService.java"

# 4. impl.paypal — depends on api and util
echo -e "${YELLOW}[4/5] Compiling com.example.payment.impl.paypal${NC}"
javac --module-path "$OUT_ROOT" \
      -d "$OUT_ROOT/com.example.payment.impl.paypal" \
      "$SRC_ROOT/impl.paypal/module-info.java" \
      "$SRC_ROOT/impl.paypal/com/example/payment/impl/paypal/PayPalPaymentService.java"

# 5. app — depends on api
echo -e "${YELLOW}[5/5] Compiling com.example.payment.app${NC}"
javac --module-path "$OUT_ROOT" \
      -d "$OUT_ROOT/com.example.payment.app" \
      "$SRC_ROOT/app/module-info.java" \
      "$SRC_ROOT/app/com/example/payment/app/PaymentApp.java"

echo -e "${GREEN}✓ Compilation successful!${NC}"
echo ""

# Show module graph
echo -e "${BLUE}Module dependency graph:${NC}"
echo "  com.example.payment.app"
echo "    └─ requires com.example.payment.api"
echo "         ├─ requires transitive java.logging"
echo "         └─ uses PaymentService"
echo ""
echo "  com.example.payment.impl.stripe"
echo "    ├─ requires com.example.payment.api"
echo "    ├─ requires com.example.payment.util"
echo "    └─ provides PaymentService with StripePaymentService"
echo ""
echo "  com.example.payment.impl.paypal"
echo "    ├─ requires com.example.payment.api"
echo "    ├─ requires com.example.payment.util"
echo "    └─ provides PaymentService with PayPalPaymentService"
echo ""

# Run the application
echo -e "${BLUE}Running application...${NC}"
echo ""

java --module-path "$OUT_ROOT" \
     --module com.example.payment.app/com.example.payment.app.PaymentApp

echo ""
echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Demo complete!${NC}"
echo -e "${GREEN}========================================${NC}"
