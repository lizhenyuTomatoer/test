package com.example.workflow.expression;

import java.util.Arrays;

/**
 * 表达式工厂，用于创建各种逻辑表达式
 */
public class ExpressionFactory {
    
    /**
     * 创建AND表达式
     */
    public static LogicalExpression and(String... agentIds) {
        return new AndExpression(agentIds);
    }
    
    /**
     * 创建OR表达式
     */
    public static LogicalExpression or(String... agentIds) {
        return new OrExpression(agentIds);
    }
    
    /**
     * 创建NOT表达式
     */
    public static LogicalExpression not(String agentId) {
        return new NotExpression(agentId);
    }
    
    /**
     * 创建单个Agent表达式
     */
    public static LogicalExpression single(String agentId) {
        return new SingleAgentExpression(agentId);
    }
    
    /**
     * 创建复合表达式
     */
    public static CompositeExpression composite(String operator) {
        return new CompositeExpression(operator);
    }
    
    /**
     * 解析字符串表达式（简单实现）
     * 支持格式：agent1 AND agent2, agent1 OR agent2, NOT agent1
     */
    public static LogicalExpression parse(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("Expression cannot be null or empty");
        }
        
        expression = expression.trim();
        
        // 处理NOT表达式
        if (expression.startsWith("NOT ")) {
            String agentId = expression.substring(4).trim();
            return new NotExpression(agentId);
        }
        
        // 处理AND表达式
        if (expression.contains(" AND ")) {
            String[] parts = expression.split(" AND ");
            return new AndExpression(Arrays.asList(parts));
        }
        
        // 处理OR表达式
        if (expression.contains(" OR ")) {
            String[] parts = expression.split(" OR ");
            return new OrExpression(Arrays.asList(parts));
        }
        
        // 单个Agent
        return new SingleAgentExpression(expression);
    }
}

