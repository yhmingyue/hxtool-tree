package com.hx.tool.policy;



import com.hx.tool.TreeNode;

import java.util.List;

/**
 * 非root节点，parentId不存在时的处理策略
 *
 * @author hx
 * @since 2025/11/15
 */
public interface ParentNotExistHandler<T,ID> {
    void execution(List<TreeNode<T>> rootNodes, TreeNode<T> currentNode, ID id, ID parentId);
}