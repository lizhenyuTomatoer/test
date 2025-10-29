package com.example.workflow.agent;

import com.example.workflow.function.Function;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Agent基类，提供默认实现
 */
public abstract class BaseAgent implements Agent {
    
    protected Logger logger = LoggerFactory.getLogger(getClass());
    
    protected String id;
    protected String name;
    protected String description;
    protected Function inputFunction;
    protected Function outputFunction;
    protected ObjectMapper objectMapper;
    
    public BaseAgent(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.objectMapper = new ObjectMapper();
        this.inputFunction = createInputFunction();
        this.outputFunction = createOutputFunction();
    }
    
    @Override
    public String getId() {
        return id;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public String getDescription() {
        return description;
    }
    
    @Override
    public Function getInputFunction() {
        return inputFunction;
    }
    
    @Override
    public Function getOutputFunction() {
        return outputFunction;
    }
    
    @Override
    public CompletableFuture<AgentResult> execute(JsonNode input, Map<String, AgentResult> context) {
        logger.info("Agent {} 开始执行", name);
        
        // 验证输入
        if (!inputFunction.validate(input)) {
            logger.error("Agent {} 的输入验证失败", name);
            return CompletableFuture.completedFuture(
                new AgentResult(id, name, false, "输入验证失败"));
        }
        
        try {
            // 解析输入
            JsonNode parsedInput = inputFunction.parseInput(input);
            
            // 执行Agent的业务逻辑
            JsonNode output = executeInternal(parsedInput, context);
            
            logger.info("Agent {} 执行成功", name);
            return CompletableFuture.completedFuture(
                new AgentResult(id, name, true, output));
            
        } catch (Exception e) {
            logger.error("Agent {} 执行失败", name, e);
            return CompletableFuture.completedFuture(
                new AgentResult(id, name, false, e.getMessage()));
        }
    }
    
    /**
     * 子类实现具体的业务逻辑
     */
    protected abstract JsonNode executeInternal(JsonNode input, Map<String, AgentResult> context) throws Exception;
    
    /**
     * 创建输入函数定义
     */
    protected abstract Function createInputFunction();
    
    /**
     * 创建输出函数定义
     */
    protected abstract Function createOutputFunction();
}

