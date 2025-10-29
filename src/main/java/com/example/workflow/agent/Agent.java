package com.example.workflow.agent;

import com.example.workflow.function.Function;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Agent接口，定义每个Agent的基本能力
 */
public interface Agent {
    
    /**
     * Agent的唯一标识
     */
    String getId();
    
    /**
     * Agent的名称
     */
    String getName();
    
    /**
     * Agent的描述
     */
    String getDescription();
    
    /**
     * 执行Agent，接收输入并返回输出
     * @param input 输入数据
     * @param context 上下文信息（来自其他Agent的结果）
     * @return 输出结果
     */
    CompletableFuture<AgentResult> execute(JsonNode input, Map<String, AgentResult> context);
    
    /**
     * 获取Agent的输入函数定义
     */
    Function getInputFunction();
    
    /**
     * 获取Agent的输出函数定义
     */
    Function getOutputFunction();
}

