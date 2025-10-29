package com.example.workflow.graph;

import com.example.workflow.agent.Agent;
import com.example.workflow.expression.LogicalExpression;

import java.util.ArrayList;
import java.util.List;

/**
 * 工作流节点
 */
public class WorkflowNode {
    
    private String id;
    private Agent agent;
    private List<String> dependencies; // 依赖的节点ID列表
    private LogicalExpression condition; // 执行条件
    
    public WorkflowNode(String id, Agent agent) {
        this.id = id;
        this.agent = agent;
        this.dependencies = new ArrayList<>();
    }
    
    public WorkflowNode(String id, Agent agent, LogicalExpression condition) {
        this.id = id;
        this.agent = agent;
        this.dependencies = new ArrayList<>();
        this.condition = condition;
    }
    
    public void addDependency(String nodeId) {
        if (!dependencies.contains(nodeId)) {
            dependencies.add(nodeId);
        }
    }
    
    public String getId() {
        return id;
    }
    
    public Agent getAgent() {
        return agent;
    }
    
    public List<String> getDependencies() {
        return dependencies;
    }
    
    public LogicalExpression getCondition() {
        return condition;
    }
    
    public void setCondition(LogicalExpression condition) {
        this.condition = condition;
    }
    
    @Override
    public String toString() {
        return "WorkflowNode{" +
                "id='" + id + '\'' +
                ", agent=" + agent.getName() +
                ", dependencies=" + dependencies +
                ", condition=" + (condition != null ? condition.getExpressionString() : "none") +
                '}';
    }
}

