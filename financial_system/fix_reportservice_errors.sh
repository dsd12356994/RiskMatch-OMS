#!/bin/bash
echo "🔧 修复 ReportService.java 中的 SQLException 错误"
echo "=================================================="

cd src/services

echo "备份原文件..."
cp ReportService.java ReportService.java.bak

echo ""
echo "修复第408行的 orderDAO.displayMonthlySalesReport()..."
# 找到这个方法的调用并添加 try-catch
sed -i '' '408s/orderDAO.displayMonthlySalesReport();/try { orderDAO.displayMonthlySalesReport(); } catch (SQLException e) { System.err.println("显示月度销售报告时出错: " + e.getMessage()); }/' ReportService.java

echo "修复第411行的 inventoryDAO.displayAllInventory()..."
sed -i '' '411s/inventoryDAO.displayAllInventory();/try { inventoryDAO.displayAllInventory(); } catch (SQLException e) { System.err.println("显示库存时出错: " + e.getMessage()); }/' ReportService.java

echo "修复第412行的 inventoryDAO.displayLowStockAlert(10);..."
sed -i '' '412s/inventoryDAO.displayLowStockAlert(10);/try { inventoryDAO.displayLowStockAlert(10); } catch (SQLException e) { System.err.println("显示低库存警报时出错: " + e.getMessage()); }/' ReportService.java

echo ""
echo "✅ 修复完成！验证修改："
echo ""
echo "修改后的第408-412行："
sed -n '408,412p' ReportService.java

# 回到项目根目录
cd ../..

echo ""
echo "尝试重新编译..."
./compile.sh
