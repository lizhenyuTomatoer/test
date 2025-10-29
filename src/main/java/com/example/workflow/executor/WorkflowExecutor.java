package com.example.workflow.executor;

import com.example.workflow.agent.AgentResult;
import com.example.workflow.graph.WorkflowGraph;
import com.example.workflow.graph.WorkflowNode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 工作流执行器
 */
public class WorkflowExecutor {
    
    private static final Logger logger = LoggerFactory.getLogger(WorkflowExecutor.class);
    
    private WorkflowGraph graph;
    private Map<String, AgentResult> results;
    private Set<String> completedAgents;
    private ObjectMapper objectMapper;
    
    public WorkflowExecutor(WorkflowGraph graph) {
        this.graph = graph;
        this.results = new ConcurrentHashMap<>();
        this.completedAgents = ConcurrentHashMap.newKeySet();
        this.objectMapper = new ObjectMapper();
        
        // 检查是否有环
        if (graph.hasCycle()) {
            throw new IllegalStateException("工作流图包含环，无法执行");
        }
    }
    
    /**
     * 执行工作流
     */
    public CompletableFuture<Map<String, AgentResult>> execute(JsonNode initialInput) {
        logger.info("开始执行工作流...");
        
        // 获取拓扑排序
        List<String> order = graph.topologicalSort();
        logger.info("执行顺序: {}", order);
        
        // 按拓扑顺序执行
        CompletableFuture<Void> chain = CompletableFuture.completedFuture(null);
        
        for (String nodeId : order) {
            chain = chain.thenCompose(v -> executeNode(nodeId, initialInput));
        }
        
        return chain.thenApply(v -> results)
            .whenComplete((r, e) -> {
                if (e != null) {
                    logger.error("工作流执行失败", e);
                } else {
                    logger.info("工作流执行完成，共执行 {} 个Agent", results.size());
                }
            });
    }
    
    /**
     * 执行单个节点
     */
    private CompletableFuture<Void> executeNode(String nodeId, JsonNode initialInput) {
        WorkflowNode node = graph.getNode(nodeId);
        
        // 检查依赖是否满足
        if (!checkDependencies(node)) {
            logger.warn("节点 {} 的依赖未满足，跳过执行", nodeId);
            return CompletableFuture.completedFuture(null);
        }
        
        // 检查执行条件
        if (!checkCondition(node)) {
            logger.warn("节点 {} 的执行条件未满足，跳过执行", nodeId);
            return CompletableFuture.completedFuture(null);
        }
        
        logger.info("执行节点: {}", nodeId);
        
        // 获取节点输入
        JsonNode nodeInput = getNodeInput(initialInput, nodeId);
        
        // 执行Agent
        return node.getAgent()
            .execute(nodeInput, getCompletedResults())
            .thenAccept(result -> {
                results.put(nodeId, result);
                completedAgents.add(nodeId);
                
                if (result.isSuccess()) {
                    logger.info("节点 {} 执行成功", nodeId);
                } else {
                    logger.error("节点 {} 执行失败: {}", nodeId, result.getErrorMessage());
                }
            });
    }
    
    /**
     * 获取节点输入
     */
    private JsonNode getNodeInput(JsonNode initialInput, String nodeId) {
        if (initialInput == null) {
            return objectMapper.createObjectNode();
        }
        
        JsonNode node = initialInput.get(nodeId);
        return node == null ? objectMapper.createObjectNode() : node;
    }
    
    /**
     * 检查节点的依赖是否满足
     */
    private boolean checkDependencies(WorkflowNode node) {
        List<String> dependencies = node.getDependencies();
        if (dependencies.isEmpty()) {
            return true;
        }
        
        for (String depId : dependencies) {
            if (!completedAgents.contains(depId)) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * 检查节点的执行条件是否满足
     */
    private boolean checkCondition(WorkflowNode node) {
        if (node.getCondition() == null) {
            return true;
        }
        
        return node.getCondition().evaluate(results, new ArrayList<>(completedAgents));
    }
    
    /**
     * 获取已完成的Agent结果
     */
    private Map<String, AgentResult> getCompletedResults() {
        return results.entrySet().stream()
            .filter(e -> completedAgents.contains(e.getKey()))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
    
    /**
     * 获取执行结果
     */
    public Map<String, AgentResult> getResults() {
        return new HashMap<>(results);
    }
}

