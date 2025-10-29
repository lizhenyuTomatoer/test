package com.example.workflow.expression;

import com.example.workflow.agent.AgentResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 复合表达式：支持组合多个逻辑表达式
 */
public class CompositeExpression implements LogicalExpression {
    
    private List<LogicalExpression> expressions;
    private String operator; // AND 或 OR
    
    public CompositeExpression(String operator) {
        this.operator = operator;
        this.expressions = new ArrayList<>();
    }
    
    public CompositeExpression add(LogicalExpression expression) {
        expressions.add(expression);
        return this;
    }
    
    @Override
    public boolean evaluate(Map<String, AgentResult> results, List<String> completedAgents) {
        if (expressions.isEmpty()) {
            return true;
        }
        
        if ("AND".equals(operator)) {
            for (LogicalExpression expr : expressions) {
                if (!expr.evaluate(results, completedAgents)) {
                    return false;
                }
            }
            return true;
        } else if ("OR".equals(operator)) {
            for (LogicalExpression expr : expressions) {
                if (expr.evaluate(results, completedAgents)) {
                    return true;
                }
            }
            return false;
        }
        
        return false;
    }
    
    @Override
    public String getExpressionString() {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < expressions.size(); i++) {
            if (i > 0) {
                sb.append(" ").append(operator).append(" ");
            }
            sb.append(expressions.get(i).getExpressionString());
        }
        sb.append(")");
        return sb.toString();
    }
}

