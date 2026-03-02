#!/bin/bash
echo "在src目录中编译..."
echo "=================="

echo "当前目录: $(pwd)"
echo "目录内容:"
ls -la

echo ""
echo "1. 清理旧的类文件..."
rm -f *.class dao/*.class models/*.class services/*.class 2>/dev/null

echo "2. 编译models..."
javac -cp "../lib/ojdbc8.jar" models/*.java
if [ $? -eq 0 ]; then echo "  ✅ models编译成功"; else echo "  ❌ models编译失败"; fi

echo "3. 编译dao..."
javac -cp "../lib/ojdbc8.jar:." dao/*.java
if [ $? -eq 0 ]; then echo "  ✅ dao编译成功"; else echo "  ❌ dao编译失败"; fi

echo "4. 编译services..."
javac -cp "../lib/ojdbc8.jar:." services/*.java
if [ $? -eq 0 ]; then echo "  ✅ services编译成功"; else echo "  ❌ services编译失败"; fi

echo "5. 编译主类..."
javac -cp "../lib/ojdbc8.jar:." *.java
if [ $? -eq 0 ]; then echo "  ✅ 主类编译成功"; else echo "  ❌ 主类编译失败"; fi

echo ""
echo "6. 编译结果:"
echo "  当前目录: $(ls *.class 2>/dev/null | wc -l) 个类文件"
echo "  models: $(ls models/*.class 2>/dev/null | wc -l) 个类文件"
echo "  dao: $(ls dao/*.class 2>/dev/null | wc -l) 个类文件"
echo "  services: $(ls services/*.class 2>/dev/null | wc -l) 个类文件"

echo ""
echo "7. 运行LocalTestApp..."
java -cp ".:../lib/ojdbc8.jar" LocalTestApp
