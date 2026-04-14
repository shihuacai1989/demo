package com.example.demo;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/mcp")
public class McpServerController {

    private final List<ToolCallback> toolCallbacks;
    private final ChatClient chatClient;

    public McpServerController(List<ToolCallback> toolCallbacks, ChatClient chatClient) {
        this.toolCallbacks = toolCallbacks;
        this.chatClient = chatClient;
    }

    // 获取所有可用工具
    @GetMapping("/tools")
    public Map<String, Object> listTools() {
        List<Map<String, Object>> tools = toolCallbacks.stream()
            .map(tc -> Map.of(
                "name", tc.toolDefinition().name(),
                "description", tc.toolDefinition().description()
            ))
            .toList();
        return Map.of(
            "total", tools.size(),
            "tools", tools
        );
    }

    // 获取工具分类
    @GetMapping("/tools/categories")
    public Map<String, List<String>> getToolsByCategory() {
        Map<String, List<String>> categories = new HashMap<>();

        for (ToolCallback tc : toolCallbacks) {
            String name = tc.toolDefinition().name();
            String category;

            if (name.equals("getWeather") || name.equals("getRandomNumber") || name.equals("getServerStatus")) {
                category = "基础工具";
            } else if (name.equals("readFile") || name.equals("writeFile") || name.equals("listDirectory")) {
                category = "文件操作";
            } else if (name.equals("httpGet") || name.equals("httpPost")) {
                category = "HTTP请求";
            } else if (name.equals("getCurrentTime") || name.equals("getDateTimeInfo")) {
                category = "日期时间";
            } else if (name.equals("reverseString") || name.equals("countWords") ||
                       name.equals("capitalize") || name.equals("isPalindrome")) {
                category = "字符串处理";
            } else if (name.equals("parseJson") || name.equals("formatJson")) {
                category = "JSON处理";
            } else if (name.equals("calculate") || name.equals("getMathConstants")) {
                category = "计算器";
            } else if (name.equals("toBase64") || name.equals("fromBase64") || name.equals("toMd5")) {
                category = "编码转换";
            } else if (name.equals("analyzeList")) {
                category = "集合操作";
            } else if (name.equals("getAmapWeather") || name.equals("geocode") ||
                       name.equals("reverseGeocode") || name.equals("searchPOI") ||
                       name.equals("getIpLocation") || name.equals("getDrivingRoute") ||
                       name.equals("getWalkingRoute") || name.equals("getTransitRoute") ||
                       name.equals("getDistance")) {
                category = "高德地图";
            } else {
                category = "其他";
            }

            categories.computeIfAbsent(category, k -> new java.util.ArrayList<>()).add(name);
        }
        return categories;
    }

    // 调用 MCP 工具
    @PostMapping("/call")
    public Map<String, Object> callTool(@RequestBody Map<String, Object> request) {
        String toolName = (String) request.get("name");
        Object args = request.get("args");

        for (ToolCallback tc : toolCallbacks) {
            if (tc.toolDefinition().name().equals(toolName)) {
                ToolResult<?> result = tc.call(args);
                return Map.of(
                    "success", true,
                    "tool", toolName,
                    "result", result.result()
                );
            }
        }

        return Map.of(
            "success", false,
            "error", "Tool not found: " + toolName
        );
    }

    // 批量调用工具
    @PostMapping("/batch")
    public Map<String, Object> batchCall(@RequestBody List<Map<String, Object>> requests) {
        List<Map<String, Object>> results = new java.util.ArrayList<>();

        for (Map<String, Object> request : requests) {
            String toolName = (String) request.get("name");
            Object args = request.get("args");

            boolean found = false;
            for (ToolCallback tc : toolCallbacks) {
                if (tc.toolDefinition().name().equals(toolName)) {
                    ToolResult<?> result = tc.call(args);
                    results.add(Map.of(
                        "tool", toolName,
                        "success", true,
                        "result", result.result()
                    ));
                    found = true;
                    break;
                }
            }

            if (!found) {
                results.add(Map.of(
                    "tool", toolName,
                    "success", false,
                    "error", "Tool not found"
                ));
            }
        }

        return Map.of(
            "total", results.size(),
            "results", results
        );
    }

    // 使用 AI + MCP 工具进行对话
    @PostMapping("/chat")
    public Map<String, Object> chatWithTools(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        if (message == null || message.trim().isEmpty()) {
            return Map.of("error", "message is required");
        }

        try {
            String response = chatClient.prompt()
                .user(message)
                .tools(toolCallbacks.toArray(new ToolCallback[0]))
                .call()
                .content();

            return Map.of(
                "success", true,
                "response", response
            );
        } catch (Exception e) {
            return Map.of(
                "success", false,
                "error", e.getMessage()
            );
        }
    }

    // 搜索工具
    @GetMapping("/tools/search")
    public List<Map<String, String>> searchTools(@RequestParam String keyword) {
        String lower = keyword.toLowerCase();
        return toolCallbacks.stream()
            .filter(tc -> {
                String name = tc.toolDefinition().name().toLowerCase();
                String desc = tc.toolDefinition().description().toLowerCase();
                return name.contains(lower) || desc.contains(lower);
            })
            .map(tc -> Map.of(
                "name", tc.toolDefinition().name(),
                "description", tc.toolDefinition().description()
            ))
            .toList();
    }
}
