package com.cw.base.service;

import com.chr.base.BaseMapper;
import com.chr.base.BaseServiceImpl;
import com.chr.common.ApplicationContextUtils;
import com.chr.common.exception.BussinessException;
import com.chr.jdbc.DbHandler;
import com.chr.jdbc.DbUtil;
import com.chr.multds.dynamic.DynamicDataSourceContextHolder;
import com.chr.multds.dynamic.DynamicRoutingDataSource;
import com.cw.base.model.BaseFields;
import com.cw.base.model.ComponentBaseEntity;
import com.cw.base.utils.MapToObjectUtils;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * @Author: wanghao
 * @Description: ComponentServiceImpl
 * @Date: Create in 11:00 2023/12/22
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public abstract class ComponentServiceImpl<Mapper extends BaseMapper, Model extends ComponentBaseEntity> extends BaseServiceImpl<Mapper, Model>  {

    public static ThreadLocal<ConnectionStatus> connectionThreadLocal = new InheritableThreadLocal<>();
    private static DbHandler dbHandler = DbUtil.getDbHandler();
    protected abstract BaseFields setBaseField();

    /**
     * 创建ID，开发过程中才会确定的业务
     * @return
     */
    protected abstract Object getId();
    public static class ConnectionStatus{
        private Connection connection;
        private boolean isTx;
        private DataSource dataSource;

        public DataSource getDataSource() {
            return dataSource;
        }

        public void setDataSource(DataSource dataSource) {
            this.dataSource = dataSource;
        }

        public Connection getConnection() {
            return connection;
        }

        public void setConnection(Connection connection) {
            this.connection = connection;
        }

        public boolean isTx() {
            return isTx;
        }

        public void setTx(boolean tx) {
            isTx = tx;
        }

        public ConnectionStatus(DataSource dataSource,Connection connection, boolean isTx) {
            this.dataSource=dataSource;
            this.connection = connection;
            this.isTx = isTx;
        }
    }
    public void close(ConnectionStatus connection){
        try {
            if(connection==null)
                return;
            if(!connection.isTx && connection.getConnection()!=null)
                connection.getConnection().close();
        } catch (SQLException e) {
            throw new BussinessException("关闭连接失败"+e.getMessage());
        }
    }
    public void close(Connection connection){
        try {
            if(connection!=null)
                connection.close();
        } catch (SQLException e) {
            throw new BussinessException("关闭连接失败"+e.getMessage());
        }
    }
    public void close()  {
        ConnectionStatus connectionStatus = connectionThreadLocal.get();
        if(connectionStatus!=null)
            connectionThreadLocal.remove();
        close(connectionStatus);
    }
    public ConnectionStatus getConnectionStatus() throws SQLException {
        DynamicRoutingDataSource dynamicRoutingDataSource = (DynamicRoutingDataSource) ApplicationContextUtils.getBean(DynamicRoutingDataSource.class);
        ConnectionHolder connectionHolder = (ConnectionHolder) TransactionSynchronizationManager.getResource(dynamicRoutingDataSource);
        if(connectionHolder==null){
            //查看是否发生连接切花
            String key = DynamicDataSourceContextHolder.getDataSourceRouterKey();
            Map<Object,DataSource> ds = dynamicRoutingDataSource.getResolvedDataSources();
            DataSource dataSource = dynamicRoutingDataSource.getResolvedDefaultDataSource();
            if(ds.containsKey(key)){
                dataSource = ds.get(key);
            }
            ConnectionStatus connectionStatus = connectionThreadLocal.get();
            if(connectionStatus==null) {
                connectionStatus =new ConnectionStatus(dataSource, dataSource.getConnection(), false);
                connectionThreadLocal.set(connectionStatus);
                return connectionStatus;
            }
            if(!connectionStatus.getDataSource().equals(dataSource))
            {
                close(connectionStatus);
                connectionThreadLocal.remove();
                connectionStatus = new ConnectionStatus(dataSource,dataSource.getConnection(),false);
                connectionThreadLocal.set(connectionStatus);
            }
            return connectionStatus;
        }
        return  new ConnectionStatus(dynamicRoutingDataSource,connectionHolder.getConnection(),true);
    }
    public Connection getConnection() throws SQLException {
         ConnectionStatus connectionStatus = getConnectionStatus();
        return connectionStatus.getConnection();
    }
    public int dbUpdate(String sql, Object...args){
        ConnectionStatus connectionStatus = null;
        try {
            connectionStatus =getConnectionStatus();
           return dbHandler.update(connectionStatus.getConnection(),sql,args);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public int dbBatchUpdate(String sql, Object[]...args){
        ConnectionStatus connectionStatus = null;
        try {
            connectionStatus =getConnectionStatus();
            return dbHandler.batchUpdate(connectionStatus.getConnection(),sql,args);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public int dbBatchUpdate(String sql, List<Object[]> args){
        ConnectionStatus connectionStatus = null;
        try {
            connectionStatus =getConnectionStatus();
            return dbHandler.batchUpdate(connectionStatus.getConnection(),sql,args);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public int dbCount(String sql, Object...args){
        ConnectionStatus connectionStatus = null;
        try {
            connectionStatus =getConnectionStatus();
            return dbHandler.countQuery(connectionStatus.getConnection(),sql,args);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public List<Map<String,Object>> dbQuery(String sql, Object...args){
        ConnectionStatus connectionStatus = null;
        try {
            connectionStatus =getConnectionStatus();
            return dbHandler.executeQuery(connectionStatus.getConnection(),sql,args);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public <E> List<E> dbQuery(Class<E> eClass,String sql, Object...args){
        ConnectionStatus connectionStatus = null;
        try {
            connectionStatus =getConnectionStatus();
            List<Map<String,Object>> maps =dbHandler.executeQuery(connectionStatus.getConnection(),sql,args);
           List<E> eList = MapToObjectUtils.mapper(maps,eClass);
            return eList;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
    public Object doDbWork(Function func){
        try {
            ConnectionStatus connectionStatus =getConnectionStatus();
            Object oob =func.apply(connectionStatus);
            return oob;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }finally {
            close();
        }
    }
    public Object doWork(Function func){
        try {
            ConnectionStatus connectionStatus =getConnectionStatus();
            Object oob =func.apply(connectionStatus);
            return oob;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
