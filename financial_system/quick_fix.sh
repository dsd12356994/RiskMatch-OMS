#!/bin/bash
echo "一键修复..."
echo "=========="

# 切换到src目录编译
cd src

# 编译主文件
echo "编译主文件..."
javac -cp "../lib/ojdbc8.jar" DatabaseManager.java LocalTestApp.java MainApp.java

# 编译其他包
echo "编译包文件..."
javac -cp "../lib/ojdbc8.jar:." dao/*.java
javac -cp "../lib/ojdbc8.jar:." models/*.java
javac -cp "../lib/ojdbc8.jar:." services/*.java

# 回到根目录
cd ..

# 运行
echo "运行LocalTestApp..."
java -cp "src:lib/ojdbc8.jar" LocalTestApp
