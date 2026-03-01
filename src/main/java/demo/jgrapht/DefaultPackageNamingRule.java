package demo.jgrapht;

/**
 * Default package naming rule implementation
 */
public class DefaultPackageNamingRule implements PackageNamingRule {
    
    @Override
    public String generateClassName(JGraphTTreeBuilder.DatabaseRecord record) {
        // Simple class name generation - use original name
        return record.getOriginalName();
    }
    
    @Override
    public String generatePackageName(JGraphTTreeBuilder.DatabaseRecord record) {
        // Extract package name from parent ID
        // Assuming parentId is in format "uuid-packageName"
        String parentId = record.getParentId();
        if (parentId != null && parentId.startsWith(JGraphTTreeBuilder.UUID)) {
            String packageName = parentId.substring(JGraphTTreeBuilder.UUID.length())
                    .replace(JGraphTTreeBuilder.PACKAGE_REPLACEMENT, ".");
            
            // For proper package hierarchy, we need to ensure consistent package naming
            // If the package name is a simple name like "model", we should convert it 
            // to a proper package path to maintain hierarchy consistency
            if (!packageName.contains(".") && !packageName.equals("")) {
                // Convert simple package names to proper package paths
                return "com.example." + packageName;
            }
            
            return packageName;
        }
        
        // Default package if parent ID is not in expected format
        return "com.example.default";
    }
}