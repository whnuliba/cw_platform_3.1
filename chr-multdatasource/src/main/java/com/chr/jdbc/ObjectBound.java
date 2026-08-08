package com.chr.jdbc;

import com.chr.common.exception.BussinessException;
import com.chr.utils.ClassUtil;
import com.chr.utils.DateUtils;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Date;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Class ObjectBound
 * @author: wanghao
 * @Date:2022/3/8 8:05
 * @Version 1.0
 */
public class ObjectBound {
    /**
     * CSV文件列分隔符
     */
    private static final String CSV_COLUMN_SEPARATOR = ",";

    /**
     * CSV文件行分隔符
     */
    private static final String CSV_ROW_SEPARATOR = System.lineSeparator();

    public static  <E> List<E> resolve(ResultSet rs, Class<E> clazz) throws SQLException, IllegalAccessException, InstantiationException {
        Field [] fields = ClassUtil.getAllFields(clazz);
        List<Field> fieldList = Arrays.asList(fields);
        List<E> result = new ArrayList<>();
        Map<String,Field> fieldMap =fieldList.stream().filter(f->!Modifier.isFinal(f.getModifiers())
                && !Modifier.isStatic(f.getModifiers())
                && !Modifier.isTransient(f.getModifiers())).collect(Collectors.toMap(Field::getName, c->c));
        ResultSetMetaData rsm = rs.getMetaData();
        int colCount = rsm.getColumnCount();
        while (rs.next()){
            E e = clazz.newInstance();
            for(int i=0;i<colCount;i++){
                String originCol=rsm.getColumnName(i+1);
                String colName = ClassUtil.ConvertLower(originCol);
                if(fieldMap.containsKey(colName)){
                    Field field = fieldMap.get(colName);
                    if(Modifier.isPrivate(field.getModifiers())){
                        field.setAccessible(true);
                    }
                    String trgTypeStr = field.getType().getTypeName();
                    if(rs.getObject(originCol)==null)
                        continue;

                    String srcTypeStr = rs.getObject(originCol).getClass().getName();
                    Object target = rs.getObject(originCol);

                    if(!trgTypeStr.equals(srcTypeStr)){
                        //需要进行对象转换目标转为源对象
                        if("java.time.LocalDateTime".equals(trgTypeStr) && "java.util.Date".equals(srcTypeStr))
                            target = DateUtils.asLocalDateTime((Date) rs.getObject(originCol));
                        if("java.time.LocalDate".equals(trgTypeStr) && "java.util.Date".equals(srcTypeStr))
                            target = DateUtils.asLocalDate((Date) rs.getObject(originCol));
                        if("java.time.LocalDate".equals(srcTypeStr) && "java.util.Date".equals(trgTypeStr))
                            target = DateUtils.asDate((LocalDate) rs.getObject(originCol));
                        if("java.time.LocalDateTime".equals(srcTypeStr) && "java.util.Date".equals(trgTypeStr))
                            target = DateUtils.asDate((LocalDateTime) rs.getObject(originCol));
                        if("java.sql.Timestamp".equals(trgTypeStr) && "java.util.Date".equals(srcTypeStr)){
                            target =new Timestamp(((Date) rs.getObject(originCol)).getTime());
                        }
                        if("java.sql.Timestamp".equals(srcTypeStr) && "java.util.Date".equals(trgTypeStr))
                            target = DateUtils.asDate(((Timestamp) rs.getObject(originCol)).toLocalDateTime());
                        if("oracle.sql.TIMESTAMP".equals(srcTypeStr)){
                            try {
                                Method method =target.getClass().getMethod("localDateTimeValue");
                                LocalDateTime localDateTime = (LocalDateTime) method.invoke(rs.getObject(originCol));
                                target = DateUtils.asDate(localDateTime);
                            } catch (NoSuchMethodException ex) {
                                throw new RuntimeException(ex);
                            } catch (InvocationTargetException ex) {
                                throw new RuntimeException(ex);
                            } catch (IllegalAccessException ex) {
                                throw new RuntimeException(ex);
                            }
                        }

                    }
                    if(target instanceof Clob){
                        if(field.getType().getName().equals("java.sql.Clob") || field.getType().getName().equals("java.sql.NClob") )
                        {
                            field.set(e,target);
                        }else {
                            field.set(e,ClobToString((Clob) target));
                        }
                        continue;
                    }
                    //java.time.LocalDateTime
                    field.set(e,target);
                }
            }
            result.add(e);
        }
        return result;
    }

