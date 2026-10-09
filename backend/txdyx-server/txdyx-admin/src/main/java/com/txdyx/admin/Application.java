package com.txdyx.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.txdyx")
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