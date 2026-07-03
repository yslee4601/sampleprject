package com.shinhan.hr.controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.shinhan.hr.dto.DepartmentDTO;
import com.shinhan.hr.dto.EmployeeDTO;
import com.shinhan.hr.service.EmployeeService;

/**
 * 설명 : 직원 '전체 목록' 화면을 담당하는 Controller(Servlet).
 *        - 요청 URL : GET /employee/list
 *        - 처리     : 전체 직원 + 부서목록(검색 드롭다운용)을 조회해 list.jsp 로 forward 한다.
 *
 * [Servlet 이란?]
 *   - 클라이언트의 HTTP 요청을 받아 처리하고 응답을 만드는 '서버 쪽 자바 프로그램'.
 *   - HttpServlet 을 상속하고, GET 요청은 doGet(), POST 요청은 doPost() 에 작성한다.
 *   - 이 목록 조회는 데이터를 '읽기'만 하므로 GET(doGet) 으로 처리한다.
 *
 * [MVC 흐름]
 *   브라우저 → (요청) → 이 Servlet(Controller) → Service → DAO → DB
 *                              ↓ request 에 데이터 저장 후 forward
 *                           list.jsp(View) → (HTML 응답) → 브라우저
 *
 * @WebServlet("/employee/list") : 이 URL 로 들어오는 요청을 이 클래스가 처리한다는 매핑 설정.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebServlet("/employee/list")
public class EmployeeListServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	// Service 는 상태가 없으므로(요청마다 새 데이터) 한 번만 만들어 재사용해도 안전하다.
	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 1) Service 를 통해 데이터 조회 (Controller 는 SQL 을 모른다 = 관심사 분리)
		List<EmployeeDTO> employeeList = employeeService.getAllEmployees();
		List<DepartmentDTO> departmentList = employeeService.getAllDepartments(); // 검색 폼의 부서 드롭다운용

		// 2) 조회 결과를 request 영역(attribute)에 담는다.
		//    → 같은 요청 내에서 forward 되는 JSP 가 ${employeeList} 처럼 EL 로 꺼내 쓸 수 있다.
		request.setAttribute("employeeList", employeeList);
		request.setAttribute("departmentList", departmentList);

		// 3) View(JSP)로 forward.
		//    - forward 는 '서버 내부에서' 요청을 넘기는 것 → 브라우저 URL 은 그대로(/employee/list).
		//    - JSP 를 WEB-INF 아래 두면 브라우저가 직접 URL 로 접근할 수 없어, 반드시 Controller 를 거치게 된다(보안/일관성).
		request.getRequestDispatcher("/WEB-INF/views/employee/list.jsp").forward(request, response);
	}
}
