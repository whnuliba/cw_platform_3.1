package com.cw.data.component.utils;
import com.chr.base.BaseUtil;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.exception.BussinessException;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.data.component.mapper.CwDynTableDatasourceMapper;
import com.cw.data.component.model.CwDynTableColumn;
import com.cw.data.component.model.CwDynTableDatasource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: wanghao
 * @Description: TableUtils
 * @Date: Create in 9:58 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */

public class DataComponentUtils {
    public static List<CwDynTableColumn> getColumns(String tableName,String dsName){
        DynamicRoutingDataSource dynamicRoutingDataSource = (DynamicRoutingDataSource) ApplicationContextUtils.getBean(DynamicRoutingDataSource.class);
        Connection connection =null;
        try {
            connection = dynamicRoutingDataSource.getConnection();
            List<CwDynTableColumn> getColumns = getColumns(connection,tableName,dsName,dsName);
            if(getColumns!=null && getColumns.size()>0)
                return getColumns;
            return getColumnByTable(dsName,tableName);
        } catch (SQLException e) {
            throw new BussinessException("数据连接失败|或数据处理失败 "+e.getMessage());
        }finally {
            if(connection!=null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
    public static List<CwDynTableColumn> getColumnByTable(String dsName,String tableName){
        CwDynTableDatasourceMapper cwDynTableDatasourceMapper = (CwDynTableDatasourceMapper) ApplicationContextUtils.getBean(CwDynTableDatasourceMapper.class);
        CwDynTableDatasource cwDynTableDatasource =  cwDynTableDatasourceMapper.selectByDsName(dsName);
        if(cwDynTableDatasource==null)
            throw new BussinessException("没有配置指定的数据源");
        return getColumnByTable(cwDynTableDatasource,tableName);
    }

    public static List<CwDynTableColumn> getColumnByTable(CwDynTableDatasource dynTableDatasource ,String tableName){
        List<CwDynTableColumn> columns = new ArrayList<>();
        Connection connection =null;
        try {
            DbHandler dbHandler = DbUtil.getDbHandler();
            connection = dbHandler.getConnection(dynTableDatasource.getJdbcDriver(),dynTableDatasource.getJdbcUri(),dynTableDatasource.getJdbcUsername(),dynTableDatasource.getJdbcPassword());
            //Connection conn,String table,String catalogs, String database,String dbType
            List<Map<String,Object>> columnsMap = dbHandler.getColumns(connection,tableName,null,null,null);
            columnsMap.forEach(item->{
                CwDynTableColumn cwDynTableColumn = new CwDynTableColumn();
                if(item.containsKey("columnName") && item.get("columnName")!=null)
                    cwDynTableColumn.setColumnName(item.get("columnName").toString());
                if(item.containsKey("columnType") && item.get("columnType")!=null)
                    cwDynTableColumn.setColumnType(item.get("columnType").toString());
                if(item.containsKey("size") && item.get("size")!=null)
                    cwDynTableColumn.setColumnLength((Integer) item.get("size"));
                if(item.containsKey("remarks") && item.get("remarks")!=null)
                    cwDynTableColumn.setColumnComments(item.get("remarks")==null?null:item.get("remarks").toString());

                cwDynTableColumn.saveInit();
                cwDynTableColumn.setId(BaseUtil.getUUID());
                columns.add(cwDynTableColumn);
            });
        } catch (Exception e) {
            throw new BussinessException("数据连接失败|或数据处理失败 "+e.getMessage());
        }finally {
            if(connection!=null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return columns;
    }
    public static List<CwDynTableColumn> getColumns(Connection connection,String table,String dsName,String dbName){
        String sql = "    select\n" +
                "      COL.ID, COL.`COLUMN_NAME`, COL.COLUMN_COMMENTS, COL.COLUMN_MAPPER, COL.COLUMN_TYPE, COL.COLUMN_LENGTH, COL.COLUMN_IS_NULL,\n" +
                "      COL.COLUMN_DEFAULT, COL.COLUMN_JDBC_TYPE, COL.COLUMN_STATE, COL.`STATUS`, COL.CREATE_USER, COL.CREATE_TIME,\n" +
                "      COL.COLUMN_CODE_TYPE, COL.UDF1, COL.UDF2, COL.UDF3, COL.UDF4, COL.UDF5, COL.UDF6, COL.UDF7, COL.UDF8, COL.UDF9, COL.UDF10, COL.TABLE_ID\n" +
                "    from CW_DYN_TABLE_COLUMN COL\n" +
                "      INNER JOIN CW_DYN_TABLE_NAME TAB ON TAB.ID = COL.TABLE_ID\n" +
                "      INNER JOIN CW_DYN_TABLE_DATABASE db ON db.ID = TAB.DB_ID\n" +
                "      INNER JOIN CW_DYN_TABLE_DATASOURCE ds ON ds.ID = db.DS_ID\n" +
                "    where TAB.TABLE_NAME = '"+table+"'" +
                "        and ds.DS_NAME = '"+dsName+"'" +
                "        and db.DATABASE_NAME = '"+dbName+"'";
        DbHandler dbHandler = DbUtil.getDbHandler();
        List<Map<String,Object>> res = dbHandler.executeQuery(connection,sql,null);
        List<CwDynTableColumn> cols = new ArrayList<>();
        if(res!=null && res.size()>0){
            cols = res.stream().filter(c->c.containsKey("COLUMN_NAME") && c.get("COLUMN_NAME")!=null).map(c->{
                CwDynTableColumn cwDynTableColumn = new CwDynTableColumn();
                cwDynTableColumn.setColumnName(c.get("COLUMN_NAME").toString());
                cwDynTableColumn.saveInit();
                cwDynTableColumn.setId(BaseUtil.getUUID());
                return cwDynTableColumn;
            }).collect(Collectors.toList());
        }
        return cols;
    }
}