    public static  <E> List<E> resolveBySetMethod(ResultSet rs, Class<E> clazz) throws SQLException, InvocationTargetException, IllegalAccessException, InstantiationException {
        Method[] methods = ClassUtil.getAllMethod(clazz);
        List<Method> methodList = Arrays.asList(methods);
        List<E> result = new ArrayList<>();
        Map<String,Method> methodMap =methodList.stream().filter(f->!Modifier.isFinal(f.getModifiers())
                && !Modifier.isTransient(f.getModifiers())).collect(Collectors.toMap(Method::getName, c->c));
        ResultSetMetaData rsm = rs.getMetaData();
        int colCount = rsm.getColumnCount();
        while (rs.next()){
            E e = clazz.newInstance();
            for(int i=0;i<colCount;i++){
                String originCol=rsm.getColumnName(i+1);
                String colName = "set"+ClassUtil.ConvertLower(originCol);
                if(methodMap.containsKey(colName)){
                    Method method = methodMap.get(colName);
                    if(Modifier.isPrivate(method.getModifiers())){
                        continue;
                    }
                    method.invoke(e,rs.getObject(originCol));
                }
            }
            result.add(e);
        }
        return result;
    }

    public static  List<Map<String,Object>> resolve(ResultSet rs) throws SQLException{
        ResultSetMetaData rsm = rs.getMetaData();
        int colCount = rsm.getColumnCount();
        List<Map<String,Object>> result = new ArrayList<>();
        while (rs.next()){
            Map<String,Object> map = new HashMap<>();
            for(int i=0;i<colCount;i++){
                String originCol=rsm.getColumnName(i+1);
                //String colName = ClassUtil.ConvertLower(originCol);
                map.put(originCol,dataConvert(rs.getObject(originCol)));
            }
            result.add(map);
        }
        return result;
    }


    public static void resolveXls(ResultSet rs, Map<String,String> fields, OutputStream os) throws SQLException, IOException {
        ResultSetMetaData rsm = rs.getMetaData();
        int colCount = rsm.getColumnCount();
        List<Map<String,Object>> result = new ArrayList<>();
        List<String> cols = new ArrayList<>();
        for(int i=0;i<colCount;i++){
            cols.add(rsm.getColumnName(i+1));
        }
        List<String> content = new ArrayList<>();
        fields.forEach((k,v)->{
            content.add(v);
        });
        Set<String> colKeys =fields.keySet();
        HSSFWorkbook xssfWorkbook = new HSSFWorkbook();
        HSSFSheet xssfSheet = xssfWorkbook.createSheet();
        HSSFRow row = xssfSheet.createRow(0);
        for (int i = 0;i<content.size();i++){
            HSSFCell cell = row.createCell(i);
            cell.setCellValue(content.get(i));
        }
        int i = 1;
        while (rs.next()){
            HSSFRow rowBody = xssfSheet.createRow(i);
            int j = 0;
            for(String k :colKeys){
                HSSFCell cell = rowBody.createCell(j);
                if(cols.contains(k)){
                    Object o = dataConvert(rs.getObject(k));

                    if(o==null)
                        cell.setCellValue(o==null?"":o.toString());
                    else if(o instanceof Date)
                        cell.setCellValue((Date)o);
                    else if(o instanceof String )
                        cell.setCellValue(o.toString());
                    else if(o instanceof LocalDateTime)
                        cell.setCellValue((LocalDateTime)o);
                    else if(o instanceof Boolean)
                        cell.setCellValue((Boolean)o);
                    else if(o instanceof Double)
                        cell.setCellValue((Double)o);
                    else if(o instanceof RichTextString)
                        cell.setCellValue((RichTextString) o);
                    else if(o instanceof Calendar)
                        cell.setCellValue((Calendar) o);
                    else {
                        cell.setCellValue(o.toString());
                    }
                }else{
                    cell.setCellValue("");
                }
                j++;
            }
            i++;
        }
        xssfWorkbook.write(os);
        os.flush();
    }

