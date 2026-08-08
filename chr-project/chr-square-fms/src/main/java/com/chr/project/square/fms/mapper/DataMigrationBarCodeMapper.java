package com.chr.project.square.fms.mapper;

import com.chr.project.square.fms.entity.DataMigrationBarCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Mapper
@Repository
public interface DataMigrationBarCodeMapper {
    int deleteByPrimaryKey(Integer sequence);

    int insert(DataMigrationBarCode record);

    int replaceInsert(DataMigrationBarCode record);

    int insertSelective(DataMigrationBarCode record);

    DataMigrationBarCode selectByPrimaryKey(Integer sequence);

    int updateByPrimaryKeySelective(DataMigrationBarCode record);

    int updateByPrimaryKey(DataMigrationBarCode record);

    List<DataMigrationBarCode> queryArchiveCreateByDateTime( @Param("offlineTime") Date offlineTime,@Param("list") List<Integer>  list);

    int updateArchiveStateBySequence(@Param("status") Integer status,@Param("list") List<Integer> list,@Param("state") List<Integer> state);

    int deleteArchiveByCellBarCodes(List<String> list);
    
}