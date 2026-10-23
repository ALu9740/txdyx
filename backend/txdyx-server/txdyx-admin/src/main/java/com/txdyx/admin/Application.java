package com.txdyx.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.txdyx")
@MapperScan("com.txdyx.**.mapper")
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("""
                
                ████████ ██   ██ ██████  ██    ██ ██   ██
                   ██     ██ ██  ██   ██  ██  ██   ██ ██ 
                   ██      ███   ██   ██   ████     ███  
                   ██     ██ ██  ██   ██    ██     ██ ██ 
                   ██    ██   ██ ██████     ██    ██   ██
                                                        
              :: TXDYX  v0.1.0  —  by Alu ::
              ==========================================
              """);
    }
}