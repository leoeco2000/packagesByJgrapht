package demo.jgrapht;

/**
 * Debug class to understand package hierarchy issues
 */
public class PackageHierarchyDebug {
    
    public static void main(String[] args) {
        System.out.println("=== Package Hierarchy Debug ===\n");
        
        DefaultPackageNamingRule namingRule = new DefaultPackageNamingRule();
        
        // Test what package names are generated from different parent IDs
        System.out.println("Testing package name generation from parent IDs:");
        
        JGraphTTreeBuilder.DatabaseRecord record1 = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-com-example-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        String packageName1 = namingRule.generatePackageName(record1);
        System.out.println("Parent ID: uuid-com-example-model -> Package: " + packageName1);
        
        JGraphTTreeBuilder.DatabaseRecord record2 = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-product", "uuid-model", "Product", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        String packageName2 = namingRule.generatePackageName(record2);
        System.out.println("Parent ID: uuid-model -> Package: " + packageName2);
        
        System.out.println("\n=== Manual Package Creation Test ===");
        
        JGraphTTreeBuilder treeBuilder = new JGraphTTreeBuilder(namingRule);
        
        // Manually create packages to see the hierarchy
        System.out.println("Creating package 'com.example.model' manually:");
        ASTNode modelPackage = treeBuilder.addPackageNodeManually("com.example.model");
        System.out.println("Created: " + modelPackage.getName() + " -> ID: " + modelPackage.getId());
        
        System.out.println("\nCreating package 'model' manually:");
        ASTNode simpleModelPackage = treeBuilder.addPackageNodeManually("model");
        System.out.println("Created: " + simpleModelPackage.getName() + " -> ID: " + simpleModelPackage.getId());
        
        System.out.println("\n=== All Packages in Tree ===");
        for (ASTNode node : treeBuilder.getAllNodes()) {
            if (node.getType() == NodeType.SUB_PACKAGE || node.getType() == NodeType.ROOT_PACKAGE) {
                System.out.println("Package: " + node.getName() + " (" + node.getType() + ") -> ID: " + node.getId());
            }
        }
        
        System.out.println("\n=== Complete Tree Structure ===");
        treeBuilder.printTreeStructure();
    }
}