package demo.jgraphAdapter;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.traverse.BreadthFirstIterator;
import org.jgrapht.traverse.DepthFirstIterator;

/**
 * JGraphT适配器 - 最低成本兼容方案
 * 包装ManualTreeBuilder，提供JGraphT接口
 */
public class JGraphTAdapter {
    
    private final ManualTreeBuilder treeBuilder;
    private Graph<ASTNode, DefaultEdge> graph;
    
    public JGraphTAdapter(ManualTreeBuilder treeBuilder) {
        this.treeBuilder = treeBuilder;
        this.graph = buildGraphFromTree();
    }
    
    /**
     * 从树构建器构建JGraphT图
     */
    private Graph<ASTNode, DefaultEdge> buildGraphFromTree() {
        Graph<ASTNode, DefaultEdge> directedGraph =
            new DefaultDirectedGraph<>(DefaultEdge.class);
        
        // 添加所有节点
        for (ASTNode node : treeBuilder.getAllNodes()) {
            directedGraph.addVertex(node);
        }
        
        // 添加所有边（父子关系）
        for (ASTNode node : treeBuilder.getAllNodes()) {
            ASTNode parent = treeBuilder.getParent(node);
            if (parent != null && directedGraph.containsVertex(parent)) {
                directedGraph.addEdge(parent, node);
            }
        }
        
        return directedGraph;
    }
    
    /**
     * 获取JGraphT图实例
     */
    public Graph<ASTNode, DefaultEdge> getGraph() {
        return graph;
    }
    
    /**
     * BFS遍历（使用JGraphT）
     */
    public Iterator<ASTNode> breadthFirstTraversal(ASTNode startNode) {
        return new BreadthFirstIterator<>(graph, startNode);
    }
    
    /**
     * DFS遍历（使用JGraphT）
     */
    public Iterator<ASTNode> depthFirstTraversal(ASTNode startNode) {
        return new DepthFirstIterator<>(graph, startNode);
    }
    
    /**
     * 查找两个节点间的路径（使用JGraphT算法）
     */
    public List<ASTNode> findPath(ASTNode source, ASTNode target) {
        // 这里可以集成JGraphT的路径查找算法
        // 需要根据实际需求选择合适的算法
        return new ArrayList<>();
    }
    
    /**
     * 获取节点的入度（父节点数量）
     */
    public int getInDegree(ASTNode node) {
        return graph.inDegreeOf(node);
    }
    
    /**
     * 获取节点的出度（子节点数量）
     */
    public int getOutDegree(ASTNode node) {
        return graph.outDegreeOf(node);
    }
    
    /**
     * 获取节点的所有父节点（使用JGraphT）
     */
    public List<ASTNode> getIncomingNodes(ASTNode node) {
        return graph.incomingEdgesOf(node).stream()
                .map(graph::getEdgeSource)
                .collect(Collectors.toList());
    }
    
    /**
     * 获取节点的所有子节点（使用JGraphT）
     */
    public List<ASTNode> getOutgoingNodes(ASTNode node) {
        return graph.outgoingEdgesOf(node).stream()
                .map(graph::getEdgeTarget)
                .collect(Collectors.toList());
    }
    
    /**
     * 检查图中是否包含某个节点
     */
    public boolean containsNode(ASTNode node) {
        return graph.containsVertex(node);
    }
    
    /**
     * 检查两个节点间是否存在边
     */
    public boolean hasEdge(ASTNode source, ASTNode target) {
        return graph.containsEdge(source, target);
    }
    
    /**
     * 获取所有节点
     */
    public List<ASTNode> getAllNodes() {
        return new ArrayList<>(graph.vertexSet());
    }
    
    /**
     * 获取节点的度（入度+出度）
     */
    public int getNodeDegree(ASTNode node) {
        return graph.degreeOf(node);
    }
}