package cn.iocoder.pms.module.bpm.dal.mysql.oa;

import cn.iocoder.pms.module.bpm.controller.admin.oa.vo.BpmOALeavePageReqVO;
import cn.iocoder.pms.module.bpm.dal.dataobject.oa.BpmOALeaveDO;
import cn.iocoder.pms.framework.common.pojo.PageResult;
import cn.iocoder.pms.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.pms.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 请假申请 Mapper
 *
 * @author jason
 * @author 芋道源码
 */
@Mapper
public interface BpmOALeaveMapper extends BaseMapperX<BpmOALeaveDO> {

    default PageResult<BpmOALeaveDO> selectPage(Long userId, BpmOALeavePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmOALeaveDO>()
                .eqIfPresent(BpmOALeaveDO::getUserId, userId)
                .eqIfPresent(BpmOALeaveDO::getStatus, reqVO.getStatus())
                .eqIfPresent(BpmOALeaveDO::getType, reqVO.getType())
                .likeIfPresent(BpmOALeaveDO::getReason, reqVO.getReason())
                .betweenIfPresent(BpmOALeaveDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(BpmOALeaveDO::getId));
    }

    default int updateByIdAndStatus(Long id, Integer whereStatus, BpmOALeaveDO updateObj) {
        return update(updateObj, new LambdaUpdateWrapper<BpmOALeaveDO>()
                .eq(BpmOALeaveDO::getId, id)
                .eq(BpmOALeaveDO::getStatus, whereStatus));
    }

}
