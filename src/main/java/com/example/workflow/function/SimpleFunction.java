package com.example.workflow.function;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

/**
 * 简单函数实现
 */
public class SimpleFunction implements Function {
    
    private String name;
    private String description;
    private List<FunctionParameter> parameters;
    
    public SimpleFunction(String name, String description) {
        this.name = name;
        this.description = description;
        this.parameters = new ArrayList<>();
    }
    
    public SimpleFunction addParameter(String name, String type, String description, boolean required) {
        parameters.add(new FunctionParameter(name, type, description, required));
        return this;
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
    public List<FunctionParameter> getParameters() {
        return parameters;
    }
    
    @Override
    public boolean validate(JsonNode input) {
        if (input == null) {
            return false;
        }
        
        // 检查必需参数
        for (FunctionParameter param : parameters) {
            if (param.isRequired() && !input.has(param.getName())) {
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    public JsonNode parseInput(JsonNode input) {
        return input;
    }
}

