package com.hx.tool;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

/**
 * 树节点包装类（用于存储原始实体 + 子节点列表）
 * 若不想用包装类，可让实体类自行维护子节点列表（需调整代码）
 *
 * @author hx
 * @since 2025/11/15
 */
@Getter
@ToString
public class TreeNode<T> {
    private final T data; // 原始实体数据

    @Setter
    private List<TreeNode<T>> children = new ArrayList<>(); // 子节点列表

    public TreeNode(T data) {
        this.data = data;
    }
}