    public static void resolveXlsx(ResultSet rs, Map<String,String> fields, OutputStream os) throws SQLException, IOException {
        ResultSetMetaData rsm = rs.getMetaData();
        int colCount = rsm.getColumnCount();
        List<Map<String,Object>> result = new ArrayList<>();
        List<String> cols = new ArrayList<>();
        for(int i=0;i<colCount;i++){
            cols.add(rsm.getColumnName(i+1));
        }
        List<String> content = new ArrayList<>();
        fields.forEach((k,v)->{
            content.add(v);
        });
        Set<String> colKeys =fields.keySet();
        SXSSFWorkbook xssfWorkbook = new SXSSFWorkbook(3000);
        SXSSFSheet xssfSheet = xssfWorkbook.createSheet();
        SXSSFRow row = xssfSheet.createRow(0);
        for (int i = 0;i<content.size();i++){
            SXSSFCell cell = row.createCell(i);
            cell.setCellValue(content.get(i));
        }
        int i = 1;
        while (rs.next()){
            SXSSFRow rowBody = xssfSheet.createRow(i);
            int j = 0;
            for(String k :colKeys){
                SXSSFCell cell = rowBody.createCell(j);
                if(cols.contains(k)){
                    Object o = dataConvert(rs.getObject(k));
                    if(o==null)
                        cell.setCellValue(o==null?"":o.toString());
                    else if(o instanceof Date)
                        cell.setCellValue((Date)o);
                    else if(o instanceof String )
                        cell.setCellValue(o.toString());
                    else if(o instanceof LocalDateTime)
                        cell.setCellValue((LocalDateTime)o);
                    else if(o instanceof Boolean)
                        cell.setCellValue((Boolean)o);
                    else if(o instanceof Double)
                        cell.setCellValue((Double)o);
                    else if(o instanceof RichTextString)
                        cell.setCellValue((RichTextString) o);
                    else if(o instanceof Calendar)
                        cell.setCellValue((Calendar) o);
                    else {
                        cell.setCellValue(o==null?"":o.toString());
                    }
                }else{
                    cell.setCellValue("");
                }
                j++;
            }
            i++;
        }
        xssfWorkbook.write(os);
        os.flush();
    }




    public static void resolve(ResultSet rs, Map<String,String> fields, OutputStream os) throws SQLException, IOException {
        ResultSetMetaData rsm = rs.getMetaData();
        int colCount = rsm.getColumnCount();
        List<Map<String,Object>> result = new ArrayList<>();
        List<String> cols = new ArrayList<>();
        for(int i=0;i<colCount;i++){
            cols.add(rsm.getColumnName(i+1));
        }
        StringBuilder stringBuilder = new StringBuilder();
        List<String> content = new ArrayList<>();
        fields.forEach((k,v)->{
            content.add(v);
        });

        stringBuilder.append(String.join(CSV_COLUMN_SEPARATOR,content)+CSV_ROW_SEPARATOR);
        Set<String> colKeys =fields.keySet();
        while (rs.next()){
            Map<String,Object> map = new HashMap<>();
            content.clear();
            for(String k :colKeys){
                if(cols.contains(k)){
                    Object o = dataConvert(rs.getObject(k));
                    content.add(o==null?"":o.toString());
                }else{
                    content.add("");
                }
            }
            stringBuilder.append(String.join(CSV_COLUMN_SEPARATOR,content)+CSV_ROW_SEPARATOR);
        }
        os.write(stringBuilder.toString().getBytes("GBK"));
        os.flush();
    }




    public static void resolveMap(List<Map<String,Object>> rs, OutputStream os) throws IOException {
        Map<String,Object> header = rs.get(0);

        StringBuilder stringBuilder = new StringBuilder();
        List<String> content = new ArrayList<>();
        header.forEach((k,v)->{
            content.add(k);
        });
        stringBuilder.append(String.join(CSV_COLUMN_SEPARATOR,content)+CSV_ROW_SEPARATOR);
        rs.forEach(item->{
            content.clear();
            Iterator<Map.Entry<String,Object>> iter = item.entrySet().iterator();
            while (iter.hasNext()){
                Map.Entry<String,Object> entry = iter.next();
                Object value = entry.getValue();
                Object o = dataConvert(value);
                content.add(o==null?"":o.toString());
            }
            stringBuilder.append(String.join(CSV_COLUMN_SEPARATOR,content)+CSV_ROW_SEPARATOR);
        });
        os.write(stringBuilder.toString().getBytes("GBK"));
        os.flush();
    }


