package com.cmj.redis.loader;

import com.cmj.redis.RedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * TB_LABEL → label:{LANG} (다국어 문구) + label:POLICY (정책 값)
 * ✅ 화면마다 DB를 조회하지 않으려고 Redis에 둠 (본인이 판단해 코드 추가)
 * ⚠️ 예시 코드
 */
@Component
public class LabelLoader implements RedisLoader {

    private final JdbcTemplate jdbc;
    private final StringRedisTemplate redis;

    public LabelLoader(JdbcTemplate jdbc, StringRedisTemplate redis) {
        this.jdbc = jdbc;
        this.redis = redis;
    }

    @Override public String name() { return "label"; }

    @Override
    public int load() {
        Map<String, Map<String, String>> byKey = new HashMap<>();
        jdbc.query("SELECT LABEL_GRP, LANG_CD, LABEL_KEY, LABEL_TEXT FROM TB_LABEL WHERE USE_YN = 'Y'", rs -> {
            String key = "POLICY".equals(rs.getString("LABEL_GRP")) ? RedisKeys.POLICY : RedisKeys.label(rs.getString("LANG_CD"));
            byKey.computeIfAbsent(key, k -> new HashMap<>()).put(rs.getString("LABEL_KEY"), rs.getString("LABEL_TEXT"));
        });
        return RedisWriter.replaceHashes(redis, byKey);
    }
}
