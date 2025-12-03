package cn.firegod.tools.invoiceocr;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 发票图像分析器，使用大模型处理发票图像并提取关键信息
 * 支持多种大模型服务，如 LM Studio、Ollama 等
 */
public class InvoiceImageAnalyzer {
    private final LLMClient llmClient;
    private final Gson gson;
    
    /**
     * 默认构造函数，使用默认配置的 LMStudioClient
     */
    public InvoiceImageAnalyzer() {
        this(new LMStudioClient());
    }
    
    /**
     * 构造函数，根据指定类型创建大模型客户端
     * @param clientType 客户端类型，支持 "lmstudio" 或 "ollama"
     */
    public InvoiceImageAnalyzer(String clientType) {
        this(createLLMClient(clientType));
    }
    
    /**
     * 构造函数，允许注入自定义的 LLMClient
     * @param llmClient 大模型客户端实例
     */
    public InvoiceImageAnalyzer(LLMClient llmClient) {
        this.llmClient = llmClient;
        this.gson = new Gson();
    }
    
    /**
     * 根据类型创建大模型客户端实例
     * @param clientType 客户端类型
     * @return LLMClient 实例
     */
    private static LLMClient createLLMClient(String clientType) {
        if (clientType == null || clientType.trim().isEmpty()) {
            return new LMStudioClient();
        }
        
        switch (clientType.toLowerCase()) {
            case "ollama":
                return new OllamaClient();
            case "lmstudio":
            default:
                return new LMStudioClient();
        }
    }
    
    /**
     * 分析发票图像并提取关键信息
     * @param imagePath 发票图像文件路径
     * @return 包含发票关键信息的 Map
     * @throws IOException 如果图像读取或 API 调用失败
     * @throws JsonParseException 如果解析返回的 JSON 失败
     */
    public Map<String, String> analyzeInvoiceImage(String imagePath) throws IOException, JsonParseException {
        // 验证大模型服务是否运行
        if (!llmClient.isServerRunning()) {
            throw new IOException("大模型服务未运行，请确保服务已启动并且 API 端口可用");
        }
        
        // 调用大模型 API 分析发票
        String rawResponse = llmClient.analyzeInvoice(imagePath);
        
        // 解析返回的 JSON 响应
        Map<String, String> invoiceFields = new HashMap<>();
        
        try {
            // 尝试直接解析为 JSON 对象
            JsonObject jsonObject = gson.fromJson(rawResponse, JsonObject.class);
            
            // 提取各种发票字段
            extractFieldsFromJson(jsonObject, invoiceFields);
        } catch (JsonParseException e) {
            // 如果直接解析失败，尝试从文本中提取 JSON 部分
            // 模型可能返回了一些额外的文本说明，需要提取其中的 JSON
            String cleanJson = extractJsonFromText(rawResponse);
            if (cleanJson != null) {
                JsonObject jsonObject = gson.fromJson(cleanJson, JsonObject.class);
                extractFieldsFromJson(jsonObject, invoiceFields);
            } else {
                throw new JsonParseException("无法从模型响应中解析 JSON: " + rawResponse);
            }
        }
        
        // 验证必要字段是否存在
        validateRequiredFields(invoiceFields);
        
        return invoiceFields;
    }
    
    /**
     * 从 JSON 对象中提取发票字段
     * @param jsonObject JSON 对象
     * @param invoiceFields 存储提取字段的 Map
     */
    private void extractFieldsFromJson(JsonObject jsonObject, Map<String, String> invoiceFields) {
        // 定义需要提取的字段映射 - 使用与prompt中一致的snake_case字段名
        Map<String, String> fieldMapping = new HashMap<>();
        fieldMapping.put("发票代码", "invoice_code");
        fieldMapping.put("发票号码", "invoice_number");
        fieldMapping.put("开票日期", "invoice_date");
        fieldMapping.put("销售方名称", "seller_name");
        fieldMapping.put("销售方纳税人识别号", "seller_tax_id");
        fieldMapping.put("购买方名称", "buyer_name");
        fieldMapping.put("购买方纳税人识别号", "buyer_tax_id");
        fieldMapping.put("价税合计", "total_amount");
        fieldMapping.put("车牌号", "license_plate");
        fieldMapping.put("发票类型", "invoice_title");
        fieldMapping.put("通行日期起", "passage_start_date");
        fieldMapping.put("通行日期止", "passage_end_date");
        fieldMapping.put("税率", "tax_rate");
        fieldMapping.put("税额", "tax_amount");

        // 也尝试使用英文键名 - 使用与prompt一致的snake_case字段名
        String[] englishFields = {"invoice_code", "invoice_number", "invoice_date", "seller_name", 
                                "seller_tax_id", "buyer_name", "buyer_tax_id", "total_amount",
                                "license_plate", "invoice_title", "passage_start_date", 
                                "passage_end_date", "tax_rate", "tax_amount"};
        for (String field : englishFields) {
            if (jsonObject.has(field) && !invoiceFields.containsKey(field)) {
                invoiceFields.put(field, jsonObject.get(field).getAsString().trim());
            }
        }
    }
    
    /**
     * 从文本中提取 JSON 部分
     * @param text 包含 JSON 的文本
     * @return 提取出的 JSON 字符串，如果没有找到则返回 null
     */
    private String extractJsonFromText(String text) {
        int jsonStart = text.indexOf('{');
        int jsonEnd = text.lastIndexOf('}');
        
        if (jsonStart != -1 && jsonEnd != -1 && jsonEnd > jsonStart) {
            return text.substring(jsonStart, jsonEnd + 1);
        }
        
        return null;
    }
    
    /**
     * 验证必要字段是否存在
     * @param invoiceFields 发票字段
     * @throws JsonParseException 如果缺少必要字段
     */
    private void validateRequiredFields(Map<String, String> invoiceFields) throws JsonParseException {
        // 检查关键字段是否存在
        boolean hasRequiredFields = invoiceFields.containsKey("invoiceCode") || 
                                   invoiceFields.containsKey("invoiceNumber") ||
                                   invoiceFields.containsKey("invoiceDate") ||
                                   invoiceFields.containsKey("totalAmount");
        
        if (!hasRequiredFields && invoiceFields.isEmpty()) {
            throw new JsonParseException("未能从发票图像中提取到任何有效的字段信息");
        }
    }
    
    /**
     * 获取大模型服务状态
     * @return 如果服务正常运行返回 true，否则返回 false
     */
    public boolean isServiceAvailable() {
        return llmClient.isServerRunning();
    }
}