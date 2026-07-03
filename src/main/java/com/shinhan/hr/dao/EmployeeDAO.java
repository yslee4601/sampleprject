package com.shinhan.hr.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.hr.dto.EmployeeDTO;
import com.shinhan.hr.util.DBConnectionUtil;

/**
 * 설명 : EMPLOYEES 테이블에 대한 DB 접근(CRUD)을 전담하는 DAO(Data Access Object).
 *        - SQL 실행은 오직 이 계층에서만 한다(관심사 분리). Service/Controller 는 SQL 을 몰라도 된다.
 *        - 모든 SQL 은 PreparedStatement + '?' 바인딩으로 작성한다 → SQL Injection 방지.
 *
 * [조회 메서드 vs 변경 메서드의 Connection 처리 방침]
 *   - 조회(selectAll/selectById/search) : 트랜잭션이 필요 없으므로 메서드 안에서 직접 연결을 열고 닫는다(try-with-resources).
 *   - 변경(insert/update/delete)        : Service 가 넘겨준 Connection 을 사용한다.
 *                                         → 여러 변경을 하나의 트랜잭션(commit/rollback)으로 묶기 위함. 여기서 close 하지 않는다.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class EmployeeDAO {

	/**
	 * 전체 직원 목록을 조회한다. (부서명/직무명은 JOIN 으로 함께 가져온다)
	 * - LEFT JOIN 을 쓰는 이유 : department_id 가 NULL 인 직원도 목록에서 빠지지 않게 하기 위함.
	 *
	 * @return 직원 목록 (없으면 빈 리스트)
	 */
	public List<EmployeeDTO> selectAll() {
		String sql =
				"SELECT e.employee_id, e.first_name, e.last_name, e.email, e.phone_number, " +
				"       e.hire_date, e.job_id, e.salary, e.commission_pct, e.manager_id, e.department_id, " +
				"       d.department_name, j.job_title " +
				"  FROM employees e " +
				"  LEFT JOIN departments d ON e.department_id = d.department_id " +
				"  LEFT JOIN jobs        j ON e.job_id        = j.job_id " +
				" ORDER BY e.employee_id";

		List<EmployeeDTO> list = new ArrayList<>();

		// try-with-resources : Connection, PreparedStatement, ResultSet 를 자동으로 close 한다.
		try (Connection con = DBConnectionUtil.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql);
			 ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {
				list.add(mapRow(rs)); // 한 행 → DTO 한 개로 변환
			}

		} catch (SQLException e) {
			// DAO 의 SQLException 은 비즈니스적으로 복구 불가 → RuntimeException 으로 감싸 상위(Service/Controller)로 던진다.
			throw new RuntimeException("직원 전체 조회 실패", e);
		}
		return list;
	}

	/**
	 * 사번(PK)으로 직원 1명을 조회한다.
	 *
	 * @param employeeId 사번
	 * @return 직원 DTO, 없으면 null
	 */
	public EmployeeDTO selectById(int employeeId) {
		String sql =
				"SELECT e.employee_id, e.first_name, e.last_name, e.email, e.phone_number, " +
				"       e.hire_date, e.job_id, e.salary, e.commission_pct, e.manager_id, e.department_id, " +
				"       d.department_name, j.job_title " +
				"  FROM employees e " +
				"  LEFT JOIN departments d ON e.department_id = d.department_id " +
				"  LEFT JOIN jobs        j ON e.job_id        = j.job_id " +
				" WHERE e.employee_id = ?";

		try (Connection con = DBConnectionUtil.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {

			pstmt.setInt(1, employeeId); // 첫 번째 '?' 에 사번을 바인딩

			// ResultSet 은 별도 try 로 닫는다(파라미터 바인딩 후 실행해야 하므로).
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return mapRow(rs);
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("직원 단건 조회 실패(employeeId=" + employeeId + ")", e);
		}
		return null; // 해당 사번 없음
	}

	/**
	 * 이름(성/이름 부분일치) + 부서로 직원을 검색한다.
	 * - 두 조건 모두 선택적(optional). 비어 있으면 그 조건은 적용하지 않는다(동적 SQL).
	 *
	 * @param keyword      이름 검색어(first_name 또는 last_name 부분일치). null/빈문자열이면 미적용
	 * @param departmentId 부서 번호. null 이면 미적용
	 * @return 검색 결과 목록
	 */
	public List<EmployeeDTO> search(String keyword, Integer departmentId) {
		// 동적으로 WHERE 절을 조립한다. 'WHERE 1=1' 로 시작하면 뒤에 'AND ...' 를 붙이기 편하다(고전 기법).
		StringBuilder sql = new StringBuilder(
				"SELECT e.employee_id, e.first_name, e.last_name, e.email, e.phone_number, " +
				"       e.hire_date, e.job_id, e.salary, e.commission_pct, e.manager_id, e.department_id, " +
				"       d.department_name, j.job_title " +
				"  FROM employees e " +
				"  LEFT JOIN departments d ON e.department_id = d.department_id " +
				"  LEFT JOIN jobs        j ON e.job_id        = j.job_id " +
				" WHERE 1 = 1 ");

		// 바인딩할 값을 순서대로 담아둘 리스트(조건 개수가 가변이므로)
		List<Object> params = new ArrayList<>();

		boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
		if (hasKeyword) {
			// 이름 또는 성에 검색어가 포함되면 매칭. LOWER() 로 대소문자 구분 없이 검색.
			sql.append(" AND (LOWER(e.first_name) LIKE ? OR LOWER(e.last_name) LIKE ?) ");
			String like = "%" + keyword.trim().toLowerCase() + "%";
			params.add(like);
			params.add(like);
		}
		if (departmentId != null) {
			sql.append(" AND e.department_id = ? ");
			params.add(departmentId);
		}
		sql.append(" ORDER BY e.employee_id");

		List<EmployeeDTO> list = new ArrayList<>();

		try (Connection con = DBConnectionUtil.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql.toString())) {

			// params 리스트 순서대로 '?' 에 바인딩. setObject 는 타입을 자동 처리한다.
			for (int i = 0; i < params.size(); i++) {
				pstmt.setObject(i + 1, params.get(i)); // JDBC 인덱스는 1부터 시작
			}

			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					list.add(mapRow(rs));
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException("직원 검색 실패", e);
		}
		return list;
	}

	/**
	 * 직원을 신규 등록한다. (사번은 시퀀스 employees_seq 로 자동 생성)
	 * - Service 가 넘겨준 Connection 을 사용한다(트랜잭션의 일부). 여기서 close 하지 않는다.
	 *
	 * @param con Service 가 관리하는 Connection
	 * @param dto 등록할 직원 정보
	 * @return 영향받은 행 수(정상 등록 시 1)
	 * @throws SQLException 제약조건 위반(이메일 중복, FK 위반 등) 시 → Service 가 rollback 하도록 그대로 던진다
	 */
	public int insert(Connection con, EmployeeDTO dto) throws SQLException {
		String sql =
				"INSERT INTO employees " +
				"(employee_id, first_name, last_name, email, phone_number, hire_date, " +
				" job_id, salary, commission_pct, manager_id, department_id) " +
				"VALUES (employees_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement pstmt = con.prepareStatement(sql)) {
			bindEmployeeForWrite(pstmt, dto, 1); // 1번 '?' 부터 dto 값들을 채운다
			// executeUpdate : INSERT/UPDATE/DELETE 에 사용. 영향받은 행 수를 반환한다.
			return pstmt.executeUpdate();
		}
	}

	/**
	 * 기존 직원 정보를 수정한다. (사번은 변경하지 않고 WHERE 조건으로만 사용)
	 *
	 * @param con Service 가 관리하는 Connection
	 * @param dto 수정할 직원 정보(employeeId 로 대상 식별)
	 * @return 영향받은 행 수(정상 수정 시 1, 대상 없으면 0)
	 * @throws SQLException 제약조건 위반 시 → Service 가 rollback
	 */
	public int update(Connection con, EmployeeDTO dto) throws SQLException {
		String sql =
				"UPDATE employees SET " +
				"  first_name = ?, last_name = ?, email = ?, phone_number = ?, hire_date = ?, " +
				"  job_id = ?, salary = ?, commission_pct = ?, manager_id = ?, department_id = ? " +
				"WHERE employee_id = ?";

		try (PreparedStatement pstmt = con.prepareStatement(sql)) {
			int nextIndex = bindEmployeeForWrite(pstmt, dto, 1); // 10개 값 바인딩 후 다음 인덱스 반환
			pstmt.setInt(nextIndex, dto.getEmployeeId()); // 마지막 '?' = WHERE 의 사번
			return pstmt.executeUpdate();
		}
	}

	/**
	 * 사번으로 직원을 삭제한다.
	 * - 주의 : job_history 등 다른 테이블이 이 사번을 참조(FK)하고 있으면 삭제가 실패한다(SQLException).
	 *          → Service 가 rollback 하고, Controller 가 사용자에게 안내한다.
	 *
	 * @param con        Service 가 관리하는 Connection
	 * @param employeeId 삭제할 사번
	 * @return 영향받은 행 수(정상 삭제 시 1, 대상 없으면 0)
	 * @throws SQLException FK 제약 위반 등
	 */
	public int delete(Connection con, int employeeId) throws SQLException {
		String sql = "DELETE FROM employees WHERE employee_id = ?";
		try (PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, employeeId);
			return pstmt.executeUpdate();
		}
	}

	// =====================================================================
	//  private 보조 메서드들 (중복 제거 = 유지보수성 향상)
	// =====================================================================

	/**
	 * ResultSet 의 '현재 행' 을 EmployeeDTO 로 변환한다.
	 * - NULL 이 될 수 있는 숫자 컬럼은 getInt/getDouble 후 wasNull() 로 NULL 여부를 확인한다.
	 *   (getInt 는 NULL 을 0 으로 돌려주므로, 그냥 쓰면 NULL 과 0 을 구분할 수 없다)
	 */
	private EmployeeDTO mapRow(ResultSet rs) throws SQLException {
		EmployeeDTO dto = new EmployeeDTO();
		dto.setEmployeeId(rs.getInt("employee_id"));
		dto.setFirstName(rs.getString("first_name"));
		dto.setLastName(rs.getString("last_name"));
		dto.setEmail(rs.getString("email"));
		dto.setPhoneNumber(rs.getString("phone_number"));
		dto.setHireDate(rs.getDate("hire_date"));
		dto.setJobId(rs.getString("job_id"));
		dto.setSalary(rs.getDouble("salary"));

		// commission_pct (NULL 가능)
		double commission = rs.getDouble("commission_pct");
		dto.setCommissionPct(rs.wasNull() ? null : commission);

		// manager_id (NULL 가능)
		int managerId = rs.getInt("manager_id");
		dto.setManagerId(rs.wasNull() ? null : managerId);

		// department_id (NULL 가능)
		int deptId = rs.getInt("department_id");
		dto.setDepartmentId(rs.wasNull() ? null : deptId);

		// JOIN 으로 가져온 표시용 컬럼
		dto.setDepartmentName(rs.getString("department_name"));
		dto.setJobTitle(rs.getString("job_title"));
		return dto;
	}

	/**
	 * INSERT/UPDATE 에서 공통으로 쓰이는 '직원 값 10개' 를 PreparedStatement 에 바인딩한다.
	 * - NULL 가능 컬럼은 setObject 를 쓰면 값이 null 일 때 자동으로 SQL NULL 로 처리된다.
	 *
	 * @param pstmt      대상 PreparedStatement
	 * @param dto        값을 꺼낼 DTO
	 * @param startIndex 바인딩을 시작할 '?' 인덱스(1부터)
	 * @return 다음에 바인딩할 인덱스(UPDATE 의 WHERE 절 등에서 이어 쓰기 위함)
	 */
	private int bindEmployeeForWrite(PreparedStatement pstmt, EmployeeDTO dto, int startIndex) throws SQLException {
		int i = startIndex;
		pstmt.setString(i++, dto.getFirstName());
		pstmt.setString(i++, dto.getLastName());
		pstmt.setString(i++, dto.getEmail());
		pstmt.setString(i++, dto.getPhoneNumber());
		pstmt.setDate(i++, dto.getHireDate());
		pstmt.setString(i++, dto.getJobId());
		pstmt.setDouble(i++, dto.getSalary());
		pstmt.setObject(i++, dto.getCommissionPct()); // Double, NULL 가능
		pstmt.setObject(i++, dto.getManagerId()); // Integer, NULL 가능
		pstmt.setObject(i++, dto.getDepartmentId()); // Integer, NULL 가능
		return i; // 다음 인덱스
	}
}
