package demo.jgraphAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.Data;

/**
 * 手动树构建器 - 支持逐个手动添加节点，包信息动态生成
 */
public class ManualTreeBuilder {

    public static final String UUID = "uuid-";
    public static final String ORIGINAL_PARENT_ID = "originalParentId";
    public static final String ORIGINAL_NAME = "originalName";
    public static final String ORIGINAL_UUID = "originalUuid";
    public static final String ROOT_ID = "root";
    public static final String ROOT_NAME = "ROOT";
    public static final String CURRENT_PACKAGE_DELIMITER = ".";
    public static final String PACKAGE_RAW_PARTS_REGEX = "\\.";
    public static final String PACKAGE_REPLACEMENT = "-";
    private final Map<String, ASTNode> nodeMap;
    private final Map<String, List<ASTNode>> childrenMap;
    private final PackageNamingRule namingRule;
    private ASTNode rootNode;
    
    public ManualTreeBuilder(PackageNamingRule namingRule) {
        this.nodeMap = new HashMap<>();
        this.childrenMap = new HashMap<>();
        this.namingRule = namingRule;
        
        // 自动创建根节点
        this.rootNode = new ASTNode(ROOT_ID, ROOT_NAME, NodeType.ROOT_PACKAGE);
        this.rootNode.setFullPath("");
        this.nodeMap.put(rootNode.getId(), rootNode);
    }
    
    /**
     * 手动添加package节点
     * @param packageName 完整包路径（如 "com.example.model"）
     */
    public ASTNode addPackageNodeManually(String packageName) {
        return findOrCreatePackageNode(packageName);
    }
    
    /**
     * 手动添加package节点（带原始数据）
     * @param packageName 完整包路径
     * @param uuid 原始UUID
     * @param rawData 原始数据
     */
    public ASTNode addPackageNodeManually(String packageName, String uuid, Object rawData) {
        ASTNode packageNode = findOrCreatePackageNode(packageName);
        
        // 设置原始数据
        packageNode.setRawData(rawData);
        packageNode.getMetadata().put(ORIGINAL_UUID, uuid);
        
        return packageNode;
    }
    
    /**
     * 手动添加单个class节点（包节点自动创建）
     */
    public ASTNode addClassNodeManually(DatabaseRecord record) {

        // 使用规则生成类名和包名
        String className = namingRule.generateClassName(record);
        String packageName = namingRule.generatePackageName(record);

        // 创建class节点
        ASTNode classNode = new ASTNode(record.getUuid(), className, NodeType.CLASS);
        classNode.setRawData(record.getRawData());

        // 保存原始信息到metadata
        classNode.getMetadata().put(ORIGINAL_PARENT_ID, record.getParentId());
        classNode.getMetadata().put(ORIGINAL_NAME, record.getOriginalName());

        // 自动创建或查找包节点（相对于根节点）
        ASTNode packageNode = findOrCreatePackageNode(packageName);

        // 建立父子关系
        classNode.setParent(packageNode);
        packageNode.addChild(classNode);
        childrenMap.computeIfAbsent(packageNode.getId(), k -> new ArrayList<>()).add(classNode);
        
        // 生成完整路径
        classNode.setFullPath(packageNode.getFullPath() + CURRENT_PACKAGE_DELIMITER + classNode.getName());
        
        // 添加到节点映射
        nodeMap.put(classNode.getId(), classNode);
        
        // 打印父节点链
        printParentChain(classNode);
        
        return classNode;
    }
    
    /**
     * 查找或创建包节点（自动处理包层级）
     */
    private ASTNode findOrCreatePackageNode(String packageName) {
        // 检查包节点是否已存在
        ASTNode existingPackage = findPackageByName(packageName);
        if (existingPackage != null) {
            return existingPackage;
        }
        
        // 创建包节点链（从根节点开始）
        String[] packageParts = packageName.split(PACKAGE_RAW_PARTS_REGEX);
        ASTNode currentParent = rootNode;
        ASTNode targetPackage = null;
        
        for (int i = 0; i < packageParts.length; i++) {
            String currentPackageName = String.join(
                CURRENT_PACKAGE_DELIMITER, Arrays.copyOfRange(packageParts, 0, i + 1));
            String packageId = UUID + currentPackageName.replace(CURRENT_PACKAGE_DELIMITER,
                PACKAGE_REPLACEMENT);
            
            // 检查当前层级的包是否已存在
            ASTNode existingSubPackage = findPackageByName(currentPackageName);
            if (existingSubPackage != null) {
                currentParent = existingSubPackage;
                if (i == packageParts.length - 1) {
                    targetPackage = existingSubPackage;
                }
                continue;
            }
            
            // 创建新的包节点
            NodeType packageType = (i == 0) ? NodeType.ROOT_PACKAGE : NodeType.SUB_PACKAGE;
            ASTNode packageNode = new ASTNode(packageId, packageParts[i], packageType);
            packageNode.setFullPath(currentPackageName);
            
            // 设置父节点（包节点之间建立双向关系）
            if (currentParent != null) {
                packageNode.setParent(currentParent);
                // 建立children关系（包节点之间）
                childrenMap.computeIfAbsent(currentParent.getId(), k -> new ArrayList<>()).add(packageNode);
            }
            
            // 添加到节点映射
            nodeMap.put(packageNode.getId(), packageNode);
            currentParent = packageNode;
            
            if (i == packageParts.length - 1) {
                targetPackage = packageNode;
            }
        }
        
        return targetPackage;
    }
    
