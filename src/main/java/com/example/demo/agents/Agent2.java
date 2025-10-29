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
 * Agent2: 数据分析Agent
 * 功能：分析数据并提供分析结果
 */
public class Agent2 extends BaseAgent {
    
    private static final Logger logger = LoggerFactory.getLogger(Agent2.class);
    
    public Agent2() {
        super("agent2", "数据分析Agent", 
              "负责分析数据并提供洞察");
    }
    
    @Override
    protected JsonNode executeInternal(JsonNode input, Map<String, AgentResult> context) throws Exception {
        logger.info("Agent2 开始分析数据");
        
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        
        // 获取输入数据
        String data = input.has("query") ? input.get("query").asText() : "无查询数据";
        
        // 模拟数据分析
        String analysisResult = analyzeData(data);
        
        output.put("status", "success");
        output.put("analysisResult", analysisResult);
        output.put("confidence", 0.85);
        output.put("timestamp", System.currentTimeMillis());
        output.put("agent", "Agent2");
        
        logger.info("Agent2 分析完成: {}", analysisResult);
        
        return output;
    }
    
    private String analyzeData(String query) {
        // 模拟数据分析逻辑
        if (query == null || query.trim().isEmpty()) {
            return "无法分析空数据";
        }
        return "分析结果: " + query + " 包含 " + query.length() + " 个字符";
    }
    
    @Override
    protected Function createInputFunction() {
        return new SimpleFunction("dataAnalysisInput", "数据分析输入")
                .addParameter("query", "string", "要分析的查询", true);
    }
    
    @Override
    protected Function createOutputFunction() {
        return new SimpleFunction("dataAnalysisOutput", "数据分析输出")
                .addParameter("status", "string", "分析状态", true)
                .addParameter("analysisResult", "string", "分析结果", true)
                .addParameter("confidence", "number", "置信度", true);
    }
}

