package com.example.workflow.expression;

import com.example.workflow.agent.AgentResult;

import java.util.List;
import java.util.Map;

/**
 * NOT表达式：Agent未完成或失败
 */
public class NotExpression implements LogicalExpression {
    
    private String agentId;
    
    public NotExpression(String agentId) {
        this.agentId = agentId;
    }
    
    @Override
    public boolean evaluate(Map<String, AgentResult> results, List<String> completedAgents) {
        if (agentId == null) {
            return false;
        }
        
        // Agent未完成或失败
        if (!completedAgents.contains(agentId)) {
            return true;
        }
        
        AgentResult result = results.get(agentId);
        return result == null || !result.isSuccess();
    }
    
    @Override
    public String getExpressionString() {
        return "NOT " + agentId;
    }
}

