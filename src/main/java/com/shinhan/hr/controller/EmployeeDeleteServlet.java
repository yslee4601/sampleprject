package com.shinhan.hr.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.shinhan.hr.service.EmployeeService;
import com.shinhan.hr.util.RequestUtil;

/**
 * 설명 : 직원을 '삭제' 하는 Controller.
 *        - 요청 URL : POST /employee/delete  (form 의 hidden empId)
 *        - 처리     : Service.remove → 성공 시 목록으로 redirect(PRG).
 *
 * [삭제에 POST 를 쓰는 이유]
 *   - 삭제는 서버 데이터를 바꾸는 위험한 작업이라 GET(링크) 대신 POST(폼 전송)로 처리한다.
 *   - GET 으로 삭제를 만들면, 검색엔진/브라우저 미리읽기 등이 링크를 눌러 의도치 않은 삭제가 날 수 있다.
 *
 * [실패 케이스 학습]
 *   - HR 데이터에서 job_history 가 참조하는 사번(예: 101, 200 등)은 FK 제약 때문에 삭제가 거부된다.
 *   - 이때 Service 가 던진 예외를 잡아 사용자에게 친절히 안내한다(오류 화면).
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebServlet("/employee/delete")
public class EmployeeDeleteServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		int empId = RequestUtil.parseInt(request.getParameter("empId"), -1);
		if (empId < 0) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "사번(empId)이 올바르지 않습니다.");
			return;
		}

		try {
			// Service 로 삭제(트랜잭션)
			employeeService.removeEmployee(empId);

			// PRG : 삭제 성공 → 목록으로 redirect
			response.sendRedirect(request.getContextPath() + "/employee/list");

		} catch (RuntimeException e) {
			// FK 제약 위반 등으로 삭제 실패 → 오류 화면 안내
			request.setAttribute("errorMessage",
					"직원(사번 " + empId + ") 삭제에 실패했습니다. " +
					"이 직원을 참조하는 다른 데이터(이력 등)가 있을 수 있습니다.\\n상세: " + e.getMessage());
			request.getRequestDispatcher("/WEB-INF/views/error/error.jsp").forward(request, response);
		}
	}
}
