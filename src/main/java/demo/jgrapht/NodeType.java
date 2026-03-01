package demo.jgrapht;

/**
 * Node type enumeration for AST nodes
 */
public enum NodeType {
    ROOT_PACKAGE,    // Root package node
    SUB_PACKAGE,     // Sub package node
    CLASS,           // Class node
    METHOD,          // Method node
    FIELD,          // Field node
    ANNOTATION,      // Annotation node
    INTERFACE,       // Interface node
    ENUM            // Enum node
}