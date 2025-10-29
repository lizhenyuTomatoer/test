package com.example.workflow.expression;

import com.example.workflow.agent.AgentResult;

import java.util.List;
import java.util.Map;

/**
 * 单个Agent表达式
 */
public class SingleAgentExpression implements LogicalExpression {
    
    private String agentId;
    
    public SingleAgentExpression(String agentId) {
        this.agentId = agentId;
    }
    
    @Override
    public boolean evaluate(Map<String, AgentResult> results, List<String> completedAgents) {
        if (!completedAgents.contains(agentId)) {
            return false;
        }
        
        AgentResult result = results.get(agentId);
        return result != null && result.isSuccess();
    }
    
    @Override
    public String getExpressionString() {
        return agentId;
    }
}

