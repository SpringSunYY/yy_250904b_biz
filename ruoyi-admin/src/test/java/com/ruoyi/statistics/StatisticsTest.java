package com.ruoyi.statistics;

import com.ruoyi.statistics.constants.DateTypeConstants;
import com.ruoyi.statistics.domain.dto.StatisticsDto;
import com.ruoyi.statistics.domain.vo.PieStatisticsVo;
import com.ruoyi.statistics.service.IBizStatisticsService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.List;

/**
 * TODO
 *
 * @Project: RuoYi-biz
 * @Author: YY
 * @CreateTime: 2025-11-14  16:38
 * @Version: 1.0
 */
@SpringBootTest
public class StatisticsTest {
    @Resource
    private IBizStatisticsService statisticsService;

    @Test
    public void trainingRateTest() {
        StatisticsDto statisticsDto = new StatisticsDto();
        statisticsDto.setDateType(DateTypeConstants.DAY);
        statisticsDto.setStartDate("2025-10-01");
        statisticsDto.setEndDate("2025-11-30");
        List<PieStatisticsVo<Long>> pieStatisticsVos = statisticsService.trainingRateStatistics(statisticsDto);
        System.out.println("天");
        pieStatisticsVos.forEach(System.out::println);
        statisticsDto.setDateType(DateTypeConstants.MONTH);
        pieStatisticsVos = statisticsService.trainingRateStatistics(statisticsDto);
        System.out.println("月");
        pieStatisticsVos.forEach(System.out::println);
        statisticsDto.setDateType(DateTypeConstants.QUARTER);
        pieStatisticsVos = statisticsService.trainingRateStatistics(statisticsDto);
        System.out.println("季");
        pieStatisticsVos.forEach(System.out::println);
        statisticsDto.setDateType(DateTypeConstants.YEAR);
        pieStatisticsVos = statisticsService.trainingRateStatistics(statisticsDto);
        System.out.println("年");
        pieStatisticsVos.forEach(System.out::println);

    }
}
