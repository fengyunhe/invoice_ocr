package cn.firegod.tools.invoiceocr;

import java.io.File;

import java.util.Map;

/**
 * 发票OCR识别主类
 * 支持识别图片格式和PDF格式的发票
 */
public class App 
{
    public static void main( String[] args )
    {
        System.out.println("===== 发票OCR识别工具 =====");
        
        // 检查命令行参数
        if (args.length < 1) {
            System.out.println("使用方法:");
            System.out.println("  java -jar invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar <文件路径> [lmstudio|ollama]");
            System.out.println("  支持的文件格式: PDF, PNG, JPG, JPEG, TIFF, BMP");
            System.out.println("  可选参数: 大模型客户端类型，默认为 lmstudio");
            System.out.println();
            System.out.println("示例:");
            System.out.println("  java -jar invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar invoice.pdf");
            System.out.println("  java -jar invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar invoice.jpg ollama");
            return;
        }
        
        String filePath = args[0];
        String clientType = args.length > 1 ? args[1] : "lmstudio";
        File file = new File(filePath);
        
        // 检查文件是否存在
        if (!file.exists()) {
            System.out.println("错误: 文件不存在 - " + filePath);
            return;
        }
        try {
            long startTime = System.currentTimeMillis();
            // 使用指定类型的大模型客户端进行智能识别
            InvoiceImageAnalyzer analyzer = new InvoiceImageAnalyzer(clientType);
            if (analyzer.isServiceAvailable()) {
                System.out.println(clientType.toUpperCase() + "服务可用，使用智能识别模式...");
                Map<String, String> stringStringMap = analyzer.analyzeInvoiceImage(filePath);
                long endTime = System.currentTimeMillis();
                System.out.println("\n===== 识别完成 =====");
                System.out.println("处理时间: " + (endTime - startTime) + " 毫秒");

                System.out.println("识别结果:");
                stringStringMap.forEach((key, value) -> System.out.println(key + ": " + value));
            } else {
                System.out.println(clientType.toUpperCase() + "服务不可用...");
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("错误: 识别失败 - " + e.getMessage());
        }
    }
}