    public static void resolveMapByStream(Stream<Map> rs, Map<String,String> fields, OutputStream os) throws IOException {

        if(rs==null)
            return;
        //处理流中的数据
        StringBuilder stringBuilder = new StringBuilder();
        List<String> content = new ArrayList<>();
        rs.forEach(item->{
            content.clear();
            if("".equals(stringBuilder.toString())){
                fields.forEach((k,v)->{
                    if(item.containsKey(k)){
                        content.add(v);
                    }
                });
                stringBuilder.append(String.join(CSV_COLUMN_SEPARATOR,content)+CSV_ROW_SEPARATOR);
                content.clear();
            }
            Iterator<Map.Entry<String,String>> iter = fields.entrySet().iterator();
            while (iter.hasNext()){
                Map.Entry<String,String> entry = iter.next();
                String key = entry.getKey();
                if(!item.containsKey(key))
                    continue;
                Object value =item.get(key);
                Object o = dataConvert(value);
                content.add(o==null?"":o.toString());
            }
            stringBuilder.append(String.join(CSV_COLUMN_SEPARATOR,content)+CSV_ROW_SEPARATOR);
        });
        os.write(stringBuilder.toString().getBytes("GBK"));
        os.flush();
    }


    public static void exportMapXlsxByStream(Stream<Map> rs,Map<String,String> fields, OutputStream os) throws IOException {
        if(rs==null)
            return;
        //处理流中的数据
        SXSSFWorkbook xssfWorkbook = new SXSSFWorkbook();
        SXSSFSheet xssfSheet = xssfWorkbook.createSheet();
        Set<String> keys =fields.keySet();
        ArrayList<String> headerList = new ArrayList<String>(keys);
        rs.forEach(c->{
            if(xssfSheet.getLastRowNum()==-1){
                SXSSFRow row = xssfSheet.createRow(0);
                for (int i = 0;i<headerList.size();i++){
                    if(c.containsKey(headerList.get(i))){
                        SXSSFCell cell = row.createCell(i);
                        cell.setCellValue(fields.get(headerList.get(i)));
                    }
                }
            }

            SXSSFRow rowBody = xssfSheet.createRow(xssfSheet.getLastRowNum()+1);
            Map<String,Object> data = c;
            //Iterator<Map.Entry<String,Object>> iter = data.entrySet().iterator();
            Iterator<Map.Entry<String,String>> iter = fields.entrySet().iterator();

            int j = 0;
            while (iter.hasNext()){
                Map.Entry<String,String> entry = iter.next();
                String key = entry.getKey();
                if(!data.containsKey(key)){
                    continue;
                }
                Object value = data.get(key);
                Object o = dataConvert(value);
                SXSSFCell cell = rowBody.createCell(j);
                if(o==null)
                    cell.setCellValue(o==null?"":o.toString());
                else if(o instanceof Date)
                    cell.setCellValue((Date)o);
                else if(o instanceof String )
                    cell.setCellValue(o.toString());
                else if(o instanceof LocalDateTime)
                    cell.setCellValue((LocalDateTime)o);
                else if(o instanceof Boolean)
                    cell.setCellValue((Boolean)o);
                else if(o instanceof Double)
                    cell.setCellValue((Double)o);
                else if(o instanceof RichTextString)
                    cell.setCellValue((RichTextString) o);
                else if(o instanceof Calendar)
                    cell.setCellValue((Calendar) o);
                else {
                    cell.setCellValue(o==null?"":o.toString());
                }
                j++;
            }
        });
        xssfWorkbook.write(os);
        os.flush();
    }

