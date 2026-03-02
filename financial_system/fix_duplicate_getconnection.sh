#!/bin/bash
echo "🔧 修复重复的 getConnection() 方法"
echo "=================================="

# 进入 src/dao 目录
cd src/dao

echo ""
echo "📄 修复前状态："
echo "OrderDAO.java 有 $(grep -c "public Connection getConnection()" OrderDAO.java) 个 getConnection() 方法"
echo "CustomerDAO.java 有 $(grep -c "public Connection getConnection()" CustomerDAO.java) 个 getConnection() 方法"

echo ""
echo "🔍 检查重复方法位置："
echo "OrderDAO.java 中的 getConnection 方法："
grep -n "public Connection getConnection()" OrderDAO.java

echo ""
echo "CustomerDAO.java 中的 getConnection 方法："
grep -n "public Connection getConnection()" CustomerDAO.java

echo ""
echo "🛠️ 开始修复..."
echo ""

# 备份原文件
echo "📦 备份原文件..."
cp OrderDAO.java OrderDAO.java.bak
cp CustomerDAO.java CustomerDAO.java.bak

# 使用更安全的 Python 脚本来处理
cat > fix_duplicate.py << 'PYEOF'
import sys
import os

def fix_duplicate_methods(filename):
    print(f"处理 {filename}...")
    
    with open(filename, 'r') as f:
        lines = f.readlines()
    
    # 查找所有 getConnection 方法的行号
    method_positions = []
    for i, line in enumerate(lines):
        if 'public Connection getConnection()' in line:
            # 找到方法开始和结束
            start = i
            # 查找方法结束的 }
            brace_count = 0
            for j in range(i, len(lines)):
                if '{' in lines[j]:
                    brace_count += 1
                if '}' in lines[j]:
                    brace_count -= 1
                    if brace_count == 0:
                        end = j
                        break
            
            method_positions.append((start, end))
    
    print(f"  找到 {len(method_positions)} 个 getConnection 方法")
    
    if len(method_positions) <= 1:
        print(f"  无需修复，跳过")
        return False
    
    # 保留第一个，删除其他的
    keep_start, keep_end = method_positions[0]
    to_remove = []
    
    for start, end in method_positions[1:]:
        to_remove.extend(range(start, end + 1))
    
    # 从后往前删除，避免行号变化
    to_remove.sort(reverse=True)
    for line_num in to_remove:
        del lines[line_num]
    
    # 写回文件
    with open(filename, 'w') as f:
        f.writelines(lines)
    
    print(f"  已删除 {len(method_positions) - 1} 个重复方法")
    return True

if __name__ == "__main__":
    files = ["OrderDAO.java", "CustomerDAO.java"]
    for file in files:
        if os.path.exists(file):
            fix_duplicate_methods(file)
PYEOF

# 运行 Python 修复脚本
python3 fix_duplicate.py

echo ""
echo "✅ 修复完成！"

echo ""
echo "📋 验证修复结果："
echo ""
echo "OrderDAO.java 现在有 $(grep -c "public Connection getConnection()" OrderDAO.java) 个 getConnection() 方法"
echo "CustomerDAO.java 现在有 $(grep -c "public Connection getConnection()" CustomerDAO.java) 个 getConnection() 方法"

echo ""
echo "🔍 详细验证："
echo "OrderDAO.java 中的 getConnection 方法位置："
grep -n "public Connection getConnection()" OrderDAO.java

echo ""
echo "CustomerDAO.java 中的 getConnection 方法位置："
grep -n "public Connection getConnection()" CustomerDAO.java

# 回到项目根目录
cd ../..

echo ""
echo "🎉 修复完成！现在可以重新编译项目："
echo "./compile.sh"
