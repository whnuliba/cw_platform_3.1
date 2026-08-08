package com.chr.chrauthcenter.ukey;

import com.chr.common.MyObjectUtils;
import com.chr.common.Request;
import com.chr.common.StringUtil;
import com.chr.common.exception.BussinessException;
import com.chr.common.result.ResponseEntity;
import com.chr.common.utils.RsaUtil;
import com.chr.core.key.UKey;
import com.chr.core.key.UKeyConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @Author: wanghao
 * @Description: CreateUkeyController
 * @Date: Create in 14:58 2023/7/20
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
@RestController
@RequestMapping("uk")
public class CreateUKeyController {

    @Autowired
    private RsaUtil rsaUtil;
    @PostMapping("create")
    public ResponseEntity createUk(@RequestBody Request<UKey> data){
        if(!Request.isRequest(data)){
             return ResponseEntity.error("参数不能为空");
        }
        if(!StringUtil.isNoneEmpty(data.getData().getProject()))
            throw new BussinessException("项目不能为空");
        data.getData().setInitDate(new Date());
        data.getData().setUkDate(new Date());
        if(data.getData().getInitDate()==null)
            throw new BussinessException("失效时间不能为空");
        if(data.getData().getExpireDate()==null)
            throw new BussinessException("失效时间不能为空");
        String secret = MyObjectUtils.serialize(data.getData());
        try {
           String str = rsaUtil.Encrypt(secret, UKeyConstant.publicKey);
           return ResponseEntity.success(str);
        } catch (Exception e) {
            throw new BussinessException(e.getMessage());
        }

    }
}
