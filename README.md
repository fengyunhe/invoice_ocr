# 发票识别工具

这是一个基于Java、LmStudio（qwen3-vl-8b) 开发的发票OCR识别工具，支持识别PDF格式和多种图片格式的发票文件。

## 功能特点

- 支持PDF格式发票的OCR识别（自动转换为图片后识别）
- 支持多种图片格式（PNG、JPG、JPEG、TIFF、BMP、GIF）的发票识别
- 可配置的语言支持（默认英文，可添加中文语言包支持中文识别）
- 简单易用的命令行界面

## 技术栈

- Java 8
- Maven
- PDFBox（PDF处理）
- OkHttp（HTTP客户端）
- Gson（JSON处理）
- JUnit（测试框架）
- Mockito（测试辅助库）
- Lombok（代码简化工具）
- Qwen3-vl-8b（OCR引擎）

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

## 使用方法

### 命令行使用

使用包含依赖的jar包来运行程序：

```bash
# 识别PDF格式发票
java -jar target/invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar your_invoice.pdf

# 识别图片格式发票
java -jar target/invoice_ocr-1.0-SNAPSHOT-jar-with-dependencies.jar your_invoice.jpg
```

如果需要扩展功能，可以考虑以下方向：

1. 添加发票信息结构化提取功能，从识别结果中提取发票号码、金额等关键字段
2. 增加图像预处理功能，提高OCR识别精度
3. 添加GUI界面，提升用户体验
4. 集成更多语言包，支持多语言发票识别

## 许可证

本项目采用MIT许可证。

## 联系方式

如有问题或建议，欢迎提出。


## 赞助
![微信扫码](https://www.firegod.cn/wp-content/uploads/2025/10/IMG_0008-632x632.jpg)
