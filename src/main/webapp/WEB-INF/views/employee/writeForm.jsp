<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
  설명 : 직원 '등록' 입력 폼 화면.
         - 전달받는 데이터 : ${departmentList}, ${jobList} (드롭다운용)
         - 제출하면 POST /employee/insert 로 전송된다.

  [HTML form 핵심]
   - action : 어디로 보낼지(서버 URL)
   - method : 어떻게 보낼지(post = 본문에 담아 전송, 등록/수정/삭제에 사용)
   - 각 <input> 의 name 속성값이 서버에서 request.getParameter("name") 의 키가 된다 → 이름이 정확히 일치해야 한다!

  [HTML5 입력 검증(클라이언트 측)]
   - required : 필수 입력. 비우면 브라우저가 제출을 막는다(JS 없이 동작).
   - type="email" / "date" / "number" / "tel" : 입력 형식을 브라우저가 도와준다.
     ※ 단, 클라이언트 검증은 '편의' 일 뿐. 서버(DB 제약/Service)에서도 반드시 검증해야 안전하다.

  작성자 : yslee / since 2026-06-24 / version 1.2
--%>
<c:set var="pageTitle" value="직원 등록" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

  <h2>직원 등록</h2>

  <%-- 2026-06-25 yslee - 폼에 id="employeeForm" + novalidate 추가
       기존: <form action=".../insert" method="post">
       개선: id 로 JS(form-validate.js)가 이 폼을 찾는다.
             novalidate : 브라우저 기본 검증을 끄고 JS 검증으로 일원화(커스텀 메시지 표시 위함). --%>
  <form id="employeeForm" action="${pageContext.request.contextPath}/employee/insert" method="post" novalidate>

    <%-- 각 항목을 <p> 로 한 줄씩. label 의 for 와 input 의 id 를 맞추면 라벨 클릭 시 입력칸이 포커스됨 --%>
    <p>
      <label for="firstName">이름(First name)</label>
      <input type="text" id="firstName" name="firstName" maxlength="20">
    </p>
    <p>
      <label for="lastName">성(Last name) *</label>
      <input type="text" id="lastName" name="lastName" maxlength="25" required>
    </p>
    <p>
      <label for="email">이메일 *</label>
      <input type="email" id="email" name="email" maxlength="25" required>
    </p>
    <p>
      <label for="phoneNumber">전화번호</label>
      <input type="tel" id="phoneNumber" name="phoneNumber" maxlength="20" placeholder="515.123.4567">
    </p>
    <p>
      <label for="hireDate">입사일 *</label>
      <input type="date" id="hireDate" name="hireDate" required>
    </p>
    <p>
      <label for="jobId">직무 *</label>
      <select id="jobId" name="jobId" required>
        <option value="">== 선택 ==</option>
        <c:forEach var="job" items="${jobList}">
          <option value="${job.jobId}">${job.jobTitle} (${job.jobId})</option>
        </c:forEach>
      </select>
    </p>
    <p>
      <label for="salary">급여</label>
      <%-- number + min : 0 이하 입력 방지(DB 의 CHECK salary>0 과 짝을 이룸) --%>
      <input type="number" id="salary" name="salary" min="1" step="1">
    </p>
    <p>
      <label for="commissionPct">커미션 비율</label>
      <%-- 0.0 ~ 0.99 사이 소수. 비워두면 NULL 로 저장됨 --%>
      <input type="number" id="commissionPct" name="commissionPct" min="0" max="0.99" step="0.01">
    </p>
    <p>
      <label for="managerId">관리자 사번</label>
      <input type="number" id="managerId" name="managerId" step="1">
    </p>
    <p>
      <label for="departmentId">부서</label>
      <select id="departmentId" name="departmentId">
        <option value="">== 선택 ==</option>
        <c:forEach var="dept" items="${departmentList}">
          <option value="${dept.departmentId}">${dept.departmentName} (${dept.departmentId})</option>
        </c:forEach>
      </select>
    </p>

    <p>
      <%-- 2026-06-25 yslee - 버튼/링크에 .btn 스타일 부여 --%>
      <button type="submit" class="btn">등록</button>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/list">취소(목록으로)</a>
    </p>
  </form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