    public static void exportMapXlsByStream(Stream<Map> rs,Map<String,String> fields, OutputStream os) throws IOException {
        if(rs==null)
            return;
        HSSFWorkbook xssfWorkbook = new HSSFWorkbook();
        HSSFSheet xssfSheet = xssfWorkbook.createSheet();
        Set<String> keys =fields.keySet();
        ArrayList<String> headerList = new ArrayList<String>(keys);

        rs.forEach(c->{
            if(xssfSheet.getLastRowNum()==-1){
                HSSFRow row = xssfSheet.createRow(0);
                for (int i = 0;i<headerList.size();i++){
                    if(c.containsKey(headerList.get(i))){
                        HSSFCell cell = row.createCell(i);
                        cell.setCellValue(fields.get(headerList.get(i)));
                    }
                }
            }

            HSSFRow rowBody = xssfSheet.createRow(xssfSheet.getLastRowNum()+1);
            Map<String,Object> data = c;
            Iterator<Map.Entry<String,String>> iter = fields.entrySet().iterator();
            int j = 0;
            while (iter.hasNext()){

                Map.Entry<String,String> entry = iter.next();
                String key = entry.getKey();
                if(!data.containsKey(key)){
                    continue;
                }

                Object value = data.get(key);
                Object o = dataConvert(value);
                HSSFCell cell = rowBody.createCell(j);
                if(o==null)
                    cell.setCellValue(o==null?"":o.toString());
                else if(o instanceof Date)
                    cell.setCellValue((Date)o);
                else if(o instanceof String )
                    cell.setCellValue(o.toString());
                else if(o instanceof LocalDateTime)
                    cell.setCellValue((LocalDateTime)o);
                else if(o instanceof Boolean)
                    cell.setCellValue((Boolean)o);
                else if(o instanceof Double)
                    cell.setCellValue((Double)o);
                else if(o instanceof RichTextString)
                    cell.setCellValue((RichTextString) o);
                else if(o instanceof Calendar)
                    cell.setCellValue((Calendar) o);
                else {
                    cell.setCellValue(o==null?"":o.toString());
                }
                j++;
            }

        });
        xssfWorkbook.write(os);
        os.flush();
    }

    public static void resolveMap(List<Map<String,Object>> rs,Map<String,String> fields, OutputStream os) throws IOException {
        Map<String,Object> header = rs.get(0);

        StringBuilder stringBuilder = new StringBuilder();
        List<String> content = new ArrayList<>();
        fields.forEach((k,v)->{
            if(header.containsKey(k)){
                content.add(v);
            }
        });
        stringBuilder.append(String.join(CSV_COLUMN_SEPARATOR,content)+CSV_ROW_SEPARATOR);
        rs.forEach(item->{
            content.clear();
            Iterator<Map.Entry<String,String>> iter = fields.entrySet().iterator();
            while (iter.hasNext()){
                Map.Entry<String,String> entry = iter.next();
                String key = entry.getKey();
                if(!item.containsKey(key))
                    continue;
                Object value =item.get(key);
                Object o = dataConvert(value);
                content.add(o==null?"":o.toString());
            }
            stringBuilder.append(String.join(CSV_COLUMN_SEPARATOR,content)+CSV_ROW_SEPARATOR);
        });
        os.write(stringBuilder.toString().getBytes("GBK"));
        os.flush();
    }
    public static void exportMapXlsx(List<Map<String,Object>> rs,Map<String,String> fields, OutputStream os) throws IOException {
        if(rs ==null || rs.size()==0)
            throw new BussinessException("数据未空");
        SXSSFWorkbook xssfWorkbook = new SXSSFWorkbook(1000);
        SXSSFSheet xssfSheet = xssfWorkbook.createSheet();
        Map<String,Object> header = rs.get(0);
        SXSSFRow row = xssfSheet.createRow(0);
        Set<String> keys =fields.keySet();
        ArrayList<String> headerList = new ArrayList<String>(keys);


        for (int i = 0;i<headerList.size();i++){
            if(header.containsKey(headerList.get(i))){
                SXSSFCell cell = row.createCell(i);
                cell.setCellValue(fields.get(headerList.get(i)));
            }
        }

        for (int i=0;i<rs.size();i++){
            SXSSFRow rowBody = xssfSheet.createRow(i+1);
            Map<String,Object> data = rs.get(i);
            //Iterator<Map.Entry<String,Object>> iter = data.entrySet().iterator();
            Iterator<Map.Entry<String,String>> iter = fields.entrySet().iterator();

            int j = 0;
            while (iter.hasNext()){
                Map.Entry<String,String> entry = iter.next();
                String key = entry.getKey();
                if(!data.containsKey(key)){
                    continue;
                }
                Object value = data.get(key);
                Object o = dataConvert(value);
                SXSSFCell cell = rowBody.createCell(j);
                if(o==null)
                    cell.setCellValue(o==null?"":o.toString());
                else if(o instanceof Date)
                    cell.setCellValue((Date)o);
                else if(o instanceof String )
                    cell.setCellValue(o.toString());
                else if(o instanceof LocalDateTime)
                    cell.setCellValue((LocalDateTime)o);
                else if(o instanceof Boolean)
                    cell.setCellValue((Boolean)o);
                else if(o instanceof Double)
                    cell.setCellValue((Double)o);
                else if(o instanceof RichTextString)
                    cell.setCellValue((RichTextString) o);
                else if(o instanceof Calendar)
                    cell.setCellValue((Calendar) o);
                else {
                    cell.setCellValue(o==null?"":o.toString());
                }
                j++;
            }
        }
        rs.clear();
        xssfWorkbook.write(os);
        os.flush();
    }


