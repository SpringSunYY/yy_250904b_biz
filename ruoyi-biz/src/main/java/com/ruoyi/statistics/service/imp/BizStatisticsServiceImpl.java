package com.ruoyi.statistics.service.imp;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.prepare.mapper.BizToolInventoryMapper;
import com.ruoyi.statistics.constants.DateTypeConstants;
import com.ruoyi.statistics.domain.dto.StatisticsDto;
import com.ruoyi.statistics.domain.jo.StatisticsTempJo;
import com.ruoyi.statistics.domain.ro.StatisticsRo;
import com.ruoyi.statistics.domain.ro.StatisticsToolRo;
import com.ruoyi.statistics.domain.vo.PieStatisticsVo;
import com.ruoyi.statistics.service.IBizStatisticsService;
import com.ruoyi.training.domain.BizTrainingRecords;
import com.ruoyi.training.mapper.BizTrainingAttendanceMapper;
import com.ruoyi.training.mapper.BizTrainingRecordsMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.BiFunction;

/**
 * 统计
 *
 * @Project: RuoYi-biz
 * @Author: YY
 * @CreateTime: 2025-11-13  22:33
 * @Version: 1.0
 */
@Service
public class BizStatisticsServiceImpl implements IBizStatisticsService {
    @Resource
    private BizTrainingRecordsMapper trainingRecordsMapper;

    @Resource
    private BizTrainingAttendanceMapper trainingAttendanceMapper;

    @Resource
    private BizToolInventoryMapper toolInventoryMapper;

