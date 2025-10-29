package com.example.workflow.expression;

import com.example.workflow.agent.AgentResult;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * OR表达式：至少一个Agent成功完成
 */
public class OrExpression implements LogicalExpression {
    
    private List<String> agentIds;
    
    public OrExpression(List<String> agentIds) {
        this.agentIds = agentIds;
    }
    
    public OrExpression(String... agentIds) {
        this.agentIds = Arrays.asList(agentIds);
    }
    
    @Override
    public boolean evaluate(Map<String, AgentResult> results, List<String> completedAgents) {
        if (agentIds == null || agentIds.isEmpty()) {
            return false;
        }
        
        // 至少一个Agent已完成且成功
        for (String agentId : agentIds) {
            if (completedAgents.contains(agentId)) {
                AgentResult result = results.get(agentId);
                if (result != null && result.isSuccess()) {
                    return true;
                }
            }
        }
        
        return false;
    }
    
    @Override
    public String getExpressionString() {
        return String.join(" OR ", agentIds);
    }
}

