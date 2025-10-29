package com.example.workflow.graph;

import com.example.workflow.agent.Agent;
import com.example.workflow.expression.ExpressionFactory;
import com.example.workflow.expression.LogicalExpression;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作流图（DAG）管理器
 */
public class WorkflowGraph {
    
    private Map<String, WorkflowNode> nodes;
    private List<String> topologicalOrder;  // 拓扑排序结果
    
    public WorkflowGraph() {
        this.nodes = new HashMap<>();
        this.topologicalOrder = new ArrayList<>();
    }
    
    /**
     * 添加节点
     */
    public void addNode(String nodeId, Agent agent) {
        WorkflowNode node = new WorkflowNode(nodeId, agent);
        nodes.put(nodeId, node);
    }
    
    /**
     * 添加带条件的节点
     */
    public void addNode(String nodeId, Agent agent, LogicalExpression condition) {
        WorkflowNode node = new WorkflowNode(nodeId, agent, condition);
        nodes.put(nodeId, node);
    }
    
    /**
     * 添加边（依赖关系）
     */
    public void addEdge(String fromNodeId, String toNodeId) {
        WorkflowNode toNode = nodes.get(toNodeId);
        if (toNode != null) {
            toNode.addDependency(fromNodeId);
        }
    }
    
    /**
     * 批量添加边
     */
    public void addEdges(String fromNodeId, String... toNodeIds) {
        for (String toNodeId : toNodeIds) {
            addEdge(fromNodeId, toNodeId);
        }
    }
    
    /**
     * 设置节点的执行条件
     */
    public void setCondition(String nodeId, LogicalExpression condition) {
        WorkflowNode node = nodes.get(nodeId);
        if (node != null) {
            node.setCondition(condition);
        }
    }
    
    /**
     * 使用字符串表达式设置条件
     */
    public void setCondition(String nodeId, String expression) {
        LogicalExpression condition = ExpressionFactory.parse(expression);
        setCondition(nodeId, condition);
    }
    
    /**
     * 拓扑排序 - 计算节点执行顺序
     */
    public List<String> topologicalSort() {
        if (!topologicalOrder.isEmpty()) {
            return topologicalOrder;
        }
        
        Map<String, Integer> inDegree = new HashMap<>();
        List<String> result = new ArrayList<>();
        
        // 初始化入度
        for (String nodeId : nodes.keySet()) {
            inDegree.put(nodeId, 0);
        }
        
        // 计算入度
        for (WorkflowNode node : nodes.values()) {
            for (String dep : node.getDependencies()) {
                inDegree.put(node.getId(), inDegree.get(node.getId()) + 1);
            }
        }
        
        // Kahn算法
        List<String> queue = new ArrayList<>();
        for (String nodeId : inDegree.keySet()) {
            if (inDegree.get(nodeId) == 0) {
                queue.add(nodeId);
            }
        }
        
        while (!queue.isEmpty()) {
            String current = queue.remove(0);
            result.add(current);
            
            // 更新入度
            for (WorkflowNode node : nodes.values()) {
                if (node.getDependencies().contains(current)) {
                    inDegree.put(node.getId(), inDegree.get(node.getId()) - 1);
                    if (inDegree.get(node.getId()) == 0) {
                        queue.add(node.getId());
                    }
                }
            }
        }
        
        topologicalOrder = result;
        return result;
    }
    
    /**
     * 获取节点
     */
    public WorkflowNode getNode(String nodeId) {
        return nodes.get(nodeId);
    }
    
    /**
     * 获取所有节点
     */
    public Map<String, WorkflowNode> getNodes() {
        return nodes;
    }
    
    /**
     * 检查是否有环
     */
    public boolean hasCycle() {
        int[] colors = new int[nodes.size()];
        Map<String, Integer> nodeIndex = new HashMap<>();
        int index = 0;
        for (String nodeId : nodes.keySet()) {
            nodeIndex.put(nodeId, index++);
        }
        
        for (WorkflowNode node : nodes.values()) {
            int idx = nodeIndex.get(node.getId());
            if (colors[idx] == 0) {
                if (dfs(node, colors, nodeIndex)) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    private boolean dfs(WorkflowNode node, int[] colors, Map<String, Integer> nodeIndex) {
        int idx = nodeIndex.get(node.getId());
        colors[idx] = 1;  // 标记为访问中
        
        for (String depId : node.getDependencies()) {
            WorkflowNode depNode = nodes.get(depId);
            if (depNode != null) {
                int depIdx = nodeIndex.get(depId);
                if (colors[depIdx] == 1) {
                    return true;  // 发现环
                } else if (colors[depIdx] == 0) {
                    if (dfs(depNode, colors, nodeIndex)) {
                        return true;
                    }
                }
            }
        }
        
        colors[idx] = 2;  // 标记为已访问
        return false;
    }
}

