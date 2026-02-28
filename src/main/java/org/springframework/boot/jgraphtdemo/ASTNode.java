package org.springframework.boot.jgraphtdemo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AST node class for representing nodes in a multi-tree
 */
public class ASTNode {
    /**
     * Node ID
     */
    private String id;
    
    /**
     * Node name
     */
    private String name;
    
    /**
     * Node type (package/class/method etc.)
     */
    private NodeType type;
    
    /**
     * Parent node reference
     */
    private ASTNode parent;
    
    /**
     * Child node list
     */
    private List<ASTNode> children;
    
    /**
     * Original information from parsing
     */
    private Object rawData;
    
    /**
     * Generated full path (package name/class name)
     */
    private String fullPath;

    /**
     * Metadata storage for additional node information
     */
    private Map<String, Object> metadata;
    
    /**
     * Constructor
     */
    public ASTNode(String id, String name, NodeType type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.children = new ArrayList<>();
        this.metadata = new HashMap<>();
    }
    
    /**
     * Constructor
     */
    public ASTNode(String id, String name, NodeType type, String fullPath) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.fullPath = fullPath;
        this.children = new ArrayList<>();
        this.metadata = new HashMap<>();
    }
    
    /**
     * Add child node
     */
    public void addChild(ASTNode child) {
        child.setParent(this);
        this.children.add(child);
    }
    
    /**
     * Get all ancestor nodes
     */
    public List<ASTNode> getAncestors() {
        List<ASTNode> ancestors = new ArrayList<>();
        ASTNode current = this.parent;
        while (current != null) {
            ancestors.add(current);
            current = current.getParent();
        }
        return ancestors;
    }
    
    /**
     * Get all descendant nodes
     */
    public List<ASTNode> getDescendants() {
        List<ASTNode> descendants = new ArrayList<>();
        getDescendantsRecursive(this, descendants);
        return descendants;
    }
    
    private void getDescendantsRecursive(ASTNode node, List<ASTNode> descendants) {
        for (ASTNode child : node.getChildren()) {
            descendants.add(child);
            getDescendantsRecursive(child, descendants);
        }
    }
    
    /**
     * Check if it's a root node
     */
    public boolean isRoot() {
        return parent == null;
    }
    
    /**
     * Check if it's a leaf node
     */
    public boolean isLeaf() {
        return children.isEmpty();
    }

    // Getter and Setter methods
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public NodeType getType() { return type; }
    public void setType(NodeType type) { this.type = type; }
    
    public ASTNode getParent() { return parent; }
    public void setParent(ASTNode parent) { this.parent = parent; }
    
    public List<ASTNode> getChildren() { return children; }
    public void setChildren(List<ASTNode> children) { this.children = children; }
    
    public Object getRawData() { return rawData; }
    public void setRawData(Object rawData) { this.rawData = rawData; }
    
    public String getFullPath() { return fullPath; }
    public void setFullPath(String fullPath) { this.fullPath = fullPath; }
    
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }

    @Override
    public String toString() {
        return String.format("ASTNode{id='%s', name='%s', type=%s, fullPath='%s'}", 
                id, name, type, fullPath);
    }
}