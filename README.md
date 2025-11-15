# 树结构数据处理相关工具包
## 提供方法：
### List转树结构
TreeBuilder.create().buildTree();
#### 测试代码
```java
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.hx.tool.policy.AbortPolicy;
import com.hx.tool.policy.DiscardPolicy;
import lombok.Data;
import lombok.experimental.Accessors;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class TreeBuilderTest {
    @Test
    public void testTree() {
        // 查询数据
        List<Org> list = getOrgList();

        // 1、创建自定义根规则的 TreeBuilder
        TreeBuilder<Org, Long> treeBuilder = TreeBuilder.create(
                Org::getId,
                Org::getParentId,
                // 自定义根节点的判断规则，不传则默认以parentId为空作为根节点
                o -> o.getParentId() == null || o.getParentId().intValue() == 0
        );

        // 2、List转Tree        
        // 2.1、parentId在list列表中不存在是的处理策略：不传参，默认作为根节点处理
        List<TreeNode<Org>> treeNodes1 = treeBuilder.buildTree(list);
        System.out.println("parentId不存在时作为根节点处理：\n" + JSONObject.toJSONString(treeNodes1, SerializerFeature.WriteMapNullValue));

        // 2.2、parentId在list列表中不存在是的处理策略：丢弃数据
        List<TreeNode<Org>> treeNodes2 = treeBuilder.buildTree(list, new DiscardPolicy<>());
        System.out.println("\n丢弃parentId不存在的节点：\n" + JSONObject.toJSONString(treeNodes2, SerializerFeature.WriteMapNullValue));

        // 2.3、parentId在list列表中不存在是的处理策略：抛异常
        List<TreeNode<Org>> treeNodes3 = treeBuilder.buildTree(list, new AbortPolicy<>());
    }

    private static List<Org> getOrgList() {
        Org org = new Org().setId(1L).setName("org1-根节点").setPath("path1").setParentId(0L);
        Org org1 = new Org().setId(2L).setName("org2").setPath("path2").setParentId(1L);
        Org org2 = new Org().setId(3L).setName("org3").setPath("path3").setParentId(2L);
        Org org3 = new Org().setId(4L).setName("org4").setPath("path4").setParentId(1L);
        Org org4 = new Org().setId(5L).setName("org5").setPath("path5").setParentId(4L);
        Org org5 = new Org().setId(6L).setName("org6").setPath("path6").setParentId(1L);
        Org org6 = new Org().setId(7L).setName("org7-多根节点测试").setPath("path7").setParentId(null);
        Org org7 = new Org().setId(8L).setName("org8").setPath("path8").setParentId(7L);
        Org org8 = new Org().setId(9L).setName("org9-parentId不存在测试").setPath("path9").setParentId(999L);

        List<Org> list = new ArrayList<>();
        list.add(org);
        list.add(org1);
        list.add(org2);
        list.add(org3);
        list.add(org4);
        list.add(org5);
        list.add(org6);
        list.add(org7);
        list.add(org8);
        return list;
    }

    @Data
    @Accessors(chain = true)
    public static class Org{
        private Long id;
        private String name;
        private String path;
        private Long parentId;
    }

}
```