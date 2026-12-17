package com.upao.gameitems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GameItemsApplication {

    public static void main(String[] args) {
        SpringApplication.run(GameItemsApplication.class, args);
    }
}
