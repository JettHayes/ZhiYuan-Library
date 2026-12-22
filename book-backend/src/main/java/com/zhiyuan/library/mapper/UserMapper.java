package com.zhiyuan.library.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhiyuan.library.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 基础用户 Mapper：继承 MyBatis-Plus BaseMapper 提供标准 CRUD 能力。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
