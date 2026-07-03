/**
 * 설명 : 목록의 '미리보기' 버튼을 누르면, 페이지 이동 없이 그 직원의 상세를
 *        서버 API(/api/employee)에서 JSON 으로 받아와 패널에 보여주는 스크립트(AJAX).
 *
 * [AJAX 란?]
 *   - Asynchronous JavaScript And XML 의 약자. '화면 전체를 새로 불러오지 않고'
 *     필요한 데이터만 서버에서 받아 화면 일부만 갱신하는 기술.
 *   - 요즘은 XML 대신 주로 JSON 데이터를 주고받는다.
 *
 * [이 파일에서 배우는 JavaScript 개념]
 *   1) fetch(url) : 서버에 HTTP 요청을 보내고 '약속(Promise)'을 받는다
 *   2) async / await : 비동기(시간이 걸리는) 작업을 동기처럼 읽기 쉽게 작성
 *   3) response.ok / response.json() : 응답 성공 여부 확인 + JSON 파싱
 *   4) try / catch : 네트워크/서버 오류를 잡아 사용자에게 안내
 *   5) dataset(data-url) : 버튼에 박아둔 요청 주소 읽기
 *
 * 크롬 개발자도구(F12) → Network 탭에서 이 fetch 요청이 XHR/Fetch 로 잡히는 것을 확인하자.
 * 작성자 : yslee / since 2026-06-25 / version 1.2
 */

document.addEventListener('DOMContentLoaded', function () {

  var panel = document.getElementById('previewPanel');
  var buttons = document.querySelectorAll('.preview-btn');

  // 방어 코드 : 패널이나 버튼이 없으면 종료.
  if (!panel || buttons.length === 0) {
    return;
  }

  buttons.forEach(function (btn) {
    btn.addEventListener('click', function () {
      var url = btn.dataset.url; // JSP 가 넣어준 '/api/employee?empId=100' 같은 주소
      loadPreview(url);
    });
  });

  /**
   * 서버에서 직원 1명의 JSON 을 받아 패널에 렌더한다.
   * async 함수 안에서 await 로 fetch 결과를 기다린다.
   */
  async function loadPreview(url) {
    panel.classList.remove('hidden');     // 패널 보이기
    panel.innerHTML = '<p class="muted">불러오는 중…</p>';

    try {
      // 1) 서버에 요청 → 응답이 올 때까지 기다림(await)
      var response = await fetch(url);

      // 2) HTTP 상태가 200대가 아니면(404/500 등) 오류로 처리
      if (!response.ok) {
        throw new Error('서버 응답 오류 (HTTP ' + response.status + ')');
      }

      // 3) 응답 본문을 JSON 객체로 변환(await)
      var emp = await response.json();

      // 4) 받은 데이터로 화면 구성
      renderPreview(emp);

    } catch (err) {
      // 네트워크 끊김, JSON 파싱 실패, 위에서 throw 한 오류가 여기로 온다.
      panel.innerHTML = '<p class="error-text">미리보기를 불러오지 못했습니다: ' + err.message + '</p>';
      console.error('[employee-preview] 실패', err);
    }
  }

  /**
   * JSON 객체(emp)를 받아 패널 HTML 을 만든다.
   * - 값이 없을 수 있는 항목은 'safe()' 로 '-' 처리.
   */
  function renderPreview(emp) {
    panel.innerHTML =
      '<h3>빠른 미리보기 — 사번 ' + safe(emp.employeeId) + '</h3>' +
      '<p><strong>이름</strong> : ' + safe(emp.firstName) + ' ' + safe(emp.lastName) + '</p>' +
      '<p><strong>이메일</strong> : ' + safe(emp.email) + '</p>' +
      '<p><strong>직무</strong> : ' + safe(emp.jobTitle) + '</p>' +
      '<p><strong>부서</strong> : ' + safe(emp.departmentName) + '</p>' +
      '<p><strong>급여</strong> : ' + safe(emp.salary) + '</p>';
  }

  // null/undefined/빈값을 '-' 로 바꿔 안전하게 출력
  function safe(value) {
    return (value === null || value === undefined || value === '') ? '-' : value;
  }
});
