<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%--
  설명 : 직원 '수정' 입력 폼 화면.
         - 전달받는 데이터 : ${employee}(현재 값), ${departmentList}, ${jobList}
         - 등록 폼과 거의 같지만 두 가지가 다르다 :
             1) 모든 입력칸에 기존 값(${employee.xxx})을 미리 채운다(prefill).
             2) 수정 대상 식별을 위해 employeeId 를 hidden 으로 함께 보낸다.
         - 제출하면 POST /employee/update 로 전송된다.

  [참고] java.sql.Date 는 ${employee.hireDate} 로 출력하면 자동으로 "yyyy-MM-dd" 형태가 되어
         <input type="date"> 의 value 형식과 정확히 맞는다.

  작성자 : yslee / since 2026-06-24 / version 1.2
--%>
<c:set var="pageTitle" value="직원 수정" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

  <h2>직원 수정 (사번 ${employee.employeeId})</h2>

  <%-- 2026-06-25 yslee - 폼에 id="employeeForm" + novalidate 추가 (등록폼과 동일한 JS 검증 적용)
       기존: <form action=".../update" method="post"> --%>
  <form id="employeeForm" action="${pageContext.request.contextPath}/employee/update" method="post" novalidate>

    <%-- 수정 대상 사번 : 사용자가 바꾸지 못하도록 hidden 으로 전송 --%>
    <input type="hidden" name="employeeId" value="${employee.employeeId}">

    <p>
      <label>사번</label>
      <%-- 보여주기만(읽기전용). readonly 라서 값이 서버로도 전송되지만, 실제 식별은 위 hidden 을 사용 --%>
      <input type="text" value="${employee.employeeId}" readonly>
    </p>
    <p>
      <label for="firstName">이름(First name)</label>
      <input type="text" id="firstName" name="firstName" maxlength="20" value="${employee.firstName}">
    </p>
    <p>
      <label for="lastName">성(Last name) *</label>
      <input type="text" id="lastName" name="lastName" maxlength="25" value="${employee.lastName}" required>
    </p>
    <p>
      <label for="email">이메일 *</label>
      <input type="email" id="email" name="email" maxlength="25" value="${employee.email}" required>
    </p>
    <p>
      <label for="phoneNumber">전화번호</label>
      <input type="tel" id="phoneNumber" name="phoneNumber" maxlength="20" value="${employee.phoneNumber}">
    </p>
    <p>
      <label for="hireDate">입사일 *</label>
      <input type="date" id="hireDate" name="hireDate" value="${employee.hireDate}" required>
    </p>
    <p>
      <label for="jobId">직무 *</label>
      <select id="jobId" name="jobId" required>
        <c:forEach var="job" items="${jobList}">
          <%-- 현재 직무와 같은 항목을 selected 로 미리 선택 --%>
          <option value="${job.jobId}" <c:if test="${job.jobId == employee.jobId}">selected</c:if>>
            ${job.jobTitle} (${job.jobId})
          </option>
        </c:forEach>
      </select>
    </p>
    <p>
      <label for="salary">급여</label>
      <input type="number" id="salary" name="salary" min="1" step="1" value="${employee.salary}">
    </p>
    <p>
      <label for="commissionPct">커미션 비율</label>
      <input type="number" id="commissionPct" name="commissionPct" min="0" max="0.99" step="0.01"
             value="${employee.commissionPct}">
    </p>
    <p>
      <label for="managerId">관리자 사번</label>
      <input type="number" id="managerId" name="managerId" step="1" value="${employee.managerId}">
    </p>
    <p>
      <label for="departmentId">부서</label>
      <select id="departmentId" name="departmentId">
        <option value="">== 선택 ==</option>
        <c:forEach var="dept" items="${departmentList}">
          <option value="${dept.departmentId}" <c:if test="${dept.departmentId == employee.departmentId}">selected</c:if>>
            ${dept.departmentName} (${dept.departmentId})
          </option>
        </c:forEach>
      </select>
    </p>

    <p>
      <%-- 2026-06-25 yslee - 버튼/링크에 .btn 스타일 부여 --%>
      <button type="submit" class="btn">수정 저장</button>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/detail?empId=${employee.employeeId}">취소(상세로)</a>
    </p>
  </form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
