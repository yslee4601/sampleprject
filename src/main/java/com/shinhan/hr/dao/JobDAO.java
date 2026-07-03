package com.shinhan.hr.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shinhan.hr.dto.JobDTO;
import com.shinhan.hr.util.DBConnectionUtil;

/**
 * 설명 : JOBS 테이블 조회용 DAO.
 *        - 등록/수정 폼의 직무 드롭다운 목록을 제공한다.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class JobDAO {

	/**
	 * 모든 직무를 직무명 순으로 조회한다.
	 *
	 * @return 직무 목록
	 */
	public List<JobDTO> selectAll() {
		String sql = "SELECT job_id, job_title FROM jobs ORDER BY job_title";

		List<JobDTO> list = new ArrayList<>();
		try (Connection con = DBConnectionUtil.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql);
			 ResultSet rs = pstmt.executeQuery()) {

			while (rs.next()) {
				JobDTO dto = new JobDTO();
				dto.setJobId(rs.getString("job_id"));
				dto.setJobTitle(rs.getString("job_title"));
				list.add(dto);
			}
		} catch (SQLException e) {
			throw new RuntimeException("직무 목록 조회 실패", e);
		}
		return list;
	}
}
