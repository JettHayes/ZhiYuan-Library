package com.zhiyuan.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.sql.Timestamp;

/**
 * 基础用户实体：对应 user 表，作为脚手架认证与角色权限的最小数据模型。
 */
@Data
@TableName("user")
public class User {
    /** 自增主键 ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 登录用户名（唯一） */
    private String username;
    /** BCrypt 加密密码（仅允许反序列化写入，禁止序列化返回给前端） */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    /** 显示名称 / 昵称 */
    private String name;
    /** 角色类型（ADMIN / LIBRARIAN / USER） */
    private String roleType;
    /** 联系邮箱 */
    private String email;
    /** 头像路径 */
    private String avatar;
    /** 账号状态（0 禁用 / 1 正常） */
    private Integer status;
    /** 创建时间 */
    private Timestamp createTime;
    /** 更新时间 */
    private Timestamp updateTime;
}
