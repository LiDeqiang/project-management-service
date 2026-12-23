package cn.iocoder.yudao.module.system.dal.dataobject.config;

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
@Data
public class SystemConfigDO {

    /**
     * 参数主键
     */
    @TableId(value = "config_id")
    private Long id;
    /**
     * 租户编号
     */
    private String tenantId;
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
