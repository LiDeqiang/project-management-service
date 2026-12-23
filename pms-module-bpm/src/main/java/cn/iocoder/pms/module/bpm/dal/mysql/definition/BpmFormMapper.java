package cn.iocoder.pms.module.bpm.dal.mysql.definition;


import cn.iocoder.pms.module.bpm.controller.admin.definition.vo.form.BpmFormPageReqVO;
import cn.iocoder.pms.module.bpm.dal.dataobject.definition.BpmFormDO;
import cn.iocoder.pms.framework.common.pojo.PageResult;
import cn.iocoder.pms.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.pms.framework.mybatis.core.query.LambdaQueryWrapperX;
import org.apache.ibatis.annotations.Mapper;

/**
 * 动态表单 Mapper
 *
 * @author 风里雾里
 */
@Mapper
public interface BpmFormMapper extends BaseMapperX<BpmFormDO> {

    default PageResult<BpmFormDO> selectPage(BpmFormPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmFormDO>()
                .likeIfPresent(BpmFormDO::getName, reqVO.getName())
                .orderByDesc(BpmFormDO::getId));
    }

}
