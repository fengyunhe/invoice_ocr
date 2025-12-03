package cn.firegod.tools.invoiceocr;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import okhttp3.*;

import java.io.IOException;
import java.util.Base64;
import java.util.concurrent.TimeUnit;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * LM Studio 客户端类，用于与 LM Studio API 进行交互
 * 支持调用 qwen/qwen3-vl-8b 模型处理发票图像
 */
public class LMStudioClient implements LLMClient {
    private static final String DEFAULT_BASE_URL = "http://localhost:1234";
    private static final String DEFAULT_MODEL = "qwen/qwen3-vl-8b";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // 默认字段定义常量
    public static final Map<String, String> DEFAULT_INVOICE_FIELDS = createDefaultFields();
    
    private final String baseUrl;
    private final String model;
    private final OkHttpClient client;
    private final Gson gson;
    private final Map<String, String> customFields;

    /**
     * 创建默认的发票字段映射
     */
    private static Map<String, String> createDefaultFields() {
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("invoice_code", "发票代码");
        fields.put("invoice_number", "发票号码");
        fields.put("invoice_date", "开票日期");
        fields.put("seller_name", "销售方名称");
        fields.put("seller_tax_id", "销售方纳税人识别号");
        fields.put("buyer_name", "购买方名称");
        fields.put("buyer_tax_id", "购买方纳税人识别号");
        fields.put("total_amount", "价税合计");
        fields.put("license_plate", "车牌号");
        fields.put("invoice_title", "发票标题");
        fields.put("passage_start_date", "通行日期起");
        fields.put("passage_end_date", "通行日期止");
        fields.put("tax_rate", "税率");
        fields.put("tax_amount", "税额");
        return fields;
    }

    /**
     * 默认构造函数，使用默认的 URL 和模型
     */
    public LMStudioClient() {
        this(DEFAULT_BASE_URL, DEFAULT_MODEL, DEFAULT_INVOICE_FIELDS);
    }

    /**
     * 构造函数，允许指定 URL 和模型
     *
     * @param baseUrl LM Studio API 的基础 URL
     * @param model   要使用的模型名称
     */
    public LMStudioClient(String baseUrl, String model) {
        this(baseUrl, model, DEFAULT_INVOICE_FIELDS);
    }

    /**
     * 构造函数，允许完全自定义配置
     *
     * @param baseUrl      LM Studio API 的基础 URL
     * @param model        要使用的模型名称
     * @param customFields 自定义字段映射（英文字段名 -> 中文字段描述）
     */
    public LMStudioClient(String baseUrl, String model, Map<String, String> customFields) {
        this.baseUrl = baseUrl;
        this.model = model;
        this.customFields = customFields != null ? customFields : DEFAULT_INVOICE_FIELDS;

        // 配置 OkHttpClient，增加超时设置和重试机制
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        this.gson = new Gson();
    }

    /**
     * 将图像文件编码为 Base64 字符串
     *
     * @param imagePath 图像文件路径
     * @return Base64 编码的图像数据
     * @throws IOException 如果读取文件失败
     */
    private String encodeImageToBase64(String imagePath) throws IOException {
        byte[] imageData = Files.readAllBytes(Paths.get(imagePath));
        return Base64.getEncoder().encodeToString(imageData);
    }

    /**
     * 分析发票图像，提取关键信息
     *
     * @param imagePath 发票图像文件路径
     * @return 模型返回的发票分析结果
     * @throws IOException 如果 API 调用失败
     */
    public String analyzeInvoice(String imagePath) throws IOException {
        return analyzeInvoiceWithCustomFields(imagePath, customFields);
    }

