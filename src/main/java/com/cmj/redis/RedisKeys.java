package com.cmj.redis;

/**
 * Redis에 저장하는 값의 "정의" — 어떤 키에 어떤 모양으로 넣는지 한곳에 모아 둔다.
 * ✅ 저장할 값들을 이 프로젝트에 다 정의해 두었음
 * ⚠️ 키 이름·모양은 예시. 세션(session:{userId})도 이 프로젝트에 정의되어 있었는지는 미확인 —
 *    참고 코드에서는 세션은 공통 보안 라이브러리(cmj-common-security)가 로그인 때 저장한다.
 * ⚠️ 다른 서비스가 이 키 이름을 어떻게 공유했는지(같은 상수 복사, 공통 jar 등)는 미확인.
 */
public final class RedisKeys {
    private RedisKeys() {}

    /** 다국어 라벨. 해시 — 라벨키 → 문구. LANG = EN, SW, FR, KO (✅ 영어·스와힐리어·불어·한국어) */
    public static String label(String langCd) { return "label:" + langCd; }

    /** 정책 값. 해시 — LOGIN_MAX_FAIL, LOGIN_LOCK_MINUTES, MFA_MAX_FAIL, MFA_VALID_MINUTES (✅ 라벨로 관리) */
    public static final String POLICY = "label:POLICY";

    /** 공통 코드. 해시 — 코드값 → 코드명 (그룹·언어별). 예: code:EMP_STATUS:EN */
    public static String commonCode(String grpCd, String langCd) { return "code:" + grpCd + ":" + langCd; }

    /** 포털별 테마. 문자열 — IPT / OPT / EPT (✅ CSS 변수 테마) */
    public static String theme(String portalCd) { return "theme:" + portalCd; }
}
