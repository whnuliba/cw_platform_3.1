package com.cw.base.eo;

/**
 * @Author: wanghao
 * @Description: SqlString
 * @Date: Create in 12:58 2023/12/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface SqlString {
    String ORACLE="ORACLE";
    String MYSQL="MYSQL";
    String SQLSERVER="SQLSERVER";
    interface KeyWords{
        String WHERE="WHERE";
        String AND="AND";
    }
    String DYN_PREFIX = "DYN_";
    String MAPPER_PREFIX = "DYN_MAPPER:";
    String DYN_ROLE_PREFIX="ROLE_DYN_";
    String  UPDATE = "update {0} set {1}  {2}";
    String  INSERT_INTO = "insert into {0} ({1}) values {2}";

    String  DELETE_SQL = "DELETE FROM {0} {1}";
    String  MYSQL_QUERY_PAGE = "select {0} from {1}  {2} {3} limit {4} , {5}";

    String   QUERY = "select {0} from {1}  {2} {3}";
    String COUNT_SQL = "select count(*) from {0}  {1}";
    String  MSSQL_QUERY_PAGE = "select {0} from {1}  {2} {3} offset {4} rows fetch next {5} rows only";

    String MYSQL_ADD_COLUMN = "ALTER TABLE {0} ADD COLUMN {1} {2} {3}";

    String MSSQL_ADD_COLUMN = "ALTER TABLE {0} ADD COLUMN {1} {2} {3}";

    String ORACLE_QUERY_PAGE = "select {0} from {1}  {2} {3} offset {4} rows fetch next {5} rows only";

    String ORACLE11_QUERY_PAGE = "select {0} from (select a.*,row_number() over({3}) as rn from {1}) where rn between {4} and {5}";

}