    /**
     * 分析发票图像，使用自定义字段配置
     *
     * @param imagePath  发票图像文件路径
     * @param fieldConfig 自定义字段配置
     * @return 模型返回的发票分析结果
     * @throws IOException 如果 API 调用失败
     */
    public String analyzeInvoiceWithCustomFields(String imagePath, Map<String, String> fieldConfig) throws IOException {
        // 首先检查服务器是否运行
        if (!isServerRunning()) {
            throw new IOException("LM Studio 服务器未运行或无法连接。请确保 LM Studio 已启动并监听 " + baseUrl);
        }

        // 检查文件类型，如果是PDF则转换为图像
        String imageToAnalyze = imagePath;
        if (imagePath.toLowerCase().endsWith(".pdf")) {
            System.out.println("检测到PDF文件，正在转换为图像...");
            try {
                // 使用PDFUtil将PDF转换为图像
                java.util.List<File> imageFiles = PDFUtil.pdfToImages(imagePath);
                if (imageFiles.isEmpty()) {
                    throw new IOException("PDF转换失败，未生成图像文件");
                }
                // 使用第一页图像进行分析
                imageToAnalyze = imageFiles.get(0).getAbsolutePath();
                System.out.println("PDF转换完成，使用图像: " + imageToAnalyze);
            } catch (Exception e) {
                throw new IOException("PDF转换为图像失败: " + e.getMessage(), e);
            }
        }

        // 将图像编码为 Base64
        String base64Image = encodeImageToBase64(imageToAnalyze);

        // 构建提示信息
        String prompt = buildPromptWithFields(fieldConfig);

        // 构建 API 请求体
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", model);

        // 构建包含图像和文本的内容
        JsonObject content = new JsonObject();
        content.addProperty("type", "text");
        content.addProperty("text", prompt);

        JsonObject imageContent = new JsonObject();
        imageContent.addProperty("type", "image_url");

        JsonObject imageUrl = new JsonObject();
        imageUrl.addProperty("url", "data:image/jpeg;base64," + base64Image);
        imageContent.add("image_url", imageUrl);

        // 创建消息对象，包含role和content字段
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.add("content", gson.toJsonTree(new Object[]{content, imageContent}));

        // 添加到请求体
        requestBody.add("messages", gson.toJsonTree(new Object[]{message}));
        requestBody.addProperty("temperature", 0.0);
        requestBody.addProperty("max_tokens", 2000);

        // 创建请求
        Request request = new Request.Builder()
                .url(baseUrl + "/v1/chat/completions")
                .post(RequestBody.create(gson.toJson(requestBody), JSON))
                .build();

        // 发送请求，添加重试逻辑
        int maxRetries = 3;
        int retryCount = 0;
        IOException lastException = null;

        while (retryCount < maxRetries) {
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "无错误详情";
                    throw new IOException("API 调用失败: " + response.code() + " " + response.message() +
                            ". 错误详情: " + errorBody);
                }

                // 解析响应
                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

                // 提取模型的回答
                if (jsonResponse.has("choices") && jsonResponse.getAsJsonArray("choices").size() > 0) {
                    JsonObject choice = jsonResponse.getAsJsonArray("choices").get(0).getAsJsonObject();
                    if (choice.has("message") && choice.getAsJsonObject("message").has("content")) {
                        return choice.getAsJsonObject("message").get("content").getAsString();
                    }
                }

                return responseBody;
            } catch (IOException e) {
                lastException = e;
                retryCount++;

                if (retryCount < maxRetries) {
                    System.err.println("请求失败，正在重试 (" + retryCount + "/" + maxRetries + "): " + e.getMessage());
                    try {
                        Thread.sleep(2000 * retryCount); // 递增延迟
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new IOException("请求被中断", ie);
                    }
                }
            }
        }

        throw new IOException("请求失败，已达到最大重试次数: " + maxRetries, lastException);
    }

    /**
     * 根据字段配置构建提示信息
     *
     * @param fieldConfig 字段配置
     * @return 构建的提示信息
     */
    private String buildPromptWithFields(Map<String, String> fieldConfig) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请详细分析这张发票图片，提取以下信息并以指定的JSON字段名返回：\\n");
        prompt.append("重要：请直接输出最终结果，不要包含任何思考过程或解释。不要转换日期格式。\\n");
        prompt.append("输出必须是纯JSON格式，不要有任何额外的文本。\\n\\n");
        
        int index = 1;
        for (Map.Entry<String, String> entry : fieldConfig.entrySet()) {
            String englishFieldName = entry.getKey();
            String chineseDescription = entry.getValue();
            prompt.append(index).append(". ").append(chineseDescription)
                  .append(" (字段名: ").append(englishFieldName).append(")\\n");
            index++;
        }
        
        prompt.append("请以JSON格式返回所有提取的字段，使用指定的英文字段名作为key。如果某个字段在发票中不存在，请返回null或空字符串。");
        
        return prompt.toString();
    }

    /**
     * 验证 LM Studio 是否正常运行
     *
     * @return 如果服务正常返回 true，否则返回 false
     */
    public boolean isServerRunning() {
        try {
            Request request = new Request.Builder()
                    .url(baseUrl + "/v1/models")
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {
                return response.isSuccessful();
            }
        } catch (IOException e) {
            System.err.println("无法连接到 LM Studio 服务器: " + e.getMessage());
            return false;
        }
    }

    /**
     * 获取当前使用的字段配置
     *
     * @return 当前的字段配置
     */
    public Map<String, String> getCurrentFieldConfig() {
        return new LinkedHashMap<>(customFields);
    }

    /**
     * 获取默认字段配置
     *
     * @return 默认的字段配置
     */
    public Map<String, String> getDefaultFieldConfig() {
        return new LinkedHashMap<>(DEFAULT_INVOICE_FIELDS);
    }
}