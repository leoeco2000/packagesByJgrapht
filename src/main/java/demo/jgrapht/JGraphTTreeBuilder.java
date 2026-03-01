package demo.jgrapht;

import demo.jgraphX.JGraphTToJGraphXUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jgrapht.Graph;
import org.jgrapht.ListenableGraph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.DefaultListenableGraph;

/**
 * JGraphT-based tree builder - Complete implementation using JGraphT
 * Replaces ManualTreeBuilder with full JGraphT integration
 */
public class JGraphTTreeBuilder {

    public static final String UUID = "uuid-";
    public static final String ORIGINAL_PARENT_ID = "originalParentId";
    public static final String ORIGINAL_NAME = "originalName";
    public static final String ORIGINAL_UUID = "originalUuid";
    public static final String ROOT_ID = "root";
    public static final String ROOT_NAME = "ROOT";
    public static final String CURRENT_PACKAGE_DELIMITER = ".";
    public static final String PACKAGE_RAW_PATTS_REGEX = "\\.";
    public static final String PACKAGE_REPLACEMENT = "-";
    
    private final Graph<ASTNode, DefaultEdge> graph;
    private final Map<String, ASTNode> nodeMap;
    private final PackageNamingRule namingRule;
    private ASTNode rootNode;

    public JGraphTTreeBuilder(PackageNamingRule namingRule) {
        this(namingRule, false);
    }

    public JGraphTTreeBuilder(PackageNamingRule namingRule, Boolean isVisilized) {
//        this.graph = new DefaultDirectedGraph<>(DefaultEdge.class);
        this.graph = new DefaultListenableGraph<>(
                new DefaultDirectedGraph<>(DefaultEdge.class)
            );
//        ListenableGraph<String, DefaultEdge> graph =
//            new DefaultListenableGraph<>(
//                new DefaultDirectedGraph<>(DefaultEdge.class)
//            );
        this.nodeMap = new HashMap<>();
        this.namingRule = namingRule;
        
        // Automatically create root node
        this.rootNode = new ASTNode(ROOT_ID, ROOT_NAME, NodeType.ROOT_PACKAGE);
        this.rootNode.setFullPath("");
        this.nodeMap.put(rootNode.getId(), rootNode);

        if (isVisilized) {
            JGraphTToJGraphXUtil.visilizationAdapter(
                (ListenableGraph<ASTNode, DefaultEdge>) this.graph);
        }

        this.graph.addVertex(rootNode);
    }

    /**
     * Database record inner class
     */
    public static class DatabaseRecord {
        private final String uuid;
        private final String parentId;
        private final String originalName;
        private final Object rawData;
        
        public DatabaseRecord(String uuid, String parentId, String originalName, Object rawData) {
            this.uuid = uuid;
            this.parentId = parentId;
            this.originalName = originalName;
            this.rawData = rawData;
        }
        
        public String getUuid() { return uuid; }
        public String getParentId() { return parentId; }
        public String getOriginalName() { return originalName; }
        public Object getRawData() { return rawData; }
    }
    
    /**
     * Manually add package node
     */
    public ASTNode addPackageNodeManually(String packageName) {
        return findOrCreatePackageNode(packageName);
    }
    
    /**
     * Manually add package node with raw data
     */
    public ASTNode addPackageNodeManually(String packageName, String uuid, Object rawData) {
        ASTNode packageNode = findOrCreatePackageNode(packageName);
        packageNode.setRawData(rawData);
        packageNode.getMetadata().put("originalUuid", uuid);
        return packageNode;
    }
    
    /**
     * Manually add single class node (package nodes auto-created)
     */
    public ASTNode addClassNodeManually(DatabaseRecord record) {
        // Use rules to generate class and package names
        String className = namingRule.generateClassName(record);
        String packageName = namingRule.generatePackageName(record);

        // Create class node
        ASTNode classNode = new ASTNode(record.getUuid(), className, NodeType.CLASS);
        classNode.setRawData(record.getRawData());

        // Save original information to metadata
        classNode.getMetadata().put("originalParentId", record.getParentId());
        classNode.getMetadata().put("originalName", record.getOriginalName());

        // Auto create or find package node (relative to root)
        ASTNode packageNode = findOrCreatePackageNode(packageName);

        // Build parent-child relationship using JGraphT
        classNode.setParent(packageNode);
        graph.addVertex(classNode);
        graph.addEdge(packageNode, classNode);
        
        // Generate full path
        classNode.setFullPath(packageNode.getFullPath() + "." + classNode.getName());
        
        // Add to node mapping
        nodeMap.put(classNode.getId(), classNode);
        
        // Print parent chain
        printParentChain(classNode);
        
        return classNode;
    }
    
