#!/bin/bash
echo "========================================="
echo "  重建并运行项目"
echo "========================================="

# 步骤1：清理
echo "1. 清理..."
rm -rf classes *.class src/*.class 2>/dev/null

# 步骤2：编译
echo "2. 编译..."
javac -cp "lib/ojdbc8.jar" -d . src/DatabaseManager.java src/LocalTestApp.java src/MainApp.java 2>&1 | head -20

# 步骤3：编译其他包
javac -cp "lib/ojdbc8.jar:." -d . src/dao/*.java 2>&1 | tail -5
javac -cp "lib/ojdbc8.jar:." -d . src/models/*.java 2>&1 | tail -5
javac -cp "lib/ojdbc8.jar:." -d . src/services/*.java 2>&1 | tail -5

# 步骤4：检查结果
echo "3. 检查类文件..."
find . -name "*.class" -type f | wc -l
find . -name "*.class" -type f | head -10

# 步骤5：运行
echo "4. 运行LocalTestApp..."
if [ -f "LocalTestApp.class" ]; then
    java -cp ".:lib/ojdbc8.jar" LocalTestApp
elif [ -f "src/LocalTestApp.class" ]; then
    java -cp "src:lib/ojdbc8.jar" LocalTestApp
else
    echo "找不到LocalTestApp.class"
    echo "尝试从classes目录运行..."
    java -cp "classes:lib/ojdbc8.jar" LocalTestApp 2>&1 || echo "运行失败"
fi
