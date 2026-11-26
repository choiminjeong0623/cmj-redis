package com.cmj.redis.loader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 서버가 뜰 때 정의된 값을 모두 DB에서 읽어 Redis에 올린다.
 * ✅ 그래서 라벨을 고치면 이 서버를 "재기동"해서 반영했음 (2026-11-26 확인)
 *    → 운영 중 라벨 변경은 재기동(배포 절차)이 필요했다는 기억과 맞는 구조
 * 📘 개선한다면: 관리자가 라벨을 저장할 때 해당 키만 바로 갱신하거나, 갱신 요청을 메시지(Redis Pub/Sub 등)로 받아
 *    재기동 없이 다시 적재. 실제로 하지 않은 일이므로 "개선안"으로만 말하기
 */
@Component
public class StartupLoadRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupLoadRunner.class);
    private final List<RedisLoader> loaders;

    public StartupLoadRunner(List<RedisLoader> loaders) {
        this.loaders = loaders;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (RedisLoader loader : loaders) {
            long start = System.currentTimeMillis();
            int count = loader.load();
            log.info("[redis-load] {} : {} entries ({} ms)", loader.name(), count, System.currentTimeMillis() - start);
        }
    }
}
