package com.zhiyuan.library.controller;

import com.zhiyuan.library.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 健康检查控制器：提供无需登录的基础联通性探测端点，便于前后端联调与容器探针检查。
 */
@Tag(name = "系统健康检查")
@RestController
@RequestMapping("/health")
public class HealthController {

    /**
     * 返回服务运行状态、项目标识与服务器时间。
     */
    @Operation(summary = "服务健康检查")
    @GetMapping
    public Result<Map<String, Object>> health() {
        return Result.success(Map.of(
                "status", "UP",
                "service", "ZhiYuan-Library Starter",
                "timestamp", LocalDateTime.now()
        ));
    }
}
