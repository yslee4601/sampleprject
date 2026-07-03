package com.shinhan.hr.util;

import java.sql.Date;

/**
 * 설명 : HTTP 요청 파라미터(항상 String)를 자바 타입으로 안전하게 변환하는 도우미.
 *        - 폼에서 비워둔 값은 빈 문자열("")로 오는데, 이를 null/기본값으로 깔끔히 처리한다.
 *        - 변환 로직을 한 곳에 모아 컨트롤러들의 중복을 줄인다(유지보수성).
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class RequestUtil {

	private RequestUtil() {
	}

	/**
	 * 문자열을 다듬어(trim) 반환하되, 비어 있으면 null 을 반환한다.
	 * - 선택 입력 항목(전화번호 등)에서 "빈칸 = 값 없음(null)" 으로 다루기 위함.
	 */
	public static String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	/**
	 * 문자열을 int 로 변환한다. 변환 불가/빈값이면 defaultValue 를 반환한다.
	 * - 필수 숫자(사번 등)에 사용. (NULL 이 없는 값)
	 */
	public static int parseInt(String value, int defaultValue) {
		String v = trimToNull(value);
		if (v == null) {
			return defaultValue;
		}
		try {
			return Integer.parseInt(v);
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	/**
	 * 문자열을 Integer 로 변환한다. 빈값/변환불가면 null 을 반환한다.
	 * - NULL 이 허용되는 숫자 컬럼(부서번호, 관리자사번)에 사용.
	 */
	public static Integer parseIntegerOrNull(String value) {
		String v = trimToNull(value);
		if (v == null) {
			return null;
		}
		try {
			return Integer.valueOf(v);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * 문자열을 double 로 변환한다. 빈값/변환불가면 defaultValue 를 반환한다.
	 */
	public static double parseDouble(String value, double defaultValue) {
		String v = trimToNull(value);
		if (v == null) {
			return defaultValue;
		}
		try {
			return Double.parseDouble(v);
		} catch (NumberFormatException e) {
			return defaultValue;
		}
	}

	/**
	 * 문자열을 Double 로 변환한다. 빈값/변환불가면 null 을 반환한다.
	 * - NULL 이 허용되는 커미션 비율에 사용.
	 */
	public static Double parseDoubleOrNull(String value) {
		String v = trimToNull(value);
		if (v == null) {
			return null;
		}
		try {
			return Double.valueOf(v);
		} catch (NumberFormatException e) {
			return null;
		}
	}

	/**
	 * HTML5 date 입력값("yyyy-MM-dd" 형식 문자열)을 java.sql.Date 로 변환한다.
	 * - 빈값/형식오류면 null 을 반환한다.
	 * - java.sql.Date.valueOf 는 정확히 "yyyy-MM-dd" 형식을 요구한다.
	 */
	public static Date parseDateOrNull(String value) {
		String v = trimToNull(value);
		if (v == null) {
			return null;
		}
		try {
			return Date.valueOf(v); // 예: "2026-06-24" → SQL DATE
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
