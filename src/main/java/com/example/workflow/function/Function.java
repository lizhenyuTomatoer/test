package com.example.workflow.function;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

/**
 * 函数接口，定义输入/输出函数的规范
 */
public interface Function {
    
    /**
     * 函数名称
     */
    String getName();
    
    /**
     * 函数描述
     */
    String getDescription();
    
    /**
     * 获取参数列表
     */
    List<FunctionParameter> getParameters();
    
    /**
     * 验证输入数据
     */
    boolean validate(JsonNode input);
    
    /**
     * 解析输入数据
     */
    JsonNode parseInput(JsonNode input);
}

