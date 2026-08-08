package com.chr.jdbc;

import com.chr.common.StringUtil;
import oracle.jdbc.OracleConnection;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.*;
import java.util.*;
import java.util.Date;

/**
 * @Class DbUtils
 * @author: wanghao
 * @Date:2022/3/8 7:52
 * @Version 1.0
 */
public class DefaultsDbHandlerImpl implements DbHandler{

    @Override
    public <E> List<E> executeQuery(DataSource dataSource, String sql, Class<E> clazz, Object ...args) {
        PreparedStatement statement = null;
        List<E> result;
        ResultSet rs = null;
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            rs = statement.executeQuery();
            result = ObjectBound.resolve(rs,clazz);

        } catch (SQLException throwables) {
            throw new RuntimeException("sql执行错误",throwables);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("反射解析语法错误",e);
        } catch (InstantiationException e) {
            throw new RuntimeException("反射解析语法错误",e);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
                if(connection!=null)
                {
                    connection.close();
                }
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> executeQuery(DataSource dataSource, String sql, Object... args) {
        PreparedStatement statement = null;
        List<Map<String,Object>> result;
        ResultSet rs = null;
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            rs = statement.executeQuery();
            result = ObjectBound.resolve(rs);
        } catch (SQLException throwables) {
            throw new RuntimeException("sql执行错误",throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
                if(connection!=null)
                {
                    connection.close();
                }
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        return result;
    }

    @Override
    public <E> List<E> executeQuery(Connection dataSource, String sql, Class<E> clazz, Object... args) {
        PreparedStatement statement = null;
        List<E> result;
        ResultSet rs = null;
        Connection connection = dataSource;
        try {
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            rs = statement.executeQuery();
            result = ObjectBound.resolve(rs,clazz);

        } catch (SQLException throwables) {
            throw new RuntimeException("sql执行错误",throwables);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("反射解析语法错误",e);
        } catch (InstantiationException e) {
            throw new RuntimeException("反射解析语法错误",e);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> executeQuery(Connection dataSource, String sql, Object... args) {
        PreparedStatement statement = null;
        List<Map<String,Object>> result;
        ResultSet rs = null;
        Connection connection = dataSource;
        try {
            String dbName = connection.getMetaData().getDatabaseProductName();

            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            rs = statement.executeQuery();
            result = ObjectBound.resolve(rs);
        } catch (SQLException throwables) {
            throw new RuntimeException("sql执行错误"+throwables.getMessage(),throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> executeQueryNotClose(Connection dataSource, String sql, Object... args) {
        PreparedStatement statement = null;
        List<Map<String,Object>> result;
        ResultSet rs = null;
        Connection connection = dataSource;
        try {
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            rs = statement.executeQuery();
            result = ObjectBound.resolve(rs);
        } catch (SQLException throwables) {
            throw new RuntimeException("sql执行错误",throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        return result;
    }

    @Override
    public void executeQueryExport(String type,Connection dataSource, String sql, Map<String, String> fields, OutputStream os, Object... args) throws IOException {
        PreparedStatement statement = null;
        List<Map<String,Object>> result;
        ResultSet rs = null;
        Connection connection = dataSource;
        try {
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            rs = statement.executeQuery();
            type = !StringUtil.isNoneEmpty(type)?"csv":type;
            if("csv".equals(type.toLowerCase()))
                ObjectBound.resolve(rs,fields,os);
            else if("xlsx".equals(type.toLowerCase()))
                ObjectBound.resolveXlsx(rs,fields,os);
            else if("xls".equals(type.toLowerCase()))
                ObjectBound.resolveXls(rs,fields,os);
            else
                ObjectBound.resolve(rs,fields,os);

        } catch (SQLException throwables) {
            throw new RuntimeException("sql执行错误",throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
                if(connection!=null)
                {
                    connection.close();
                }
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
    }

    @Override
    public int countQuery(DataSource dataSource, String sql, Object... args) {
        PreparedStatement statement = null;
        ResultSet rs = null;
        Connection connection = null;
        int result = 0;
        try {
            connection = dataSource.getConnection();
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            rs = statement.executeQuery();
            while (rs.next()){
                result = rs.getInt(1);
            }
        } catch (SQLException throwables) {
            throw new RuntimeException("sql执行错误",throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        return result;
    }

    @Override
    public int countQuery(Connection dataSource, String sql, Object... args) {
        PreparedStatement statement = null;
        ResultSet rs = null;
        Connection connection = dataSource;
        int result = 0;
        try {
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            rs = statement.executeQuery();
            while (rs.next()){
                result = rs.getInt(1);
            }
        } catch (SQLException throwables) {
            throw new RuntimeException("sql执行错误"+throwables.getMessage(),throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throwables.printStackTrace();
            }
        }
        return result;
    }

    @Override
    public void close(Connection connection) {
        if(connection!=null) {
            try {
                connection.close();
            } catch (SQLException throwables) {
                throwables.printStackTrace();
                throw new RuntimeException("链接关闭异常",throwables);
            }
        }
    }

    @Override
    public int batchUpdate(Connection dataSource, String sql, Object []... args) {
        PreparedStatement statement = null;
        ResultSet rs = null;
        Connection connection = dataSource;
        int result =0;
        try {
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int m=0;m<args.length;m++){
                    if(args[m]!=null && args[m].length>0){
                        for(int i =0;i<args[m].length;i++){
                            if(args[m][i] instanceof Date && args[m][i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                                java.sql.Date date = new java.sql.Date(((Date) args[m][i]).getTime());
                                statement.setObject(i+1,date);
                                continue;
                            }
                            statement.setObject(i+1,args[m][i]);
                        }
                    }
                    statement.addBatch();
                }
            }
            int [] tmp =  statement.executeBatch();
            if(tmp.length>=0)
                result =tmp.length;
        } catch (SQLException throwables) {
            throw new RuntimeException("execute failure："+throwables.getMessage(),throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throw new RuntimeException("execute failure："+throwables.getMessage(),throwables);
            }
        }
        return result;
    }

    @Override
    public int batchUpdate(Connection dataSource, String sql, List<Object[]> args) {
        PreparedStatement statement = null;
        ResultSet rs = null;
        Connection connection = dataSource;
        int result =0;
        try {
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.size()>0){
                for(int m=0;m<args.size();m++){
                    if(args.get(m)!=null && args.get(m).length>0){
                        for(int i =0;i<args.get(m).length;i++){
                            if(args.get(m)[i] instanceof Date && args.get(m)[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                                java.sql.Date date = new java.sql.Date(((Date) args.get(m)[i]).getTime());
                                statement.setObject(i+1,date);
                                continue;
                            }
                            statement.setObject(i+1,args.get(m)[i]);
                        }
                    }
                    statement.addBatch();
                }
            }
            int [] tmp =  statement.executeBatch();
            if(tmp.length>=0)
                result =tmp.length;
        } catch (SQLException throwables) {
            throw new RuntimeException("execute failure："+throwables.getMessage(),throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throw new RuntimeException("execute failure："+throwables.getMessage(),throwables);
            }
        }
        return result;
    }

    @Override
    public int update(Connection dataSource, String sql, Object... args) {
        PreparedStatement statement = null;
        ResultSet rs = null;
        Connection connection = dataSource;
        int result =0;
        try {
            String dbName = connection.getMetaData().getDatabaseProductName();
            statement = connection.prepareStatement(sql);
            if(args!=null && args.length>0){
                for(int i =0;i<args.length;i++){
                    if(args[i] instanceof Date && args[i]!=null && "ORACLE".equals(dbName.toUpperCase())){
                        java.sql.Date date = new java.sql.Date(((Date) args[i]).getTime());
                        statement.setObject(i+1,date);
                        continue;
                    }
                    statement.setObject(i+1,args[i]);
                }
            }
            result = statement.executeUpdate();
        } catch (SQLException throwables) {
            throw new RuntimeException("execute failure："+throwables.getMessage(),throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throw new RuntimeException("execute failure："+throwables.getMessage(),throwables);
            }
        }
        return result;
    }

    @Override
    public Object getDbMeta(Connection dataSource) {
        Statement statement = null;
        ResultSet rs = null;
        Connection connection = dataSource;
        int result =0;
        try {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet resultSet = metaData.getCatalogs();

            statement = connection.createStatement();
            rs = statement.getResultSet();
            //ResultSetMetaData metaData = rs.getMetaData();
        } catch (SQLException throwables) {
            throw new RuntimeException("execute failure："+throwables.getMessage(),throwables);
        }finally {
            try {
                if(rs!=null)
                {
                    rs.close();
                }
                if(statement!=null)
                {
                    statement.close();
                }
            } catch (SQLException throwables) {
                throw new RuntimeException("execute failure："+throwables.getMessage(),throwables);
            }
        }
        return result;
    }

    /**
     * 获取catalog
     */
    public List<String> getCatalogs(Connection conn) throws ClassNotFoundException, SQLException {
        ArrayList<String> list = new ArrayList<>();
//        //    1、加载驱动
//        Class.forName(jdbcdriver);
//        //    2、建立连接
//        Connection conn = DriverManager.getConnection(url, username, password);
        try {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet resultSet = metaData.getCatalogs();
            while (resultSet.next()) {
                String string = resultSet.getString("TABLE_CAT");
                list.add(string);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.close();
        }
        return list;
    }
    /**
     * 获取数据库
     *
     * @param catalogs   catalogs
     */
    public List<String> getDatabase(Connection conn, String catalogs) throws ClassNotFoundException, SQLException{
        ArrayList<String> list = new ArrayList<>();
        try {
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet resultSet = metaData.getSchemas(catalogs, null);
            //  没有catalog可以采用下面这种方式
            //  ResultSet resultSet = metaData.getSchemas();
            while (resultSet.next()) {
                String string = resultSet.getString("TABLE_SCHEM");
                list.add(string);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conn.close();
        }
        return list;
    }
    /**
     * 获取表
     *
     * @param jdbcdriver 驱动类(DriverClass)(com.mysql.cj.jdbc.Driver)
     * @param url        地址(jdbc:mysql://10.20.30.40:3306)
     * @param username   用户名
     * @param password   密码
     * @param catalogs   catalogs
     * @param database   数据库
     */
    @Override
    public List<Map<String,String>> getTables(String jdbcdriver, String url, String username, String password, String catalogs, String database,String dbtype) {
        Connection conn = null;
        List<Map<String,String>> list = new ArrayList<>();
        try {

            //    1、加载驱动
            Class.forName(jdbcdriver);
            //    2、建立连接
            conn = DriverManager.getConnection(url, username, password);

            if (conn instanceof OracleConnection){
                ((OracleConnection) conn).setRemarksReporting(true);
            }

            ResultSet rs = null;
            DatabaseMetaData meta = conn.getMetaData();
            // 数据库
            String catalog = null;
            // 数据库的用户
            String schemaPattern = null;// meta.getUserName();
            // 表名
            String tableNamePattern = null;//
            // types指的是table、view
            String[] types = { "TABLE","VIEW" };
            // Oracle
            if ("ORACLE".equals(dbtype)) {
                schemaPattern = username;
                if (null != schemaPattern) {
                    schemaPattern = schemaPattern.toUpperCase();
                }
                // 查询
                rs = meta.getTables(catalog, schemaPattern, tableNamePattern, types);
            } else if ("MYSQL".equals(dbtype)) {
                // Mysql查询
                // MySQL 的 table 这一级别查询不到备注信息
                schemaPattern = database;
                rs = meta.getTables(catalog, schemaPattern, tableNamePattern, types);
            }  else if ("SQLSERVER".equals(dbtype) || "SQLSERVER2005".equals(dbtype)) {
                // SqlServer
                tableNamePattern = "%";
                rs = meta.getTables(catalog, schemaPattern, tableNamePattern, types);
            }  else if ("DB2".equals(dbtype)) {
                // DB2查询
                schemaPattern = "jence_user";
                tableNamePattern = "%";
                rs = meta.getTables(catalog, schemaPattern, tableNamePattern, types);
            } else if ("INFORMIX".equals(dbtype)) {
                // SqlServer
                tableNamePattern = "%";
                rs = meta.getTables(catalog, schemaPattern, tableNamePattern, types);
            } else if ("SYBASE".equals(dbtype)) {
                // SqlServer
                tableNamePattern = "%";
                rs = meta.getTables(catalog, schemaPattern, tableNamePattern, types);
            }  else {
                throw new RuntimeException("不认识的数据库类型!");
            }
            while (rs.next()){
                Map<String,String> map = new HashMap<>();
                String tn = rs.getString("TABLE_NAME");
                String comment = rs.getString("REMARKS");
                map.put("tableName",tn);
                map.put("comment",comment);
                list.add(map);
            }
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        } finally {
            try {
                conn.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return list;
    }




    @Override
    public List<Map<String,Object>> getColumns(Connection conn,String table){
        String sql = "SELECT * FROM "+table +" where 1=0";
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        List<Map<String,Object>> columns = new ArrayList<>();
        try {
            preparedStatement = conn.prepareStatement(sql);
            resultSet = preparedStatement.executeQuery();
            ResultSetMetaData resultSetMetaData = resultSet.getMetaData();
            int count = resultSetMetaData.getColumnCount();
            for (int i=1 ; i<=count;i++){
                Map<String,Object> objectMap = new HashMap<>();
                objectMap.put("columnName",resultSetMetaData.getColumnName(i));
                objectMap.put("columnType",resultSetMetaData.getColumnTypeName(i));
                objectMap.put("size",resultSetMetaData.getColumnDisplaySize(i));
                columns.add(objectMap);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }finally {
            try {
                if(resultSet!=null)
                    resultSet.close();
                if(preparedStatement!=null)
                    preparedStatement.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return columns;
    }

    @Override
    public Connection getConnection(String driver, String url, String username, String password) {
        try {
            Class.forName(driver);
            Connection conn = DriverManager.getConnection(url, username, password);
            return conn;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 获取字段
     *
     * @param catalogs   catalogs
     * @param database   库
     * @param table      表
     */
    @Override
    public List<Map<String,Object>> getColumns(Connection conn,String table,String catalogs, String database,String dbType) {
        ResultSet rs = null;
        List<Map<String,Object>> columns = new ArrayList<>();
        try {
            if (conn instanceof OracleConnection){
                ((OracleConnection) conn).setRemarksReporting(true);
            }
            String pd = conn.getMetaData().getDatabaseProductName();
            String catlog = null;
            if("MYSQL".equals(pd.toUpperCase())){
                catlog = conn.getCatalog();
            }
            DatabaseMetaData metaData = conn.getMetaData();
            rs = metaData.getColumns(catlog, null, table, null);
            while (rs.next()) {
                Map<String,Object> objectMap = new HashMap<>();
                objectMap.put("columnName",rs.getString("COLUMN_NAME"));
                objectMap.put("columnType",rs.getString("TYPE_NAME"));
                objectMap.put("size",rs.getInt("COLUMN_SIZE"));
                objectMap.put("remarks",rs.getString("REMARKS"));
                columns.add(objectMap);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if(rs!=null)
                    rs.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return columns;
    }
}
