package com.ticketseckill;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.ticketseckill.mapper")
@SpringBootApplication
public class TicketSeckillApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketSeckillApplication.class, args);
    }

}
