package com.hx.tool.policy;

import com.hx.tool.TreeNode;

import java.text.MessageFormat;
import java.util.List;

/**
 * 抛异常
 *
 * @author hx
 * @since 2025/11/15
 */
public class AbortPolicy<T,ID> implements ParentNotExistHandler<T,ID> {
    @Override
    public void execution(List<TreeNode<T>> rootNodes, TreeNode<T> currentNode, ID id, ID parentId) {
        throw new IllegalArgumentException(
                MessageFormat.format("Parent not exist, class={0}, id={1}, parentId={2}",
                        currentNode.getData().getClass().getName(), id, parentId)
        );
    }
}