    public static void exportMapXlsx(List<Map<String,Object>> rs, OutputStream os) throws IOException {
        if(rs ==null || rs.size()==0)
            throw new BussinessException("数据未空");
        SXSSFWorkbook xssfWorkbook = new SXSSFWorkbook(3000);
        SXSSFSheet xssfSheet = xssfWorkbook.createSheet();
        Map<String,Object> header = rs.get(0);
        SXSSFRow row = xssfSheet.createRow(0);
        Set<String> keys =header.keySet();
        ArrayList<String> headerList = new ArrayList<String>(keys);
        for (int i = 0;i<keys.size();i++){
            SXSSFCell cell = row.createCell(i);
            cell.setCellValue(headerList.get(i));
        }
        for (int i=0;i<rs.size();i++){
            SXSSFRow rowBody = xssfSheet.createRow(i+1);
            Map<String,Object> data = rs.get(i);
            Iterator<Map.Entry<String,Object>> iter = data.entrySet().iterator();
            int j = 0;
            while (iter.hasNext()){
                Map.Entry<String,Object> entry = iter.next();
                Object value = entry.getValue();
                Object o = dataConvert(value);
                SXSSFCell cell = rowBody.createCell(j);
                if(o==null)
                    cell.setCellValue(o==null?"":o.toString());
                else if(o instanceof Date)
                    cell.setCellValue((Date)o);
                else if(o instanceof String )
                    cell.setCellValue(o.toString());
                else if(o instanceof LocalDateTime)
                    cell.setCellValue((LocalDateTime)o);
                else if(o instanceof Boolean)
                    cell.setCellValue((Boolean)o);
                else if(o instanceof Double)
                    cell.setCellValue((Double)o);
                else if(o instanceof RichTextString)
                    cell.setCellValue((RichTextString) o);
                else if(o instanceof Calendar)
                    cell.setCellValue((Calendar) o);
                else {
                    cell.setCellValue(o==null?"":o.toString());
                }
                j++;
            }
        }
        rs.clear();
        xssfWorkbook.write(os);
        os.flush();
    }



    public static void exportListXlsx(List<List<Object>> rs, OutputStream os) throws IOException {
        if(rs ==null || rs.size()==0)
            throw new BussinessException("数据未空");
        SXSSFWorkbook xssfWorkbook = new SXSSFWorkbook(3000);
        SXSSFSheet xssfSheet = xssfWorkbook.createSheet();
        List<Object> header = rs.get(0);
        SXSSFRow row = xssfSheet.createRow(0);
        for (int i = 0;i<header.size();i++){
            SXSSFCell cell = row.createCell(i);
            cell.setCellValue(header.get(i).toString());
        }
        for (int i=0;i<rs.size();i++){
            SXSSFRow rowBody = xssfSheet.createRow(i+1);
            List<Object> data = rs.get(i);
            int j = 0;
            for (Object value : data){
                //Map.Entry<String,Object> entry = iter.next();
                // Object value = entry.getValue();
                Object o = dataConvert(value);
                SXSSFCell cell = rowBody.createCell(j);
                if(o==null)
                    cell.setCellValue(o==null?"":o.toString());
                else if(o instanceof Date)
                    cell.setCellValue((Date)o);
                else if(o instanceof String )
                    cell.setCellValue(o.toString());
                else if(o instanceof LocalDateTime)
                    cell.setCellValue((LocalDateTime)o);
                else if(o instanceof Boolean)
                    cell.setCellValue((Boolean)o);
                else if(o instanceof Double)
                    cell.setCellValue((Double)o);
                else if(o instanceof RichTextString)
                    cell.setCellValue((RichTextString) o);
                else if(o instanceof Calendar)
                    cell.setCellValue((Calendar) o);
                else {
                    cell.setCellValue(o==null?"":o.toString());
                }
                j++;
            }
        }
        xssfWorkbook.write(os);
        os.flush();
    }


