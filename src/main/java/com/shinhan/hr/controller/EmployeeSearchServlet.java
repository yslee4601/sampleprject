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
import com.shinhan.hr.util.RequestUtil;

/**
 * 설명 : 직원 '조건 검색'(이름/부서) 화면을 담당하는 Controller.
 *        - 요청 URL : GET /employee/search?keyword=...&departmentId=...
 *        - 처리     : 검색 조건으로 필터링한 직원 목록을 list.jsp(목록 화면 재사용)로 forward.
 *
 * [검색에 GET 을 쓰는 이유]
 *   - 검색은 데이터를 바꾸지 않는 '조회' 이고, 결과 URL 을 북마크/공유할 수 있어야 하므로 GET 이 적합.
 *   - 조건이 주소창 쿼리스트링(?keyword=...)에 그대로 보인다 → 크롬 개발자도구 Network 탭에서 확인 연습하기 좋다.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebServlet("/employee/search")
public class EmployeeSearchServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 1) 검색 파라미터 읽기. (둘 다 선택 입력 → 비었으면 null 로 처리하여 '조건 미적용')
		String keyword = RequestUtil.trimToNull(request.getParameter("keyword"));
		Integer departmentId = RequestUtil.parseIntegerOrNull(request.getParameter("departmentId"));

		// 2) Service 로 조건 검색
		List<EmployeeDTO> employeeList = employeeService.searchEmployees(keyword, departmentId);
		List<DepartmentDTO> departmentList = employeeService.getAllDepartments();

		// 3) 결과 + 검색조건(폼에 다시 채워 보여주기 위함)을 request 에 저장
		request.setAttribute("employeeList", employeeList);
		request.setAttribute("departmentList", departmentList);
		request.setAttribute("keyword", keyword); // 검색창에 직전 검색어 유지
		request.setAttribute("selectedDepartmentId", departmentId); // 드롭다운 선택 유지

		// 4) 목록 화면(list.jsp)을 그대로 재사용해 결과를 보여준다.
		request.getRequestDispatcher("/WEB-INF/views/employee/list.jsp").forward(request, response);
	}
}
