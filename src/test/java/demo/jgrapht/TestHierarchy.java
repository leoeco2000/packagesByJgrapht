package demo.jgrapht;

import java.util.ArrayList;
import java.util.List;

public class TestHierarchy {
    public static void main(String[] args) {

        System.out.println("===== 测试从根节点向下展示的层级功能 =====\n");
        
        // 创建树构建器
        JGraphTTreeBuilder treeBuilder = new JGraphTTreeBuilder(new DefaultPackageNamingRule(), true);

        // 手动添加package节点
        System.out.println("添加包节点: com.example.model");
        demo.jgrapht.ASTNode modelPackage = treeBuilder.addPackageNodeManually("com.example.model",
            "uuid-model", "{type: 'package', name: 'model'}");
        
        System.out.println("添加包节点: com.example.service");
        demo.jgrapht.ASTNode servicePackage = treeBuilder.addPackageNodeManually("com.example.service",
            "uuid-service", "{type: 'package', name: 'service'}");
        
        // 手动添加class节点
        List<JGraphTTreeBuilder.DatabaseRecord> records = new ArrayList<>();
        records.add(new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        ));
        records.add(new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-product", "uuid-model", "Product", 
            "{type: 'class', modifiers: ['public']}"
        ));
        records.add(new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-order-service", "uuid-service", "OrderService", 
            "{type: 'class', modifiers: ['public']}"
        ));
        
        for (JGraphTTreeBuilder.DatabaseRecord record : records) {
            System.out.println("添加class节点: " + record.getOriginalName());
            treeBuilder.addClassNodeManually(record);
        }
        
        System.out.println("\n=== 打印完整树结构 ===");
        treeBuilder.printTreeStructure();
        
        System.out.println("\n=== 测试从根节点向下展示的层级功能 ===");
        
        // 查找一个class节点
        demo.jgrapht.ASTNode userNode = treeBuilder.findNodeByParentId("uuid-model");
        if (userNode != null) {
            System.out.println("找到节点: " + userNode.getName());
            
            // 测试不同层级的父节点子节点（使用原有的printNodeHierarchy方法）
            System.out.println("\n1. 当前节点的所有子节点:");
            treeBuilder.printNodeHierarchy(userNode, -1);

            System.out.println("\n1. 当前节点的所有子节点:");
            treeBuilder.printNodeHierarchy(userNode, 0);
            
            System.out.println("\n2. 直接父节点的所有子节点（从当前节点向上1级）:");
            treeBuilder.printNodeHierarchy(userNode, 1);
            
            System.out.println("\n3. 祖父节点的所有子节点（从当前节点向上2级）:");
            treeBuilder.printNodeHierarchy(userNode, 2);
            
            System.out.println("\n4. 曾祖父节点的所有子节点（从当前节点向上3级）:");
            treeBuilder.printNodeHierarchy(userNode, 3);

            System.out.println("\n5. 曾祖父节点的所有子节点（从当前节点向上4级）:");
            treeBuilder.printNodeHierarchy(userNode, 4);

            System.out.println("\n6. 曾祖父节点的所有子节点（从当前节点向上5级）:");
            treeBuilder.printNodeHierarchy(userNode, 5);

            // 测试分离后的方法
            System.out.println("\n=== 测试分离后的查找和打印方法 ===");
            
            // 使用分离的方法查找目标父节点
            ASTNode targetParent = treeBuilder.findTargetParent(userNode, 1);
            System.out.println("找到的目标父节点: " + targetParent.getName());
            
            // 使用分离的方法打印回溯路径
            treeBuilder.printBacktrackPath(userNode, targetParent);
            
            // 打印目标父节点的所有子节点
            treeBuilder.printAllChildren(targetParent, 0);
        } else {
            System.out.println("未找到节点");
        }

    }
}