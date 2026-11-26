package com.cmj.redis.loader;

import com.cmj.redis.RedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 공통 코드 → code:{GRP}:{LANG}
 * ✅ 공통 코드도 Redis에 두었음 (화면의 콤보박스·상태 표시 등에서 DB 조회를 줄임)
 * ⚠️ 테이블 이름·컬럼(TB_COMM_CODE)은 예시 — db/redis-source-tables.sql 참고
 */
@Component
public class CommonCodeLoader implements RedisLoader {

    private final JdbcTemplate jdbc;
    private final StringRedisTemplate redis;

    public CommonCodeLoader(JdbcTemplate jdbc, StringRedisTemplate redis) {
        this.jdbc = jdbc;
        this.redis = redis;
    }

    @Override public String name() { return "common-code"; }

    @Override
    public int load() {
        Map<String, Map<String, String>> byKey = new HashMap<>();
        jdbc.query("""
            SELECT GRP_CD, LANG_CD, CODE, CODE_NM
              FROM TB_COMM_CODE
             WHERE USE_YN = 'Y'
             ORDER BY GRP_CD, SORT_ORD""", rs -> {
            byKey.computeIfAbsent(RedisKeys.commonCode(rs.getString("GRP_CD"), rs.getString("LANG_CD")), k -> new HashMap<>())
                .put(rs.getString("CODE"), rs.getString("CODE_NM"));
        });
        return RedisWriter.replaceHashes(redis, byKey);
    }
}
