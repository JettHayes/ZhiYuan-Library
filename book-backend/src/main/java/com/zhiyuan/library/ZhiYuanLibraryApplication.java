package com.zhiyuan.library;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ZhiYuan-Library 后端启动类。
 */
@SpringBootApplication
@MapperScan("com.zhiyuan.library.mapper")
public class ZhiYuanLibraryApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhiYuanLibraryApplication.class, args);
    }
}
