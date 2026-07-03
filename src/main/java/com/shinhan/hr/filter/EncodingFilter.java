package com.shinhan.hr.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;

/**
 * 설명 : 모든 요청/응답의 문자 인코딩을 UTF-8 로 통일하는 Filter.
 *        - 한글 파라미터가 깨지는 문제(예: POST 폼의 한글 이름)를 한 곳에서 일괄 처리한다.
 *
 * [Filter 란?]
 *   - Servlet 으로 요청이 도달하기 '전' 과 응답이 나가기 '후' 에 끼어들어 공통 처리를 하는 컴포넌트.
 *   - 모든 Servlet 마다 인코딩 코드를 반복하지 않고, Filter 한 곳에 모은다 → 중복 제거.
 *   - 동작 순서 :  [요청] → Filter(전처리) → Servlet → Filter(후처리) → [응답]
 *
 * @WebFilter("/*") : 이 앱의 '모든 URL' 요청에 이 필터를 적용한다는 어노테이션 설정.
 *                    (web.xml 에 <filter> 를 쓰지 않아도 된다)
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebFilter("/*")
public class EncodingFilter implements Filter {

	/** 사용할 문자 인코딩 */
	private static final String ENCODING = "UTF-8";

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		// 1) 요청 본문(POST 파라미터)을 UTF-8 로 해석하도록 설정.
		//    ※ 반드시 request.getParameter() 를 호출하기 '전' 에 설정해야 효과가 있다.
		request.setCharacterEncoding(ENCODING);

		// 2026-06-25 yslee - 모든 응답을 text/html 로 강제하던 코드 제거
		// 기존 코드: response.setContentType("text/html; charset=" + ENCODING) 로 '모든' 응답 타입을 고정
		// 문제: CSS(text/css)/JS(text/javascript)/JSON(application/json) 같은 정적·API 응답까지 text/html 로
		//       잘못 라벨링됨 → 브라우저가 CSS 적용을 거부하거나, fetch 가 JSON 을 텍스트로 받는 문제 소지.
		// 개선: 응답 Content-Type 은 각 화면이 스스로 정하게 둔다.
		//       - JSP : <%@ page contentType="text/html; charset=UTF-8" %> 에서 지정(이미 됨)
		//       - 정적 CSS/JS : 톰캣 기본 서블릿이 확장자로 올바른 타입 지정
		//       - JSON API : EmployeeApiServlet 이 application/json 으로 직접 지정
		//       이 필터는 '요청 인코딩(한글)' 만 책임진다(단일 책임).
		// 기존 코드(주석 보존):
		// // 2) 응답을 UTF-8 HTML 로 내보내도록 설정.
		// response.setContentType("text/html; charset=" + ENCODING);

		// 3) 다음 단계(다른 필터 또는 실제 Servlet)로 요청/응답을 넘긴다.
		//    이 호출이 없으면 요청이 Servlet 까지 도달하지 못한다.
		chain.doFilter(request, response);
	}
}
