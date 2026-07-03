/**
 * 설명 : 직원 등록/수정 폼을 '전송하기 전에' JavaScript 로 검증하는 스크립트.
 *        - 잘못된 입력이면 전송을 막고, 어떤 칸이 왜 틀렸는지 화면에 메시지를 보여준다.
 *        - 서버(DB 제약/Service)도 검증하지만, 클라이언트 검증은 사용자에게 즉시 피드백을 준다.
 *
 * [이 파일에서 배우는 JavaScript 개념]
 *   1) form.elements / input.value.trim() : 입력값 읽고 앞뒤 공백 제거
 *   2) 정규식(RegExp) test() : 이메일 형식 같은 패턴 검사
 *   3) classList.add/remove : 요소의 class 를 켜고 끄기(스타일 토글)
 *   4) DOM 생성 : document.createElement 로 오류 메시지 요소를 만들어 붙이기
 *   5) element.focus() : 첫 오류 칸으로 커서 이동(사용자 편의)
 *
 * 대상 : id="employeeForm" 인 폼(등록폼/수정폼 공통)에만 동작.
 * 작성자 : yslee / since 2026-06-25 / version 1.2
 */

document.addEventListener('DOMContentLoaded', function () {

  var form = document.getElementById('employeeForm');
  // 방어 코드 : 이 페이지에 대상 폼이 없으면 종료.
  if (!form) {
    return;
  }

  // 이메일 형식 검사용 정규식 : 문자@문자.문자 형태인지 간단 확인.
  var EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  // 폼이 제출될 때 검증한다.
  form.addEventListener('submit', function (event) {
    clearErrors(form);              // 이전 오류 표시 모두 지우고 시작
    var errors = [];                // (입력요소, 메시지) 목록

    // 검증 대상 입력 요소들을 name 으로 가져온다.
    var lastName = form.elements['lastName'];
    var email = form.elements['email'];
    var hireDate = form.elements['hireDate'];
    var jobId = form.elements['jobId'];
    var salary = form.elements['salary'];

    // 1) 성(lastName) : 필수
    if (isEmpty(lastName)) {
      errors.push([lastName, '성(Last name)은 필수 입력입니다.']);
    }
    // 2) 이메일 : 필수 + 형식
    if (isEmpty(email)) {
      errors.push([email, '이메일은 필수 입력입니다.']);
    } else if (!EMAIL_PATTERN.test(email.value.trim())) {
      errors.push([email, '이메일 형식이 올바르지 않습니다. 예) hong@hr.com']);
    }
    // 3) 입사일 : 필수
    if (isEmpty(hireDate)) {
      errors.push([hireDate, '입사일은 필수 입력입니다.']);
    }
    // 4) 직무 : 필수(드롭다운에서 선택)
    if (jobId && isEmpty(jobId)) {
      errors.push([jobId, '직무를 선택하세요.']);
    }
    // 5) 급여 : 입력했다면 0보다 커야 함(DB 의 CHECK salary>0 과 동일 규칙)
    if (salary && salary.value.trim() !== '') {
      var salaryNum = Number(salary.value);
      if (isNaN(salaryNum) || salaryNum <= 0) {
        errors.push([salary, '급여는 0보다 큰 숫자여야 합니다.']);
      }
    }

    // 오류가 하나라도 있으면 : 표시하고 전송 막기
    if (errors.length > 0) {
      event.preventDefault();           // 폼 전송 취소
      errors.forEach(function (pair) {
        showFieldError(pair[0], pair[1]);
      });
      errors[0][0].focus();             // 첫 오류 칸으로 커서 이동
      console.warn('[form-validate] 검증 실패: ' + errors.length + '건');
    }
  });

  // ---- 보조 함수들 ----

  // 값이 비었는지(공백만 있어도 빈 것으로 간주)
  function isEmpty(el) {
    return !el || el.value.trim() === '';
  }

  // 특정 입력칸 옆에 오류 메시지를 만들어 붙이고, 칸을 빨갛게 강조
  function showFieldError(el, message) {
    el.classList.add('input-error');           // CSS 의 .input-error 적용(빨간 테두리)

    var msg = document.createElement('span');  // <span> 요소를 새로 만든다
    msg.className = 'field-error';             // CSS 의 .field-error 적용(작은 빨간 글씨)
    msg.textContent = message;                 // 텍스트 내용 설정(보안상 innerHTML 대신 textContent)

    // 입력칸 바로 뒤에 메시지를 삽입한다.
    el.insertAdjacentElement('afterend', msg);
  }

  // 이전에 표시했던 오류 강조/메시지를 모두 제거(재검증 전 초기화)
  function clearErrors(scope) {
    scope.querySelectorAll('.input-error').forEach(function (el) {
      el.classList.remove('input-error');
    });
    scope.querySelectorAll('.field-error').forEach(function (el) {
      el.remove();
    });
  }
});
