package com.cw.base.service;

import com.chr.base.BaseService;
import com.chr.common.result.Page;
import com.chr.common.result.Result;
import com.chr.file.io.BucketItem;
import com.cw.base.eo.SqlBound;
import com.cw.base.eo.SqlInsert;
import com.cw.base.eo.SqlInserts;
import com.cw.base.eo.SqlQuery;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * @Author: wanghao
 * @Description: BaseComponentService
 * @Date: Create in 9:38 2023/12/21
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public interface BaseComponentService<T> extends BaseService<T> {
    Result createBaseComponent(SqlInsert data);
    Result createBaseComponents(SqlInserts data);
    Result createBaseComponent(SqlInsert data, BiFunction<Connection,SqlBound,Result> before, Function<Connection,Result> after);
    Result createBaseComponents(SqlInserts data, BiFunction<Connection,SqlBound,Result> before, Function<Connection,Result> after);
    Result updateById(Map<String,Object> baseComp);
    Result deleteById(String id);
    Result queryPage(Page<SqlQuery> data);
    Result query(SqlQuery query, BiFunction<Connection,SqlBound,Result> before, BiFunction<Connection,List<Map<String,Object>>,Result> after);
    Result query(SqlQuery query);
    Result queryById(String id);
    Result delete(SqlQuery query);
    Result delete(SqlQuery query, BiFunction<Connection,SqlBound,Result> before, Function<Connection,Result> after);
    Result update(SqlQuery query);
    Result update(SqlQuery query, BiFunction<Connection,SqlBound,Result> before, Function<Connection,Result> after);
    Result createBefore(Connection connection,SqlBound data);
    Result createsBefore(Connection connection,SqlBound data);
    Result queryBefore(Connection connection,SqlBound data);
    Result deleteBefore(Connection connection, SqlBound data);
    Result updateBefore(Connection connection,SqlBound data);
    Result createAfter(Connection connection);
    Result createsAfter(Connection connection);
    Result queryAfter(Connection connection, List<Map<String,Object>> data);
    Result deleteAfter(Connection connection);
    Result updateAfter(Connection connection);

    Result extendUpdate(String mode,String key,Map<String,Object> params);
    Result extendQuery(String mode,String key,Map<String,Object> params);
    Result fileUpload(Map<String,Object> map,T t, MultipartFile[] files);
    Result deleteFile(Map<String,Object> map,T t);
    Result<InputStream> downloadFile(String filename, OutputStream outputStream);
    Result removeFile(String filename);
    Result<List<String>> minIOBuckets();
    Result<List<BucketItem>> minIOObjects(String bucket, String prefix, boolean recursive,Map<String,String> extraHeaders,Map<String,String> extraQueryParams);
    T find(SqlQuery query);
    List<T> multiFind(SqlQuery query);
    List<T> find(T query);
    int count(SqlQuery query);
}
