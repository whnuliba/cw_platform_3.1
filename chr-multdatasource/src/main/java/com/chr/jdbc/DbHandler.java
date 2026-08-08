package com.chr.jdbc;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.util.List;
import java.util.Map;

/**
 * @Class DbHandler
 * @author: wanghao
 * @Date:2022/3/8 7:54
 * @Version 1.0
 */
public interface DbHandler {
    public <E> List<E> executeQuery(DataSource dataSource, String sql, Class<E> clazz, Object ...args);

    public List<Map<String,Object>> executeQuery(DataSource dataSource, String sql, Object ...args);



    public <E> List<E> executeQuery(Connection dataSource, String sql, Class<E> clazz, Object ...args);

    public List<Map<String,Object>> executeQuery(Connection dataSource, String sql, Object ...args);

    public List<Map<String,Object>> executeQueryNotClose(Connection dataSource, String sql, Object ...args);

    public void executeQueryExport(String type,Connection dataSource, String sql, Map<String,String> fields, OutputStream os, Object ...args) throws IOException;

    public int countQuery(DataSource dataSource, String sql, Object ...args);
    public int countQuery(Connection dataSource, String sql, Object ...args);

    public void close(Connection connection);

    public int batchUpdate(Connection dataSource, String sql, Object []... args);

    public int batchUpdate(Connection dataSource, String sql, List<Object []> args);

    public int update(Connection dataSource, String sql, Object ... args);

    Object getDbMeta(Connection dataSource);

    List<Map<String,Object>> getColumns(Connection connection,String table);
    List<Map<String,Object>> getColumns(Connection conn,String table,String catalogs, String database,String dbType);

    Connection getConnection(String driver,String url,String username,String password);
    public List<Map<String,String>> getTables(String jdbcdriver, String url, String username, String password, String catalogs, String database,String dbtype);
}
