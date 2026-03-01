package demo.jgraphX;

import com.mxgraph.layout.hierarchical.mxHierarchicalLayout;
import com.mxgraph.layout.mxIGraphLayout;
import com.mxgraph.model.mxCell;
import com.mxgraph.model.mxGraphModel;
import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.util.mxPoint;
import com.mxgraph.util.mxRectangle;
import com.mxgraph.view.mxGraph;
import demo.jgrapht.ASTNode;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.jgrapht.Graph;
import org.jgrapht.ListenableGraph;
import org.jgrapht.event.GraphEdgeChangeEvent;
import org.jgrapht.event.GraphListener;
import org.jgrapht.event.GraphVertexChangeEvent;
import org.jgrapht.ext.JGraphXAdapter;
import org.jgrapht.graph.DefaultDirectedGraph;
import org.jgrapht.graph.DefaultEdge;

public class JGraphTToJGraphXUtil {

    public static void main(String[] args) {

        // ===== 1. 创建 JGraphT 图 =====
        Graph<String, DefaultEdge> graph =
                new DefaultDirectedGraph<>(DefaultEdge.class);

        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");

        graph.addEdge("A", "B");
        graph.addEdge("B", "C");

//        visilization(graph);
    }

    public static void visilizationAdapter(ListenableGraph<ASTNode, DefaultEdge> graph) {
        JGraphXAdapter<ASTNode, DefaultEdge> adapter =
            new JGraphXAdapter<>(graph) {

                @Override
                public String convertValueToString(Object cell) {

                    Object value = ((mxCell) cell).getValue();

                    // 控制边显示
                    if (value instanceof DefaultEdge edge) {

                        Object src = graph.getEdgeSource(edge);
                        Object tgt = graph.getEdgeTarget(edge);

                        return buildEdgeLabel(src, tgt);
                    }

                    // 控制节点显示
                    if (value instanceof ASTNode node) {
                        return node.getName();
                    }

                    return super.convertValueToString(cell);
                }
            };

        mxGraphModel model = (mxGraphModel) adapter.getModel();

        model.beginUpdate();
        try {
            for (ASTNode v : graph.vertexSet()) {

//                Object cell = adapter.getVertexToCellMap().get(v);
                mxCell cell = (mxCell) adapter.getVertexToCellMap().get(v);

//                adapter.getModel().setValue(cell,
//                    v.getType() + "\nline:" + v.getName());

                adapter.setCellStyle(
                    "fillColor=#FFD700;fontColor=#000000;",
                    new Object[]{cell}
                );

                adapter.getModel().setStyle(cell,
                    "shape=ellipse;fillColor=#87CEFA");

            }
        } finally {
            model.endUpdate();
        }

        mxIGraphLayout layout = new mxHierarchicalLayout(adapter);
        layout.execute(adapter.getDefaultParent());

        mxGraphComponent graphComponent = new mxGraphComponent(adapter);

        graph.addGraphListener(new GraphListener<>() {

            @Override
            public void vertexRemoved(GraphVertexChangeEvent<ASTNode> graphVertexChangeEvent) {

            }

            @Override
            public void edgeRemoved(
                GraphEdgeChangeEvent<ASTNode, DefaultEdge> graphEdgeChangeEvent) {

            }

            @Override
            public void vertexAdded(GraphVertexChangeEvent<ASTNode> e) {
                SwingUtilities.invokeLater(() -> {
                        layout.execute(adapter.getDefaultParent());
                        resetLayout(adapter, graphComponent);
                    }
                );
            }

            @Override
            public void edgeAdded(GraphEdgeChangeEvent<ASTNode, DefaultEdge> e) {
                SwingUtilities.invokeLater(() -> {
                        layout.execute(adapter.getDefaultParent());
                        resetLayout(adapter, graphComponent);
                    }
                );
            }
        });

        JFrame frame = new JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(graphComponent);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

//        resetLayout(adapter, graphComponent);
    }

    private static void resetLayout(JGraphXAdapter<ASTNode, DefaultEdge> adapter,
        mxGraphComponent graphComponent) {
        SwingUtilities.invokeLater(() -> {
//            // 关键：居中并缩放到可见
//            graphComponent.zoomAndCenter();
//            // 刚好铺满窗口
//            graphComponent.zoomTo(1.0, true);
//            graphComponent.scrollToCenter(true);
            // 获取图的边界
            mxRectangle bounds = adapter.getGraphBounds();

            double graphWidth = bounds.getWidth();
            double graphHeight = bounds.getHeight();

            double viewWidth = graphComponent.getViewport().getWidth();
            double viewHeight = graphComponent.getViewport().getHeight();

            double dx = (viewWidth - graphWidth) / 2 - bounds.getX();
            double dy = (viewHeight - graphHeight) / 2 - bounds.getY();

            adapter.getView().setTranslate(new mxPoint(dx, dy));
        });
    }

    private static String buildEdgeLabel(Object src, Object tgt) {

        if (src instanceof ASTNode s && tgt instanceof ASTNode t) {
            return "";   // 你自己定义
        }

        return "";
    }

    public static void visilization(Graph<ASTNode, DefaultEdge> graph) {
        // ===== 2. 创建 JGraphX 图 =====
        mxGraph mxGraph = new mxGraph();
        Object parent = mxGraph.getDefaultParent();

        mxGraph.getModel().beginUpdate();
        try {

            Map<Object, Object> vertexMap = new HashMap<>();

            // ===== 3. 添加顶点 =====
            int x = 20;
            for (Object v : graph.vertexSet()) {

                Object cell = mxGraph.insertVertex(
                    parent,
                    null,
                    v,
                    x, 20,
                    80, 30
                );

                vertexMap.put(v, cell);
                x += 120;
            }

            // ===== 4. 添加边 =====
            for (DefaultEdge e : graph.edgeSet()) {

                Object source = graph.getEdgeSource(e);
                Object target = graph.getEdgeTarget(e);

                mxGraph.insertEdge(
                    parent,
                    null,
                    "",
                    vertexMap.get(source),
                    vertexMap.get(target)
                );
            }

        } finally {
            mxGraph.getModel().endUpdate();
        }

        // ===== 5. 显示窗口 =====
        JFrame frame = new JFrame("JGraphT + JGraphX");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mxGraphComponent component = new mxGraphComponent(mxGraph);
        frame.getContentPane().add(component);

        frame.setSize(600, 400);
        frame.setVisible(true);
    }
}