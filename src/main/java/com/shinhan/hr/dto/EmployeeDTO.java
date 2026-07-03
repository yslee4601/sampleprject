package com.shinhan.hr.dto;

import java.sql.Date;

/**
 * 설명 : EMPLOYEES 테이블 한 행(=직원 1명)을 담는 DTO(Data Transfer Object).
 *        - 계층(DAO ↔ Service ↔ Controller ↔ JSP) 사이에서 데이터를 옮기는 '운반 상자' 역할.
 *        - 테이블 컬럼과 1:1로 대응하는 필드 + 화면 표시용 부가 필드(부서명/직무명)를 가진다.
 *
 * [EMPLOYEES 컬럼 ↔ 자바 타입 매핑]
 *   employee_id     NUMBER(6)     -> int       (PK)
 *   first_name      VARCHAR2(20)  -> String
 *   last_name       VARCHAR2(25)  -> String     (NOT NULL)
 *   email           VARCHAR2(25)  -> String     (NOT NULL, UNIQUE)
 *   phone_number    VARCHAR2(20)  -> String
 *   hire_date       DATE          -> java.sql.Date (NOT NULL)
 *   job_id          VARCHAR2(10)  -> String     (NOT NULL, FK→jobs)
 *   salary          NUMBER(8,2)   -> double
 *   commission_pct  NUMBER(2,2)   -> Double      (NULL 가능 → 래퍼 타입)
 *   manager_id      NUMBER(6)     -> Integer     (NULL 가능 → 래퍼 타입, FK→employees)
 *   department_id   NUMBER(4)     -> Integer     (NULL 가능 → 래퍼 타입, FK→departments)
 *
 *   ※ NULL 이 될 수 있는 숫자 컬럼은 int/double(원시타입) 대신 Integer/Double(래퍼)를 쓴다.
 *     원시타입은 null 을 표현할 수 없어서, DB의 NULL 과 '값 0' 을 구분할 수 없기 때문.
 *
 *   ※ 1차 버전은 학습을 위해 getter/setter 를 직접 작성한다.
 *     (나중에 Lombok 의 @Getter/@Setter 로 줄이는 것은 리팩토링 학습 과제)
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class EmployeeDTO {

	// --- 테이블 컬럼에 대응하는 필드 ---
	private int employeeId; // 사번 (PK)
	private String firstName; // 이름
	private String lastName; // 성 (필수)
	private String email; // 이메일 (필수, 중복불가)
	private String phoneNumber; // 전화번호
	private Date hireDate; // 입사일 (필수)
	private String jobId; // 직무 코드 (필수)
	private double salary; // 급여
	private Double commissionPct; // 커미션 비율 (NULL 가능)
	private Integer managerId; // 관리자 사번 (NULL 가능)
	private Integer departmentId; // 부서 번호 (NULL 가능)

	// --- 화면 표시용 부가 필드(JOIN 결과). 테이블 컬럼은 아니지만 목록/상세에서 코드 대신 이름을 보여주기 위함 ---
	private String departmentName; // departments.department_name
	private String jobTitle; // jobs.job_title

	/** 기본 생성자 (JSP/프레임워크가 객체를 만들 때 필요) */
	public EmployeeDTO() {
	}

	// =====================================================================
	//  Getter / Setter
	//  - JSP 의 EL(${emp.firstName}) 은 getter(getFirstName) 를 호출해 값을 읽는다.
	//    즉 EL 의 'firstName' 은 필드명이 아니라 getXxx 규칙(자바빈 프로퍼티)을 따른다.
	// =====================================================================

	public int getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(int employeeId) {
		this.employeeId = employeeId;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public Date getHireDate() {
		return hireDate;
	}

	public void setHireDate(Date hireDate) {
		this.hireDate = hireDate;
	}

	public String getJobId() {
		return jobId;
	}

	public void setJobId(String jobId) {
		this.jobId = jobId;
	}

	public double getSalary() {
		return salary;
	}

	public void setSalary(double salary) {
		this.salary = salary;
	}

	public Double getCommissionPct() {
		return commissionPct;
	}

	public void setCommissionPct(Double commissionPct) {
		this.commissionPct = commissionPct;
	}

	public Integer getManagerId() {
		return managerId;
	}

	public void setManagerId(Integer managerId) {
		this.managerId = managerId;
	}

	public Integer getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(Integer departmentId) {
		this.departmentId = departmentId;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public String getJobTitle() {
		return jobTitle;
	}

	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}

	/**
	 * 디버깅/로그 출력용. 객체 내용을 한눈에 볼 수 있게 한다.
	 * (System.out.println(dto) 시 자동 호출됨)
	 */
	@Override
	public String toString() {
		return "EmployeeDTO{" +
				"employeeId=" + employeeId +
				", firstName='" + firstName + '\'' +
				", lastName='" + lastName + '\'' +
				", email='" + email + '\'' +
				", jobId='" + jobId + '\'' +
				", salary=" + salary +
				", departmentId=" + departmentId +
				'}';
	}
}
