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
 * 설명 : 등록 폼에서 제출(submit)된 데이터를 받아 '직원을 실제로 저장' 하는 Controller.
 *        - 요청 URL : POST /employee/insert
 *        - 처리     : 폼 파라미터 → DTO → Service.register → 성공 시 목록으로 redirect(PRG).
 *
 * [등록에 POST 를 쓰는 이유]
 *   - POST 는 데이터를 '서버 상태를 바꾸는' 요청에 쓴다(생성/수정/삭제).
 *   - 파라미터가 URL 에 노출되지 않고 요청 본문(body)에 담겨 전송된다.
 *
 * [PRG 패턴 = Post → Redirect → Get]
 *   - 저장(POST) 후 곧바로 화면을 forward 하면, 사용자가 새로고침(F5) 할 때 POST 가 재전송되어 '중복 등록' 이 발생한다.
 *   - 그래서 저장 후에는 sendRedirect 로 목록(GET) 으로 보낸다 → 새로고침해도 안전(목록 재조회만 됨).
 *   - 크롬 개발자도구 Network 탭에서 'POST → 302 → GET' 흐름을 직접 확인해 보자.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
@WebServlet("/employee/insert")
public class EmployeeInsertServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 1) 폼 파라미터(모두 String) → EmployeeDTO 로 변환
		//    ※ 한글/인코딩은 EncodingFilter 가 이미 UTF-8 로 설정해 두었다.
		EmployeeDTO dto = new EmployeeDTO();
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
			// 2) Service 를 통해 저장(트랜잭션 처리). 실패 시 RuntimeException 발생.
			employeeService.registerEmployee(dto);

			// 3) PRG : 저장 성공 → 목록 화면으로 redirect.
			//    getContextPath() = "/SampleMVCWebAppHRProject" → 절대경로로 안전하게 이동.
			response.sendRedirect(request.getContextPath() + "/employee/list");

		} catch (RuntimeException e) {
			// 4) 저장 실패(이메일 중복, 필수값 누락, 잘못된 직무코드 등) → 오류 화면으로 forward.
			//    학습 포인트 : 어떤 제약 위반인지 메시지를 보여주고, 크롬 콘솔/Network 로도 확인해 보자.
			request.setAttribute("errorMessage", "직원 등록에 실패했습니다: " + e.getMessage());
			request.getRequestDispatcher("/WEB-INF/views/error/error.jsp").forward(request, response);
		}
	}
}
