#!/bin/bash
echo "========================================="
echo "  Financial System - Main Application"
echo "========================================="

# 设置类路径
CLASSPATH="src:lib/ojdbc8.jar"

echo "Classpath: $CLASSPATH"
echo ""

# 运行主程序
java -cp "$CLASSPATH" MainApp
