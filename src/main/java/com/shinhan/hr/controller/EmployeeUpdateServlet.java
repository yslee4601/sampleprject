package com.shinhan.hr.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.shinhan.hr.dto.EmployeeDTO;
import com.shinhan.hr.service.EmployeeService;
import com.shinhan.hr.util.RequestUtil;

/**
 * 설명 : 수정 폼에서 제출된 데이터를 받아 '직원 정보를 실제로 수정' 하는 Controller.
 *        - 요청 URL : POST /employee/update
 *        - 처리     : 폼 파라미터 → DTO(사번 포함) → Service.modify → 성공 시 상세로 redirect(PRG).
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebServlet("/employee/update")
public class EmployeeUpdateServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 1) 수정 대상 사번(필수). 등록과 달리 employeeId 를 hidden 으로 함께 받는다.
		int empId = RequestUtil.parseInt(request.getParameter("employeeId"), -1);
		if (empId < 0) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "사번(employeeId)이 올바르지 않습니다.");
			return;
		}

		// 2) 폼 파라미터 → DTO
		EmployeeDTO dto = new EmployeeDTO();
		dto.setEmployeeId(empId); // WHERE 조건으로 쓰일 대상 사번
		dto.setFirstName(RequestUtil.trimToNull(request.getParameter("firstName")));
		dto.setLastName(RequestUtil.trimToNull(request.getParameter("lastName")));
		dto.setEmail(RequestUtil.trimToNull(request.getParameter("email")));
		dto.setPhoneNumber(RequestUtil.trimToNull(request.getParameter("phoneNumber")));
		dto.setHireDate(RequestUtil.parseDateOrNull(request.getParameter("hireDate")));
		dto.setJobId(RequestUtil.trimToNull(request.getParameter("jobId")));
		dto.setSalary(RequestUtil.parseDouble(request.getParameter("salary"), 0));
		dto.setCommissionPct(RequestUtil.parseDoubleOrNull(request.getParameter("commissionPct")));
		dto.setManagerId(RequestUtil.parseIntegerOrNull(request.getParameter("managerId")));
		dto.setDepartmentId(RequestUtil.parseIntegerOrNull(request.getParameter("departmentId")));

		try {
			// 3) Service 로 수정(트랜잭션)
			employeeService.modifyEmployee(dto);

			// 4) PRG : 수정 성공 → 해당 직원 상세 화면으로 redirect (바뀐 값 확인이 쉬움)
			response.sendRedirect(request.getContextPath() + "/employee/detail?empId=" + empId);

		} catch (RuntimeException e) {
			request.setAttribute("errorMessage", "직원 수정에 실패했습니다: " + e.getMessage());
			request.getRequestDispatcher("/WEB-INF/views/error/error.jsp").forward(request, response);
		}
	}
}
