package com.ruoyi.statistics.service.imp;

import com.ruoyi.choice.domain.BizContractorChoice;
import com.ruoyi.choice.mapper.BizContractorChoiceMapper;
import com.ruoyi.choice.mapper.BizContractorContractMapper;
import com.ruoyi.common.annotation.CustomCacheable;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.contents.mapper.BizContractorQualifiedMapper;
import com.ruoyi.contractor.domain.BizQualificationAudit;
import com.ruoyi.contractor.mapper.BizQualificationAuditMapper;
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
import java.util.stream.Collectors;

import static com.ruoyi.statistics.constants.RedisCacheConstants.*;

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

    @Resource
    private BizContractorChoiceMapper bizContractorChoiceMapper;

    @Resource
    private BizContractorContractMapper bizContractorContractMapper;

    @Resource
    private BizQualificationAuditMapper bizQualificationAuditMapper;

    @Resource
    private BizContractorQualifiedMapper bizContractorQualifiedMapper;

    @CustomCacheable(
            keyPrefix = STATISTICS_TRAINING_RATE,
            expireTime = REDIS_TIMEOUT,
            useQueryParamsAsKey = true
    )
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

    @CustomCacheable(keyPrefix = STATISTICS_TOOL_INVENTORY_RATE,
            expireTime = REDIS_TIMEOUT,
            useQueryParamsAsKey = true)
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


    @CustomCacheable(keyPrefix = STATISTICS_SECURITY_AGREEMENT_RATE,
            expireTime = REDIS_TIMEOUT,
            useQueryParamsAsKey = true)
    @Override
    public List<PieStatisticsVo<Long>> securityAgreementRateStatistics(StatisticsDto statisticsDto) {
        //查询到选择承包商总数
        String dateType = statisticsDto.getDateType();
        String startDate = statisticsDto.getStartDate();
        String endDate = statisticsDto.getEndDate();
        List<BizContractorChoice> choiceRos = bizContractorChoiceMapper.selectContractorChoiceStatistics(dateType, startDate, endDate);
        if (StringUtils.isEmpty(choiceRos)) {
            return new ArrayList<>();
        }
        List<Long> choiceIds = choiceRos.stream().map(BizContractorChoice::getChoiceId).collect(Collectors.toList());
        //查询时间范围内的所有协议
        List<StatisticsRo<Long>> contractRos = bizContractorContractMapper.selectContractorContractStatistics(choiceIds);
        //创建map，遍历每个结果有多少个
        Map<Long, Long> tempMap = new HashMap<>();
        for (StatisticsRo<Long> ro : contractRos) {
            long choiceId = Long.parseLong(String.valueOf(ro.getName()));
            if (!tempMap.containsKey(choiceId)) {
                tempMap.put(choiceId, ro.getValue());
            } else {
                tempMap.put(choiceId, tempMap.get(choiceId) + ro.getValue());
            }
        }
        //创建临时结果
        List<StatisticsTempJo<Long>> statisticsTempJos = new ArrayList<>();
        for (BizContractorChoice choiceRo : choiceRos) {
            StatisticsTempJo<Long> longStatisticsTempJo = new StatisticsTempJo<>();
            longStatisticsTempJo.setName(choiceRo.getChoiceId());
            longStatisticsTempJo.setTotal(1L);
            //value1是值
            longStatisticsTempJo.setValue1(1L);
            longStatisticsTempJo.setValue2(tempMap.getOrDefault(choiceRo.getChoiceId(), 0L));
            longStatisticsTempJo.setDate(choiceRo.getCreatedAt());
            statisticsTempJos.add(longStatisticsTempJo);
        }
        List<PieStatisticsVo<Long>> pieStatisticsVos = new ArrayList<>();
        //遍历结果集，构建结果
        if (dateType.equals(DateTypeConstants.DAY)) {
            //如果是天表示统计所有
            builderSecurityAgreementRateResult(null, statisticsTempJos, pieStatisticsVos);
        } else if (dateType.equals(DateTypeConstants.MONTH)) {
            processSecurityAgreementRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY_MM, DateUtils::parseDateToStr);
        } else if (dateType.equals(DateTypeConstants.QUARTER)) {
            processSecurityAgreementRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY_QQ, (type, date) -> {
                return DateUtils.formatQuarterDate(date);
            });
        } else if (dateType.equals(DateTypeConstants.YEAR)) {
            processSecurityAgreementRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY, DateUtils::parseDateToStr);
        }
        return pieStatisticsVos;

    }

    private void processSecurityAgreementRateResult(List<StatisticsTempJo<Long>> statisticsTempJos,
                                                    List<PieStatisticsVo<Long>> pieStatisticsVos,
                                                    String dateType,
                                                    BiFunction<String, Date, String> formatter) {
        Map<String, List<StatisticsTempJo<Long>>> dateMap = new HashMap<>();
        for (StatisticsTempJo<Long> statisticsTempJo : statisticsTempJos) {
            String date = formatter.apply(dateType, statisticsTempJo.getDate());
            if (!dateMap.containsKey(date)) {
                ArrayList<StatisticsTempJo<Long>> value = new ArrayList<>();
                value.add(statisticsTempJo);
                dateMap.put(date, value);
            } else {
                dateMap.get(date).add(statisticsTempJo);
            }
        }
        for (Map.Entry<String, List<StatisticsTempJo<Long>>> entry : dateMap.entrySet()) {
            builderSecurityAgreementRateResult(entry.getKey(), entry.getValue(), pieStatisticsVos);
        }
    }

    private static void builderSecurityAgreementRateResult(String prefix,
                                                           List<StatisticsTempJo<Long>> statisticsTempJos,
                                                           List<PieStatisticsVo<Long>> pieStatisticsVos) {
        Long totalValue = 0L;
        Long contractValue = 0L;
        for (StatisticsTempJo<Long> statisticsTempJo : statisticsTempJos) {
            totalValue++;
            contractValue += statisticsTempJo.getValue2();
        }
        String noContractName = "无协议";
        String contractName = "有协议";
        if (StringUtils.isNotEmpty(prefix)) {
            noContractName = prefix + "-无协议";
            contractName = prefix + "-有协议";
        }
        PieStatisticsVo<Long> noContractVo = new PieStatisticsVo<>();
        noContractVo.setName(noContractName);
        noContractVo.setValue(totalValue - contractValue);
        pieStatisticsVos.add(noContractVo);
        PieStatisticsVo<Long> contractVo = new PieStatisticsVo<>();
        contractVo.setName(contractName);
        contractVo.setValue(contractValue);
        pieStatisticsVos.add(contractVo);
    }


    @CustomCacheable(keyPrefix = STATISTICS_QUALIFICATION_RATE,
            expireTime = REDIS_TIMEOUT,
            useQueryParamsAsKey = true
    )
    @Override
    public List<PieStatisticsVo<Long>> qualificationRateStatistics(StatisticsDto statisticsDto) {
        String dateType = statisticsDto.getDateType();
        String startDate = statisticsDto.getStartDate();
        String endDate = statisticsDto.getEndDate();
        //查询到所有的承包商资格
        List<BizQualificationAudit> audits = bizQualificationAuditMapper.selectBizQualificationAuditByStatistics(dateType, startDate, endDate);
        if (StringUtils.isEmpty(audits)) {
            return new ArrayList<>();
        }
        //拿到所有的auditId
        List<Long> auditIds = audits.stream().map(BizQualificationAudit::getAuditId).collect(Collectors.toList());
        //根据auditId查询统计所有的合格承包商
        List<StatisticsRo<Long>> auditRos = bizContractorQualifiedMapper.selectBizContractorQualifiedByAuditIds(auditIds);
        //转为map
        Map<Long, Long> auditMap = new HashMap<>(auditRos.size());
        for (StatisticsRo<Long> auditRo : auditRos) {
            auditMap.put(Long.parseLong(String.valueOf(auditRo.getName())), auditRo.getValue());
        }
        //创建临时结果
        List<StatisticsTempJo<Long>> statisticsTempJos = new ArrayList<>();
        for (BizQualificationAudit audit : audits) {
            StatisticsTempJo<Long> longStatisticsTempJo = new StatisticsTempJo<>();
            longStatisticsTempJo.setName(audit.getAuditId());
            //value1存储1
            longStatisticsTempJo.setValue1(1L);
            //value2存储auditId对应的数量
            longStatisticsTempJo.setValue2(auditMap.getOrDefault(audit.getAuditId(), 0L));
            longStatisticsTempJo.setDate(audit.getApplyDate());
            statisticsTempJos.add(longStatisticsTempJo);
        }
        List<PieStatisticsVo<Long>> pieStatisticsVos = new ArrayList<>();
        if (dateType.equals(DateTypeConstants.DAY)) {
            //如果是天表示统计所有
            builderQualificationRateResult(null, statisticsTempJos, pieStatisticsVos);
        } else if (dateType.equals(DateTypeConstants.MONTH)) {
            processQualificationRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY_MM, DateUtils::parseDateToStr);
        } else if (dateType.equals(DateTypeConstants.QUARTER)) {
            processQualificationRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY_QQ, (type, date) -> {
                return DateUtils.formatQuarterDate(date);
            });
        } else {
            processQualificationRateResult(statisticsTempJos, pieStatisticsVos, DateUtils.YYYY, DateUtils::parseDateToStr);
        }
        return pieStatisticsVos;
    }

    private void processQualificationRateResult(List<StatisticsTempJo<Long>> statisticsTempJos,
                                                List<PieStatisticsVo<Long>> pieStatisticsVos,
                                                String dateType,
                                                BiFunction<String, Date, String> formatter) {
        Map<String, List<StatisticsTempJo<Long>>> dateMap = new HashMap<>();
        for (StatisticsTempJo<Long> statisticsTempJo : statisticsTempJos) {
            String date = formatter.apply(dateType, statisticsTempJo.getDate());
            if (!dateMap.containsKey(date)) {
                ArrayList<StatisticsTempJo<Long>> value = new ArrayList<>();
                value.add(statisticsTempJo);
                dateMap.put(date, value);
            } else {
                dateMap.get(date).add(statisticsTempJo);
            }
        }
        for (Map.Entry<String, List<StatisticsTempJo<Long>>> entry : dateMap.entrySet()) {
            builderQualificationRateResult(entry.getKey(), entry.getValue(), pieStatisticsVos);
        }
    }

    private void builderQualificationRateResult(String profix,
                                                List<StatisticsTempJo<Long>> statisticsTempJos,
                                                List<PieStatisticsVo<Long>> pieStatisticsVos) {
        Long totalValue = 0L;
        Long qualifiedValue = 0L;
        for (StatisticsTempJo<Long> statisticsTempJo : statisticsTempJos) {
            totalValue++;
            qualifiedValue += statisticsTempJo.getValue2();
        }
        String noQualifiedName = "未通过";
        String qualifiedName = "通过";
        if (StringUtils.isNotEmpty(profix)) {
            noQualifiedName = profix + "-未通过";
            qualifiedName = profix + "-通过";
        }
        PieStatisticsVo<Long> noQualifiedVo = new PieStatisticsVo<>();
        noQualifiedVo.setName(noQualifiedName);
        noQualifiedVo.setValue(totalValue - qualifiedValue);
        pieStatisticsVos.add(noQualifiedVo);
        PieStatisticsVo<Long> qualifiedVo = new PieStatisticsVo<>();
        qualifiedVo.setName(qualifiedName);
        qualifiedVo.setValue(qualifiedValue);
        pieStatisticsVos.add(qualifiedVo);
    }
}
