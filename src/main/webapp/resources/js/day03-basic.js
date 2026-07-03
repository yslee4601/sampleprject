// ===============================
// 1. 이름 출력
// ===============================

const greetBtn = document.querySelector("#greetBtn");

greetBtn.addEventListener("click", function () {
  const userName = document.querySelector("#userName").value;
  const greetResult = document.querySelector("#greetResult");

  if (userName === "") {
    greetResult.textContent = "이름을 입력하세요.";
    return;
  }

  greetResult.textContent = userName + "님 환영합니다.";
});


// ===============================
// 2. 점수 등급 판정
// ===============================

const gradeBtn = document.querySelector("#gradeBtn");

gradeBtn.addEventListener("click", function () {
  const scoreValue = Number(document.querySelector("#score").value);
  const gradeResult = document.querySelector("#gradeResult");

  if (scoreValue >= 90) {
    gradeResult.textContent = "A등급입니다.";
  } else if (scoreValue >= 80) {
    gradeResult.textContent = "B등급입니다.";
  } else if (scoreValue >= 70) {
    gradeResult.textContent = "C등급입니다.";
  } else if (scoreValue >= 60) {
    gradeResult.textContent = "D등급입니다.";
  } else {
    gradeResult.textContent = "F등급입니다.";
  }
});


// ===============================
// 3. 1부터 N까지 합계
// ===============================

const sumBtn = document.querySelector("#sumBtn");

sumBtn.addEventListener("click", function () {
  const n = Number(document.querySelector("#numberInput").value);
  const sumResult = document.querySelector("#sumResult");

  let total = 0;

  for (let i = 1; i <= n; i++) {
    total += i;
  }

  sumResult.textContent = "1부터 " + n + "까지의 합계는 " + total + "입니다.";
});

// 이 챕터에서 반드시 손에 익혀야 하는 패턴
// const button = document.querySelector("#버튼ID");

// button.addEventListener("click", function() {
//     const inputValue = document.querySelector("#입력창ID").value;
//     const resultBox = document.querySelector("#결과ID");

//     resultBox.textContent = inputValue;
// });

// 대부분의 초급 DOM 문제는 이 구조에서 시작한다.
// 1. 버튼 찾기
// 2. 버튼에 click 이벤트 등록
// 3. input 값 읽기
// 4. 조건/반복/계산 처리
// 5. 결과를 화면에 출력

// ===============================
// 4. 실습 3-2 함수 3개 만들기
// ===============================

