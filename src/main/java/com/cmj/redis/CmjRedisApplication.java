package com.cmj.redis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Redis 적재 서버.
 * ✅ 라벨·공통 코드 등 "Redis에 저장해야 할 값"을 모두 정의해 둔 별도 스프링 프로젝트였음 (2026-11-26)
 * ✅ 따로 떠 있는 서버였고, 컨트롤러(API)는 없었던 것 같음
 * ✅ 라벨을 고치면 이 서버를 재기동해서 Redis에 반영했음
 */
@SpringBootApplication
public class CmjRedisApplication {
    public static void main(String[] args) {
        SpringApplication.run(CmjRedisApplication.class, args);
    }
}
