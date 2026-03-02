#!/bin/bash
echo "========================================="
echo "  修复包结构问题"
echo "========================================="

# 1. 清理
echo "1. 清理旧文件..."
find . -name "*.class" -delete
rm -rf dao models services LocalTestApp.class 2>/dev/null

# 2. 检查MainApp的包声明
echo "2. 检查MainApp包声明..."
if grep -q "package src;" src/MainApp.java; then
    echo "  MainApp在src包中"
    # 需要把MainApp移到根目录或修改包声明
    cp src/MainApp.java MainApp.java.tmp
    # 移除package声明
    sed 's/package src;//' MainApp.java.tmp > MainApp.java
else
    echo "  MainApp没有包声明"
    cp src/MainApp.java MainApp.java
fi

# 3. 检查其他文件的包声明
echo "3. 检查其他文件..."
for file in src/dao/*.java src/models/*.java src/services/*.java; do
    if [ -f "$file" ]; then
        filename=$(basename "$file")
        cp "$file" "$filename"
        # 移除包声明
        sed -i '' 's/package src\.//' "$filename" 2>/dev/null || \
        sed 's/package src\.//' "$filename" > "${filename}.tmp" && mv "${filename}.tmp" "$filename"
    fi
done

# 4. 编译
echo "4. 重新编译..."
javac -cp "lib/*" *.java

# 5. 运行
echo "5. 运行MainApp..."
java -cp ".:lib/*" MainApp
