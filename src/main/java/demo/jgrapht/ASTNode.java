package demo.jgrapht;

import java.util.HashMap;
import java.util.Map;

/**
 * AST node class for representing nodes in a multi-tree using JGraphT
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
     * Generated full path (package name/class name)
     */
    private String fullPath;

    /**
     * Original information from parsing
     */
    private Object rawData;

    /**
     * Metadata storage for additional node information
     */
    private Map<String, Object> metadata;

    public ASTNode(String id, String name, NodeType type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.metadata = new HashMap<>();
    }

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public NodeType getType() { return type; }
    public void setType(NodeType type) { this.type = type; }
    
    public ASTNode getParent() { return parent; }
    public void setParent(ASTNode parent) { this.parent = parent; }
    
    public String getFullPath() { return fullPath; }
    public void setFullPath(String fullPath) { this.fullPath = fullPath; }
    
    public Object getRawData() { return rawData; }
    public void setRawData(Object rawData) { this.rawData = rawData; }
    
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }

    @Override
    public String toString() {
        return "ASTNode{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", fullPath='" + fullPath + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ASTNode astNode = (ASTNode) o;
        return id.equals(astNode.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}