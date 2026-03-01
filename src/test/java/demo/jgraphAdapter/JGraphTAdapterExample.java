package demo.jgraphAdapter;

import java.util.Iterator;
import java.util.List;

/**
 * JGraphT适配器使用示例
 * 演示如何最低成本地集成JGraphT功能
 */
public class JGraphTAdapterExample {
    
    public static void main(String[] args) {
        System.out.println("=== JGraphT适配器使用示例 ===\n");
        
        // 1. 创建原有的ManualTreeBuilder
        ManualTreeBuilder treeBuilder = new ManualTreeBuilder(new DefaultManualNamingRule());
        
        // 2. 添加一些测试节点（使用原有方式）
        System.out.println("创建测试节点...");
        
        // 添加包节点
        ASTNode modelPackage = treeBuilder.addPackageNodeManually("com.example.model", 
            "uuid-model", "{type: 'package', name: 'model'}");
        
        ASTNode servicePackage = treeBuilder.addPackageNodeManually("com.example.service", 
            "uuid-service", "{type: 'package', name: 'service'}");
        
        // 添加class节点
        ManualTreeBuilder.DatabaseRecord userRecord = new ManualTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        ManualTreeBuilder.DatabaseRecord productRecord = new ManualTreeBuilder.DatabaseRecord(
            "uuid-product", "uuid-model", "Product", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        treeBuilder.addClassNodeManually(userRecord);
        treeBuilder.addClassNodeManually(productRecord);
        
        System.out.println("节点创建完成\n");
        
        // 3. 创建JGraphT适配器（最低成本集成）
        System.out.println("创建JGraphT适配器...");
        JGraphTAdapter jgraphtAdapter = new JGraphTAdapter(treeBuilder);
        
        // 4. 使用JGraphT功能
        System.out.println("=== 使用JGraphT功能 ===");
        
        // 获取根节点
        ASTNode root = treeBuilder.getRootNode();
        System.out.println("根节点: " + root.getName());
        
        // BFS遍历
        System.out.println("\nBFS遍历:");
        Iterator<ASTNode> bfsIterator = jgraphtAdapter.breadthFirstTraversal(root);
        while (bfsIterator.hasNext()) {
            ASTNode node = bfsIterator.next();
            System.out.println("  - " + node.getName() + " (" + node.getType() + ")");
        }
        
        // DFS遍历
        System.out.println("\nDFS遍历:");
        Iterator<ASTNode> dfsIterator = jgraphtAdapter.depthFirstTraversal(root);
        while (dfsIterator.hasNext()) {
            ASTNode node = dfsIterator.next();
            System.out.println("  - " + node.getName() + " (" + node.getType() + ")");
        }
        
        // 节点度信息
        System.out.println("\n节点度信息:");
        List<ASTNode> allNodes = jgraphtAdapter.getAllNodes();
        for (ASTNode node : allNodes) {
            int inDegree = jgraphtAdapter.getInDegree(node);
            int outDegree = jgraphtAdapter.getOutDegree(node);
            System.out.println("  - " + node.getName() + ": 入度=" + inDegree + ", 出度=" + outDegree);
        }
        
        // 检查节点关系
        System.out.println("\n节点关系检查:");
        ASTNode userNode = treeBuilder.findNodeByParentId("uuid-model");
        if (userNode != null) {
            boolean hasEdgeToParent = jgraphtAdapter.hasEdge(modelPackage, userNode);
            System.out.println("  - " + modelPackage.getName() + " -> " + userNode.getName() + ": " + hasEdgeToParent);
        }
        
        System.out.println("\n=== 示例完成 ===");
    }
}