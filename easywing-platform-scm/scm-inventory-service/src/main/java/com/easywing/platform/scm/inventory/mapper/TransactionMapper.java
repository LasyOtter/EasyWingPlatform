package com.easywing.platform.scm.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easywing.platform.scm.inventory.entity.Transaction;
import org.apache.ibatis.annotations.Mapper;

/**
 * Transaction Mapper
 *
 * @author EasyWing SCM Team
 * @since 1.0.0
 */
@Mapper
public interface TransactionMapper extends BaseMapper<Transaction> {
}
