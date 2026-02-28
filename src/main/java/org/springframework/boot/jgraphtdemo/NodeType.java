package org.springframework.boot.jgraphtdemo;

/**
 * Node type enumeration
 */
public enum NodeType {
    ROOT_PACKAGE,   // Root package
    SUB_PACKAGE,    // Sub package
    CLASS,          // Class
    INTERFACE,      // Interface
    ENUM,           // Enum
    ANNOTATION,     // Annotation
    MODULE,         // Module
    UNKNOWN         // Unknown type
}