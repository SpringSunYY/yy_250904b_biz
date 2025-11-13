package com.ruoyi.contractor.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 承包商资格审查对象 biz_qualification_audit
 * 
 * @author Laogao
 * @date 2025-10-23
 */
public class BizQualificationAudit extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    @Excel(name = "序号")
    private Long auditId;

    /** 审核编号 */
    @Excel(name = "审核编号")
    private String auditNumber;

    /** 承包商名称 */
    @Excel(name = "承包商名称")
    private String companyName;

    /** 公司规模 */
    @Excel(name = "公司规模")
    private Long companySize;

    /** 统一社会信用代码 */
    @Excel(name = "统一社会信用代码")
    private String companyShortName;

    /** 注册资本(万元) */
    @Excel(name = "注册资本(万元)")
    private String registeredCapital;

    /** 法定代表人 */
    @Excel(name = "法定代表人")
    private String legalRepresentative;

    /** 经营范围 */
    @Excel(name = "经营范围")
    private String businessScope;

    /** 经营地址 */
    @Excel(name = "经营地址")
    private String businessAddress;

    /** 成立日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "成立日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date establishmentDate;

    /** 邮箱 */
    @Excel(name = "邮箱")
    private String email;

    /** 审查类型 */
    @Excel(name = "审查类型")
    private String auditType;

    /** 申请日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "申请日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date applyDate;

    /** 流程实例ID */
    private Long processInstanceId;

    /** 流程状态 */
    @Excel(name = "流程状态")
    private String processStatus;

    /** 当前节点 */
    @Excel(name = "当前节点")
    private String currentNode;

    /** 当前处理人 */
    @Excel(name = "当前处理人")
    private String currentHandler;

    /** 审核结果 */
    @Excel(name = "审核结果")
    private String auditResult;

    public void setAuditId(Long auditId) 
    {
        this.auditId = auditId;
    }

    public Long getAuditId() 
    {
        return auditId;
    }

    public void setAuditNumber(String auditNumber) 
    {
        this.auditNumber = auditNumber;
    }

    public String getAuditNumber() 
    {
        return auditNumber;
    }

    public void setCompanyName(String companyName) 
    {
        this.companyName = companyName;
    }

    public String getCompanyName() 
    {
        return companyName;
    }

    public void setCompanySize(Long companySize) 
    {
        this.companySize = companySize;
    }

    public Long getCompanySize() 
    {
        return companySize;
    }

    public void setCompanyShortName(String companyShortName) 
    {
        this.companyShortName = companyShortName;
    }

    public String getCompanyShortName() 
    {
        return companyShortName;
    }

    public void setRegisteredCapital(String registeredCapital) 
    {
        this.registeredCapital = registeredCapital;
    }

    public String getRegisteredCapital() 
    {
        return registeredCapital;
    }

    public void setLegalRepresentative(String legalRepresentative) 
    {
        this.legalRepresentative = legalRepresentative;
    }

    public String getLegalRepresentative() 
    {
        return legalRepresentative;
    }

    public void setBusinessScope(String businessScope) 
    {
        this.businessScope = businessScope;
    }

    public String getBusinessScope() 
    {
        return businessScope;
    }

    public void setBusinessAddress(String businessAddress) 
    {
        this.businessAddress = businessAddress;
    }

    public String getBusinessAddress() 
    {
        return businessAddress;
    }

    public void setEstablishmentDate(Date establishmentDate) 
    {
        this.establishmentDate = establishmentDate;
    }

    public Date getEstablishmentDate() 
    {
        return establishmentDate;
    }

    public void setEmail(String email) 
    {
        this.email = email;
    }

    public String getEmail() 
    {
        return email;
    }

    public void setAuditType(String auditType) 
    {
        this.auditType = auditType;
    }

    public String getAuditType() 
    {
        return auditType;
    }

    public void setApplyDate(Date applyDate) 
    {
        this.applyDate = applyDate;
    }

    public Date getApplyDate() 
    {
        return applyDate;
    }

    public void setProcessInstanceId(Long processInstanceId) 
    {
        this.processInstanceId = processInstanceId;
    }

    public Long getProcessInstanceId() 
    {
        return processInstanceId;
    }

    public void setProcessStatus(String processStatus) 
    {
        this.processStatus = processStatus;
    }

    public String getProcessStatus() 
    {
        return processStatus;
    }

    public void setCurrentNode(String currentNode) 
    {
        this.currentNode = currentNode;
    }

    public String getCurrentNode() 
    {
        return currentNode;
    }

    public void setCurrentHandler(String currentHandler) 
    {
        this.currentHandler = currentHandler;
    }

    public String getCurrentHandler() 
    {
        return currentHandler;
    }

    public void setAuditResult(String auditResult) 
    {
        this.auditResult = auditResult;
    }

    public String getAuditResult() 
    {
        return auditResult;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("auditId", getAuditId())
            .append("auditNumber", getAuditNumber())
            .append("companyName", getCompanyName())
            .append("companySize", getCompanySize())
            .append("companyShortName", getCompanyShortName())
            .append("registeredCapital", getRegisteredCapital())
            .append("legalRepresentative", getLegalRepresentative())
            .append("businessScope", getBusinessScope())
            .append("businessAddress", getBusinessAddress())
            .append("establishmentDate", getEstablishmentDate())
            .append("email", getEmail())
            .append("auditType", getAuditType())
            .append("applyDate", getApplyDate())
            .append("processInstanceId", getProcessInstanceId())
            .append("processStatus", getProcessStatus())
            .append("currentNode", getCurrentNode())
            .append("currentHandler", getCurrentHandler())
            .append("auditResult", getAuditResult())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
