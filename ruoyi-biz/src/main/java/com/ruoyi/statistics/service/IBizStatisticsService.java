package com.ruoyi.statistics.service;

import com.ruoyi.statistics.domain.dto.StatisticsDto;
import com.ruoyi.statistics.domain.vo.PieStatisticsVo;

import java.util.List;

public interface IBizStatisticsService {
    /**
     * 承包商人员入厂培训合格率
     *
     * @param statisticsDto
     * @return List<PieStatisticsVo < Long>>
     * @author: YY
     * @method: trainingRateStatistics
     * @date: 2025/11/14 15:32
     **/
    List<PieStatisticsVo<Long>> trainingRateStatistics(StatisticsDto statisticsDto);

    /**
     * 承包商工机具检查合格率
     *
     * @param statisticsDto
     * @return List<PieStatisticsVo < Long>>
     * @author: YY
     * @method: toolInventoryRateStatistics
     * @date: 2025/11/14 18:18
     **/
    List<PieStatisticsVo<Long>> toolInventoryRateStatistics(StatisticsDto statisticsDto);

    /**
     * 承包商安全协议签订完成率
     *
     * @param statisticsDto
     * @return List<PieStatisticsVo < Long>>
     * @author: YY
     * @method: securityAgreementRateStatistics
     * @date: 2025/11/14 20:09
     **/
    List<PieStatisticsVo<Long>> securityAgreementRateStatistics(StatisticsDto statisticsDto);

    /**
     * 承包商资质审查完成率
     *
     * @param statisticsDto
     * @return List<PieStatisticsVo < Long>>
     * @author: YY
     * @method: qualificationRateStatistics
     * @date: 2025/11/15 16:03
     **/
    List<PieStatisticsVo<Long>> qualificationRateStatistics(StatisticsDto statisticsDto);
}
