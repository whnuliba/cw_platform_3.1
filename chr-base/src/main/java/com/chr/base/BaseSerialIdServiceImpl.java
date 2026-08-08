package com.chr.base;

import com.chr.common.StringUtil;
import com.chr.common.result.Page;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ClassName BaseServiceImpl
 * Description
 * Create by 王浩
 * Date 2021/4/6 9:02
 */
public abstract class BaseSerialIdServiceImpl<T extends BaseMapper,Model extends BaseEntity> extends BaseServiceImpl<T,Model> {
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int save(Model model) {
        if(StringUtil.isNoneEmpty(model.getId())){
            model.updateInit();
            return mapper().updateByPrimaryKeySelective(model);
        }
        model.setId(BaseUtil.getId());
        model.saveInit();
        return mapper().insert(model);
    }
}
