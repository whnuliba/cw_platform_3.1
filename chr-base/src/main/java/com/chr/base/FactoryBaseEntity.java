package com.chr.base;

import com.chr.common.CurrentUserInfoHolder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @description: some desc
 * @className FactoryBaseEntity
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/11/5 9:59
 */
@Data
public class FactoryBaseEntity extends BaseEntity{
    public Object factory;
    public String factoryNo;
    public Object userGroup;
    @Override
    public void saveInit() {
        Object userInfo = CurrentUserInfoHolder.getCurrentUserInfo();
        if(userInfo!=null && userInfo instanceof Map)
        {
            Map<String,Object> userMap = (Map<String, Object>) userInfo;
            if(userMap.containsKey("factory"))
            {
                this.factory = userMap.get("factory");
                if(this.factory!=null && this.factory instanceof List)
                {
                    List<String> fc = (List<String>) this.factory;
                    this.factoryNo = String.join(",",fc);
                }
            }
            if(userMap.containsKey("userGroup")){
                this.userGroup = userMap.get("userGroup");
            }
        }
        super.saveInit();
    }
}
