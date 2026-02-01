import os
import re

file_dir = r"d:\project\guigu\report-ai\spring-ai-biz\file"

# 统计所有文件
all_files = []
schema_files = []
total_size = 0

for root, dirs, files in os.walk(file_dir):
    for file in files:
        filepath = os.path.join(root, file)
        size = os.path.getsize(filepath)
        total_size += size
        
        rel_path = os.path.relpath(filepath, file_dir)
        
        # 读取行数
        try:
            with open(filepath, 'r', encoding='utf-8') as f:
                lines = len(f.readlines())
        except:
            lines = 0
            
        file_info = {
            'name': file,
            'path': rel_path,
            'size': size,
            'size_kb': round(size / 1024, 2),
            'lines': lines
        }
        
        all_files.append(file_info)
        
        if filepath.endswith('.sql') and 'schema' in root:
            schema_files.append(file_info)

print("=" * 80)
print("1. 文件总体统计")
print("=" * 80)
print(f"总文件数: {len(all_files)}")
print(f"总大小: {round(total_size / 1024, 2)} KB ({round(total_size / 1024 / 1024, 2)} MB)")
print()

print("=" * 80)
print("2. Schema SQL文件统计 (按大小排序)")
print("=" * 80)
schema_files_sorted = sorted(schema_files, key=lambda x: x['size'], reverse=True)
print(f"{'文件名':<25} {'大小(KB)':<12} {'行数':<10}")
print("-" * 80)
for f in schema_files_sorted:
    print(f"{f['name']:<25} {f['size_kb']:<12} {f['lines']:<10}")

print()
print(f"Schema SQL总大小: {sum(f['size_kb'] for f in schema_files)} KB")
print(f"Schema SQL总行数: {sum(f['lines'] for f in schema_files)}")
print()

print("=" * 80)
print("3. 其他文件")
print("=" * 80)
other_files = [f for f in all_files if f not in schema_files]
for f in other_files:
    print(f"{f['path']:<50} {f['size_kb']:<10} KB  {f['lines']:<8} 行")

print()
print("=" * 80)
print("4. 内容规模估算 (Token数量)")
print("=" * 80)
print("估算规则: 1KB ≈ 250 tokens (中英文混合)")
print(f"Schema SQL文件: {sum(f['size_kb'] for f in schema_files)} KB ≈ {int(sum(f['size_kb'] for f in schema_files) * 250)} tokens")
print(f"Prompt模板: 22.6 KB ≈ {int(22.6 * 250)} tokens")
print(f"Schema摘要: 14.4 KB ≈ {int(14.4 * 250)} tokens")
print(f"规则文件: 2.9 KB ≈ {int(2.9 * 250)} tokens")
print(f"ER图: 26.4 KB ≈ {int(26.4 * 250)} tokens")
print(f"总计: {round(total_size / 1024, 2)} KB ≈ {int(total_size / 1024 * 250)} tokens")
