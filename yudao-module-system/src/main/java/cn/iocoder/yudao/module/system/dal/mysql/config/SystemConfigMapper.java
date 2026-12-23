package cn.iocoder.yudao.module.system.dal.mysql.config;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.system.dal.dataobject.config.SystemConfigDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SystemConfigMapper extends BaseMapperX<SystemConfigDO> {

    default SystemConfigDO selectValidByConfigKey(String configKey) {
        return selectOne(new LambdaQueryWrapperX<SystemConfigDO>()
                .eq(SystemConfigDO::getConfigKey, configKey)
                .eq(SystemConfigDO::getValidFlg, "1"));
    }

}
