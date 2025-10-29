package com.example.workflow.expression;

import com.example.workflow.agent.AgentResult;

import java.util.List;
import java.util.Map;

/**
 * 逻辑表达式接口 - 支持AND、OR、NOT逻辑
 */
public interface LogicalExpression {
    
    /**
     * 评估表达式是否满足
     * @param results 所有Agent的执行结果
     * @param completedAgents 已完成的Agent ID列表
     * @return 是否满足条件
     */
    boolean evaluate(Map<String, AgentResult> results, List<String> completedAgents);
    
    /**
     * 获取表达式字符串表示
     */
    String getExpressionString();
}

