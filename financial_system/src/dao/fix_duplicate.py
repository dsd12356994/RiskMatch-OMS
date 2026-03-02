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
