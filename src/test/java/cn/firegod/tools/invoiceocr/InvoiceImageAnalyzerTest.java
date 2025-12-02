package cn.firegod.tools.invoiceocr;

import junit.framework.TestCase;

import java.io.IOException;
import java.util.Map;

public class InvoiceImageAnalyzerTest extends TestCase {

    public void testAnalyzeInvoiceImage() throws IOException {
        Map<String, String> stringStringMap = new InvoiceImageAnalyzer()
                .analyzeInvoiceImage("src/test/resources/增值税电子普通发票.pdf");
        System.out.println(stringStringMap);
    }
}