    /**
     * Find or create package node (auto-handle package hierarchy)
     */
    private ASTNode findOrCreatePackageNode(String packageName) {
        // Check if package node already exists
        ASTNode existingPackage = findPackageByName(packageName);
        if (existingPackage != null) {
            return existingPackage;
        }
        
        // Create new package node
        String packageId = UUID + packageName.replaceAll(PACKAGE_RAW_PATTS_REGEX, PACKAGE_REPLACEMENT);
        ASTNode packageNode = new ASTNode(packageId, packageName, NodeType.SUB_PACKAGE);
        packageNode.setFullPath(packageName);
        
        // Add to graph and mapping
        graph.addVertex(packageNode);
        nodeMap.put(packageNode.getId(), packageNode);
        
        // Determine parent package and build relationship
        String parentPackageName = getParentPackageName(packageName);
        ASTNode parentPackage;
        
        if (parentPackageName.isEmpty()) {
            // Root package
            parentPackage = rootNode;
        } else {
            // Recursively create parent packages
            parentPackage = findOrCreatePackageNode(parentPackageName);
        }
        
        // Build parent-child relationship using JGraphT
        packageNode.setParent(parentPackage);
        graph.addEdge(parentPackage, packageNode);
        
        return packageNode;
    }
    
    /**
     * Find package node by name
     */
    private ASTNode findPackageByName(String packageName) {
        return nodeMap.values().stream()
                .filter(node -> (node.getType() == NodeType.ROOT_PACKAGE || 
                               node.getType() == NodeType.SUB_PACKAGE) &&
                               node.getName().equals(packageName))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Get parent package name
     */
    private String getParentPackageName(String packageName) {
        int lastDotIndex = packageName.lastIndexOf(CURRENT_PACKAGE_DELIMITER);
        if (lastDotIndex == -1) {
            return "";
        }
        return packageName.substring(0, lastDotIndex);
    }
    
    /**
     * Print parent chain for a node
     */
    public void printParentChain(ASTNode node) {
        List<ASTNode> parents = getParentChain(node.getId());
        System.out.print("Parent chain for " + node.getName() + ": ");
        for (int i = parents.size() - 1; i >= 0; i--) {
            System.out.print(parents.get(i).getName());
            if (i > 0) {
                System.out.print(" ← ");
            }
        }
        System.out.println();
    }
    
    /**
     * Get parent chain for a node (using JGraphT)
     */
    public List<ASTNode> getParentChain(String nodeId) {
        ASTNode node = nodeMap.get(nodeId);
        if (node == null) {
            return Collections.emptyList();
        }
        
        List<ASTNode> parents = new ArrayList<>();
        ASTNode current = node;
        
        while (current != null) {
            parents.add(current);
            // Get parent using JGraphT incoming edges
            Set<DefaultEdge> incomingEdges = graph.incomingEdgesOf(current);
            if (incomingEdges.isEmpty()) {
                break;
            }
            DefaultEdge edge = incomingEdges.iterator().next();
            current = graph.getEdgeSource(edge);
        }
        
        return parents;
    }
    
    /**
     * Print node hierarchy with backtracking (using JGraphT)
     */
    public void printNodeHierarchy(ASTNode node, int parentLevels) {
        List<ASTNode> parents = getParentChain(node.getId());
        
        // Determine target parent node
        ASTNode targetParent;
        if (parentLevels <= 0) {
            targetParent = node;
            System.out.println("=== All children of " + node.getName() + " ===");
        } else if (parentLevels >= parents.size()) {
            targetParent = parents.get(parents.size() - 1);
            System.out.println("=== All children of root node " + targetParent.getName() + " ===");
        } else {
            int targetIndex = parents.size() - parentLevels - 1;
            targetParent = parents.get(targetIndex);
            System.out.println("=== All children of " + targetParent.getName() + " (backtrack " + parentLevels + " levels) ===");
        }
        
        // Print backtrack path
        System.out.print("Backtrack path: ");
        for (int i = parents.size() - 1; i >= 0; i--) {
            System.out.print(parents.get(i).getName());
            if (i > 0) {
                System.out.print(" ← ");
            }
        }
        System.out.println();
        
        // Print all children using JGraphT
        printAllChildren(targetParent, 0);
    }
    
    /**
     * Print all children of a node (maintaining package hierarchy)
     */
    public void printAllChildren(ASTNode node, int depth) {
        String indent = generateIndent(depth);
        
        // Get all outgoing edges (children)
        Set<DefaultEdge> outgoingEdges = graph.outgoingEdgesOf(node);
        
        // First, print all package children (maintain hierarchy)
        for (DefaultEdge edge : outgoingEdges) {
            ASTNode child = graph.getEdgeTarget(edge);
            if (child.getType() == NodeType.SUB_PACKAGE) {
                printNode(child, indent);
                // Recursively print children of this package
                printAllChildren(child, depth + 1);
            }
        }
        
        // Then, print all class children at this level
        for (DefaultEdge edge : outgoingEdges) {
            ASTNode child = graph.getEdgeTarget(edge);
            if (child.getType() == NodeType.CLASS) {
                printNode(child, indent);
            }
        }
    }
    
    /**
     * Calculate depth difference between two nodes
     */
    private int getDepthDifference(ASTNode parent, ASTNode child) {
        List<ASTNode> parentChain = getParentChain(parent.getId());
        List<ASTNode> childChain = getParentChain(child.getId());
        return childChain.size() - parentChain.size();
    }
    
    /**
     * Print single node with formatting
     */
    private void printNode(ASTNode node, String indent) {
        String typeIcon = getTypeIcon(node.getType());
        System.out.println(indent + typeIcon + " " + node.getName() + 
                         " (" + node.getType() + ")");
    }
    
    /**
     * Get icon for node type
     */
    private String getTypeIcon(NodeType type) {
        switch (type) {
            case ROOT_PACKAGE: return "🏠";
            case SUB_PACKAGE: return "📁";
            case CLASS: return "🔷";
            case METHOD: return "🔹";
            case FIELD: return "▪";
            case ANNOTATION: return "🔸";
            case INTERFACE: return "🔶";
            case ENUM: return "🔲";
            default: return "○";
        }
    }
    
    /**
     * Generate indent string
     */
    private String generateIndent(int depth) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }
        return sb.toString();
    }
    
    /**
     * Print complete tree structure
     */
    public void printTreeStructure() {
        System.out.println("=== Complete Tree Structure ===");
        printPackageHierarchy(rootNode, 0);
    }
    
    /**
     * Recursively print package hierarchy
     */
    private void printPackageHierarchy(ASTNode packageNode, int depth) {
        String indent = generateIndent(depth);
        printNode(packageNode, indent);
        
        Set<DefaultEdge> outgoingEdges = graph.outgoingEdgesOf(packageNode);
        
        // First, recursively print all sub-packages (maintain hierarchy)
        for (DefaultEdge edge : outgoingEdges) {
            ASTNode child = graph.getEdgeTarget(edge);
            if (child.getType() == NodeType.SUB_PACKAGE) {
                printPackageHierarchy(child, depth + 1);
            }
        }
        
        // Then, print all class children at this package level
        for (DefaultEdge edge : outgoingEdges) {
            ASTNode child = graph.getEdgeTarget(edge);
            if (child.getType() == NodeType.CLASS) {
                printNode(child, indent + "  ");
            }
        }
    }
    
    /**
     * Find node by parent ID
     */
    public ASTNode findNodeByParentId(String parentId) {
        return nodeMap.values().stream()
                .filter(node -> {
                    Object originalParentId = node.getMetadata().get("originalParentId");
                    return originalParentId != null && originalParentId.equals(parentId);
                })
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Get all nodes
     */
    public List<ASTNode> getAllNodes() {
        return new ArrayList<>(nodeMap.values());
    }
    
    /**
     * Get JGraphT graph instance
     */
    public Graph<ASTNode, DefaultEdge> getGraph() {
        return graph;
    }
    
    /**
     * Get root node
     */
    public ASTNode getRootNode() {
        return rootNode;
    }

    /**
     * Find target parent node by backtracking specified levels
     * @param node the starting node
     * @param parentLevels number of levels to backtrack (0 = current node, 1 = direct parent, etc.)
     * @return the target parent node
     */
    public ASTNode findTargetParent(ASTNode node, int parentLevels) {
        List<ASTNode> parents = getParentChain(node.getId());
        
        if (parentLevels <= 0) {
            return node; // Return current node
        } else if (parentLevels >= parents.size()) {
            return parents.get(parents.size() - 1); // Return root node
        } else {
            int targetIndex = parents.size() - parentLevels - 1;
            if (targetIndex < 0) targetIndex = 0;
            else if (targetIndex >= parents.size()) targetIndex = parents.size() - 1;
            return parents.get(targetIndex);
        }
    }

    /**
     * Print backtrack path from node to target parent
     * @param node the starting node
     * @param targetParent the target parent node
     */
    public void printBacktrackPath(ASTNode node, ASTNode targetParent) {
        List<ASTNode> parents = getParentChain(node.getId());
        
        // Find the target parent in the chain
        int targetIndex = -1;
        for (int i = 0; i < parents.size(); i++) {
            if (parents.get(i).equals(targetParent)) {
                targetIndex = i;
                break;
            }
        }
        
        if (targetIndex == -1) {
            System.out.println("Target parent not found in the parent chain of " + node.getName());
            return;
        }
        
        // Print the backtrack path
        System.out.print("回溯路径: ");
        for (int i = parents.size() - 1; i >= targetIndex; i--) {
            System.out.print(parents.get(i).getName());
            if (i > targetIndex) {
                System.out.print(" ← ");
            }
        }
        System.out.println();
        
        // Print all children of the target parent
        System.out.println("=== All children of " + targetParent.getName() + " ===");
        printAllChildren(targetParent, 0);
    }
}