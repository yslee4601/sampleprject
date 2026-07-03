package com.shinhan.hr.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.shinhan.hr.dao.DepartmentDAO;
import com.shinhan.hr.dao.EmployeeDAO;
import com.shinhan.hr.dao.JobDAO;
import com.shinhan.hr.dto.DepartmentDTO;
import com.shinhan.hr.dto.EmployeeDTO;
import com.shinhan.hr.dto.JobDTO;
import com.shinhan.hr.util.DBConnectionUtil;

/**
 * 설명 : 직원 관련 '업무 로직(Business Logic)' 과 '트랜잭션' 을 담당하는 Service 계층.
 *        - Controller 는 Service 만 호출하고, Service 가 DAO 들을 조율한다(계층 분리).
 *        - 데이터를 바꾸는 작업(등록/수정/삭제)은 이 계층에서 트랜잭션으로 묶는다.
 *
 * [트랜잭션(Transaction)이란?]
 *   - 여러 DB 작업을 '전부 성공 아니면 전부 취소' 라는 하나의 단위로 묶는 것.
 *   - JDBC 기본값은 autoCommit=true (한 문장 실행할 때마다 자동 커밋).
 *   - 직접 제어하려면 : con.setAutoCommit(false) → 성공하면 con.commit(), 예외나면 con.rollback().
 *   - 지금은 단일 INSERT/UPDATE/DELETE 라 트랜잭션 효과가 크진 않지만,
 *     '변경 작업은 트랜잭션으로 감싼다' 는 모범 패턴을 처음부터 몸에 익히기 위해 적용한다.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class EmployeeService {

	// Service 가 사용하는 DAO 들. (지금은 직접 생성. 추후 의존성 주입(DI) 학습 시 개선 가능)
	private final EmployeeDAO employeeDAO = new EmployeeDAO();
	private final DepartmentDAO departmentDAO = new DepartmentDAO();
	private final JobDAO jobDAO = new JobDAO();

	// ---------------------------------------------------------------
	//  조회(Read) : 트랜잭션 불필요 → DAO 에 그대로 위임
	// ---------------------------------------------------------------

	/** 전체 직원 목록 */
	public List<EmployeeDTO> getAllEmployees() {
		return employeeDAO.selectAll();
	}

	/** 사번으로 직원 1명 조회 */
	public EmployeeDTO getEmployee(int employeeId) {
		return employeeDAO.selectById(employeeId);
	}

	/** 이름/부서 조건 검색 */
	public List<EmployeeDTO> searchEmployees(String keyword, Integer departmentId) {
		return employeeDAO.search(keyword, departmentId);
	}

	/** 부서 전체 목록 (드롭다운용) */
	public List<DepartmentDTO> getAllDepartments() {
		return departmentDAO.selectAll();
	}

	/** 직무 전체 목록 (드롭다운용) */
	public List<JobDTO> getAllJobs() {
		return jobDAO.selectAll();
	}

	// ---------------------------------------------------------------
	//  변경(Create/Update/Delete) : 트랜잭션으로 감싼다
	// ---------------------------------------------------------------

	/**
	 * 직원 신규 등록.
	 *
	 * @param dto 등록할 직원 정보
	 * @return 등록된 행 수(정상 1)
	 */
	public int registerEmployee(EmployeeDTO dto) {
		Connection con = null;
		try {
			con = DBConnectionUtil.getConnection();
			con.setAutoCommit(false); // 트랜잭션 시작 : 자동 커밋 끄기

			int result = employeeDAO.insert(con, dto);

			con.commit(); // 여기까지 예외 없으면 확정
			return result;

		} catch (SQLException e) {
			rollbackQuietly(con); // 예외 발생 → 변경사항 취소
			// 이메일 중복(UNIQUE), 필수값 누락(NOT NULL), 잘못된 직무코드(FK) 등이 여기로 온다.
			throw new RuntimeException("직원 등록 실패: " + e.getMessage(), e);
		} finally {
			closeQuietly(con); // 트랜잭션 종료 후 연결 반납
		}
	}

	/**
	 * 직원 정보 수정.
	 *
	 * @param dto 수정할 직원 정보(employeeId 로 대상 식별)
	 * @return 수정된 행 수(정상 1, 대상 없으면 0)
	 */
	public int modifyEmployee(EmployeeDTO dto) {
		Connection con = null;
		try {
			con = DBConnectionUtil.getConnection();
			con.setAutoCommit(false);

			int result = employeeDAO.update(con, dto);

			con.commit();
			return result;

		} catch (SQLException e) {
			rollbackQuietly(con);
			throw new RuntimeException("직원 수정 실패: " + e.getMessage(), e);
		} finally {
			closeQuietly(con);
		}
	}

	/**
	 * 직원 삭제.
	 *
	 * @param employeeId 삭제할 사번
	 * @return 삭제된 행 수(정상 1, 대상 없으면 0)
	 */
	public int removeEmployee(int employeeId) {
		Connection con = null;
		try {
			con = DBConnectionUtil.getConnection();
			con.setAutoCommit(false);

			int result = employeeDAO.delete(con, employeeId);

			con.commit();
			return result;

		} catch (SQLException e) {
			rollbackQuietly(con);
			// job_history 등이 이 사번을 참조하면 FK 제약으로 삭제 실패한다.
			throw new RuntimeException("직원 삭제 실패: " + e.getMessage(), e);
		} finally {
			closeQuietly(con);
		}
	}

	// ---------------------------------------------------------------
	//  private 보조 메서드 : rollback/close 시 또 예외가 나도 원래 예외를 가리지 않도록 조용히 처리
	// ---------------------------------------------------------------

	private void rollbackQuietly(Connection con) {
		if (con != null) {
			try {
				con.rollback();
			} catch (SQLException ignore) {
				// rollback 자체 실패는 로깅만 하고 무시(원래의 핵심 예외를 살리기 위함)
			}
		}
	}

	private void closeQuietly(Connection con) {
		if (con != null) {
			try {
				con.close(); // 연결을 닫으면 남은 트랜잭션은 자동 정리된다.
			} catch (SQLException ignore) {
				// close 실패도 무시
			}
		}
	}
}
