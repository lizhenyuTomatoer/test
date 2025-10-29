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
 * Agent1: 数据预处理Agent
 * 功能：接收原始数据，进行处理并输出结构化数据
 */
public class Agent1 extends BaseAgent {
    
    private static final Logger logger = LoggerFactory.getLogger(Agent1.class);
    
    public Agent1() {
        super("agent1", "数据预处理Agent", 
              "负责对输入数据进行清洗和预处理");
    }
    
    @Override
    protected JsonNode executeInternal(JsonNode input, Map<String, AgentResult> context) throws Exception {
        logger.info("Agent1 开始处理数据");
        
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        
        // 获取输入数据
        String data = input.has("data") ? input.get("data").asText() : "无输入数据";
        
        // 模拟数据处理
        String processedData = processData(data);
        
        output.put("status", "success");
        output.put("processedData", processedData);
        output.put("timestamp", System.currentTimeMillis());
        output.put("agent", "Agent1");
        
        logger.info("Agent1 数据处理完成: {}", processedData);
        
        return output;
    }
    
    private String processData(String data) {
        // 模拟数据处理逻辑
        if (data == null || data.trim().isEmpty()) {
            return "空数据已过滤";
        }
        return "处理后的数据: " + data.toUpperCase();
    }
    
    @Override
    protected Function createInputFunction() {
        return new SimpleFunction("dataPreprocessInput", "数据预处理输入")
                .addParameter("data", "string", "要处理的原始数据", true);
    }
    
    @Override
    protected Function createOutputFunction() {
        return new SimpleFunction("dataPreprocessOutput", "数据预处理输出")
                .addParameter("status", "string", "处理状态", true)
                .addParameter("processedData", "string", "处理后的数据", true)
                .addParameter("timestamp", "number", "处理时间戳", true);
    }
}

