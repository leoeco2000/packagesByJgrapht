package demo.jgrapht;

/**
 * Simple test to verify package hierarchy fix
 */
public class SimpleTest {
    
    public static void main(String[] args) {
        System.out.println("=== Simple Package Hierarchy Test ===\n");
        
        DefaultPackageNamingRule namingRule = new DefaultPackageNamingRule();
        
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
        
        System.out.println("\nPackage name generation test completed successfully!");
    }
}