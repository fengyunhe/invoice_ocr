package cn.firegod.tools.invoiceocr;

import java.io.IOException;
import java.util.Map;

/**
 * 大模型客户端接口，定义了与大模型交互的通用方法
 * 支持不同大模型服务提供商的实现，如 LM Studio、Ollama 等
 */
public interface LLMClient {
    
    /**
     * 分析发票图像，提取关键信息
     *
     * @param imagePath 发票图像文件路径
     * @return 模型返回的发票分析结果
     * @throws IOException 如果 API 调用失败
     */
    String analyzeInvoice(String imagePath) throws IOException;
    
    /**
     * 分析发票图像，使用自定义字段配置
     *
     * @param imagePath  发票图像文件路径
     * @param fieldConfig 自定义字段配置
     * @return 模型返回的发票分析结果
     * @throws IOException 如果 API 调用失败
     */
    String analyzeInvoiceWithCustomFields(String imagePath, Map<String, String> fieldConfig) throws IOException;
    
    /**
     * 验证大模型服务是否正常运行
     *
     * @return 如果服务正常返回 true，否则返回 false
     */
    boolean isServerRunning();
    
    /**
     * 获取当前使用的字段配置
     *
     * @return 当前的字段配置
     */
    Map<String, String> getCurrentFieldConfig();
    
    /**
     * 获取默认字段配置
     *
     * @return 默认的字段配置
     */
    Map<String, String> getDefaultFieldConfig();
    
    /**
     * 静态方法：获取默认字段配置
     *
     * @return 默认的字段配置
     */
    static Map<String, String> getDefaultFields() {
        // 默认实现，返回空的LinkedHashMap
        return new java.util.LinkedHashMap<>();
    }
}
