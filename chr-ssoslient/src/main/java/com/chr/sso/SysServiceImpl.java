package com.chr.sso;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.chr.common.MyObjectUtils;
import com.chr.common.Request;
import com.chr.common.result.ResponseEntity;
import com.chr.communication.http.HttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Class SysServiceImpl
 * @author: wanghao
 * @Date:2022/4/11 9:43
 * @Version 1.0
 */
@Service
public class SysServiceImpl implements SysService{
    @Value("${sso.url}")
    private String authUrlPath;

    @Autowired
    private HttpUtil httpUtil;
    @Override
    public SysParameterDts getSysParamValue(String sCode, String pCode) {
        SysParamDto sysParamDto = new SysParamDto();
        sysParamDto.setParamCode(sCode);
        sysParamDto.setParamKey(pCode);
        Request request = new Request();
        request.setData(sysParamDto);
        String _url;
        if(authUrlPath.endsWith("/")){
            _url =authUrlPath+"sys-params/sys-pk-code";
        }else
            _url=authUrlPath+"/sys-params/sys-pk-code";
        ResponseEntity<SysParameterDts> re =  httpUtil.postJson(_url,null,request);
        if(re.getCode()==200){
            if(re.getData()==null)
                return null;
            String str = JSON.toJSONString(re.getData());
            return  MyObjectUtils.deserialize(str,SysParameterDts.class);
        }else {
            return null;
        }
    }

    @Override
    public List<SysParameterDts> getSysParamValues(String sCode) {
        Request request = new Request();
        request.setData(sCode);
        String _url;
        if(authUrlPath.endsWith("/")){
            _url =authUrlPath+"sys-params/sys-p-code";
        }else
            _url=authUrlPath+"/sys-params/sys-p-code";
        ResponseEntity<List<SysParameterDts>> re =  httpUtil.postJson(_url,null, request);
        if(re.getCode()==200){
            if(re.getData()==null)
                return new ArrayList<>();;
            String str = JSON.toJSONString(re.getData());
            return  JSON.parseObject(str,new TypeReference< List<SysParameterDts>>(){});
        }else {
            return new ArrayList<>();
        }
    }
}
