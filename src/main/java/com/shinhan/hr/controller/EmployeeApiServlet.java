package com.shinhan.hr.controller;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import com.shinhan.hr.dto.EmployeeDTO;
import com.shinhan.hr.service.EmployeeService;
import com.shinhan.hr.util.RequestUtil;

/**
 * 설명 : 직원 1명 정보를 'JSON' 으로 돌려주는 API 컨트롤러(AJAX 백엔드).
 *        - 화면(HTML)을 그리는 다른 서블릿과 달리, '데이터(JSON)' 만 응답한다.
 *        - 요청 URL : GET /api/employee?empId=100
 *        - 응답 예  : {"employeeId":100,"firstName":"Steven","lastName":"King", ...}
 *
 * [HTML 응답 서블릿과의 차이]
 *   - JSP 로 forward 하지 않는다. 대신 response 에 직접 JSON 문자열을 써서 보낸다.
 *   - Content-Type 을 application/json 으로 지정해, 브라우저/JS 가 JSON 으로 인식하게 한다.
 *   - org.json 라이브러리(json-20260522.jar)의 JSONObject 로 JSON 을 안전하게 만든다(직접 문자열 조립 X).
 *
 * @author yslee
 * @since 2026-06-25
 * @version 1.2
 */
@WebServlet("/api/employee")
public class EmployeeApiServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	private final EmployeeService employeeService = new EmployeeService();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// 응답을 JSON(UTF-8)으로 선언. (EncodingFilter 가 더는 text/html 을 강제하지 않으므로 여기 설정이 그대로 적용됨)
		response.setContentType("application/json; charset=UTF-8");

		int empId = RequestUtil.parseInt(request.getParameter("empId"), -1);

		// 잘못된 파라미터 → 400 + JSON 오류 메시지
		if (empId < 0) {
			writeError(response, HttpServletResponse.SC_BAD_REQUEST, "empId 파라미터가 올바르지 않습니다.");
			return;
		}

		EmployeeDTO emp = employeeService.getEmployee(empId);

		// 없는 사번 → 404 + JSON 오류 메시지
		if (emp == null) {
			writeError(response, HttpServletResponse.SC_NOT_FOUND, "해당 직원이 없습니다. (사번 " + empId + ")");
			return;
		}

		// DTO → JSONObject 로 변환.
		// put(key, value) : null 가능 값은 toNull 로 JSONObject.NULL 처리(키는 유지하되 값은 null).
		JSONObject json = new JSONObject();
		json.put("employeeId", emp.getEmployeeId());
		json.put("firstName", toNull(emp.getFirstName()));
		json.put("lastName", toNull(emp.getLastName()));
		json.put("email", toNull(emp.getEmail()));
		json.put("phoneNumber", toNull(emp.getPhoneNumber()));
		json.put("hireDate", emp.getHireDate() == null ? JSONObject.NULL : emp.getHireDate().toString());
		json.put("jobId", toNull(emp.getJobId()));
		json.put("jobTitle", toNull(emp.getJobTitle()));
		json.put("salary", emp.getSalary());
		json.put("commissionPct", emp.getCommissionPct() == null ? JSONObject.NULL : emp.getCommissionPct());
		json.put("managerId", emp.getManagerId() == null ? JSONObject.NULL : emp.getManagerId());
		json.put("departmentId", emp.getDepartmentId() == null ? JSONObject.NULL : emp.getDepartmentId());
		json.put("departmentName", toNull(emp.getDepartmentName()));

		// 응답 본문에 JSON 문자열을 쓴다.
		try (PrintWriter out = response.getWriter()) {
			out.print(json.toString());
		}
	}

	/** 오류 응답을 JSON 형태로 보낸다. {"error":"메시지"} + 상태코드 */
	private void writeError(HttpServletResponse response, int status, String message) throws IOException {
		response.setStatus(status);
		JSONObject json = new JSONObject();
		json.put("error", message);
		try (PrintWriter out = response.getWriter()) {
			out.print(json.toString());
		}
	}

	/** 문자열이 null 이면 JSONObject.NULL(=JSON 의 null) 로 바꿔 안전하게 출력 */
	private Object toNull(String value) {
		return value == null ? JSONObject.NULL : value;
	}
}
