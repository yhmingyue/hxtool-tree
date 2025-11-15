package com.hx.tool;


import com.hx.tool.policy.AsRootNodePolicy;
import com.hx.tool.policy.ParentNotExistHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 泛型 List 转树结构工具类
 * 支持自定义 id、parentId的提取规则，以及根节点的判断规则，兼容任意实体类
 *
 * @param <T>  原始实体类型
 * @param <ID> 主键/父键数据类型（如 Long、String 等）
 * @author hx
 * @since 2025/11/15
 */
public class TreeBuilder<T, ID> {

    // 提取实体的 ID
    private final Function<T, ID> idExtractor;
    // 提取实体的 ParentId
    private final Function<T, ID> parentIdExtractor;
    // 根节点判断规则（默认 parentId 为 null 或空字符串）
    private final Predicate<T> rootPredicate;

    /**
     * 构造器（使用默认根节点规则：parentId == null 或空字符串）
     *
     * @param idExtractor       ID 提取函数（如 User::getId）
     * @param parentIdExtractor ParentId 提取函数（如 User::getParentId）
     */
    public TreeBuilder(Function<T, ID> idExtractor, Function<T, ID> parentIdExtractor) {
        this.idExtractor = idExtractor;
        this.parentIdExtractor = parentIdExtractor;
        // 默认根节点规则：parentId 为 null 或空字符串（适配 String 类型）
        this.rootPredicate = t -> {
            ID parentId = parentIdExtractor.apply(t);
            return parentId == null || (parentId instanceof String && ((String) parentId).trim().isEmpty());
        };
    }

    /**
     * 构造器（自定义根节点规则）
     *
     * @param idExtractor       ID 提取函数
     * @param parentIdExtractor ParentId 提取函数
     * @param rootPredicate     根节点判断条件（如 t -> 0L.equals(parentIdExtractor.apply(t))）
     */
    public TreeBuilder(Function<T, ID> idExtractor, Function<T, ID> parentIdExtractor, Predicate<T> rootPredicate) {
        this.idExtractor = idExtractor;
        this.parentIdExtractor = parentIdExtractor;
        this.rootPredicate = rootPredicate;
    }


    /**
     * 核心方法：List 转树结构
     *
     * @param sourceList 原始数据列表
     * @return 树结构根节点列表（可能多个根节点, 且parentId不存在时，视为根节点处理）
     */
    public List<TreeNode<T>> buildTree(List<T> sourceList) {
        return buildTree(sourceList, new AsRootNodePolicy<>());
    }

    /**
     * 核心方法：List 转树结构
     *
     * @param sourceList           原始数据列表
     * @param parentNotExistPolicy 非root节点，parentId不存在时的处理策略
     * @return 树结构根节点列表（可能多个根节点）
     */
    public List<TreeNode<T>> buildTree(List<T> sourceList, ParentNotExistHandler<T, ID> parentNotExistPolicy) {
        if (sourceList == null || sourceList.isEmpty()) {
            return Collections.emptyList();
        }

        // 1. 构建 ID -> 树节点的映射（O(n)）
        Map<ID, TreeNode<T>> nodeMap = sourceList.stream()
                .map(TreeNode::new)
                .collect(Collectors.toMap(
                        node -> idExtractor.apply(node.getData()),
                        node -> node,
                        (oldNode, newNode) -> oldNode // 处理重复 ID：保留第一个
                ));

        // 2. 构建父子关系（O(n)）
        List<TreeNode<T>> rootNodes = new ArrayList<>();
        for (TreeNode<T> node : nodeMap.values()) {
            T data = node.getData();
            ID parentId = parentIdExtractor.apply(data);

            // 判断是否为根节点
            if (rootPredicate.test(data)) {
                rootNodes.add(node);
            } else {
                // 找到父节点并添加为子节点
                TreeNode<T> parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    parentNode.getChildren().add(node);
                }
                // 若父节点不存在（非根节点且父节点未在列表中）
                else {
                    ID id = idExtractor.apply(data);
                    parentNotExistPolicy.execution(rootNodes, node, id, parentId);
                }
            }
        }

        return rootNodes;
    }

    // ------------------------------ 工具类静态工厂方法（简化调用）------------------------------

    /**
     * 静态工厂方法：创建默认根规则（parentId 为 null/空）的 TreeBuilder
     *
     * @param idExtractor       ID 提取器
     * @param parentIdExtractor ParentId 提取器
     * @param <T>               实体类型
     * @param <ID>              ID 类型
     * @return TreeBuilder 实例
     */
    public static <T, ID> TreeBuilder<T, ID> create(Function<T, ID> idExtractor, Function<T, ID> parentIdExtractor) {
        return new TreeBuilder<>(idExtractor, parentIdExtractor);
    }

    /**
     * 静态工厂方法：创建自定义根规则的 TreeBuilder
     *
     * @param idExtractor       ID 提取器
     * @param parentIdExtractor ParentId 提取器
     * @param rootPredicate     根节点判断规则
     * @param <T>               实体类型
     * @param <ID>              ID 类型
     * @return TreeBuilder 实例
     */
    public static <T, ID> TreeBuilder<T, ID> create(Function<T, ID> idExtractor, Function<T, ID> parentIdExtractor, Predicate<T> rootPredicate) {
        return new TreeBuilder<>(idExtractor, parentIdExtractor, rootPredicate);
    }
}
