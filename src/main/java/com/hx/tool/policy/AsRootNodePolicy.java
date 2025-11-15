package com.hx.tool.policy;


import com.hx.tool.TreeNode;

import java.util.List;

/**
 * 作为根节点处理
 *
 * @author hx
 * @since 2025/11/15
 */
public class AsRootNodePolicy<T,ID> implements ParentNotExistHandler<T,ID> {
    @Override
    public void execution(List<TreeNode<T>> rootNodes, TreeNode<T> currentNode, ID id, ID parentId) {
        rootNodes.add(currentNode);
    }
}