package demo.jgrapht;

import demo.jgrapht.JGraphTTreeBuilder.DatabaseRecord;

/**
 * Package naming rule interface for generating package and class names
 */
public interface PackageNamingRule {
    /**
     * Generate class name from database record
     */
    String generateClassName(DatabaseRecord record);
    
    /**
     * Generate package name from database record
     */
    String generatePackageName(DatabaseRecord record);
}