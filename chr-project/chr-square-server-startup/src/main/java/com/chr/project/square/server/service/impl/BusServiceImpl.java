package com.chr.project.square.server.service.impl;
import com.chr.cache.RedisClientService;
import com.chr.common.StringUtil;
import com.chr.project.square.fms.entity.FmsToMesInter;
import com.chr.project.square.fms.entity.InterfaceLog;
import com.chr.project.square.fms.service.FmsToMesInterService;
import com.chr.project.square.fms.service.InterfaceLogService;
import com.chr.project.square.server.MyConstant;
import com.chr.project.square.server.service.BusService;
import com.chr.project.square.tomes.common.MesConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

/**
 * ClassName BusService
 * Description
 * Create by 王浩
 * Date 2021/9/22 13:13
 */
@Service
public class BusServiceImpl implements BusService {
    @Autowired
    private InterfaceLogService interfaceLogService;
    @Autowired
    private RedisClientService redisClientService;
    @Autowired
    public FmsToMesInterService fmsToMesInterService;
    private static  List<String> NO_SAVE_DB_LOG_INT =new ArrayList<String>(){{
          this.add(MyConstant.BEAN_REQUEST_PROCESS_STANDTIME);
          this.add(MyConstant.BEAN_REQUEST_PROCESS);
          this.add(MyConstant.BEAN_UPLOAD_DEVICEAREALTIMESTATE);
          this.add(MyConstant.BEAN_UPLOAD_DEVICEALARM);
    }};
    @Override
    @Async
    public void recordLog(String resourceNo,String jsonData, HttpServletRequest req){
        String ip =getIpAddr(req);
        InterfaceLog interfaceLog = new InterfaceLog();
        interfaceLog.setIp(ip);
        interfaceLog.setBizCode(resourceNo);
        interfaceLog.setContent(jsonData);
        if(NO_SAVE_DB_LOG_INT.contains(resourceNo))
            return;
        interfaceLogService.save(interfaceLog);
        interfaceLog=null;//立即告诉GC回收该对象
    }

    @Override
    public void recordLog(String resourceNo, String jsonData, String ip) {
        InterfaceLog interfaceLog = new InterfaceLog();
        interfaceLog.setIp(ip);
        interfaceLog.setBizCode(resourceNo);
        interfaceLog.setContent(jsonData);
        if(NO_SAVE_DB_LOG_INT.contains(resourceNo))
            return;
        interfaceLogService.save(interfaceLog);
        interfaceLog=null;//立即告诉GC回收该对象
    }
    @Override
    public void FmsToMesRecord(String resourceNo, String jsonData) {
        String key = getToMesKey(resourceNo);
        if(StringUtil.isNoneEmpty(key)){
            try {
                redisClientService.set(key,jsonData,60*60*24*3);
            }catch (Exception ex){
                FmsToMesInter fmsToMesInter = new FmsToMesInter();
                fmsToMesInter.setBizCode(resourceNo);
                fmsToMesInter.setContent(jsonData);
                fmsToMesInter.setResourceKey(key);
                fmsToMesInter.setSendState(com.chr.project.square.fms.MyConstant.FmsToMesStates.WAIT.getValue());
                fmsToMesInter.setType(com.chr.project.square.fms.MyConstant.FmsToMesTypes.NOT_CACHE_TO_MES.getValue());
                fmsToMesInterService.save(fmsToMesInter);
            }
        }
    }
    private static String getToMesKey(String resourceNo){
        switch (resourceNo){
            case  MyConstant.BEAN_CHARGE_RESULT://化成
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.CHARGE_OUT);
            case MyConstant.BEAN_POINTS_FOR_RESULT://分容
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.POINTS_OUT);
            case MyConstant.BEAN_SUP_ELE_RESULT://补电
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.ELE_OUT);
            case MyConstant.BEAN_SECOND_LIQUID://二次注液
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.SECOND_LIQUID_OUT);
            case MyConstant.BEAN_OCV1_RESULT://ocv1
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.OCV1_OUT);
            case MyConstant.BEAN_OCV2_RESULT://ocv2
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.OCV2_OUT);
            case MyConstant.BEAN_OCV3_RESULT://ocv3
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.OCV3_OUT);
            case MyConstant.BEAN_DCIR_RESULT://dcir
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.DCIR_OUT);
            case MyConstant.BEAN_HECHECK_RESULT://氦检
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.HECHECK_OUT);
            case MyConstant.BEAN_LASERWELD_RESULT://焊接
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.LASERWELD_OUT);
            case MyConstant.BEAN_COATING_RESULT://包膜
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.COATINT_OUT);
            case MyConstant.BEAN_LMS_UPLOAD_INOUT_INFO://出入站
                return MesConstant.MesValueUtils.getKey(MesConstant.KEY_PREFIX,MesConstant.FMS2MESKey.INV_IN_OUT);

        }
        return null;
    }

    public static String getIpAddr(HttpServletRequest request) {
        String ipAddress = request.getHeader("x-forwarded-for");
        if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
            String localIp = "127.0.0.1";
            String localIpv6 = "0:0:0:0:0:0:0:1";
            if (ipAddress.equals(localIp) || ipAddress.equals(localIpv6)) {
                // 根据网卡取本机配置的IP
                InetAddress inet = null;
                try {
                    inet = InetAddress.getLocalHost();
                    ipAddress = inet.getHostAddress();
                } catch (UnknownHostException e) {
                    e.printStackTrace();
                }
            }
        }
        // 对于通过多个代理的情况，第一个IP为客户端真实IP,多个IP按照','分割
        String ipSeparate = ",";
        int ipLength = 15;
        if (ipAddress != null && ipAddress.length() > ipLength) {
            if (ipAddress.indexOf(ipSeparate) > 0) {
                ipAddress = ipAddress.substring(0, ipAddress.indexOf(ipSeparate));
            }
        }
        return ipAddress;
    }
}
