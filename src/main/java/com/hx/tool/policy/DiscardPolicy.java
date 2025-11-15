package com.hx.tool.policy;



import com.hx.tool.TreeNode;

import java.util.List;

/**
 * 丢弃数据
 *
 * @author hx
 * @since 2025/11/15
 */
public class DiscardPolicy<T,ID> implements ParentNotExistHandler<T,ID> {
    @Override
    public void execution(List<TreeNode<T>> rootNodes, TreeNode<T> currentNode, ID id, ID parentId) {
        // do nothing
    }
}