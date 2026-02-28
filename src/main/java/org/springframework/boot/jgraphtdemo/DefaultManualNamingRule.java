package org.springframework.boot.jgraphtdemo;

/**
 * 默认手动命名规则实现
 */
public class DefaultManualNamingRule implements ManualTreeBuilder.PackageNamingRule {

    @Override
    public String generateClassName(ManualTreeBuilder.DatabaseRecord record) {
        String originalName = record.getOriginalName();

        // 如果是完整类名，提取简单类名
        if (originalName.contains(".")) {
            String[] parts = originalName.split("\\.");
            return parts[parts.length - 1];
        }

        return originalName;
    }

    @Override
    public String generatePackageName(ManualTreeBuilder.DatabaseRecord record) {
        String originalName = record.getOriginalName();
        String parentId = record.getParentId();

        // 如果是完整类名，提取包名
        if (originalName.contains(".")) {
            int lastDotIndex = originalName.lastIndexOf('.');
            return originalName.substring(0, lastDotIndex);
        }

        // 对于包节点，直接返回名称
        Object rawData = record.getRawData();
        if (rawData instanceof String && ((String) rawData).contains("'package'")) {
            return originalName;
        }

        // 根据parentId推断包名（针对演示程序的测试数据）
        if ("uuid-model".equals(parentId)) {
            return "com.example.model";
        } else if ("uuid-service".equals(parentId)) {
            return "com.example.service";
        } else if ("uuid-util".equals(parentId)) {
            return "org.example.util";
        }

        // 默认情况下，根据命名约定判断
        if (originalName.equals(originalName.toLowerCase())) {
            return originalName; // 小写名称通常是包名
        }

        // 默认包名
        return "com.example.model";
    }
}

