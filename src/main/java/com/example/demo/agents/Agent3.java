package com.example.demo.agents;

import com.example.workflow.agent.AgentResult;
import com.example.workflow.agent.BaseAgent;
import com.example.workflow.function.Function;
import com.example.workflow.function.SimpleFunction;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Agent3: 综合报告Agent
 * 功能：整合Agent1和Agent2的结果，生成综合报告
 */
public class Agent3 extends BaseAgent {
    
    private static final Logger logger = LoggerFactory.getLogger(Agent3.class);
    
    public Agent3() {
        super("agent3", "综合报告Agent", 
              "整合多个Agent的结果，生成综合报告");
    }
    
    @Override
    protected JsonNode executeInternal(JsonNode input, Map<String, AgentResult> context) throws Exception {
        logger.info("Agent3 开始生成综合报告");
        
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        
        // 从上下文中获取Agent1和Agent2的结果
        String agent1Result = "未找到Agent1结果";
        String agent2Result = "未找到Agent2结果";
        
        if (context.containsKey("agent1")) {
            AgentResult agent1 = context.get("agent1");
            if (agent1.isSuccess()) {
                JsonNode agent1Output = agent1.getOutput();
                if (agent1Output.has("processedData")) {
                    agent1Result = agent1Output.get("processedData").asText();
                }
            }
        }
        
        if (context.containsKey("agent2")) {
            AgentResult agent2 = context.get("agent2");
            if (agent2.isSuccess()) {
                JsonNode agent2Output = agent2.getOutput();
                if (agent2Output.has("analysisResult")) {
                    agent2Result = agent2Output.get("analysisResult").asText();
                }
            }
        }
        
        // 生成综合报告
        String report = generateReport(agent1Result, agent2Result);
        
        output.put("status", "success");
        output.put("report", report);
        output.put("agent1Result", agent1Result);
        output.put("agent2Result", agent2Result);
        output.put("timestamp", System.currentTimeMillis());
        output.put("agent", "Agent3");
        
        logger.info("Agent3 报告生成完成");
        logger.info("=== 综合报告 ===");
        logger.info(report);
        
        return output;
    }
    
    private String generateReport(String agent1Result, String agent2Result) {
        StringBuilder report = new StringBuilder();
        report.append("=== 综合报告 ===\n\n");
        report.append("数据预处理结果:\n").append(agent1Result).append("\n\n");
        report.append("数据分析结果:\n").append(agent2Result).append("\n\n");
        report.append("报告生成时间: ").append(System.currentTimeMillis()).append("\n");
        report.append("状态: 所有任务已完成");
        
        return report.toString();
    }
    
    @Override
    protected Function createInputFunction() {
        return new SimpleFunction("reportGenerationInput", "报告生成输入")
                .addParameter("context", "object", "上下文数据", false);
    }
    
    @Override
    protected Function createOutputFunction() {
        return new SimpleFunction("reportGenerationOutput", "报告生成输出")
                .addParameter("status", "string", "生成状态", true)
                .addParameter("report", "string", "综合报告", true)
                .addParameter("agent1Result", "string", "Agent1结果", true)
                .addParameter("agent2Result", "string", "Agent2结果", true);
    }
}

