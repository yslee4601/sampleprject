<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--
  설명 : 직원 목록 + 조건검색 화면.
         - EmployeeListServlet(전체) 과 EmployeeSearchServlet(검색) 이 공통으로 forward 하는 화면.
         - 전달받는 데이터 :
             ${employeeList}          : 직원 목록 (List<EmployeeDTO>)
             ${departmentList}        : 부서 목록 (검색 드롭다운용)
             ${keyword}               : 직전 검색어(검색일 때만)
             ${selectedDepartmentId}  : 직전 선택 부서(검색일 때만)
         - 스크립틀릿(<% %>) 없이 JSTL(<c:...>) + EL(${...}) 만 사용한다 = 모범적인 JSP.

  작성자 : yslee / since 2026-06-24 / version 1.2
--%>

<%-- 화면 제목을 정한 뒤, 공통 머리말 조각을 정적 include 로 합친다 --%>
<c:set var="pageTitle" value="직원 목록" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

  <h2>직원 목록</h2>

  <!-- ============ 검색 영역 (서버 검색 : DB 재조회) ============ -->
  <!-- form method="get" : 검색은 조회이므로 GET. 조건이 주소창 쿼리스트링(?keyword=...)에 남는다 -->
  <%-- 2026-06-25 yslee - <section> 에 검색바 스타일(class) 부여 (기존: <section>) --%>
  <section class="search-bar">
    <form action="${pageContext.request.contextPath}/employee/search" method="get">
      <label for="keyword">이름</label>
      <%-- value 에 ${keyword} 를 넣어, 검색 후에도 입력값이 유지되게 한다 --%>
      <input type="text" id="keyword" name="keyword" value="${keyword}" placeholder="이름 일부 입력">

      <label for="departmentId">부서</label>
      <select id="departmentId" name="departmentId">
        <option value="">== 전체 ==</option>
        <%-- 부서 목록을 돌면서 <option> 을 그린다 --%>
        <c:forEach var="dept" items="${departmentList}">
          <%-- 직전에 선택한 부서면 selected 를 붙여 선택 상태를 유지 --%>
          <option value="${dept.departmentId}"
            <c:if test="${selectedDepartmentId == dept.departmentId}">selected</c:if>>
            ${dept.departmentName}
          </option>
        </c:forEach>
      </select>

      <%-- 2026-06-25 yslee - 버튼/링크에 .btn 스타일 부여 (기존: class 없음) --%>
      <button type="submit" class="btn">검색</button>
      <%-- 검색 초기화 : 조건 없이 전체 목록으로 --%>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/list">초기화</a>
    </form>
  </section>

  <%-- 2026-06-25 yslee - 빠른 필터 추가 (JS : list-table.js)
       서버 검색과 달리, '이미 화면에 있는 행' 만 즉시 걸러낸다(서버 요청 없음). --%>
  <section class="search-bar">
    <label for="quickFilter">빠른 필터(현재 목록 내 즉시 검색)</label>
    <input type="text" id="quickFilter" placeholder="아무 컬럼 값이나 입력하면 즉시 걸러집니다">
  </section>

  <%-- 2026-06-25 yslee - AJAX 미리보기 패널 추가 (JS : employee-preview.js)
       '미리보기' 버튼을 누르면 fetch 로 받은 직원 정보가 여기에 표시된다. 기본은 숨김(.hidden). --%>
  <section id="previewPanel" class="hidden"></section>

  <p>총 <strong>${employeeList.size()}</strong> 명</p>

  <!-- ============ 목록 영역 ============ -->
  <%-- 결과가 비어 있으면 안내, 아니면 표를 그린다 (c:choose = if/else) --%>
  <c:choose>
    <c:when test="${empty employeeList}">
      <p>표시할 직원이 없습니다.</p>
    </c:when>
    <c:otherwise>
      <!-- table : 표 형식 데이터. thead(머리행)/tbody(본문행)로 구분 -->
      <%-- 2026-06-25 yslee - 표에 id="employeeTable" 부여 + border 속성 제거(테두리는 CSS 가 담당)
           기존: <table border="1">
           개선: id 로 JS(list-table.js)가 이 표를 찾고, 디자인은 style.css 가 맡는다(구조와 표현 분리). --%>
      <table id="employeeTable">
        <thead>
          <%-- 2026-06-25 yslee - 정렬 가능한 헤더에 class="sortable" + data-col(열 번호) + data-type(자료형) 부여
               JS 가 클릭 시 해당 열 기준으로 행을 정렬한다. '관리' 열은 정렬 대상이 아니므로 제외. --%>
          <tr>
            <th class="sortable" data-col="0" data-type="number">사번</th>
            <th class="sortable" data-col="1" data-type="text">이름</th>
            <th class="sortable" data-col="2" data-type="text">이메일</th>
            <th>전화번호</th>
            <th class="sortable" data-col="4" data-type="date">입사일</th>
            <th class="sortable" data-col="5" data-type="text">직무</th>
            <th class="sortable" data-col="6" data-type="number">급여</th>
            <th class="sortable" data-col="7" data-type="text">부서</th>
            <th>관리</th>
          </tr>
        </thead>
        <tbody>
          <%-- employeeList 를 한 명(emp)씩 돌면서 행(tr)을 만든다 --%>
          <c:forEach var="emp" items="${employeeList}">
            <tr>
              <td>${emp.employeeId}</td>
              <td>${emp.firstName} ${emp.lastName}</td>
              <td>${emp.email}</td>
              <td>${emp.phoneNumber}</td>
              <%-- 날짜 포맷팅 : DATE 값을 yyyy-MM-dd 문자열로 표시 --%>
              <td><fmt:formatDate value="${emp.hireDate}" pattern="yyyy-MM-dd" /></td>
              <td>${emp.jobTitle}</td>
              <%-- 숫자 포맷팅 : 1000 단위 콤마 --%>
              <td><fmt:formatNumber value="${emp.salary}" pattern="#,##0" /></td>
              <td>${emp.departmentName}</td>
              <td>
                <%-- 2026-06-25 yslee - 미리보기(AJAX) 버튼 추가
                     data-url 에 JSON API 주소를 넣어두면 JS(employee-preview.js)가 fetch 한다.
                     type="button" : form 전송이 아닌 '순수 버튼'(JS 전용)으로 동작. --%>
                <button type="button" class="btn btn-secondary preview-btn"
                        data-url="${pageContext.request.contextPath}/api/employee?empId=${emp.employeeId}">미리보기</button>
                <%-- 상세/수정은 단순 조회/폼이므로 링크(GET) --%>
                <%-- 2026-06-25 yslee - 링크/버튼에 .btn 스타일 부여 (기존: class 없음) --%>
                <a class="btn" href="${pageContext.request.contextPath}/employee/detail?empId=${emp.employeeId}">상세</a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/modify?empId=${emp.employeeId}">수정</a>
                <%-- 삭제는 데이터를 바꾸므로 작은 form(POST)로 처리 --%>
                <%-- 2026-06-25 yslee - 삭제 폼에 class="delete-form" 부여 + 삭제버튼 .btn-danger
                     기존: <form ... style="display:inline"> / 삭제 확인창은 다음 단계 예정이라고만 적어둠
                     개선: class 로 JS(delete-confirm.js)가 이 폼을 찾아 제출 전 confirm() 확인창을 띄운다. --%>
                <form action="${pageContext.request.contextPath}/employee/delete" method="post"
                      class="delete-form" style="display:inline">
                  <input type="hidden" name="empId" value="${emp.employeeId}">
                  <button type="submit" class="btn btn-danger">삭제</button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </c:otherwise>
  </c:choose>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
