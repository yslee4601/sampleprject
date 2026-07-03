package com.shinhan.hr.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.hr.dto.DepartmentDTO;
import com.shinhan.hr.util.DBConnectionUtil;

/**
 * 설명 : DEPARTMENTS 테이블 조회용 DAO.
 *        - 검색 화면의 부서 드롭다운, 등록/수정 폼의 부서 선택 목록을 제공한다.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class DepartmentDAO {

	/**
	 * 모든 부서를 부서명 순으로 조회한다.
	 *
	 * @return 부서 목록
	 */
	public List<DepartmentDTO> selectAll() {
		String sql = "SELECT department_id, department_name FROM departments ORDER BY department_name";

		List<DepartmentDTO> list = new ArrayList<>();
		try (Connection con = DBConnectionUtil.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql);
			 ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {
				DepartmentDTO dto = new DepartmentDTO();
				dto.setDepartmentId(rs.getInt("department_id"));
				dto.setDepartmentName(rs.getString("department_name"));
				list.add(dto);
			}
		} catch (SQLException e) {
			throw new RuntimeException("부서 목록 조회 실패", e);
		}
		return list;
	}
}
