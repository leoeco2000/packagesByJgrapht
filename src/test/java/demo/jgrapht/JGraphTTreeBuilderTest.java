package demo.jgrapht;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test class for JGraphTTreeBuilder
 */
class JGraphTTreeBuilderTest {
    
    private JGraphTTreeBuilder treeBuilder;
    private DefaultPackageNamingRule namingRule;
    
    @BeforeEach
    void setUp() {
        namingRule = new DefaultPackageNamingRule();
        treeBuilder = new JGraphTTreeBuilder(namingRule);
    }
    
    @Test
    void testAddPackageNodeManually() {
        // Test adding package node
        ASTNode packageNode = treeBuilder.addPackageNodeManually("com.example.model");
        
        assertNotNull(packageNode);
        assertEquals("com.example.model", packageNode.getName());
        Assertions.assertEquals(NodeType.SUB_PACKAGE, packageNode.getType());
        assertEquals("com.example.model", packageNode.getFullPath());
    }
    
    @Test
    void testAddClassNodeManually() {
        // First add a package
        treeBuilder.addPackageNodeManually("com.example.model");
        
        // Then add a class
        JGraphTTreeBuilder.DatabaseRecord record = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-com-example-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        
        ASTNode classNode = treeBuilder.addClassNodeManually(record);
        
        assertNotNull(classNode);
        assertEquals("User", classNode.getName());
        assertEquals(NodeType.CLASS, classNode.getType());
        assertEquals("com.example.model.User", classNode.getFullPath());
    }
    
    @Test
    void testGetParentChain() {
        // Create package hierarchy
        treeBuilder.addPackageNodeManually("com.example.model");
        
        // Add class
        JGraphTTreeBuilder.DatabaseRecord record = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-com-example-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        ASTNode classNode = treeBuilder.addClassNodeManually(record);
        
        // Get parent chain
        List<ASTNode> parentChain = treeBuilder.getParentChain("uuid-user");
        
        assertEquals(3, parentChain.size()); // class -> package -> root
        assertEquals("User", parentChain.get(0).getName());
        assertEquals("com.example.model", parentChain.get(1).getName());
        assertEquals("ROOT", parentChain.get(2).getName());
    }
    
    @Test
    void testFindNodeByParentId() {
        // Add package
        treeBuilder.addPackageNodeManually("com.example.model");
        
        // Add class
        JGraphTTreeBuilder.DatabaseRecord record = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-com-example-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        treeBuilder.addClassNodeManually(record);
        
        // Find node by parent ID
        ASTNode foundNode = treeBuilder.findNodeByParentId("uuid-com-example-model");
        
        assertNotNull(foundNode);
        assertEquals("User", foundNode.getName());
        assertEquals(NodeType.CLASS, foundNode.getType());
    }
    
    @Test
    void testGetAllNodes() {
        // Add some nodes
        treeBuilder.addPackageNodeManually("com.example.model");
        treeBuilder.addPackageNodeManually("com.example.service");
        
        JGraphTTreeBuilder.DatabaseRecord userRecord = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-com-example-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        treeBuilder.addClassNodeManually(userRecord);
        
        JGraphTTreeBuilder.DatabaseRecord productRecord = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-product", "uuid-com-example-model", "Product", 
            "{type: 'class', modifiers: ['public']}"
        );
        treeBuilder.addClassNodeManually(productRecord);
        
        // Get all nodes
        List<ASTNode> allNodes = treeBuilder.getAllNodes();
        
        assertEquals(5, allNodes.size()); // root + 2 packages + 2 classes
    }
    
    @Test
    void testGraphStructure() {
        // Test that JGraphT graph is properly built
        treeBuilder.addPackageNodeManually("com.example.model");
        
        JGraphTTreeBuilder.DatabaseRecord record = new JGraphTTreeBuilder.DatabaseRecord(
            "uuid-user", "uuid-com-example-model", "User", 
            "{type: 'class', modifiers: ['public']}"
        );
        treeBuilder.addClassNodeManually(record);
        
        // Check graph properties
        assertEquals(5, treeBuilder.getGraph().vertexSet().size());
        assertEquals(2, treeBuilder.getGraph().edgeSet().size());
    }
}