package com.example.workflow.function;

/**
 * 函数参数定义
 */
public class FunctionParameter {
    
    private String name;
    private String type;
    private String description;
    private boolean required;
    
    public FunctionParameter(String name, String type, String description, boolean required) {
        this.name = name;
        this.type = type;
        this.description = description;
        this.required = required;
    }
    
    public String getName() {
        return name;
    }
    
    public String getType() {
        return type;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isRequired() {
        return required;
    }
    
    @Override
    public String toString() {
        return "FunctionParameter{" +
                "name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", description='" + description + '\'' +
                ", required=" + required +
                '}';
    }
}