    public static void exportMapXls(List<Map<String,Object>> rs,Map<String,String> fields, OutputStream os) throws IOException {
        if(rs ==null || rs.size()==0)
            throw new BussinessException("数据未空");
        HSSFWorkbook xssfWorkbook = new HSSFWorkbook();
        HSSFSheet xssfSheet = xssfWorkbook.createSheet();
        Map<String,Object> header = rs.get(0);
        HSSFRow row = xssfSheet.createRow(0);
        Set<String> keys =fields.keySet();
        ArrayList<String> headerList = new ArrayList<String>(keys);
        for (int i = 0;i<headerList.size();i++){
            if(header.containsKey(headerList.get(i))){
                HSSFCell cell = row.createCell(i);
                cell.setCellValue(fields.get(headerList.get(i)));
            }
        }
        for (int i=0;i<rs.size();i++){
            HSSFRow rowBody = xssfSheet.createRow(i+1);
            Map<String,Object> data = rs.get(i);
            Iterator<Map.Entry<String,String>> iter = fields.entrySet().iterator();
            int j = 0;
            while (iter.hasNext()){

                Map.Entry<String,String> entry = iter.next();
                String key = entry.getKey();
                if(!data.containsKey(key)){
                    continue;
                }

                Object value = data.get(key);
                Object o = dataConvert(value);
                HSSFCell cell = rowBody.createCell(j);
                if(o==null)
                    cell.setCellValue(o==null?"":o.toString());
                else if(o instanceof Date)
                    cell.setCellValue((Date)o);
                else if(o instanceof String )
                    cell.setCellValue(o.toString());
                else if(o instanceof LocalDateTime)
                    cell.setCellValue((LocalDateTime)o);
                else if(o instanceof Boolean)
                    cell.setCellValue((Boolean)o);
                else if(o instanceof Double)
                    cell.setCellValue((Double)o);
                else if(o instanceof RichTextString)
                    cell.setCellValue((RichTextString) o);
                else if(o instanceof Calendar)
                    cell.setCellValue((Calendar) o);
                else {
                    cell.setCellValue(o==null?"":o.toString());
                }
                j++;
            }
        }
        rs.clear();
        xssfWorkbook.write(os);
        os.flush();
    }


    public static void exportMapXls(List<Map<String,Object>> rs, OutputStream os) throws IOException {
        if(rs ==null || rs.size()==0)
            throw new BussinessException("数据未空");
        HSSFWorkbook xssfWorkbook = new HSSFWorkbook();
        HSSFSheet xssfSheet = xssfWorkbook.createSheet();
        Map<String,Object> header = rs.get(0);
        HSSFRow row = xssfSheet.createRow(0);
        Set<String> keys =header.keySet();
        ArrayList<String> headerList = new ArrayList<String>(keys);
        for (int i = 0;i<keys.size();i++){
            HSSFCell cell = row.createCell(i);
            cell.setCellValue(headerList.get(i));
        }
        for (int i=0;i<rs.size();i++){
            HSSFRow rowBody = xssfSheet.createRow(i+1);
            Map<String,Object> data = rs.get(i);
            Iterator<Map.Entry<String,Object>> iter = data.entrySet().iterator();
            int j = 0;
            while (iter.hasNext()){
                Map.Entry<String,Object> entry = iter.next();
                Object value = entry.getValue();
                Object o = dataConvert(value);
                HSSFCell cell = rowBody.createCell(j);
                if(o==null)
                    cell.setCellValue(o==null?"":o.toString());
                else if(o instanceof Date)
                    cell.setCellValue((Date)o);
                else if(o instanceof String )
                    cell.setCellValue(o.toString());
                else if(o instanceof LocalDateTime)
                    cell.setCellValue((LocalDateTime)o);
                else if(o instanceof Boolean)
                    cell.setCellValue((Boolean)o);
                else if(o instanceof Double)
                    cell.setCellValue((Double)o);
                else if(o instanceof RichTextString)
                    cell.setCellValue((RichTextString) o);
                else if(o instanceof Calendar)
                    cell.setCellValue((Calendar) o);
                else {
                    cell.setCellValue(o==null?"":o.toString());
                }
                j++;
            }
        }
        xssfWorkbook.write(os);
        os.flush();
    }



