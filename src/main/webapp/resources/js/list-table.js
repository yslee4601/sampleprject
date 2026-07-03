/**
 * 설명 : 직원 목록 표(table)를 다루는 스크립트 — (1) 빠른 필터, (2) 열 정렬.
 *        - 둘 다 '서버 요청 없이' 브라우저가 이미 가진 행(row)만 가지고 처리한다(클라이언트측).
 *        - 서버 검색(/employee/search)과는 별개의, 화면 즉시 반응 기능이다.
 *
 * [이 파일에서 배우는 JavaScript 개념]
 *   1) 'input' 이벤트 : 입력칸에 글자를 칠 때마다 실시간 발생
 *   2) String.toLowerCase().indexOf / includes : 부분 문자열 포함 검사(대소문자 무시)
 *   3) style.display 토글 : 행을 보이거나('') 숨기기('none')
 *   4) Array.from(NodeList) + sort(비교함수) : 행들을 배열로 바꿔 정렬
 *   5) dataset(데이터 속성) : HTML 의 data-* 값을 JS 에서 읽기
 *   6) appendChild 로 정렬된 순서대로 다시 붙이기(같은 노드를 append 하면 '이동'이 됨)
 *
 * 대상 : id="employeeTable" 인 표가 있을 때만 동작.
 * 작성자 : yslee / since 2026-06-25 / version 1.2
 */

document.addEventListener('DOMContentLoaded', function () {

  var table = document.getElementById('employeeTable');
  if (!table) {
    return; // 목록 화면이 아니면 종료
  }

  var tbody = table.querySelector('tbody');

  // ============ (1) 빠른 필터 ============
  var filterInput = document.getElementById('quickFilter');
  if (filterInput) {
    filterInput.addEventListener('input', function () {
      var keyword = filterInput.value.trim().toLowerCase();

      // 모든 본문 행을 돌면서, 행 전체 텍스트에 검색어가 있으면 보이고 없으면 숨긴다.
      tbody.querySelectorAll('tr').forEach(function (row) {
        var text = row.textContent.toLowerCase();
        // includes : 포함하면 true. 검색어가 빈 문자열이면 모든 행이 true → 전부 보임.
        var match = text.includes(keyword);
        row.style.display = match ? '' : 'none';
      });
    });
  }

  // ============ (2) 열 정렬 ============
  // class 가 'sortable' 인 헤더(th)에만 클릭 정렬을 단다.
  var sortableHeaders = table.querySelectorAll('thead th.sortable');

  sortableHeaders.forEach(function (th) {
    th.addEventListener('click', function () {
      var colIndex = parseInt(th.dataset.col, 10); // data-col : 몇 번째 열인지(0부터)
      var type = th.dataset.type || 'text';        // data-type : 'number' | 'date' | 'text'

      // 정렬 방향 토글 : 직전이 'asc' 면 'desc', 아니면 'asc'
      var ascending = th.dataset.dir !== 'asc';
      th.dataset.dir = ascending ? 'asc' : 'desc';

      // 본문 행들을 '배열'로 변환(NodeList 는 sort 가 없으므로)
      var rows = Array.from(tbody.querySelectorAll('tr'));

      rows.sort(function (a, b) {
        var v1 = cellValue(a, colIndex, type);
        var v2 = cellValue(b, colIndex, type);
        var compare;
        if (type === 'number' || type === 'date') {
          compare = v1 - v2;          // 숫자/날짜는 뺄셈으로 비교
        } else {
          compare = String(v1).localeCompare(String(v2), 'ko'); // 문자열은 사전순(한글 포함)
        }
        return ascending ? compare : -compare; // 방향에 따라 부호 뒤집기
      });

      // 정렬된 순서대로 tbody 에 다시 붙인다(같은 노드 append → 위치 이동).
      rows.forEach(function (row) {
        tbody.appendChild(row);
      });

      // 헤더에 정렬 방향 화살표 표시(시각 피드백)
      updateSortIndicators(sortableHeaders, th, ascending);
    });
  });

  // ---- 보조 함수 ----

  // 특정 행(row)의 colIndex 번째 셀 값을, type 에 맞게 비교 가능한 형태로 변환
  function cellValue(row, colIndex, type) {
    var cell = row.children[colIndex];
    var text = cell ? cell.textContent.trim() : '';
    if (type === 'number') {
      // 콤마(#,##0) 제거 후 숫자로. 숫자가 아니면 0.
      var n = parseFloat(text.replace(/,/g, ''));
      return isNaN(n) ? 0 : n;
    }
    if (type === 'date') {
      // 'yyyy-MM-dd' → 시간값(밀리초). 빈 값은 0.
      var t = Date.parse(text);
      return isNaN(t) ? 0 : t;
    }
    return text.toLowerCase();
  }

  // 모든 정렬 헤더의 화살표를 지우고, 방금 누른 헤더에만 ▲/▼ 표시
  function updateSortIndicators(headers, activeTh, ascending) {
    headers.forEach(function (h) {
      // 기존 화살표( ▲ ▼ )를 떼어내고 원래 라벨만 남긴다.
      h.textContent = h.textContent.replace(/[\s▲▼]+$/, '');
    });
    activeTh.textContent = activeTh.textContent + (ascending ? ' ▲' : ' ▼');
  }
});
