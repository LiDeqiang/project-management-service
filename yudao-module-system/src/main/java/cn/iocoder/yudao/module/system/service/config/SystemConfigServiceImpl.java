package cn.iocoder.yudao.module.system.service.config;

import cn.iocoder.yudao.module.system.dal.dataobject.config.SystemConfigDO;
import cn.iocoder.yudao.module.system.dal.mysql.config.SystemConfigMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;

/**
 * 系统参数配置 Service 实现类
 */
@Service
@Validated
public class SystemConfigServiceImpl implements SystemConfigService {

    /**
     * 登录密码 SM2 加密公钥的固定配置键
     */
    private static final String SM2_PUBLIC_KEY = "sm2.publicKey";

    @Resource
    private SystemConfigMapper systemConfigMapper;

    @Override
    public String getSm2PublicKey() {
        SystemConfigDO config = systemConfigMapper.selectValidByConfigKey(SM2_PUBLIC_KEY);
        return config != null ? config.getConfigValue() : null;
    }

}