    @Override
    public List<PieStatisticsVo<Long>> trainingRateStatistics(StatisticsDto statisticsDto) {
        // 首先拿到这个选择的时间段内所有培训计划
        Long choiceId = statisticsDto.getChoiceId();
        String dateType = statisticsDto.getDateType();
        String startDate = statisticsDto.getStartDate();
        String endDate = statisticsDto.getEndDate();

        List<BizTrainingRecords> records = trainingRecordsMapper.selectBizTrainingRecordsListByStatistics(
                choiceId, "1", dateType, startDate, endDate);

        if (StringUtils.isEmpty(records)) { // 使用 isEmpty 更合适
            return new ArrayList<>();
        }

        List<Long> trainingIds = new ArrayList<>();
        List<StatisticsTempJo<Long>> statisticsTempJos = new ArrayList<>();

        for (BizTrainingRecords record : records) {
            trainingIds.add(record.getId());
            StatisticsTempJo<Long> longStatisticsTempJo = new StatisticsTempJo<>();
            longStatisticsTempJo.setName(record.getId());
            // 记录应该参加的人数
            longStatisticsTempJo.setTotal(record.getPlannedAttendees());
            longStatisticsTempJo.setDate(record.getCreatedAt());
            statisticsTempJos.add(longStatisticsTempJo);
        }

        // 根据 ids 拿到所有培训计划下的培训记录
        List<StatisticsRo<Long>> recordHistoryList = trainingAttendanceMapper.selectTrainingRecordHistory(trainingIds);
        // 转为 map
        Map<Long, StatisticsRo<Long>> recordHistoryMap = new HashMap<>();
        recordHistoryList.forEach(recordHistory ->
                recordHistoryMap.put(Long.valueOf(String.valueOf(recordHistory.getName())), recordHistory));

        // 计算实际参加与未参加人数
        for (StatisticsTempJo<Long> statisticsTempJo : statisticsTempJos) {
            StatisticsRo<Long> statisticsRo = recordHistoryMap.get(statisticsTempJo.getName());
            if (statisticsRo != null) {
                statisticsTempJo.setValue1(statisticsRo.getValue()); // 实际参加人数
                statisticsTempJo.setValue2(statisticsTempJo.getTotal() - statisticsRo.getValue()); // 未参加人数
            } else {
                statisticsTempJo.setValue1(0L);
                statisticsTempJo.setValue2(statisticsTempJo.getTotal());
            }
        }

        // 构建结果
        List<PieStatisticsVo<Long>> pieStatisticsVos = new ArrayList<>();

        // 如果时间粒度是天，则汇总总参加和未参加人数
        if (DateTypeConstants.DAY.equals(dateType)) {
            builderTrainingRateResult(statisticsTempJos, pieStatisticsVos, null);
        } else if (DateTypeConstants.MONTH.equals(dateType)) {
            processTrainingRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY_MM, DateUtils::parseDateToStr);
        } else if (DateTypeConstants.QUARTER.equals(dateType)) {
            processTrainingRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY_QQ, (type, date) -> {
                return DateUtils.formatQuarterDate(date);
            });
        } else {
            processTrainingRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY, DateUtils::parseDateToStr);
        }
        return pieStatisticsVos;
    }

    private static void processTrainingRateResult(List<StatisticsTempJo<Long>> statisticsTempJos,
                                                  List<PieStatisticsVo<Long>> pieStatisticsVos,
                                                  String dateType,
                                                  BiFunction<String, Date, String> formatter) {
        //构建一个时间的map
        Map<String, List<StatisticsTempJo<Long>>> dateMap = new HashMap<>();
        for (StatisticsTempJo<Long> tempJo : statisticsTempJos) {
            String dateToStr = formatter.apply(dateType, tempJo.getDate());
            if (!dateMap.containsKey(dateToStr)) {
                ArrayList<StatisticsTempJo<Long>> value = new ArrayList<>();
                value.add(tempJo);
                dateMap.put(dateToStr, value);
            } else {
                dateMap.get(dateToStr).add(tempJo);
            }
        }
        for (Map.Entry<String, List<StatisticsTempJo<Long>>> entry : dateMap.entrySet()) {
            String key = entry.getKey();
            List<StatisticsTempJo<Long>> value = entry.getValue();
            builderTrainingRateResult(value, pieStatisticsVos, key);
        }
    }

    private static void builderTrainingRateResult(List<StatisticsTempJo<Long>> statisticsTempJos,
                                                  List<PieStatisticsVo<Long>> pieStatisticsVos,
                                                  String prefix) {
        Long joinCount = 0L;
        Long notJoinCount = 0L;
        String joinName = "已参加";
        String notJoinName = "未参加";
        if (StringUtils.isNotEmpty(prefix)) {
            joinName = prefix + "-已参加";
            notJoinName = prefix + "-未参加";
        }
        for (StatisticsTempJo<Long> tempJo : statisticsTempJos) {
            joinCount += tempJo.getValue1();     // 正确累加参加人数
            notJoinCount += tempJo.getValue2();   // 正确累加未参加人数
        }

        if (joinCount > 0L) {
            PieStatisticsVo<Long> join = new PieStatisticsVo<>();
            join.setName(joinName);
            join.setValue(joinCount);
            pieStatisticsVos.add(join);
        }

        if (notJoinCount > 0L) {
            PieStatisticsVo<Long> notJoin = new PieStatisticsVo<>();
            notJoin.setName(notJoinName);
            notJoin.setValue(notJoinCount);
            pieStatisticsVos.add(notJoin);
        }
    }

    @Override
    public List<PieStatisticsVo<Long>> toolInventoryRateStatistics(StatisticsDto statisticsDto) {
        //查询到工具
        Long choiceId = statisticsDto.getChoiceId();
        String dateType = statisticsDto.getDateType();
        String startDate = statisticsDto.getStartDate();
        String endDate = statisticsDto.getEndDate();
        List<StatisticsToolRo> ros = toolInventoryMapper.selectToolInventoryStatistics(choiceId, dateType, startDate, endDate);
        ArrayList<PieStatisticsVo<Long>> result = new ArrayList<>();
        //构建结果，如果是天
        if (DateTypeConstants.DAY.equals(dateType)) {
            builderToolInventoryRateResult(null, ros, result);
        } else if (DateTypeConstants.MONTH.equals(dateType)) {
            processToolInventoryRateResult(ros, result, DateUtils.YYYY_MM, (type, date) -> {
                return DateUtils.parseDateToStr(type, DateUtils.parseDate(date));
            });
        } else if (DateTypeConstants.QUARTER.equals(dateType)) {
            processToolInventoryRateResult(ros, result, DateUtils.YYYY_QQ, (type, date) -> {
                return DateUtils.formatQuarterDate(DateUtils.parseDate(date));
            });
        } else {
            processToolInventoryRateResult(ros, result, DateUtils.YYYY, (type, date) -> {
                return DateUtils.parseDateToStr(type, DateUtils.parseDate(date));
            });
        }
        return result;

    }

    private void processToolInventoryRateResult(List<StatisticsToolRo> ros,
                                                ArrayList<PieStatisticsVo<Long>> result,
                                                String dateType,
                                                BiFunction<String, String, String> formatter) {
        //构建一个时间的map
        Map<String, List<StatisticsToolRo>> dateMap = new HashMap<>();
        for (StatisticsToolRo ro : ros) {
            String dateToStr = formatter.apply(dateType, ro.getDate());
            if (!dateMap.containsKey(dateToStr)) {
                ArrayList<StatisticsToolRo> value = new ArrayList<>();
                value.add(ro);
                dateMap.put(dateToStr, value);
            } else {
                dateMap.get(dateToStr).add(ro);
            }
        }
        for (Map.Entry<String, List<StatisticsToolRo>> entry : dateMap.entrySet()) {
            String key = entry.getKey();
            List<StatisticsToolRo> value = entry.getValue();
            builderToolInventoryRateResult(key, value, result);
        }
    }

    private static void builderToolInventoryRateResult(String prefix, List<StatisticsToolRo> ros, ArrayList<PieStatisticsVo<Long>> result) {
        Long totalValue = 0L;
        Long intactValue = 0L;
        for (StatisticsToolRo ro : ros) {
            totalValue += ro.getValue();
            if (ro.getIntegrityCheck().equals("1")) {
                intactValue += ro.getValue();
            }
        }
        String intactName = "完好";
        String noIntactName = "非完好";
        if (StringUtils.isNotEmpty(prefix)) {
            intactName = prefix + "-完好";
            noIntactName = prefix + "-非完好";
        }
        PieStatisticsVo<Long> intactVo = new PieStatisticsVo<>();
        intactVo.setName(intactName);
        intactVo.setValue(intactValue);
        PieStatisticsVo<Long> noIntactVo = new PieStatisticsVo<>();
        noIntactVo.setName(noIntactName);
        noIntactVo.setValue(totalValue - intactValue);
        result.add(intactVo);
        result.add(noIntactVo);
    }
}
