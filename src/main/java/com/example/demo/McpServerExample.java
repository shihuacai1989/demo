package com.example.demo;

import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.method.MethodToolCallback;
import org.springframework.ai.tool.ToolDefinition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class McpService {

    private final Random random = new Random();
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${spring.amap.api-key}")
    private String amapApiKey;

    @Value("${spring.amap.base-url}")
    private String amapBaseUrl;

    // ============ 基础工具方法 ============

    public String getWeather(String city) {
        return city + " 天气晴朗，25°C";
    }

    public int getRandomNumber(int min, int max) {
        return random.nextInt(max - min + 1) + min;
    }

    public String getServerStatus() {
        return "服务器运行正常";
    }

    // ============ 文件操作工具 ============

    public String readFile(String path) {
        try {
            java.nio.file.Path filePath = java.nio.file.Paths.get(path);
            if (java.nio.file.Files.exists(filePath)) {
                return java.nio.file.Files.readString(filePath);
            }
            return "文件不存在: " + path;
        } catch (Exception e) {
            return "读取文件失败: " + e.getMessage();
        }
    }

    public Map<String, Object> writeFile(String path, String content) {
        try {
            java.nio.file.Path filePath = java.nio.file.Paths.get(path);
            java.nio.file.Files.writeString(filePath, content);
            return Map.of("success", true, "path", path);
        } catch (Exception e) {
            return Map.of("success", false, "error", e.getMessage());
        }
    }

    public List<String> listDirectory(String path) {
        try {
            java.nio.file.Path dirPath = java.nio.file.Paths.get(path);
            if (java.nio.file.Files.exists(dirPath) && java.nio.file.Files.isDirectory(dirPath)) {
                try (var stream = java.nio.file.Files.list(dirPath)) {
                    return stream.map(p -> p.getFileName().toString()).toList();
                }
            }
            return List.of("目录不存在: " + path);
        } catch (Exception e) {
            return List.of("列出目录失败: " + e.getMessage());
        }
    }

    // ============ HTTP 请求工具 ============

    public String httpGet(String url) {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            return response.getBody();
        } catch (Exception e) {
            return "HTTP GET 失败: " + e.getMessage();
        }
    }

    public Map<String, Object> httpPost(String url, String body) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            return Map.of(
                "success", true,
                "status", response.getStatusCode().value(),
                "body", response.getBody()
            );
        } catch (Exception e) {
            return Map.of("success", false, "error", e.getMessage());
        }
    }

    // ============ 日期时间工具 ============

    public String getCurrentTime(String format) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            return LocalDateTime.now().format(formatter);
        } catch (Exception e) {
            return LocalDateTime.now().toString();
        }
    }

    public Map<String, String> getDateTimeInfo() {
        LocalDateTime now = LocalDateTime.now();
        return Map.of(
            "current", now.toString(),
            "date", now.toLocalDate().toString(),
            "time", now.toLocalTime().toString(),
            "timestamp", String.valueOf(System.currentTimeMillis())
        );
    }

    // ============ 字符串处理工具 ============

    public String reverseString(String input) {
        return new StringBuilder(input).reverse().toString();
    }

    public int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }

    public String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return Arrays.stream(text.split("\\s+"))
            .map(word -> word.isEmpty() ? word : Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase())
            .reduce((a, b) -> a + " " + b)
            .orElse("");
    }

    public boolean isPalindrome(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        String clean = text.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        return clean.equals(new StringBuilder(clean).reverse().toString());
    }

    // ============ JSON 处理工具 ============

    public Map<String, Object> parseJson(String jsonStr) {
        try {
            JsonNode node = objectMapper.readTree(jsonStr);
            return objectMapper.convertValue(node, Map.class);
        } catch (Exception e) {
            return Map.of("error", "JSON 解析失败: " + e.getMessage());
        }
    }

    public String formatJson(String jsonStr) {
        try {
            JsonNode node = objectMapper.readTree(jsonStr);
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (Exception e) {
            return "JSON 格式化失败: " + e.getMessage();
        }
    }

    // ============ 计算器工具 ============

    public double calculate(String expression) {
        try {
            // 安全计算：只支持基本运算
            if (!expression.matches("^[0-9+\\-*/().\\s]+$")) {
                return Double.NaN;
            }
            // 使用 ScriptEngine 进行计算
            javax.script.ScriptEngine engine = new javax.script.ScriptEngineManager().getEngineByName("JavaScript");
            Object result = engine.eval(expression);
            return Double.parseDouble(result.toString());
        } catch (Exception e) {
            return Double.NaN;
        }
    }

    public Map<String, Object> getMathConstants() {
        return Map.of(
            "pi", Math.PI,
            "e", Math.E,
            "sqrt2", Math.sqrt(2),
            "sqrtPI", Math.sqrt(Math.PI),
            "log2e", Math.log(Math.E) / Math.log(2)
        );
    }

    // ============ 编码转换工具 ============

    public String toBase64(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes());
    }

    public String fromBase64(String encoded) {
        try {
            return new String(Base64.getDecoder().decode(encoded));
        } catch (Exception e) {
            return "Base64 解码失败: " + e.getMessage();
        }
    }

    public String toMd5(String text) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(text.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "MD5 计算失败: " + e.getMessage();
        }
    }

    // ============ 集合操作工具 ============

    public Map<String, Object> analyzeList(List<String> items) {
        if (items == null || items.isEmpty()) {
            return Map.of("count", 0);
        }
        Set<String> unique = new HashSet<>(items);
        return Map.of(
            "count", items.size(),
            "uniqueCount", unique.size(),
            "hasDuplicates", items.size() != unique.size(),
            "first", items.get(0),
            "last", items.get(items.size() - 1)
        );
    }

    // ============ 高德地图 Amap 工具 ============

    /**
     * 查询天气信息
     */
    public Map<String, Object> getAmapWeather(String city) {
        try {
            String url = amapBaseUrl + "/weather/weatherInfo?key=" + amapApiKey + "&city=" + URLEncoder.encode(city, "UTF-8");
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1000".equals(root.path("status").asText())) {
                JsonNode lives = root.path("lives");
                if (lives.isArray() && !lives.isEmpty()) {
                    JsonNode live = lives.get(0);
                    return Map.of(
                        "city", live.path("city").asText(),
                        "weather", live.path("weather").asText(),
                        "temperature", live.path("temperature").asText() + "°C",
                        "windDirection", live.path("winddirection").asText(),
                        "windPower", live.path("windpower").asText(),
                        "humidity", live.path("humidity").asText() + "%",
                        "reportTime", live.path("reporttime").asText()
                    );
                }
            }
            return Map.of("error", "查询失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "天气查询失败: " + e.getMessage());
        }
    }

    /**
     * 地址编码 - 将地址转换为经纬度坐标
     */
    public Map<String, Object> geocode(String address, String city) {
        try {
            String url = amapBaseUrl + "/geocode/geo?key=" + amapApiKey
                + "&address=" + URLEncoder.encode(address, "UTF-8");
            if (city != null && !city.isEmpty()) {
                url += "&city=" + URLEncoder.encode(city, "UTF-8");
            }

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1".equals(root.path("status").asText())) {
                JsonNode geocodes = root.path("geocodes");
                if (geocodes.isArray() && !geocodes.isEmpty()) {
                    JsonNode geo = geocodes.get(0);
                    return Map.of(
                        "province", geo.path("province").asText(),
                        "city", geo.path("city").asText(),
                        "district", geo.path("district").asText(),
                        "location", geo.path("location").asText(),
                        "level", geo.path("level").asText()
                    );
                }
            }
            return Map.of("error", "地理编码失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "地理编码失败: " + e.getMessage());
        }
    }

    /**
     * 逆地址编码 - 根据经纬度获取地址
     */
    public Map<String, Object> reverseGeocode(String longitude, String latitude) {
        try {
            String url = amapBaseUrl + "/geocode/regeo?key=" + amapApiKey
                + "&location=" + longitude + "," + latitude;

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1000".equals(root.path("status").asText())) {
                JsonNode regeocode = root.path("regeocode");
                if (!regeocode.isMissingNode()) {
                    return Map.of(
                        "formattedAddress", regeocode.path("formatted_address").asText(),
                        "province", regeocode.path("addressComponent").path("province").asText(),
                        "city", regeocode.path("addressComponent").path("city").asText(),
                        "district", regeocode.path("addressComponent").path("district").asText(),
                        "street", regeocode.path("addressComponent").path("streetNumber").path("street").asText(),
                        "pois", regeocode.path("pois").isArray() ? regeocode.path("pois").size() : 0
                    );
                }
            }
            return Map.of("error", "逆地理编码失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "逆地理编码失败: " + e.getMessage());
        }
    }

    /**
     * POI 搜索
     */
    public Map<String, Object> searchPOI(String keywords, String city, String type) {
        try {
            String url = amapBaseUrl + "/place/text?key=" + amapApiKey
                + "&keywords=" + URLEncoder.encode(keywords, "UTF-8")
                + "&city=" + URLEncoder.encode(city != null ? city : "", "UTF-8");

            if (type != null && !type.isEmpty()) {
                url += "&types=" + URLEncoder.encode(type, "UTF-8");
            }

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1".equals(root.path("status").asText())) {
                JsonNode pois = root.path("pois");
                List<Map<String, String>> poiList = new ArrayList<>();

                if (pois.isArray()) {
                    for (JsonNode poi : pois) {
                        poiList.add(Map.of(
                            "name", poi.path("name").asText(),
                            "address", poi.path("address").asText(),
                            "location", poi.path("location").asText(),
                            "type", poi.path("type").asText()
                        ));
                    }
                }

                return Map.of(
                    "count", root.path("count").asInt(),
                    "pois", poiList
                );
            }
            return Map.of("error", "POI搜索失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "POI搜索失败: " + e.getMessage());
        }
    }

    /**
     * IP 定位
     */
    public Map<String, Object> getIpLocation(String ip) {
        try {
            String url = amapBaseUrl + "/ip?key=" + amapApiKey;
            if (ip != null && !ip.isEmpty() && !"0.0.0.0".equals(ip)) {
                url += "&ip=" + ip;
            }

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1000".equals(root.path("status").asText())) {
                return Map.of(
                    "province", root.path("province").asText(),
                    "city", root.path("city").asText(),
                    "rectangle", root.path("rectangle").asText()
                );
            }
            return Map.of("error", "IP定位失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "IP定位失败: " + e.getMessage());
        }
    }

    /**
     * 驾车路径规划
     */
    public Map<String, Object> getDrivingRoute(String origin, String destination) {
        try {
            String url = amapBaseUrl + "/direction/driving?key=" + amapApiKey
                + "&origin=" + origin
                + "&destination=" + destination;

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1".equals(root.path("status").asText())) {
                JsonNode route = root.path("route");
                JsonNode paths = route.path("paths");

                List<Map<String, Object>> routes = new ArrayList<>();
                if (paths.isArray()) {
                    for (JsonNode path : paths) {
                        routes.add(Map.of(
                            "distance", path.path("distance").asText() + "米",
                            "duration", formatDuration(path.path("duration").asInt()),
                            "strategy", path.path("strategy").asText(),
                            "steps", path.path("steps").isArray() ? path.path("steps").size() : 0
                        ));
                    }
                }

                return Map.of(
                    "origin", route.path("origin").asText(),
                    "destination", route.path("destination").asText(),
                    "routes", routes
                );
            }
            return Map.of("error", "路径规划失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "路径规划失败: " + e.getMessage());
        }
    }

    /**
     * 步行路径规划
     */
    public Map<String, Object> getWalkingRoute(String origin, String destination) {
        try {
            String url = amapBaseUrl + "/direction/walking?key=" + amapApiKey
                + "&origin=" + origin
                + "&destination=" + destination;

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1".equals(root.path("status").asText())) {
                JsonNode route = root.path("route");
                JsonNode paths = route.path("paths");

                List<Map<String, Object>> routes = new ArrayList<>();
                if (paths.isArray()) {
                    for (JsonNode path : paths) {
                        routes.add(Map.of(
                            "distance", path.path("distance").asText() + "米",
                            "duration", formatDuration(path.path("duration").asInt()),
                            "steps", path.path("steps").isArray() ? path.path("steps").size() : 0
                        ));
                    }
                }

                return Map.of(
                    "origin", route.path("origin").asText(),
                    "destination", route.path("destination").asText(),
                    "routes", routes
                );
            }
            return Map.of("error", "步行路径规划失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "步行路径规划失败: " + e.getMessage());
        }
    }

    /**
     * 公交路径规划
     */
    public Map<String, Object> getTransitRoute(String city, String origin, String destination) {
        try {
            String url = amapBaseUrl + "/direction/transit/integrated?key=" + amapApiKey
                + "&city=" + URLEncoder.encode(city, "UTF-8")
                + "&origin=" + origin
                + "&destination=" + destination;

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1".equals(root.path("status").asText())) {
                JsonNode route = root.path("route");
                JsonNode transits = route.path("transits");

                List<Map<String, Object>> routes = new ArrayList<>();
                if (transits.isArray()) {
                    for (JsonNode transit : transits) {
                        routes.add(Map.of(
                            "distance", transit.path("distance").asText() + "米",
                            "duration", formatDuration(transit.path("duration").asInt()),
                            "nightFlag", transit.path("nightflag").asText(),
                            "segments", transit.path("segments").isArray() ? transit.path("segments").size() : 0
                        ));
                    }
                }

                return Map.of(
                    "origin", route.path("origin").asText(),
                    "destination", route.path("destination").asText(),
                    "routes", routes
                );
            }
            return Map.of("error", "公交路径规划失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "公交路径规划失败: " + e.getMessage());
        }
    }

    /**
     * 距离测量
     */
    public Map<String, Object> getDistance(String origins, String destination) {
        try {
            String url = amapBaseUrl + "/distance?key=" + amapApiKey
                + "&origins=" + origins
                + "&destination=" + destination;

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if ("1".equals(root.path("status").asText())) {
                JsonNode results = root.path("results");
                List<Map<String, String>> distances = new ArrayList<>();

                if (results.isArray()) {
                    for (JsonNode result : results) {
                        distances.add(Map.of(
                            "origin", result.path("origin").asText(),
                            "destination", result.path("destination").asText(),
                            "distance", result.path("distance").asText() + "米",
                            "duration", formatDuration(result.path("duration").asInt())
                        ));
                    }
                }

                return Map.of("results", distances);
            }
            return Map.of("error", "距离测量失败: " + root.path("info").asText());
        } catch (Exception e) {
            return Map.of("error", "距离测量失败: " + e.getMessage());
        }
    }

    /**
     * 格式化时长
     */
    private String formatDuration(int seconds) {
        if (seconds < 60) {
            return seconds + "秒";
        }
        int minutes = seconds / 60;
        if (minutes < 60) {
            return minutes + "分钟";
        }
        int hours = minutes / 60;
        int remainingMinutes = minutes % 60;
        return hours + "小时" + remainingMinutes + "分钟";
    }

    // ============ 所有工具回调定义 ============

    @Bean
    public List<ToolCallback> toolCallbacks() {
        return List.of(
            // 原有工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getWeather")
                    .description("获取城市天气信息")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "city": {"type": "string", "description": "城市名称"}
                          },
                          "required": ["city"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getWeather((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getRandomNumber")
                    .description("生成指定范围内的随机数")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "min": {"type": "integer", "description": "最小值"},
                            "max": {"type": "integer", "description": "最大值"}
                          },
                          "required": ["min", "max"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getRandomNumber((Integer) args[0], (Integer) args[1]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getServerStatus")
                    .description("获取服务器状态")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {}
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getServerStatus();
                    }
                })
                .build(),

            // 文件操作工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("readFile")
                    .description("读取文件内容")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "path": {"type": "string", "description": "文件路径"}
                          },
                          "required": ["path"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return readFile((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("writeFile")
                    .description("写入文件内容")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "path": {"type": "string", "description": "文件路径"},
                            "content": {"type": "string", "description": "文件内容"}
                          },
                          "required": ["path", "content"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return writeFile((String) args[0], (String) args[1]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("listDirectory")
                    .description("列出目录内容")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "path": {"type": "string", "description": "目录路径"}
                          },
                          "required": ["path"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return listDirectory((String) args[0]);
                    }
                })
                .build(),

            // HTTP 请求工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("httpGet")
                    .description("发送 HTTP GET 请求")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "url": {"type": "string", "description": "请求 URL"}
                          },
                          "required": ["url"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return httpGet((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("httpPost")
                    .description("发送 HTTP POST 请求")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "url": {"type": "string", "description": "请求 URL"},
                            "body": {"type": "string", "description": "请求体 JSON"}
                          },
                          "required": ["url", "body"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return httpPost((String) args[0], (String) args[1]);
                    }
                })
                .build(),

            // 日期时间工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getCurrentTime")
                    .description("获取当前时间")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "format": {"type": "string", "description": "时间格式，如 yyyy-MM-dd HH:mm:ss"}
                          },
                          "required": ["format"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getCurrentTime((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getDateTimeInfo")
                    .description("获取详细的日期时间信息")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {}
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getDateTimeInfo();
                    }
                })
                .build(),

            // 字符串处理工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("reverseString")
                    .description("反转字符串")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "input": {"type": "string", "description": "输入字符串"}
                          },
                          "required": ["input"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return reverseString((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("countWords")
                    .description("统计单词数量")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "text": {"type": "string", "description": "输入文本"}
                          },
                          "required": ["text"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return countWords((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("capitalize")
                    .description("首字母大写")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "text": {"type": "string", "description": "输入文本"}
                          },
                          "required": ["text"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return capitalize((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("isPalindrome")
                    .description("检查是否为回文")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "text": {"type": "string", "description": "输入文本"}
                          },
                          "required": ["text"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return isPalindrome((String) args[0]);
                    }
                })
                .build(),

            // JSON 处理工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("parseJson")
                    .description("解析 JSON 字符串为对象")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "jsonStr": {"type": "string", "description": "JSON 字符串"}
                          },
                          "required": ["jsonStr"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return parseJson((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("formatJson")
                    .description("格式化 JSON 字符串")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "jsonStr": {"type": "string", "description": "JSON 字符串"}
                          },
                          "required": ["jsonStr"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return formatJson((String) args[0]);
                    }
                })
                .build(),

            // 计算器工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("calculate")
                    .description("数学计算")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "expression": {"type": "string", "description": "数学表达式，如 2+3*4"}
                          },
                          "required": ["expression"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return calculate((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getMathConstants")
                    .description("获取数学常数")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {}
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getMathConstants();
                    }
                })
                .build(),

            // 编码转换工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("toBase64")
                    .description("字符串转 Base64")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "text": {"type": "string", "description": "原始文本"}
                          },
                          "required": ["text"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return toBase64((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("fromBase64")
                    .description("Base64 解码")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "encoded": {"type": "string", "description": "Base64 编码字符串"}
                          },
                          "required": ["encoded"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return fromBase64((String) args[0]);
                    }
                })
                .build(),

            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("toMd5")
                    .description("计算 MD5 哈希")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "text": {"type": "string", "description": "原始文本"}
                          },
                          "required": ["text"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return toMd5((String) args[0]);
                    }
                })
                .build(),

            // 集合操作工具
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("analyzeList")
                    .description("分析列表数据")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "items": {"type": "array", "items": {"type": "string"}, "description": "字符串列表"}
                          },
                          "required": ["items"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return analyzeList((List<String>) args[0]);
                    }
                })
                .build(),

            // ============ 高德地图 Amap 工具 ============

            // 天气查询
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getAmapWeather")
                    .description("查询高德地图天气信息")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "city": {"type": "string", "description": "城市名称，如：北京市、杭州市"}
                          },
                          "required": ["city"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getAmapWeather((String) args[0]);
                    }
                })
                .build(),

            // 地址编码
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("geocode")
                    .description("将地址转换为经纬度坐标")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "address": {"type": "string", "description": "详细地址，如：北京市朝阳区望京街道某地点"},
                            "city": {"type": "string", "description": "城市名称，可为空"}
                          },
                          "required": ["address"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return geocode((String) args[0], (String) args[1]);
                    }
                })
                .build(),

            // 逆地址编码
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("reverseGeocode")
                    .description("根据经纬度坐标获取地址")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "longitude": {"type": "string", "description": "经度，如：116.397428"},
                            "latitude": {"type": "string", "description": "纬度，如：39.90923"}
                          },
                          "required": ["longitude", "latitude"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return reverseGeocode((String) args[0], (String) args[1]);
                    }
                })
                .build(),

            // POI搜索
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("searchPOI")
                    .description("搜索兴趣点（POI）")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "keywords": {"type": "string", "description": "关键词，如：餐厅、超市、医院"},
                            "city": {"type": "string", "description": "搜索城市，如：北京市"},
                            "type": {"type": "string", "description": "POI类型，如：餐饮服务、风景名胜"}
                          },
                          "required": ["keywords"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return searchPOI((String) args[0], (String) args[1], (String) args[2]);
                    }
                })
                .build(),

            // IP定位
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getIpLocation")
                    .description("根据IP获取地理位置")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "ip": {"type": "string", "description": "IP地址，如：58.16.0.1，留空使用本机IP"}
                          }
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getIpLocation((String) args[0]);
                    }
                })
                .build(),

            // 驾车路径规划
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getDrivingRoute")
                    .description("驾车路径规划")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "origin": {"type": "string", "description": "起点经纬度，如：116.397428,39.90923"},
                            "destination": {"type": "string", "description": "终点经纬度，如：116.482428,39.90923"}
                          },
                          "required": ["origin", "destination"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getDrivingRoute((String) args[0], (String) args[1]);
                    }
                })
                .build(),

            // 步行路径规划
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getWalkingRoute")
                    .description("步行路径规划")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "origin": {"type": "string", "description": "起点经纬度，如：116.397428,39.90923"},
                            "destination": {"type": "string", "description": "终点经纬度，如：116.397428,39.90923"}
                          },
                          "required": ["origin", "destination"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getWalkingRoute((String) args[0], (String) args[1]);
                    }
                })
                .build(),

            // 公交路径规划
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getTransitRoute")
                    .description("公交路径规划")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "city": {"type": "string", "description": "城市名称，如：北京市"},
                            "origin": {"type": "string", "description": "起点经纬度，如：116.397428,39.90923"},
                            "destination": {"type": "string", "description": "终点经纬度，如：116.482428,39.90923"}
                          },
                          "required": ["city", "origin", "destination"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getTransitRoute((String) args[0], (String) args[1], (String) args[2]);
                    }
                })
                .build(),

            // 距离测量
            MethodToolCallback.builder()
                .toolDefinition(ToolDefinition.builder()
                    .name("getDistance")
                    .description("测量两点之间的距离")
                    .inputSchema("""
                        {
                          "type": "object",
                          "properties": {
                            "origins": {"type": "string", "description": "起点经纬度，支持多个用|分隔，如：116.397428,39.90923|116.482428,39.90923"},
                            "destination": {"type": "string", "description": "终点经纬度，如：116.482428,39.90923"}
                          },
                          "required": ["origins", "destination"]
                        }
                        """)
                    .build())
                .methodHandler(new org.springframework.ai.tool.method.MethodToolCallback.MethodToolInvokeInfo() {
                    @Override
                    public Object invoke(Object... args) {
                        return getDistance((String) args[0], (String) args[1]);
                    }
                })
                .build()
        );
    }
}
