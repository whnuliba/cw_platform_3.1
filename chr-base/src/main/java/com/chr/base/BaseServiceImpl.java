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
public abstract class BaseServiceImpl<T extends BaseMapper,Model extends BaseEntity> implements BaseService<Model> {
    protected abstract T mapper();
    protected abstract Model defaultModel();
    @Override
    public Page<Model> getPages(Page<Model> page) {
        if(page.getRequestData()==null)
            page.setRequestData(defaultModel());
         List<Model> lst =mapper().getPage(page);
         int count = mapper().getTotal(page);
         return Page.getPage(lst,count);
    }
    @Override
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public int save(Model model) {
        if(StringUtil.isNoneEmpty(model.getId())){
            model.updateInit();
            return mapper().updateByPrimaryKeySelective(model);
        }
        model.setId(BaseUtil.getUUID());
        model.saveInit();
        return mapper().insert(model);
    }
    @Override
    public int edit(Model model){
        model.updateInit();
        return mapper().updateByPrimaryKeySelective(model);
    }
    @Override
    public int del(String Id){
        return mapper().deleteByPrimaryKey(Id);
    }
}
