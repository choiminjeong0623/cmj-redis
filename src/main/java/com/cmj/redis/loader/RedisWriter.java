package com.cmj.redis.loader;

import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Map;

/**
 * 해시를 통째로 바꿔 넣기.
 * 📘 지우고(DEL) 다시 넣는(HSET) 사이에 다른 서비스가 읽으면 빈 값을 볼 수 있으므로 MULTI/EXEC 로 묶음.
 *    (⚠️ 실제 프로젝트가 이렇게 했는지는 미확인 — 꼬리 질문 대비용)
 */
final class RedisWriter {
    private RedisWriter() {}

    static int replaceHashes(StringRedisTemplate redis, Map<String, Map<String, String>> byKey) {
        redis.execute(new SessionCallback<Object>() {
            @Override
            @SuppressWarnings({"unchecked", "rawtypes"})
            public Object execute(RedisOperations ops) throws DataAccessException {
                ops.multi();
                byKey.forEach((key, entries) -> {
                    ops.delete(key);
                    ops.opsForHash().putAll(key, entries);
                });
                return ops.exec();
            }
        });
        return byKey.values().stream().mapToInt(Map::size).sum();
    }
}
