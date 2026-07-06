package com.chayuan.backend.service;  // 定义服务类所在的包路径

import com.fasterxml.jackson.core.type.TypeReference;  // 用于JSON类型转换
import com.fasterxml.jackson.databind.JsonNode;        // 处理JSON树结构
import com.fasterxml.jackson.databind.ObjectMapper;    // JSON序列化/反序列化核心类
import lombok.RequiredArgsConstructor;                // Lombok注解，生成包含final字段的构造器
import org.apache.tomcat.jni.Proc;
import org.springframework.stereotype.Service;          // 声明为Spring服务组件

import java.io.*;                                     // 输入输出流相关
import java.nio.charset.StandardCharsets;             // 标准字符集定义
import java.util.*;                                   // 集合框架
import java.util.concurrent.atomic.AtomicLong;        // 原子长整型，用于线程安全ID生成

@Service  // 标记为Spring服务组件，由容器管理
@RequiredArgsConstructor  // Lombok生成构造函数注入final字段
public class McpService {
    private final ObjectMapper mapper = new ObjectMapper();  // JSON处理器实例

    private Process mcpProcess;       // 外部进程对象
    private boolean connected = false; // 连接状态标志
    private OutputStream processStdin; // 进程的标准输入流
    private InputStream processStdout; // 进程的标准输出流

    private final AtomicLong idGen = new AtomicLong(1);  // 请求ID生成器（线程安全）

    // 连接外部MCP进程
    public synchronized void connect(String command, List<String> args) throws Exception {
        // 检查是否已连接
        if (mcpProcess != null && connected) {
            throw new IllegalStateException("MCP已连接");
        }

        // 处理Windows兼容性问题
        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        List<String> cmd = new ArrayList<>();

        // Windows特殊处理：包装非可执行文件
        if (isWindows && (command.equalsIgnoreCase("npx") ||
                command.equalsIgnoreCase("node") ||
                !command.endsWith(".exe") && !command.endsWith(".cmd") && !command.endsWith(".bat"))) {
            cmd.add("cmd");
            cmd.add("/c");
            cmd.add(command);
            if (args != null) cmd.addAll(args);  // 添加参数列表
        } else {
            // 非Windows或可直接执行的命令
            cmd.add(command);
            if (args != null) cmd.addAll(args);
        }

        // 创建并启动进程
        ProcessBuilder pb = new ProcessBuilder(cmd);

        // 合并错误流到标准输出
        pb.redirectErrorStream( true);


        
        // 设置环境变量以确保正确的字符编码
        Map<String, String> env = pb.environment();
        env.put("LANG", "zh_CN.UTF-8");
        env.put("LC_ALL", "zh_CN.UTF-8");
        if (isWindows) {
            env.put("CHCP", "65001");  // Windows UTF-8 代码页
        }
        
        // 启动进程
        mcpProcess = pb.start();
        // 获取进程的输入输出流
        processStdout = mcpProcess.getInputStream();
        processStdin = mcpProcess.getOutputStream();
        // 更新连接状态
        connected = true;






    }

    // 断开连接并清理资源
    public synchronized void disconnect() {
        connected = false;  // 重置连接状态
        if (mcpProcess != null) {
            mcpProcess.destroyForcibly();  // 强制终止进程
            mcpProcess = null;             // 释放进程引用
        }
        // 清空流引用
        processStdin = null;
        processStdout = null;
    }

    // 检查是否已连接
    public synchronized boolean isConnected() {
        // 需同时满足状态标记和进程存在
        return connected && mcpProcess != null;
    }

    // 检查进程是否在运行（不判断连接状态）
    public synchronized boolean isProcessRunning() {
        return mcpProcess != null;  // 仅检查进程对象是否存在
    }

    // 获取工具列表
    public synchronized Object listTools() throws Exception {
        // 构建JSON-RPC请求
        Map<String, Object> req = new HashMap<>();
        // 协议版本
        req.put("jsonrpc", "2.0");
        // 生成唯一ID
        req.put("id", idGen.getAndIncrement());
        // 方法名
        req.put("method", "tools/list");
        // 空参数
        req.put("params", Collections.emptyMap());
        // 执行远程调用
        return rpc(req);

    }

    // 调用指定工具
    public synchronized Object callTool(String toolName, Object params) throws Exception {
        if (toolName == null || toolName.isEmpty())
            throw new IllegalArgumentException("toolName不能为空");

        // 构建JSON-RPC请求
        Map<String, Object> req = new HashMap<>();
        req.put("jsonrpc", "2.0");
        req.put("id", idGen.getAndIncrement());
        req.put("method", "tools/call");  // 工具调用方法

        // 构建参数结构
        Map<String, Object> p = new HashMap<>();
        p.put("name", toolName);  // 工具名称
        p.put("arguments", params == null ? Collections.emptyMap() : params); // 处理空参数
        req.put("params", p);

        return rpc(req);  // 执行远程调用
    }

    // JSON-RPC核心通信方法
    private Object rpc(Map<String, Object> request) throws Exception {
        if (!isConnected())
            throw new IllegalStateException("MCP未连接");

        // 将请求转为JSON字符串 + 换行符（作为消息分隔符）
        String json = mapper.writeValueAsString(request) + "\n";

        // 写入请求到进程输入流
        processStdin.write(json.getBytes(StandardCharsets.UTF_8));
        processStdin.flush();  // 确保数据发送

        // 准备读取响应（带超时）
        BufferedReader br = new BufferedReader(
                new InputStreamReader(processStdout, StandardCharsets.UTF_8));
        long deadline = System.currentTimeMillis() + 15000;  // 15秒超时

        while (System.currentTimeMillis() < deadline) {
            String line = br.readLine();  // 读取一行响应
            if (line == null) {
                throw new IOException("MCP无响应");  // 流结束
            }

            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;  // 跳过空行

            // 过滤非JSON行（如日志输出）
            if (!(trimmed.startsWith("{") || trimmed.startsWith("["))) {
                continue;
            }

            try {
                JsonNode node = mapper.readTree(trimmed);  // 解析JSON

                // 错误响应处理
                if (node.has("error")) {
                    return mapper.convertValue(
                            node.get("error"),
                            new TypeReference<Map<String, Object>>(){}
                    );
                }

                // 正常结果处理
                if (node.has("result")) {
                    return mapper.convertValue(
                            node.get("result"),
                            new TypeReference<Object>(){}
                    );
                }

                // 其他有效JSON响应
                return mapper.convertValue(
                        node,
                        new TypeReference<Map<String, Object>>(){}
                );
            } catch (Exception parseEx) {
                // 解析失败继续尝试读取（可能是部分输出）
                continue;
            }
        }
        throw new IOException("MCP响应超时或无有效JSON");  // 超时处理
    }
}