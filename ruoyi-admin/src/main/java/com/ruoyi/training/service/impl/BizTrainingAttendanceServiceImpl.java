package com.ruoyi.training.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.training.mapper.BizTrainingAttendanceMapper;
import com.ruoyi.training.domain.BizTrainingAttendance;
import com.ruoyi.training.service.IBizTrainingAttendanceService;

/**
 * 人员参训记录Service业务层处理
 * 
 * @author Laogao
 * @date 2025-10-24
 */
@Service
public class BizTrainingAttendanceServiceImpl implements IBizTrainingAttendanceService 
{
    @Autowired
    private BizTrainingAttendanceMapper bizTrainingAttendanceMapper;

    /**
     * 查询人员参训记录
     * 
     * @param id 人员参训记录主键
     * @return 人员参训记录
     */
    @Override
    public BizTrainingAttendance selectBizTrainingAttendanceById(Long id)
    {
        return bizTrainingAttendanceMapper.selectBizTrainingAttendanceById(id);
    }

    /**
     * 查询人员参训记录列表
     * 
     * @param bizTrainingAttendance 人员参训记录
     * @return 人员参训记录
     */
    @Override
    public List<BizTrainingAttendance> selectBizTrainingAttendanceList(BizTrainingAttendance bizTrainingAttendance)
    {
        return bizTrainingAttendanceMapper.selectBizTrainingAttendanceList(bizTrainingAttendance);
    }

    /**
     * 新增人员参训记录
     * 
     * @param bizTrainingAttendance 人员参训记录
     * @return 结果
     */
    @Override
    public int insertBizTrainingAttendance(BizTrainingAttendance bizTrainingAttendance)
    {
        return bizTrainingAttendanceMapper.insertBizTrainingAttendance(bizTrainingAttendance);
    }

    /**
     * 修改人员参训记录
     * 
     * @param bizTrainingAttendance 人员参训记录
     * @return 结果
     */
    @Override
    public int updateBizTrainingAttendance(BizTrainingAttendance bizTrainingAttendance)
    {
        return bizTrainingAttendanceMapper.updateBizTrainingAttendance(bizTrainingAttendance);
    }

    /**
     * 批量删除人员参训记录
     * 
     * @param ids 需要删除的人员参训记录主键
     * @return 结果
     */
    @Override
    public int deleteBizTrainingAttendanceByIds(Long[] ids)
    {
        return bizTrainingAttendanceMapper.deleteBizTrainingAttendanceByIds(ids);
    }

    /**
     * 删除人员参训记录信息
     * 
     * @param id 人员参训记录主键
     * @return 结果
     */
    @Override
    public int deleteBizTrainingAttendanceById(Long id)
    {
        return bizTrainingAttendanceMapper.deleteBizTrainingAttendanceById(id);
    }
}
