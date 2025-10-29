# Agent Workflow Orchestrator

一个基于Java的Agent工作流编排系统，支持DAG（有向无环图）调度和逻辑表达式控制。

## 项目简介

本项目实现了一个完整的Agent工作流管理系统，可以：
- 管理多个Agent的执行顺序
- 使用DAG进行依赖管理
- 支持AND、OR、NOT逻辑表达式
- 自动进行拓扑排序
- 异步执行Agent任务
- 上下文传递和结果聚合

## 核心特性

### 1. DAG工作流编排
- 支持复杂的依赖关系定义
- 自动拓扑排序确定执行顺序
- 环检测防止死锁

### 2. 逻辑表达式
- **AND**: 所有指定Agent必须成功完成
- **OR**: 至少一个Agent成功完成
- **NOT**: Agent未完成或失败

### 3. Agent设计
- 每个Agent专注于单一职责
- 支持Input/Output Function定义
- 自动参数验证
- 异步执行支持

### 4. 上下文传递
- Agent结果自动传递给依赖节点
- 支持复杂数据结构（JSON）
- 完整的执行历史记录

## 项目结构

```
src/main/java/com/example/
├── workflow/
│   ├── agent/              # Agent核心接口和基类
│   │   ├── Agent.java
│   │   ├── AgentResult.java
│   │   └── BaseAgent.java
│   ├── expression/         # 逻辑表达式
│   │   ├── LogicalExpression.java
│   │   ├── AndExpression.java
│   │   ├── OrExpression.java
│   │   ├── NotExpression.java
│   │   ├── SingleAgentExpression.java
│   │   ├── CompositeExpression.java
│   │   └── ExpressionFactory.java
│   ├── function/           # 函数定义
│   │   ├── Function.java
│   │   ├── FunctionParameter.java
│   │   └── SimpleFunction.java
│   ├── graph/              # DAG图管理
│   │   ├── WorkflowGraph.java
│   │   └── WorkflowNode.java
│   └── executor/           # 工作流执行器
│       └── WorkflowExecutor.java
└── demo/
    ├── agents/             # 示例Agent实现
    │   ├── Agent1.java     # 数据预处理Agent
    │   ├── Agent2.java     # 数据分析Agent
    │   └── Agent3.java     # 综合报告Agent
    └── WorkflowDemo.java   # 演示程序
```

## 快速开始

### 环境要求
- Java 8+
- Maven 3.x

### 编译项目
```bash
mvn clean compile
```

### 运行演示
```bash
mvn exec:java -Dexec.mainClass="com.example.demo.WorkflowDemo"
```

## 使用示例

### 1. 创建Agent

```java
public class MyAgent extends BaseAgent {
    public MyAgent() {
        super("myAgent", "我的Agent", "Agent描述");
    }
    
    @Override
    protected JsonNode executeInternal(JsonNode input, Map<String, AgentResult> context) {
        // 实现Agent逻辑
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode output = mapper.createObjectNode();
        output.put("result", "处理结果");
        return output;
    }
    
    @Override
    protected Function createInputFunction() {
        return new SimpleFunction("myInput", "输入描述")
            .addParameter("data", "string", "数据", true);
    }
    
    @Override
    protected Function createOutputFunction() {
        return new SimpleFunction("myOutput", "输出描述")
            .addParameter("result", "string", "结果", true);
    }
}
```

### 2. 构建工作流

```java
// 创建工作流图
WorkflowGraph graph = new WorkflowGraph();

// 添加Agent节点
graph.addNode("agent1", new Agent1());
graph.addNode("agent2", new Agent2());
graph.addNode("agent3", new Agent3());

// 设置依赖关系
graph.addEdge("agent1", "agent3");
graph.addEdge("agent2", "agent3");

// 设置执行条件：Agent1 AND Agent2 都完成后才执行Agent3
graph.setCondition("agent3", ExpressionFactory.and("agent1", "agent2"));
```

### 3. 执行工作流

```java
// 创建执行器
WorkflowExecutor executor = new WorkflowExecutor(graph);

// 准备输入数据
ObjectMapper mapper = new ObjectMapper();
Map<String, Object> input = new HashMap<>();
input.put("agent1", Collections.singletonMap("data", "输入数据"));

// 执行工作流
executor.execute(mapper.valueToTree(input))
    .thenRun(() -> {
        Map<String, AgentResult> results = executor.getResults();
        // 处理结果
    })
    .join();
```

## 工作流示例

本项目包含一个完整的示例工作流：

```
Agent1 (数据预处理)  ──┐
                      ├──> Agent3 (综合报告)
Agent2 (数据分析)    ──┘
```

**执行逻辑**：
1. Agent1和Agent2并行执行
2. 当Agent1 AND Agent2都成功完成后
3. Agent3开始执行，整合两者的结果
4. 生成最终综合报告

## 逻辑表达式详解

### AND表达式
```java
// Agent1和Agent2都必须成功
ExpressionFactory.and("agent1", "agent2")
```

### OR表达式
```java
// Agent1或Agent2至少一个成功
ExpressionFactory.or("agent1", "agent2")
```

### NOT表达式
```java
// Agent1未完成或失败
ExpressionFactory.not("agent1")
```

### 复合表达式
```java
// (Agent1 AND Agent2) OR Agent3
CompositeExpression expr = ExpressionFactory.composite("OR");
expr.add(ExpressionFactory.and("agent1", "agent2"));
expr.add(ExpressionFactory.single("agent3"));
```

## 技术栈

- **Java 8**: 核心语言
- **Maven**: 项目管理
- **Jackson**: JSON处理
- **SLF4J + Logback**: 日志框架
- **CompletableFuture**: 异步编程

## 架构设计

### DAG调度
使用Kahn算法进行拓扑排序，确保：
- 依赖关系正确执行
- 无环检测
- 最优执行顺序

### 异步执行
使用CompletableFuture实现：
- 非阻塞执行
- 链式调用
- 异常处理

### 上下文管理
- 线程安全的结果存储
- 自动上下文传递
- 完整的执行历史

## 扩展开发

### 添加新的Agent
1. 继承`BaseAgent`类
2. 实现`executeInternal`方法
3. 定义输入输出函数
4. 添加到工作流图

### 自定义逻辑表达式
1. 实现`LogicalExpression`接口
2. 实现`evaluate`方法
3. 在`ExpressionFactory`中注册

## 许可证

MIT License

## 作者

Agent Workflow Orchestrator Team

## 贡献

欢迎提交Issue和Pull Request！

