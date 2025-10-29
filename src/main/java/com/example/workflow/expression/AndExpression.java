package com.example.workflow.expression;

import com.example.workflow.agent.AgentResult;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * AND表达式：所有Agent都必须成功完成
 */
public class AndExpression implements LogicalExpression {
    
    private List<String> agentIds;
    
    public AndExpression(List<String> agentIds) {
        this.agentIds = agentIds;
    }
    
    public AndExpression(String... agentIds) {
        this.agentIds = Arrays.asList(agentIds);
    }
    
    @Override
    public boolean evaluate(Map<String, AgentResult> results, List<String> completedAgents) {
        if (agentIds == null || agentIds.isEmpty()) {
            return false;
        }
        
        // 检查所有Agent是否都已完成
        for (String agentId : agentIds) {
            if (!completedAgents.contains(agentId)) {
                return false;
            }
        }
        
        // 检查所有Agent是否都成功
        for (String agentId : agentIds) {
            AgentResult result = results.get(agentId);
            if (result == null || !result.isSuccess()) {
                return false;
            }
        }
        
        return true;
    }
    
    @Override
    public String getExpressionString() {
        return String.join(" AND ", agentIds);
    }
}

