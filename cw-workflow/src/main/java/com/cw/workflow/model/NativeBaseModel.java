package com.cw.workflow.model;

import com.chr.base.FactoryBaseEntity;
import com.cw.workflow.utils.FactoryUtils;

/**
 * @Author: wanghao
 * @Description: NativaBaseModel
 * @Date: Create in 10:30 2023/11/15
 * @Modified by: USER
 * @ProjectName: chr-platform
 */
public class NativeBaseModel extends FactoryBaseEntity {
    @Override
    public void saveInit() {
        super.saveInit();
        FactoryUtils.setFactory(this);
    }
}
