package cn.firegod.tools.invoiceocr;

import java.io.IOException;
import java.util.Map;

import org.mockito.Mockito;

import junit.framework.TestCase;

public class InvoiceImageAnalyzerTest extends TestCase {

    public void testAnalyzeInvoiceImage() throws IOException {
        // 创建模拟的LLMClient
        LLMClient mockClient = Mockito.mock(LLMClient.class);

        // 设置模拟行为
        Mockito.when(mockClient.isServerRunning()).thenReturn(true);

        // 模拟模型返回的JSON结果
        String mockResponse = "{\"invoice_code\":\"021002300112\",\"invoice_number\":\"31123757\",\"invoice_date\":\"2025年11月13日\",\"seller_name\":\"辽宁交通投资有限责任公司\",\"seller_tax_id\":\"9121000008530810XM\",\"buyer_name\":\"西安西飞航空产业物流发展有限公司\",\"buyer_tax_id\":\"916101147700173435\",\"total_amount\":\"180.52\",\"license_plate\":\"陕A0Y6N7\",\"invoice_title\":\"辽宁增值税电子普通发票\",\"passage_start_date\":\"20251029\",\"passage_end_date\":\"20251031\",\"tax_rate\":\"3%\",\"tax_amount\":\"5.26\"}";
        Mockito.when(mockClient.analyzeInvoice(Mockito.anyString())).thenReturn(mockResponse);

        // 使用模拟客户端创建InvoiceImageAnalyzer
        InvoiceImageAnalyzer analyzer = new InvoiceImageAnalyzer(mockClient);

        // 调用分析方法
        Map<String, String> result = analyzer.analyzeInvoiceImage("src/test/resources/增值税电子普通发票.pdf");

        // 验证解析结果
        assertEquals("5.26", result.get("tax_amount"));
        assertEquals("西安西飞航空产业物流发展有限公司", result.get("buyer_name"));
        assertEquals("20251029", result.get("passage_start_date"));
        assertEquals("3%", result.get("tax_rate"));
        assertEquals("2025年11月13日", result.get("invoice_date"));
        assertEquals("9121000008530810XM", result.get("seller_tax_id"));
        assertEquals("916101147700173435", result.get("buyer_tax_id"));
        assertEquals("021002300112", result.get("invoice_code"));
        assertEquals("陕A0Y6N7", result.get("license_plate"));
        assertEquals("辽宁交通投资有限责任公司", result.get("seller_name"));
        assertEquals("180.52", result.get("total_amount"));
        assertEquals("20251031", result.get("passage_end_date"));
        assertTrue(result.get("invoice_title").contains("辽宁增值税电子普通发票"));
        assertEquals("31123757", result.get("invoice_number"));
    }

    public void testAnalyzeInvoiceImage2() throws IOException {

        // 使用LMStudioClient创建InvoiceImageAnalyzer
        InvoiceImageAnalyzer analyzer = new InvoiceImageAnalyzer("lmstudio");
        // 也可以使用OllamaClient
        analyzer = new InvoiceImageAnalyzer("ollama");

        // 调用分析方法
        Map<String, String> result = analyzer.analyzeInvoiceImage("src/test/resources/增值税电子普通发票.pdf");

        // 验证解析结果
        assertEquals("5.26", result.get("tax_amount"));
        assertEquals("西安西飞航空产业物流发展有限公司", result.get("buyer_name"));
        assertEquals("20251029", result.get("passage_start_date"));
        assertEquals("3%", result.get("tax_rate"));
        assertEquals("2025年11月13日", result.get("invoice_date"));
        assertEquals("9121000008530810XM", result.get("seller_tax_id"));
        assertEquals("916101147700173435", result.get("buyer_tax_id"));
        assertEquals("021002300112", result.get("invoice_code"));
        assertEquals("陕A0Y6N7", result.get("license_plate"));
        assertEquals("辽宁交通投资有限责任公司", result.get("seller_name"));
        assertEquals("180.52", result.get("total_amount"));
        assertEquals("20251031", result.get("passage_end_date"));
        assertEquals("31123757", result.get("invoice_number"));
        assertTrue(result.get("invoice_title").contains("辽宁增值税电子普通发票"));
    }

    public void testClientCreation() throws IOException {
        // 测试默认构造函数创建的是LMStudioClient
        InvoiceImageAnalyzer analyzer1 = new InvoiceImageAnalyzer();
        assertNotNull(analyzer1);

        // 测试使用lmstudio参数创建的是LMStudioClient
        InvoiceImageAnalyzer analyzer2 = new InvoiceImageAnalyzer("lmstudio");
        assertNotNull(analyzer2);

        // 测试使用ollama参数创建的是OllamaClient
        InvoiceImageAnalyzer analyzer3 = new InvoiceImageAnalyzer("ollama");
        assertNotNull(analyzer3);
    }
}