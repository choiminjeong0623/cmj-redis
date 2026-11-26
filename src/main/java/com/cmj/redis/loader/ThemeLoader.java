package com.cmj.redis.loader;

import com.cmj.redis.RedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * TB_PORTAL_THEME → theme:{PORTAL_CD}
 * ✅ 색상은 CSS 변수 + 테마, 관리자 화면에서 포털별로 고름 (Q20)
 * ⚠️ 테마도 이 서버가 올렸는지는 미확인 — "Redis에 저장할 값을 다 정의해 둔 프로젝트"라는 기억에 맞춰 예시로 넣음
 */
@Component
public class ThemeLoader implements RedisLoader {

    private final JdbcTemplate jdbc;
    private final StringRedisTemplate redis;

    public ThemeLoader(JdbcTemplate jdbc, StringRedisTemplate redis) {
        this.jdbc = jdbc;
        this.redis = redis;
    }

    @Override public String name() { return "theme"; }

    @Override
    public int load() {
        int[] n = {0};
        jdbc.query("SELECT PORTAL_CD, THEME_CD FROM TB_PORTAL_THEME", rs -> {
            redis.opsForValue().set(RedisKeys.theme(rs.getString("PORTAL_CD")), rs.getString("THEME_CD"));
            n[0]++;
        });
        return n[0];
    }
}
