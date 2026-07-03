package com.shinhan.hr.dto;

/**
 * 설명 : DEPARTMENTS 테이블의 부서 정보를 담는 DTO.
 *        - 검색 화면의 '부서 선택' 드롭다운, 등록/수정 폼의 부서 선택에 사용한다.
 *        - 여기서는 화면에 필요한 최소 컬럼(부서번호/부서명)만 담는다.
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class DepartmentDTO {

	private int departmentId; // 부서 번호 (PK)
	private String departmentName; // 부서명

	public DepartmentDTO() {
	}

	public int getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(int departmentId) {
		this.departmentId = departmentId;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	@Override
	public String toString() {
		return "DepartmentDTO{departmentId=" + departmentId + ", departmentName='" + departmentName + "'}";
	}
}
