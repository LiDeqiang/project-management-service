package cn.iocoder.yudao.module.system.dal.dataobject.config;

import cn.iocoder.yudao.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 系统参数配置 DO
 *
 * 对应历史遗留的 system_config 表，不继承 BaseDO，
 * 因为该表没有 creator、create_time、updater、update_time、deleted 字段。
 */
@TableName("system_config")
@TenantIgnore // 历史遗留表，不存在 tenant_id 字段，不参与多租户过滤
@Data
public class SystemConfigDO {

    /**
     * 参数主键
     */
    @TableId(value = "config_id")
    private Long id;
    /**
     * 参数键名
     */
    private String configKey;
    /**
     * 参数键值
     */
    private String configValue;
    /**
     * 是否有效
     */
    private String validFlg;

}
