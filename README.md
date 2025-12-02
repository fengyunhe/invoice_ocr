# 发票OCR识别工具

这是一个基于Java和Tess4j开发的发票OCR识别工具，支持识别PDF格式和多种图片格式的发票文件。

## 功能特点

- 支持PDF格式发票的OCR识别（自动转换为图片后识别）
- 支持多种图片格式（PNG、JPG、JPEG、TIFF、BMP、GIF）的发票识别
- 可配置的语言支持（默认英文，可添加中文语言包支持中文识别）
- 识别结果保存为文本文件
- 简单易用的命令行界面

## 技术栈

- Java 8
- Maven
- Tess4j（OCR引擎）
- PDFBox（PDF处理）

## 安装和配置

### 1. 环境要求

- JDK 1.8 或更高版本
- Maven 3.0 或更高版本
- 操作系统：Windows、Linux、macOS

### 2. 构建项目

```bash
# 克隆或下载项目后进入项目目录
cd invoice_ocr

# 构建项目
mvn clean package
```

构建成功后，会在`target`目录下生成两个jar文件：
- `invoice_ocr-1.0-SNAPSHOT.jar`（不含依赖）
- `invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar`（包含所有依赖，推荐使用）

### 3. 语言包配置（可选）

默认情况下，Tess4j只包含英文语言包。如果需要识别中文发票，需要下载中文语言包：

1. 从 [Tesseract 语言数据下载页面](https://github.com/tesseract-ocr/tessdata) 下载 `chi_sim.traineddata`（简体中文）
2. 创建`tessdata`目录
3. 将下载的语言包放入`tessdata`目录

然后修改代码中的语言设置：

```java
// 改为支持中英文
OCRUtil ocrUtil = new OCRUtil("chi_sim+eng");
```

## 使用方法

### 命令行使用

使用包含依赖的jar包来运行程序：

```bash
# 识别PDF格式发票
java -jar target/invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar your_invoice.pdf

# 识别图片格式发票
java -jar target/invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar your_invoice.jpg
```

### 示例输出

```
===== 发票OCR识别工具 =====
开始处理PDF文件: your_invoice.pdf
PDF文件共有 1 页
已将第 1 页转换为图片: temp/page_1.png

===== 识别结果 =====
... OCR识别的文本内容 ...

===== 识别完成 =====
处理时间: 2500 毫秒
识别结果已保存到: your_invoice.pdf.txt
```

## 项目结构

```
src/main/java/com/invoiceocr/
├── App.java              # 主类，命令行入口
├── OCRUtil.java          # OCR识别核心工具类
└── PDFUtil.java          # PDF文件处理工具类
```

## 核心类说明

### 1. OCRUtil

OCR识别的核心工具类，封装了Tess4j的使用方法。

- `recognizeImage()`: 识别单张图片中的文字
- `recognizePDFInvoice()`: 识别PDF格式的发票
- `getDefaultInstance()`: 获取默认配置的OCR实例

### 2. PDFUtil

PDF文件处理工具类，用于将PDF文件转换为图片。

- `pdfToImages()`: 将PDF文件的每一页转换为图片

### 3. App

主类，提供命令行界面，处理用户输入的文件路径并调用相应的识别方法。

## 注意事项

1. **识别精度**：OCR识别的精度受多种因素影响，包括图片质量、分辨率、光线条件等。对于高质量的发票图片，识别效果较好。

2. **中文识别**：需要额外下载中文语言包并正确配置才能识别中文发票。

3. **PDF处理**：PDF文件会先转换为图片再进行识别，生成的临时图片保存在`temp`目录中。

4. **性能**：处理大文件或多页PDF时可能需要较长时间，请耐心等待。

## 扩展开发

如果需要扩展功能，可以考虑以下方向：

1. 添加发票信息结构化提取功能，从识别结果中提取发票号码、金额等关键字段
2. 增加图像预处理功能，提高OCR识别精度
3. 添加GUI界面，提升用户体验
4. 集成更多语言包，支持多语言发票识别

## 许可证

本项目采用MIT许可证。

## 联系方式

如有问题或建议，欢迎提出。