<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%--
  설명 : 직원 1명의 상세 정보 화면.
         - 전달받는 데이터 : ${employee} (EmployeeDTO 1개)
         - 수정(폼으로 이동) / 삭제(POST) / 목록으로 돌아가기 링크 제공.

  작성자 : yslee / since 2026-06-24 / version 1.2
--%>
<c:set var="pageTitle" value="직원 상세" />
<%@ include file="/WEB-INF/views/common/header.jspf" %>

  <h2>직원 상세 정보</h2>

  <!-- 단건 정보는 표(table)의 '머리=항목명, 값=내용' 2열 형태로 보여주면 보기 좋다 -->
  <table border="1">
    <tr><th>사번</th><td>${employee.employeeId}</td></tr>
    <tr><th>이름</th><td>${employee.firstName} ${employee.lastName}</td></tr>
    <tr><th>이메일</th><td>${employee.email}</td></tr>
    <tr><th>전화번호</th><td>${employee.phoneNumber}</td></tr>
    <tr><th>입사일</th><td><fmt:formatDate value="${employee.hireDate}" pattern="yyyy-MM-dd" /></td></tr>
    <tr><th>직무</th><td>${employee.jobTitle} (${employee.jobId})</td></tr>
    <tr><th>급여</th><td><fmt:formatNumber value="${employee.salary}" pattern="#,##0" /></td></tr>
    <tr>
      <th>커미션</th>
      <td>
        <%-- 커미션은 NULL 일 수 있다 → 값이 있을 때만 표시, 없으면 '-' --%>
        <c:choose>
          <c:when test="${empty employee.commissionPct}">-</c:when>
          <c:otherwise><fmt:formatNumber value="${employee.commissionPct}" type="percent" /></c:otherwise>
        </c:choose>
      </td>
    </tr>
    <tr><th>관리자 사번</th><td>${empty employee.managerId ? '-' : employee.managerId}</td></tr>
    <tr><th>부서</th><td>${employee.departmentName} (${employee.departmentId})</td></tr>
  </table>

  <p>
    <!-- 수정 폼으로 이동(GET) -->
    <%-- 2026-06-25 yslee - 링크에 .btn 스타일 부여 (기존: class 없음) --%>
    <a class="btn" href="${pageContext.request.contextPath}/employee/modify?empId=${employee.employeeId}">수정</a>

    <!-- 목록으로 돌아가기 -->
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/employee/list">목록으로</a>
  </p>

  <!-- 삭제(POST) : 상세 화면에서도 삭제 가능 -->
  <%-- 2026-06-25 yslee - 삭제 폼에 class="delete-form" 부여 → JS 가 제출 전 confirm() 확인창을 띄운다
       기존: <form ...> + 주석으로 '확인창은 다음 단계' 라고만 적어둠 --%>
  <form action="${pageContext.request.contextPath}/employee/delete" method="post" class="delete-form">
    <input type="hidden" name="empId" value="${employee.employeeId}">
    <button type="submit" class="btn btn-danger">이 직원 삭제</button>
  </form>

<%@ include file="/WEB-INF/views/common/footer.jspf" %>
