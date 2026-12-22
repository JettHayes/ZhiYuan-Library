package com.zhiyuan.library.VO;

import com.zhiyuan.library.entity.User;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.sql.Timestamp;

/**
 * 用户安全视图对象：过滤密码字段后返回给前端，登录响应时附带 JWT token。
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String name;
    private String roleType;
    private String email;
    private String avatar;
    private Integer status;
    private Timestamp createTime;
    /** 访问令牌（仅登录接口填充） */
    private String token;

    /** 从 User 实体构造脱敏视图对象 */
    public static UserVO from(User user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
