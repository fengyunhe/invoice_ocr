package cn.firegod.tools.invoiceocr;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import net.sourceforge.tess4j.util.LoadLibs;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * OCR工具类，用于发票文字识别
 */
public class OCRUtil {
    
    private Tesseract tesseract;
    
    /**
     * 默认构造函数，使用英文语言包
     */
    public OCRUtil() {
        initTesseract(null);
    }
    
    /**
     * 构造函数，指定语言
     * @param language 语言代码，如chi_sim(简体中文)、eng(英文)，多个语言用+连接
     */
    public OCRUtil(String language) {
        initTesseract(language);
    }
    
    /**
     * 初始化Tesseract
     * @param language 语言代码
     */
    private void initTesseract(String language) {
        tesseract = new Tesseract();
        
        // 设置Tess4j的本地库目录
        File tessDataFolder = LoadLibs.extractTessResources("tessdata");
        tesseract.setDatapath(tessDataFolder.getAbsolutePath());
        
        // 设置语言
        if (language != null) {
            tesseract.setLanguage(language);
        } else {
            // 默认使用英文，如果需要中文识别，可以设置为"chi_sim+eng"
            tesseract.setLanguage("eng");
        }
        
        // 设置OCR引擎模式
        tesseract.setOcrEngineMode(1); // OEM_TESSERACT_ONLY
        
        // 设置页面分割模式
        tesseract.setPageSegMode(3); // PSM_AUTO
    }
    
    /**
     * 设置语言包
     * @param language 语言代码
     */
    public void setLanguage(String language) {
        tesseract.setLanguage(language);
    }
    
    /**
     * 设置语言数据路径
     * @param dataPath 语言数据路径
     */
    public void setDatapath(String dataPath) {
        tesseract.setDatapath(dataPath);
    }
    
    /**
     * 识别图片中的文字
     * @param imageFile 图片文件
     * @return 识别出的文字
     * @throws TesseractException Tesseract异常
     */
    public String recognizeImage(File imageFile) throws TesseractException {
        if (!imageFile.exists()) {
            throw new IllegalArgumentException("图片文件不存在: " + imageFile.getAbsolutePath());
        }
        
        return tesseract.doOCR(imageFile);
    }
    
    /**
     * 识别图片中的文字
     * @param imagePath 图片文件路径
     * @return 识别出的文字
     * @throws TesseractException Tesseract异常
     */
    public String recognizeImage(String imagePath) throws TesseractException {
        return recognizeImage(new File(imagePath));
    }
    
    /**
     * 识别多个图片中的文字
     * @param imageFiles 图片文件列表
     * @return 每一页的识别结果列表
     * @throws TesseractException Tesseract异常
     */
    public List<String> recognizeImages(List<File> imageFiles) throws TesseractException {
        List<String> results = new ArrayList<>();
        
        for (File imageFile : imageFiles) {
            results.add(recognizeImage(imageFile));
        }
        
        return results;
    }
    
    /**
     * 识别PDF发票
     * @param pdfFilePath PDF文件路径
     * @return 识别结果
     * @throws Exception 异常
     */
    public String recognizePDFInvoice(String pdfFilePath) throws Exception {
        // 将PDF转换为图片
        List<File> imageFiles = PDFUtil.pdfToImages(pdfFilePath);
        
        // 识别所有图片
        List<String> results = recognizeImages(imageFiles);
        
        // 合并结果
        StringBuilder combinedResult = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            combinedResult.append("===== 第 ").append(i + 1).append(" 页 =====\n");
            combinedResult.append(results.get(i)).append("\n");
        }
        
        return combinedResult.toString();
    }
    
    /**
     * 获取默认的OCR工具实例，支持中英文识别
     * @return OCR工具实例
     */
    public static OCRUtil getDefaultInstance() {
        // 注意：需要下载中文语言包才能正常识别中文
        return new OCRUtil("chi_sim+eng");
    }
}