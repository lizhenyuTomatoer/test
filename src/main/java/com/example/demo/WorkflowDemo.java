package com.example.demo;

import com.example.demo.agents.Agent1;
import com.example.demo.agents.Agent2;
import com.example.demo.agents.Agent3;
import com.example.workflow.agent.Agent;
import com.example.workflow.agent.AgentResult;
import com.example.workflow.executor.WorkflowExecutor;
import com.example.workflow.expression.ExpressionFactory;
import com.example.workflow.graph.WorkflowGraph;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Workflow演示主类
 * 
 * 工作流设计：
 * 1. Agent1: 数据预处理
 * 2. Agent2: 数据分析
 * 3. Agent3: 综合报告（依赖于Agent1和Agent2）
 * 
 * 逻辑表达式：Agent1 AND Agent2 -> Agent3
 */
public class WorkflowDemo {
    
    private static final Logger logger = LoggerFactory.getLogger(WorkflowDemo.class);
    
    public static void main(String[] args) {
        logger.info("=== Agent Workflow 演示程序 ===");
        
        try {
            // 1. 创建工作流图
            WorkflowGraph graph = createWorkflowGraph();
            
            // 2. 打印拓扑排序
            logger.info("\n拓扑排序结果:");
            for (String nodeId : graph.topologicalSort()) {
                logger.info("  - {}", nodeId);
            }
            
            // 3. 准备输入数据
            JsonNode inputData = createInputData();
            logger.info("\n初始输入数据:");
            logger.info("  {}", inputData);
            
            // 4. 执行工作流
            WorkflowExecutor executor = new WorkflowExecutor(graph);
            executor.execute(inputData).thenRun(new Runnable() {
                @Override
                public void run() {
                    // 5. 打印结果
                    printResults(executor.getResults());
                }
            }).join();
            
            logger.info("\n=== 演示完成 ===");
            
        } catch (Exception e) {
            logger.error("执行失败", e);
        }
    }
    
    /**
     * 创建工作流图
     */
    private static WorkflowGraph createWorkflowGraph() {
        logger.info("\n创建Workflow Graph...");
        
        WorkflowGraph graph = new WorkflowGraph();
        
        // 添加三个Agent节点
        Agent agent1 = new Agent1();
        Agent agent2 = new Agent2();
        Agent agent3 = new Agent3();
        
        graph.addNode("agent1", agent1);
        graph.addNode("agent2", agent2);
        graph.addNode("agent3", agent3);
        
        // 设置Agent3的依赖关系
        graph.addEdge("agent1", "agent3");
        graph.addEdge("agent2", "agent3");
        
        // 设置Agent3的执行条件：Agent1 AND Agent2 都完成后才执行
        graph.setCondition("agent3", ExpressionFactory.and("agent1", "agent2"));
        
        logger.info("节点数: {}", graph.getNodes().size());
        logger.info("Agent3的依赖: {}", graph.getNode("agent3").getDependencies());
        logger.info("Agent3的条件: {}", graph.getNode("agent3").getCondition().getExpressionString());
        
        return graph;
    }
    
    /**
     * 创建输入数据
     */
    private static JsonNode createInputData() {
        ObjectMapper mapper = new ObjectMapper();
        
        // 为Agent1创建数据
        Map<String, Object> agent1Data = new HashMap<>();
        agent1Data.put("data", "示例原始数据 - 请问什么叫通义千问");

        // 为Agent2创建数据
        Map<String, Object> agent2Data = new HashMap<>();
        agent2Data.put("query", "需要分析的数据内容");

        // 组合输入
        Map<String, Object> input = new HashMap<>();
        input.put("agent1", agent1Data);
        input.put("agent2", agent2Data);
        
        return mapper.valueToTree(input);
    }
    
    /**
     * 打印执行结果
     */
    private static void printResults(Map<String, AgentResult> results) {
        logger.info("\n=== 执行结果 ===");
        
        for (Map.Entry<String, AgentResult> entry : results.entrySet()) {
            String agentId = entry.getKey();
            AgentResult result = entry.getValue();
            
            logger.info("\nAgent: {}", agentId);
            logger.info("  状态: {}", result.isSuccess() ? "成功" : "失败");
            logger.info("  时间: {}", result.getExecutionTime());
            
            if (result.isSuccess()) {
                logger.info("  输出: {}", result.getOutput());
            } else {
                logger.info("  错误: {}", result.getErrorMessage());
            }
        }
        
        // 特别打印Agent3的最终报告
        AgentResult agent3Result = results.get("agent3");
        if (agent3Result != null && agent3Result.isSuccess()) {
            JsonNode output = agent3Result.getOutput();
            if (output.has("report")) {
                logger.info("\n=== 最终综合报告 ===");
                logger.info(output.get("report").asText());
            }
        }
    }
}

