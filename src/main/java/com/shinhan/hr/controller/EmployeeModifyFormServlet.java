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
 * 설명 : 직원 '수정 폼'(기존 값이 채워진 입력 화면)을 보여주는 Controller.
 *        - 요청 URL : GET /employee/modify?empId=100
 *        - 처리     : 기존 직원 정보 + 부서/직무 목록을 조회해 modifyForm.jsp 로 forward.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebServlet("/employee/modify")
public class EmployeeModifyFormServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		int empId = RequestUtil.parseInt(request.getParameter("empId"), -1);
		if (empId < 0) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "사번(empId) 파라미터가 올바르지 않습니다.");
			return;
		}

		// 1) 수정 대상 직원의 현재 값을 조회 → 폼에 미리 채우기 위함(prefill)
		EmployeeDTO employee = employeeService.getEmployee(empId);
		if (employee == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND, "수정할 직원을 찾을 수 없습니다. (사번: " + empId + ")");
			return;
		}

		// 2) 현재 값 + 드롭다운 목록을 담아 수정 폼으로 forward
		request.setAttribute("employee", employee);
		request.setAttribute("departmentList", employeeService.getAllDepartments());
		request.setAttribute("jobList", employeeService.getAllJobs());
		request.getRequestDispatcher("/WEB-INF/views/employee/modifyForm.jsp").forward(request, response);
	}
}
