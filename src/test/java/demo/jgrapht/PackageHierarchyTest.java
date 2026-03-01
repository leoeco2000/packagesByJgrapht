package demo.jgrapht;

/**
 * Test class to verify package hierarchy structure
 */
public class PackageHierarchyTest {
    
    public static void main(String[] args) {
        System.out.println("=== Package Hierarchy Test ===\n");
        
        DefaultPackageNamingRule namingRule = new DefaultPackageNamingRule();
        JGraphTTreeBuilder treeBuilder = new JGraphTTreeBuilder(namingRule);
        
        // Test package name generation
        System.out.println("Testing package name generation:");
        
        JGraphTTreeBuilder.DatabaseRecord testRecord1 = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-com-example-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        String packageName1 = namingRule.generatePackageName(testRecord1);
        System.out.println("Parent ID: uuid-com-example-model -> Package: " + packageName1);
        
        JGraphTTreeBuilder.DatabaseRecord testRecord2 = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-product", "uuid-model", "Product", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        String packageName2 = namingRule.generatePackageName(testRecord2);
        System.out.println("Parent ID: uuid-model -> Package: " + packageName2);
        
        System.out.println("\n=== Adding Nodes Test ===");
        
        // Add package nodes manually
        System.out.println("Manually adding package nodes:");
        ASTNode modelPackage = treeBuilder.addPackageNodeManually("com.example.model");
        System.out.println("Added package: " + modelPackage.getName() + " -> ID: " + modelPackage.getId());
        
        ASTNode servicePackage = treeBuilder.addPackageNodeManually("com.example.service");
        System.out.println("Added package: " + servicePackage.getName() + " -> ID: " + servicePackage.getId());
        
        // Add class nodes via DatabaseRecord
        System.out.println("\nAdding class nodes via DatabaseRecord:");
        
        JGraphTTreeBuilder.DatabaseRecord userRecord = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-com-example-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        ASTNode userNode = treeBuilder.addClassNodeManually(userRecord);
        System.out.println("Added class: " + userNode.getName() + " -> Full path: " + userNode.getFullPath());
        
        JGraphTTreeBuilder.DatabaseRecord productRecord = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-product", "uuid-model", "Product", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        ASTNode productNode = treeBuilder.addClassNodeManually(productRecord);
        System.out.println("Added class: " + productNode.getName() + " -> Full path: " + productNode.getFullPath());
        
        // Print complete tree structure
        System.out.println("\n=== Complete Tree Structure ===");
        treeBuilder.printTreeStructure();
        
        // Print all nodes
        System.out.println("\n=== All Nodes ===");
        for (ASTNode node : treeBuilder.getAllNodes()) {
            System.out.println("Node: " + node.getName() + " (" + node.getType() + ") -> ID: " + node.getId());
        }
    }
}