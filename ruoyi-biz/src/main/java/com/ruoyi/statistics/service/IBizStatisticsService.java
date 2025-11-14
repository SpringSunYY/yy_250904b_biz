package com.ruoyi.statistics.service;

import com.ruoyi.statistics.domain.dto.StatisticsDto;
import com.ruoyi.statistics.domain.vo.PieStatisticsVo;

import java.util.List;

public interface IBizStatisticsService {
    /**
     * 承包商人员入厂培训合格率
     * @author: YY
     * @method: trainingRateStatistics
     * @date: 2025/11/14 15:32
     * @param statisticsDto
     * @return List<PieStatisticsVo<Long>>
     **/
    List<PieStatisticsVo<Long>> trainingRateStatistics(StatisticsDto statisticsDto);

    /**
     * 承包商工机具检查合格率
     * @author: YY
     * @method: toolInventoryRateStatistics
     * @date: 2025/11/14 18:18
     * @param statisticsDto
     * @return List<PieStatisticsVo<Long>>
     **/
    List<PieStatisticsVo<Long>> toolInventoryRateStatistics(StatisticsDto statisticsDto);
}
