package com.example.workflow.agent;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Agent执行结果
 */
public class AgentResult {
    
    private String agentId;
    private String agentName;
    private boolean success;
    private JsonNode output;
    private String errorMessage;
    private long executionTime;
    
    public AgentResult(String agentId, String agentName, boolean success, JsonNode output) {
        this.agentId = agentId;
        this.agentName = agentName;
        this.success = success;
        this.output = output;
        this.executionTime = System.currentTimeMillis();
    }
    
    public AgentResult(String agentId, String agentName, boolean success, String errorMessage) {
        this.agentId = agentId;
        this.agentName = agentName;
        this.success = success;
        this.errorMessage = errorMessage;
        this.executionTime = System.currentTimeMillis();
    }
    
    public String getAgentId() {
        return agentId;
    }
    
    public String getAgentName() {
        return agentName;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public JsonNode getOutput() {
        return output;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public long getExecutionTime() {
        return executionTime;
    }
    
    @Override
    public String toString() {
        return "AgentResult{" +
                "agentId='" + agentId + '\'' +
                ", agentName='" + agentName + '\'' +
                ", success=" + success +
                ", output=" + output +
                ", errorMessage='" + errorMessage + '\'' +
                ", executionTime=" + executionTime +
                '}';
    }
}