    public static void exportListXls(List<List<Object>> rs, OutputStream os) throws IOException {
        if(rs ==null || rs.size()==0)
            throw new BussinessException("数据未空");
        HSSFWorkbook xssfWorkbook = new HSSFWorkbook();
        HSSFSheet xssfSheet = xssfWorkbook.createSheet();
        List<Object> header = rs.get(0);
        HSSFRow row = xssfSheet.createRow(0);
        for (int i = 0;i<header.size();i++){
            HSSFCell cell = row.createCell(i);
            cell.setCellValue(header.get(i).toString());
        }
        for (int i=0;i<rs.size();i++){
            HSSFRow rowBody = xssfSheet.createRow(i+1);
            List<Object> data = rs.get(i);
            int j = 0;
            for (Object value : data){
                //Map.Entry<String,Object> entry = iter.next();
                // Object value = entry.getValue();
                Object o = dataConvert(value);
                HSSFCell cell = rowBody.createCell(j);
                if(o==null)
                    cell.setCellValue(o==null?"":o.toString());
                else if(o instanceof Date)
                    cell.setCellValue((Date)o);
                else if(o instanceof String )
                    cell.setCellValue(o.toString());
                else if(o instanceof LocalDateTime)
                    cell.setCellValue((LocalDateTime)o);
                else if(o instanceof Boolean)
                    cell.setCellValue((Boolean)o);
                else if(o instanceof Double)
                    cell.setCellValue((Double)o);
                else if(o instanceof RichTextString)
                    cell.setCellValue((RichTextString) o);
                else if(o instanceof Calendar)
                    cell.setCellValue((Calendar) o);
                else {
                    cell.setCellValue(o==null?"":o.toString());
                }
                j++;
            }
        }
        xssfWorkbook.write(os);
        os.flush();
    }

    public static  List<Map<String,Object>> resolve(ResultSet rs, Map<String,String> fields) throws SQLException{
        ResultSetMetaData rsm = rs.getMetaData();
        int colCount = rsm.getColumnCount();
        List<Map<String,Object>> result = new ArrayList<>();
        while (rs.next()){
            Map<String,Object> map = new HashMap<>();
            for(int i=0;i<colCount;i++){
                String originCol=rsm.getColumnName(i+1);
                //String colName = ClassUtil.ConvertLower(originCol);
                Object obj =rs.getObject(originCol);
                map.put(originCol,dataConvert(obj));
            }
            result.add(map);
        }
        return result;
    }

    /**
     * clob转String
     *
     * @param clob
     * @return
     */
    public static String ClobToString(Clob clob) {
        String reString = "";
        try {
            reString = clob.getSubString((long) 1, (int) clob.length());
        } catch (Exception e) {
            throw new RuntimeException("Oracle数据处理失败"+e.getMessage());
        }
        return reString;
    }

    private static String clobConvertString(Object obj){
        if(obj instanceof Clob){
            return ClobToString((Clob) obj);
        }
        return null;
    }
    private static Object dataConvert(Object date){
        if(date==null)
            return date;
        if(date instanceof Clob){
            return ClobToString((Clob) date);
        }
        String srcTypeStr = date.getClass().getName();
        DateTimeFormatter dtf=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        if("java.util.Date".equals(srcTypeStr)){
            LocalDateTime localDateTime = DateUtils.asLocalDateTime((Date)date);
            return localDateTime.format(dtf);
        }
        if("java.time.LocalDateTime".equals(srcTypeStr)){
            LocalDateTime localDateTime =(LocalDateTime)date;
            return localDateTime.format(dtf);
        }

        if("java.time.LocalDate".equals(srcTypeStr)){
            LocalDate localDateTime =(LocalDate)date;
            return localDateTime.format(dtf);
        }
        if("java.sql.Timestamp".equals(srcTypeStr)){
            Timestamp localDateTime =(Timestamp)date;
            if(localDateTime==null)
                return date;
            return localDateTime.toLocalDateTime().format(dtf);
        }
        if("oracle.sql.TIMESTAMP".equals(srcTypeStr)){
            try {
                Method method =date.getClass().getMethod("localDateTimeValue");
                LocalDateTime localDateTime = (LocalDateTime) method.invoke(date);
                return localDateTime.format(dtf);
            } catch (NoSuchMethodException e) {
                throw new RuntimeException(e);
            } catch (InvocationTargetException e) {
                throw new RuntimeException(e);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        return date;
    }
}
