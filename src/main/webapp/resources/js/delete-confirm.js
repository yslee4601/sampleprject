/**
 * 설명 : 삭제 버튼 클릭 시 '정말 삭제할까요?' 확인창을 띄우는 스크립트.
 *        - 사용자가 [취소] 하면 폼 전송을 막아 실수 삭제를 예방한다.
 *
 * [이 파일에서 배우는 JavaScript 개념]
 *   1) DOMContentLoaded : HTML(DOM) 이 다 만들어진 뒤에 코드를 실행 (요소를 못 찾는 실수 방지)
 *   2) document.querySelectorAll(선택자) : 조건에 맞는 '여러' 요소를 모아 NodeList 로 반환
 *   3) element.addEventListener('이벤트', 함수) : 특정 이벤트가 일어나면 함수를 실행(이벤트 리스너)
 *   4) event.preventDefault() : 브라우저의 기본 동작(여기선 폼 전송)을 '취소' 한다
 *   5) confirm(메시지) : 확인/취소 창. [확인]→true, [취소]→false 반환
 *
 * 작성자 : yslee / since 2026-06-25 / version 1.2
 */

// HTML 이 모두 준비되면(=DOM 완성) 안쪽 함수를 실행한다.
document.addEventListener('DOMContentLoaded', function () {

  // class 가 'delete-form' 인 모든 삭제 폼을 찾는다. (list.jsp/detail.jsp 의 삭제 <form>)
  var deleteForms = document.querySelectorAll('form.delete-form');

  // 방어 코드 : 이 페이지에 삭제 폼이 없으면(예: 등록 폼 화면) 그냥 끝낸다.
  if (deleteForms.length === 0) {
    return;
  }

  // 찾은 폼 each : 각각에 'submit(제출)' 이벤트 리스너를 단다.
  deleteForms.forEach(function (form) {
    form.addEventListener('submit', function (event) {
      // confirm 이 false(취소)면 → 기본 동작(전송)을 막는다 → 삭제 안 됨.
      var ok = confirm('정말 이 직원을 삭제하시겠습니까?\n삭제하면 되돌릴 수 없습니다.');
      if (!ok) {
        event.preventDefault();
      }
      // ok 가 true 면 아무것도 안 함 → 폼이 정상 전송되어 서버가 삭제 처리.
    });
  });

  console.log('[delete-confirm] 삭제 확인 기능 활성화됨, 삭제 폼 ' + deleteForms.length + '개');
});
