package cn.firegod.tools.invoiceocr;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import net.sourceforge.tess4j.TesseractException;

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
            System.out.println("  java -jar invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar <文件路径>");
            System.out.println("  支持的文件格式: PDF, PNG, JPG, JPEG, TIFF, BMP");
            System.out.println();
            System.out.println("示例:");
            System.out.println("  java -jar invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar invoice.pdf");
            System.out.println("  java -jar invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar invoice.jpg");
            return;
        }
        
        String filePath = args[0];
        File file = new File(filePath);
        
        // 检查文件是否存在
        if (!file.exists()) {
            System.out.println("错误: 文件不存在 - " + filePath);
            return;
        }
        
        try {
            // 获取文件扩展名
            String fileName = file.getName();
            String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
            
            // 创建OCR工具实例
            // 注意：默认使用英文识别，如果需要中文识别，需要下载中文语言包并放在tessdata目录下
            OCRUtil ocrUtil = new OCRUtil();
            
            String result;
            long startTime = System.currentTimeMillis();
            
            // 根据文件类型选择不同的处理方式
            if ("pdf".equals(extension)) {
                System.out.println("开始处理PDF文件: " + filePath);
                // 处理PDF文件
                result = ocrUtil.recognizePDFInvoice(filePath);
            } else if (isImageFormat(extension)) {
                System.out.println("开始处理图片文件: " + filePath);
                // 处理图片文件
                result = ocrUtil.recognizeImage(filePath);
            } else {
                System.out.println("错误: 不支持的文件格式 - " + extension);
                return;
            }
            
            long endTime = System.currentTimeMillis();
            
            // 输出识别结果
            System.out.println("\n===== 识别结果 =====");
            System.out.println(result);
            
            // 保存结果到文件
            String outputFileName = fileName + ".txt";
            Files.write(Paths.get(outputFileName), result.getBytes());
            
            System.out.println("\n===== 识别完成 =====");
            System.out.println("处理时间: " + (endTime - startTime) + " 毫秒");
            System.out.println("识别结果已保存到: " + outputFileName);
            
        } catch (TesseractException e) {
            System.out.println("OCR识别错误:");
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("文件操作错误:");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("发生未知错误:");
            e.printStackTrace();
        }
    }
    
    /**
     * 检查是否为支持的图片格式
     * @param extension 文件扩展名
     * @return 是否为支持的图片格式
     */
    private static boolean isImageFormat(String extension) {
        String[] supportedFormats = {"png", "jpg", "jpeg", "tiff", "bmp", "gif"};
        for (String format : supportedFormats) {
            if (format.equals(extension)) {
                return true;
            }
        }
        return false;
    }
}
