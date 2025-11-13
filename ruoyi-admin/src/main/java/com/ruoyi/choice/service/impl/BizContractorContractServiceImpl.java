package com.ruoyi.choice.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.choice.mapper.BizContractorContractMapper;
import com.ruoyi.choice.domain.BizContractorContract;
import com.ruoyi.choice.service.IBizContractorContractService;

/**
 * 合同与协议Service业务层处理
 * 
 * @author Laogao
 * @date 2025-10-24
 */
@Service
public class BizContractorContractServiceImpl implements IBizContractorContractService 
{
    @Autowired
    private BizContractorContractMapper bizContractorContractMapper;

    /**
     * 查询合同与协议
     * 
     * @param id 合同与协议主键
     * @return 合同与协议
     */
    @Override
    public BizContractorContract selectBizContractorContractById(Long id)
    {
        return bizContractorContractMapper.selectBizContractorContractById(id);
    }

    /**
     * 查询合同与协议列表
     * 
     * @param bizContractorContract 合同与协议
     * @return 合同与协议
     */
    @Override
    public List<BizContractorContract> selectBizContractorContractList(BizContractorContract bizContractorContract)
    {
        return bizContractorContractMapper.selectBizContractorContractList(bizContractorContract);
    }

    /**
     * 新增合同与协议
     * 
     * @param bizContractorContract 合同与协议
     * @return 结果
     */
    @Override
    public int insertBizContractorContract(BizContractorContract bizContractorContract)
    {
        return bizContractorContractMapper.insertBizContractorContract(bizContractorContract);
    }

    /**
     * 修改合同与协议
     * 
     * @param bizContractorContract 合同与协议
     * @return 结果
     */
    @Override
    public int updateBizContractorContract(BizContractorContract bizContractorContract)
    {
        return bizContractorContractMapper.updateBizContractorContract(bizContractorContract);
    }

    /**
     * 批量删除合同与协议
     * 
     * @param ids 需要删除的合同与协议主键
     * @return 结果
     */
    @Override
    public int deleteBizContractorContractByIds(Long[] ids)
    {
        return bizContractorContractMapper.deleteBizContractorContractByIds(ids);
    }

    /**
     * 删除合同与协议信息
     * 
     * @param id 合同与协议主键
     * @return 结果
     */
    @Override
    public int deleteBizContractorContractById(Long id)
    {
        return bizContractorContractMapper.deleteBizContractorContractById(id);
    }
}
