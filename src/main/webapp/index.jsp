<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%--
  설명 : 애플리케이션 첫 화면(랜딩/메뉴).
         - web.xml 의 welcome-file 로 지정되어, 컨텍스트 루트로 접속하면 이 페이지가 뜬다.
           예) http://localhost:9999/SampleMVCWebAppHRProject/
         - HTML5 시맨틱 태그(header/nav/main/section/article/footer)의 '의미'를 익히는 화면.
           ※ 시맨틱 태그는 화면 모양을 바꾸기보다, 영역의 '뜻'을 브라우저/검색엔진/스크린리더에 알려준다.
           ※ 크롬 개발자도구(F12) → Elements 탭에서 이 태그들이 트리로 보이는 것을 확인해 보자.

  작성자 : yslee / since 2026-06-24 / version 1.2
--%>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>HR 직원관리 시스템 | 메인</title>
  <%-- 2026-06-25 yslee - 공통 CSS 연결 추가 (이 페이지는 header.jspf 를 include 하지 않으므로 직접 연결) --%>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/style.css">
</head>
<body>

  <!-- header : 사이트 머리말 -->
  <header>
    <h1>HR 직원관리 시스템</h1>
    <p>Servlet / JSP / MVC Model 2 학습용 샘플 프로젝트</p>
  </header>

  <!-- nav : 주요 메뉴 이동 -->
  <nav>
    <a href="${pageContext.request.contextPath}/employee/list">직원 목록</a> |
    <a href="${pageContext.request.contextPath}/employee/write">직원 등록</a>
  </nav>

  <hr>

  <!-- main : 본문 -->
  <main>

    <!-- section : 주제별로 묶는 영역 -->
    <section>
      <h2>기능 바로가기</h2>

      <!-- ul/li : 순서 없는 목록(unordered list)으로 메뉴를 나열 -->
      <ul>
        <li>
          <a href="${pageContext.request.contextPath}/employee/list">직원 전체 목록 보기</a>
          - 모든 직원을 표(table)로 조회
        </li>
        <li>
          <a href="${pageContext.request.contextPath}/employee/search">직원 검색</a>
          - 이름/부서 조건으로 검색
        </li>
        <li>
          <a href="${pageContext.request.contextPath}/employee/write">직원 등록</a>
          - 새 직원 추가(폼 입력)
        </li>
      </ul>
    </section>

    <!-- article : 그 자체로 독립적인 내용 한 덩어리 -->
    <article>
      <h2>이 프로젝트에서 배우는 것</h2>
      <ol>
        <li>클라이언트(브라우저) ↔ 웹서버/WAS(Tomcat) ↔ DB(Oracle) 의 요청/응답 흐름</li>
        <li>Servlet(컨트롤러) → Service → DAO → DB 로 이어지는 계층 분리</li>
        <li>JSP + JSTL/EL 로 화면 그리기(스크립틀릿 없이)</li>
        <li>HTML5 태그와 폼(form)으로 데이터 주고받기 (CRUD)</li>
      </ol>
    </article>

  </main>

  <hr>

  <!-- footer : 꼬리말 -->
  <footer>
    <small>&copy; 2026 SampleMVCWebAppHRProject - 작성자 yslee</small>
  </footer>

</body>
</html>
