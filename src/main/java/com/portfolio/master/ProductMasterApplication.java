package com.portfolio.master;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 商品マスター管理アプリケーションのエントリポイント。
 * <p>
 * {@link SpringBootServletInitializer} を継承しているため、
 * 組み込みTomcatでの起動（java -jar）と、外部Tomcatへの WAR デプロイの両方に対応する。
 */
@SpringBootApplication
public class ProductMasterApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(ProductMasterApplication.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(ProductMasterApplication.class);
    }
}
