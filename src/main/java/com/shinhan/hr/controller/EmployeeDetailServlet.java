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
 * 설명 : 직원 '상세 조회' 화면을 담당하는 Controller.
 *        - 요청 URL : GET /employee/detail?empId=100
 *        - 처리     : 사번으로 1명을 조회해 detail.jsp 로 forward. 없으면 404.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebServlet("/employee/detail")
public class EmployeeDetailServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 1) URL 파라미터 empId 를 정수로 읽는다. (없거나 숫자가 아니면 -1)
		int empId = RequestUtil.parseInt(request.getParameter("empId"), -1);

		// 2) 잘못된 요청 방어 : empId 가 유효하지 않으면 400(Bad Request) 응답.
		if (empId < 0) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "사번(empId) 파라미터가 올바르지 않습니다.");
			return;
		}

		// 3) Service 로 단건 조회
		EmployeeDTO employee = employeeService.getEmployee(empId);

		// 4) 존재하지 않는 사번이면 404(Not Found).
		if (employee == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND, "해당 직원을 찾을 수 없습니다. (사번: " + empId + ")");
			return;
		}

		// 5) 조회 결과를 담아 상세 화면으로 forward
		request.setAttribute("employee", employee);
		request.getRequestDispatcher("/WEB-INF/views/employee/detail.jsp").forward(request, response);
	}
}
