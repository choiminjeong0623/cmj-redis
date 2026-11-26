package com.cmj.redis.loader;

/** Redis에 올릴 값 한 종류를 맡는 적재기. 새 종류가 생기면 구현체만 하나 더 만든다. */
public interface RedisLoader {
    String name();
    int load(); // 올린 건수
}
