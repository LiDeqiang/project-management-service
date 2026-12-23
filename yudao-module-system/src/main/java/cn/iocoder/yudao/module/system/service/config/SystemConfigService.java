package cn.iocoder.yudao.module.system.service.config;

/**
 * 系统参数配置 Service 接口
 */
public interface SystemConfigService {

    /**
     * 获得登录密码加密使用的 SM2 公钥
     *
     * @return SM2 公钥；未配置时返回 null
     */
    String getSm2PublicKey();

}
