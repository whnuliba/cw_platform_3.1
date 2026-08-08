//package com.chr.file.office;
//
///**
// * WordUtils
// * 2022/10/28 9:12
// *
// * @author wanghao
// * @vrsion 1.0
// * IntelliJ IDEA
// * chr-platform
// */
//import com.chr.file.FileUtils;
//import lombok.extern.slf4j.Slf4j;
//import org.docx4j.Docx4J;
//import org.docx4j.fonts.IdentityPlusMapper;
//import org.docx4j.fonts.Mapper;
//import org.docx4j.fonts.PhysicalFont;
//import org.docx4j.fonts.PhysicalFonts;
//import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
//import org.docx4j.org.apache.poi.util.IOUtils;
//
//import javax.servlet.http.HttpServletResponse;
//import java.io.*;
//@Slf4j
//public class WordUtils {
//    public static void main(String[] args) throws Exception {
//        WordUtils.convertDocxToPdf("C:\\test\\bak5.docx","C:/temp/test.pdf");
//    }
//    /**
//     * docx文档转换为PDF
//     * @param body 文档
//     * @param response 响应给前端
//     * @return pdf 输出流
//     * @throws Exception 可能为Docx4JException, FileNotFoundException, IOException等
//     */
//    public static void convertDocxToPdf(byte[] body ,String path,String fileName, HttpServletResponse response) throws Exception {
//        response.setContentType("application/pdf");
//        File docxFile = FileUtils.byteToFile(body, path ,fileName);
//        try {
//            WordprocessingMLPackage mlPackage = WordprocessingMLPackage.load(docxFile);
//            setFontMapper(mlPackage);
//            Docx4J.toPDF(mlPackage, response.getOutputStream());
//        }catch (Exception e){
//            e.printStackTrace();
//            log.error("docx文档转换为PDF失败");
//        }
//        FileUtils.deleteFile(docxFile);
//    }
//
//    /**
//     *
//     * @param inputStream 输入流
//     * @param outputStream 输出流
//     * @throws Exception
//     */
//    public static void convertDocxToPdf(InputStream inputStream,OutputStream outputStream) throws Exception {
//        try {
//            WordprocessingMLPackage mlPackage = WordprocessingMLPackage.load(inputStream);
//            setFontMapper(mlPackage);
//            Docx4J.toPDF(mlPackage, outputStream);
//        }catch (Exception e){
//            e.printStackTrace();
//            log.error("docx文档转换为PDF失败");
//        }finally {
//            if(inputStream!=null)
//                inputStream.close();
//        }
//    }
//
//    /**
//     * docx文档转换为PDF
//     *
//     * @param pdfPath PDF文档存储路径
//     * @throws Exception 可能为Docx4JException, FileNotFoundException, IOException等
//     */
//    public static void convertDocxToPdf(String docxPath, String pdfPath) throws Exception {
//
//        FileOutputStream fileOutputStream = null;
//        try {
//            File file = new File(docxPath);
//            fileOutputStream = new FileOutputStream(new File(pdfPath));
//            WordprocessingMLPackage mlPackage = WordprocessingMLPackage.load(file);
//            setFontMapper(mlPackage);
//            Docx4J.toPDF(mlPackage, new FileOutputStream(new File(pdfPath)));
//        }catch (Exception e){
//            e.printStackTrace();
//            log.error("docx文档转换为PDF失败");
//        }finally {
//            IOUtils.closeQuietly(fileOutputStream);
//        }
//    }
//
//    private static void setFontMapper(WordprocessingMLPackage mlPackage) throws Exception {
//        Mapper fontMapper = new IdentityPlusMapper();
//        //加载字体文件（解决linux环境下无中文字体问题）
//        if(PhysicalFonts.get("SimSun") == null) {
//            System.out.println("加载本地SimSun字体库");
////          PhysicalFonts.addPhysicalFonts("SimSun", WordUtils.class.getResource("/fonts/SIMSUN.TTC"));
//        }
//        fontMapper.put("隶书", PhysicalFonts.get("LiSu"));
//        fontMapper.put("宋体", PhysicalFonts.get("SimSun"));
//        fontMapper.put("微软雅黑", PhysicalFonts.get("Microsoft Yahei"));
//        fontMapper.put("黑体", PhysicalFonts.get("SimHei"));
//        fontMapper.put("楷体", PhysicalFonts.get("KaiTi"));
//        fontMapper.put("新宋体", PhysicalFonts.get("NSimSun"));
//        fontMapper.put("华文行楷", PhysicalFonts.get("STXingkai"));
//        fontMapper.put("华文仿宋", PhysicalFonts.get("STFangsong"));
//        fontMapper.put("仿宋", PhysicalFonts.get("FangSong"));
//        fontMapper.put("幼圆", PhysicalFonts.get("YouYuan"));
//        fontMapper.put("华文宋体", PhysicalFonts.get("STSong"));
//        fontMapper.put("华文中宋", PhysicalFonts.get("STZhongsong"));
//        fontMapper.put("等线", PhysicalFonts.get("SimSun"));
//        fontMapper.put("等线 Light", PhysicalFonts.get("SimSun"));
//        fontMapper.put("华文琥珀", PhysicalFonts.get("STHupo"));
//        fontMapper.put("华文隶书", PhysicalFonts.get("STLiti"));
//        fontMapper.put("华文新魏", PhysicalFonts.get("STXinwei"));
//        fontMapper.put("华文彩云", PhysicalFonts.get("STCaiyun"));
//        fontMapper.put("方正姚体", PhysicalFonts.get("FZYaoti"));
//        fontMapper.put("方正舒体", PhysicalFonts.get("FZShuTi"));
//        fontMapper.put("华文细黑", PhysicalFonts.get("STXihei"));
//        fontMapper.put("宋体扩展", PhysicalFonts.get("simsun-extB"));
//        fontMapper.put("仿宋_GB2312", PhysicalFonts.get("FangSong_GB2312"));
//        fontMapper.put("新細明體", PhysicalFonts.get("SimSun"));
//        //解决宋体（正文）和宋体（标题）的乱码问题
//        PhysicalFonts.put("PMingLiU", PhysicalFonts.get("SimSun"));
//        PhysicalFonts.put("新細明體", PhysicalFonts.get("SimSun"));
//        //宋体&新宋体
//        PhysicalFont simsunFont = PhysicalFonts.get("SimSun");
//        fontMapper.put("SimSun", simsunFont);
//        //设置字体
//        mlPackage.setFontMapper(fontMapper);
//    }
//
//}
