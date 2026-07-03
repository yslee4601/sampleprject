<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
  설명 : 공통 오류 안내 화면.
         - 두 가지 경로로 도달한다 :
           1) Controller 가 직접 forward (예: 등록/수정/삭제 실패) → ${errorMessage} 로 메시지 전달.
           2) web.xml 의 <error-page> 매핑으로 404/500 발생 시 자동 표시.
         - isErrorPage="true" : 이 JSP 가 '에러 페이지' 임을 선언(예외 객체 등을 다룰 수 있게 됨).

  작성자 : yslee / since 2026-06-24 / version 1.2
--%>
<c:set var="pageTitle" value="오류" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

  <h2>요청을 처리하는 중 문제가 발생했습니다</h2>

  <%-- Controller 가 넘긴 메시지가 있으면 보여준다 --%>
  <%-- 2026-06-25 yslee - 인라인 style 을 CSS class 로 교체
       기존: <p style="color:red;"> (HTML 안에 디자인이 섞임 = 표현과 구조 혼재)
       개선: .error-text class 사용 → 색상 규칙을 style.css 한 곳에서 관리(유지보수성). --%>
  <c:if test="${not empty errorMessage}">
    <p class="error-text">${errorMessage}</p>
  </c:if>

  <%-- web.xml error-page 로 들어온 경우, 상태코드/요청경로 정보가 request 에 담긴다 --%>
  <c:if test="${not empty requestScope['javax.servlet.error.status_code']}">
    <p>오류 코드 : ${requestScope['javax.servlet.error.status_code']}</p>
    <p>요청 경로 : ${requestScope['javax.servlet.error.request_uri']}</p>
  </c:if>

  <p>
    <a href="${pageContext.request.contextPath}/employee/list">직원 목록으로 돌아가기</a>
    <a href="${pageContext.request.contextPath}/index.jsp">홈으로</a>
  </p>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
