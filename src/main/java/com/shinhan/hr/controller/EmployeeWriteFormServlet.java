package com.shinhan.hr.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.shinhan.hr.service.EmployeeService;

/**
 * 설명 : 직원 '등록 폼'(빈 입력 화면)을 보여주는 Controller.
 *        - 요청 URL : GET /employee/write
 *        - 처리     : 부서/직무 목록(드롭다운용)을 조회해 writeForm.jsp 로 forward.
 *
 * [폼 화면(GET)과 등록 처리(POST)를 나누는 이유]
 *   - 화면을 '보여주는 것'(GET /employee/write) 과 실제 데이터를 '저장하는 것'(POST /employee/insert)은
 *     역할이 다르므로 서블릿을 분리한다 → 책임 분리, 흐름이 명확해짐.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebServlet("/employee/write")
public class EmployeeWriteFormServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 등록 폼의 <select> 에 채울 부서/직무 목록을 조회한다.
		request.setAttribute("departmentList", employeeService.getAllDepartments());
		request.setAttribute("jobList", employeeService.getAllJobs());

		// 빈 등록 폼으로 forward
		request.getRequestDispatcher("/WEB-INF/views/employee/writeForm.jsp").forward(request, response);
	}
}
