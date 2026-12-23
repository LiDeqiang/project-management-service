package cn.iocoder.pms.module.system.dal.mysql.logger;

import cn.iocoder.pms.framework.common.pojo.PageResult;
import cn.iocoder.pms.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.pms.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.pms.module.system.controller.admin.logger.vo.loginlog.LoginLogPageReqVO;
import cn.iocoder.pms.module.system.dal.dataobject.logger.LoginLogDO;
import cn.iocoder.pms.module.system.enums.logger.LoginResultEnum;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LoginLogMapper extends BaseMapperX<LoginLogDO> {

    default PageResult<LoginLogDO> selectPage(LoginLogPageReqVO reqVO) {
        LambdaQueryWrapperX<LoginLogDO> query = new LambdaQueryWrapperX<LoginLogDO>()
                .likeIfPresent(LoginLogDO::getUserIp, reqVO.getUserIp())
                .likeIfPresent(LoginLogDO::getUsername, reqVO.getUsername())
                .betweenIfPresent(LoginLogDO::getCreateTime, reqVO.getCreateTime());
        if (Boolean.TRUE.equals(reqVO.getStatus())) {
            query.eq(LoginLogDO::getResult, LoginResultEnum.SUCCESS.getResult());
        } else if (Boolean.FALSE.equals(reqVO.getStatus())) {
            query.gt(LoginLogDO::getResult, LoginResultEnum.SUCCESS.getResult());
        }
        query.orderByDesc(LoginLogDO::getId); // 降序
        return selectPage(reqVO, query);
    }

}
