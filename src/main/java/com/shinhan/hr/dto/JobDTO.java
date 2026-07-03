package com.shinhan.hr.dto;

/**
 * 설명 : JOBS 테이블의 직무 정보를 담는 DTO.
 *        - 등록/수정 폼의 '직무 선택' 드롭다운에 사용한다.
 *        - job_id 는 문자열 코드(예: "IT_PROG"), job_title 은 사람이 읽는 이름(예: "Programmer").
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class JobDTO {

	private String jobId; // 직무 코드 (PK, 예: IT_PROG)
	private String jobTitle; // 직무명 (예: Programmer)

	public JobDTO() {
	}

	public String getJobId() {
		return jobId;
	}

	public void setJobId(String jobId) {
		this.jobId = jobId;
	}

	public String getJobTitle() {
		return jobTitle;
	}

	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}

	@Override
	public String toString() {
		return "JobDTO{jobId='" + jobId + "', jobTitle='" + jobTitle + "'}";
	}
}