    /**
     * 根据parentId查询节点
     */
    public ASTNode findNodeByParentId(String parentId) {
        return nodeMap.values().stream()
                .filter(node -> {
                    Object originalParentId = node.getMetadata().get(ORIGINAL_PARENT_ID);
                    return originalParentId != null && originalParentId.equals(parentId);
                })
                .findFirst()
                .orElse(null);
    }
    
    /**
     * 根据完整包路径查询包节点
     */
    public ASTNode findPackageByName(String fullPackagePath) {
        return nodeMap.values().stream()
                .filter(node -> (node.getType() == NodeType.ROOT_PACKAGE ||
                                node.getType() == NodeType.SUB_PACKAGE) &&
                               node.getFullPath().equals(fullPackagePath))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * 获取节点的所有父节点
     */
    public List<ASTNode> getParentChain(String nodeId) {
        List<ASTNode> parents = new ArrayList<>();
        ASTNode node = nodeMap.get(nodeId);
        
        if (node != null) {
            ASTNode current = node.getParent();
            while (current != null) {
                parents.add(current);
                current = current.getParent();
            }
        }
        
        return parents;
    }
    
    /**
     * 打印父节点链
     */
    private void printParentChain(ASTNode node) {
        List<ASTNode> parentChain = getParentChain(node.getId());
        System.out.println("父节点链: " +
            parentChain.stream()
                      .map(ASTNode::getName)
                      .collect(Collectors.joining(" -> ")));
    }
    
    /**
     * 打印当前添加节点的所有父节点（从高到低显示）
     */
    public void printAllParents(ASTNode node) {
        System.out.println("=== " + node.getName() + " 的所有父节点 ===");

        List<ASTNode> parents = getParentChain(node.getId());
        
        // 从高到低显示（根节点在最上面）
        for (int i = parents.size() - 1; i >= 0; i--) {
            ASTNode parent = parents.get(i);
            String indent = generateIndent(parents.size() - 1 - i);
            System.out.println(indent + "↳ " + parent.getName() +
                           " (" + parent.getType() + ", " + parent.getId() + ")");
        }
        
        if (parents.isEmpty()) {
            System.out.println("  无父节点");
        }
    }
    
    /**
     * 打印当前节点的N级父节点的所有子节点（向上回溯方式）
     * @param node 要查询的节点
     * @param parentLevels 从当前节点向上回溯的父节点层级数
     *                     - 0: 当前节点本身的所有子节点
     *                     - 1: 直接父节点的所有子节点
     *                     - 2: 祖父节点的所有子节点
     *                     - n: 向上n级父节点的所有子节点
     */
    public void printNodeHierarchy(ASTNode node, int parentLevels) {
        // Use separated method to find target parent node
        ASTNode targetParent = findTargetParent(node, parentLevels);
        
        // Display different titles based on backtrack level
        if (parentLevels <= 0) {
            System.out.println("=== All children of " + node.getName() + " ===");
        } else if (parentLevels >= getParentChain(node.getId()).size()) {
            System.out.println("=== All children of root node " + targetParent.getName() + " ===");
        } else {
            System.out.println("=== All children of " + targetParent.getName() + " (backtrack " + parentLevels + " levels) ===");
        }
        
        // Use separated method to print backtrack path
        printBacktrackPath(node, targetParent);
        
        // 打印目标父节点的所有子节点（包含package和class节点）
        printAllChildren(targetParent, 0);
    }
    
    /**
     * Find target parent node (upward backtracking)
     * @param node Current node
     * @param parentLevels Number of levels to backtrack upward
     * @return Target parent node
     */
    public ASTNode findTargetParent(
        ASTNode node, int parentLevels) {
        List<ASTNode> parents = getParentChain(node.getId());
        
        if (parentLevels <= 0) {
            return node;
        } else if (parentLevels > parents.size()) {
            return parents.get(parents.size());
        } else {
//            int targetIndex = parents.size() - parentLevels;
//            if (targetIndex < 0) targetIndex = 0;
//            else if (targetIndex >= parents.size()) targetIndex = parents.size() - 1;
            return parents.get(parentLevels-1);
        }
    }
    
    /**
     * 打印回溯路径
     * @param node 当前节点
     * @param targetParent 目标父节点
     */
    public void printBacktrackPath(
        ASTNode node, ASTNode targetParent) {
        List<ASTNode> parents = getParentChain(node.getId());
        
        System.out.print("回溯路径: ");
        for (int i = parents.size() - 1; i >= 0; i--) {
            ASTNode parent = parents.get(i);
            System.out.print(parent.getName());
            if (i > 0) {
                System.out.print(" ← ");
            }
        }
        System.out.println();
    }
    
    /**
     * 递归打印所有子节点
     */
    public void printAllChildren(ASTNode node, int depth) {
        List<ASTNode> children = childrenMap.getOrDefault(node.getId(), new ArrayList<>());
        children.sort(Comparator.comparing(ASTNode::getName));
        
        for (ASTNode child : children) {
            printNode(child, depth);

            // 递归打印子节点的子节点
            printAllChildren(child, depth + 1);
        }
    }
    
    /**
     * 获取所有节点列表（用于外部访问）
     */
    public List<ASTNode> getAllNodes() {
        return new ArrayList<>(nodeMap.values());
    }
    
    /**
     * 获取节点的所有子节点（用于JGraphT适配）
     */
    public List<ASTNode> getChildren(
        ASTNode node) {
        return childrenMap.getOrDefault(node.getId(), new ArrayList<>());
    }
    
    /**
     * 获取节点的父节点（用于JGraphT适配）
     */
    public ASTNode getParent(
        ASTNode node) {
        return node.getParent();
    }
    
    /**
     * 获取根节点（用于JGraphT适配）
     */
    public ASTNode getRootNode() {
        return rootNode;
    }

    /**
     * 打印完整树结构
     */
    public void printTreeStructure() {
        System.out.println("=== 完整树结构 ===");

        // 找到所有根包节点
        List<ASTNode> rootPackages = nodeMap.values().stream()
                .filter(node -> (node.getType() == NodeType.ROOT_PACKAGE || node.getType() == NodeType.SUB_PACKAGE) &&
                               node.getParent() == null)
                .sorted(Comparator.comparing(ASTNode::getName))
                .collect(Collectors.toList());

        ASTNode root = rootPackages.get(0);
        printNode(root, 0);

        printNodeHierarchy(root, 0);

//        for (ASTNode rootPackage : rootPackages) {
////            printPackageHierarchy(rootPackage, 0);
//            printNodeHierarchy(rootPackage, 0);
//        }
    }

    private void printNode(ASTNode root, int depth) {
        String indent = generateIndent(depth);
        String packageIcon = getNodeIcon(root.getType());

        System.out.println(indent + packageIcon + " " + root.getName() +
            " (" + root.getType() + ", " + root.getId() + ") -> " +
            root.getFullPath());
    }

    /**
     * 打印包层级结构（避免循环引用）
     */
    private void printPackageHierarchy(ASTNode packageNode, int depth) {
        printNode(packageNode, depth);

        // 打印当前包下的class节点
        List<ASTNode> classChildren = childrenMap.getOrDefault(packageNode.getId(), new ArrayList<>());
        classChildren.sort(Comparator.comparing(ASTNode::getName));
        
        for (ASTNode classNode : classChildren) {
            printNode(classNode, depth + 1);
        }
        
        // 递归打印子包（通过nodeMap查找，使用正确的父子关系过滤）
        List<ASTNode> subPackages = nodeMap.values().stream()
                .filter(node -> (node.getType() == NodeType.ROOT_PACKAGE || node.getType() == NodeType.SUB_PACKAGE) &&
                               node.getParent() != null && node.getParent().equals(packageNode))
                .sorted(Comparator.comparing(ASTNode::getName))
                .collect(Collectors.toList());
        
        for (ASTNode subPackage : subPackages) {
            printPackageHierarchy(subPackage, depth + 1);
        }
        System.out.println();
    }
    
    private void printNodeRecursive(ASTNode node, int depth) {
        printNode(node, depth);

        // 只打印class子节点（避免包节点循环）
        List<ASTNode> children = childrenMap.getOrDefault(node.getId(), new ArrayList<>());
        children.sort(Comparator.comparing(ASTNode::getName));
        
        for (ASTNode child : children) {
            // 只处理class节点
            if (child.getType() == NodeType.CLASS) {
                printNodeRecursive(child, depth + 1);
            }
        }
    }
    
    private String getNodeIcon(NodeType type) {
        switch (type) {
            case ROOT_PACKAGE: return "🌳";
            case SUB_PACKAGE: return "📦";
            case CLASS: return "📄";
            case INTERFACE: return "📋";
            case ENUM: return "🔢";
            case ANNOTATION: return "🏷️";
            default: return "❓";
        }
    }

    /**
     * 生成缩进字符串（替代String.repeat()方法）
     */
    private String generateIndent(int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append("  ");
        }
        return sb.toString();
    }

    /**
     * 数据库记录类
     */
    @Data
    public static class DatabaseRecord {
        private String uuid;
        private String parentId;
        private String originalName;
        private Object rawData;

        public DatabaseRecord() {
        }

        public DatabaseRecord(String uuid, String parentId, String originalName, Object rawData) {
            this.uuid = uuid;
            this.parentId = parentId;
            this.originalName = originalName;
            this.rawData = rawData;
        }

    }

    /**
     * 包命名规则接口（专注于class节点）
     */
    public interface PackageNamingRule {
        String generateClassName(DatabaseRecord record);
        String generatePackageName(DatabaseRecord record);
    }

}


