package demo.jgrapht;

import org.jgrapht.graph.DefaultEdge;

public class ASTEdge extends DefaultEdge {

    String relation;
    String type;

    public ASTEdge(String relation, String type) {
        this.relation = relation;
        this.type = type;
    }

    @Override
    public String toString() {
        return type + "(" + relation + ")";
    }
}