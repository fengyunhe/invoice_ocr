package cn.firegod.tools.invoiceocr;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * PDF工具类，用于将PDF文件转换为图片
 */
public class PDFUtil {
    
    /**
     * 将PDF文件转换为图片
     * @param pdfFilePath PDF文件路径
     * @param outputDir 输出图片目录
     * @param imageFormat 图片格式，如png、jpg等
     * @param dpi 分辨率，建议300以上以获得较好的OCR效果
     * @return 生成的图片文件列表
     * @throws IOException IO异常
     */
    public static List<File> pdfToImages(String pdfFilePath, String outputDir, String imageFormat, int dpi) throws IOException {
        List<File> imageFiles = new ArrayList<>();
        
        // 创建输出目录
        File outputDirectory = new File(outputDir);
        if (!outputDirectory.exists()) {
            outputDirectory.mkdirs();
        }
        
        // 加载PDF文档
        try (PDDocument document = PDDocument.load(new File(pdfFilePath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            
            // 获取PDF页数
            int pageCount = document.getNumberOfPages();
            
            System.out.println("PDF文件共有 " + pageCount + " 页");
            
            // 遍历每一页转换为图片
            for (int i = 0; i < pageCount; i++) {
                // 渲染PDF页面为BufferedImage
                BufferedImage image = renderer.renderImageWithDPI(i, dpi);
                
                // 生成图片文件名
                String imageFileName = outputDir + File.separator + "page_" + (i + 1) + "." + imageFormat;
                File imageFile = new File(imageFileName);
                
                // 保存图片
                ImageIO.write(image, imageFormat, imageFile);
                imageFiles.add(imageFile);
                
                System.out.println("已将第 " + (i + 1) + " 页转换为图片: " + imageFileName);
            }
        }
        
        return imageFiles;
    }
    
    /**
     * 将PDF文件转换为图片（使用默认参数）
     * @param pdfFilePath PDF文件路径
     * @return 生成的图片文件列表
     * @throws IOException IO异常
     */
    public static List<File> pdfToImages(String pdfFilePath) throws IOException {
        // 默认输出到系统临时目录，使用png格式，300dpi分辨率
        String outputDir = System.getProperty("java.io.tmpdir");
        return pdfToImages(pdfFilePath, outputDir, "png", 300);
    }
}