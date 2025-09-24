// 비동기로 공공데이터 - 시도별 미세먼지 정보 조회
const getAirQuality = async (cityName) => {

    // 서비스키를 서버에 비동기 POST방식으로 요청해서 가져오기(숨기기)
    // -> 비동기는 코드 수행을 기다리지 않고 다음코드를 수행
    // -> 서비스키를 얻어오지 못하 ㄴ상태에서 공공데이터를 요청하는 문제 발생!

    // * 해결방법 : 비동기 -> 동기식 요청으로 변경(async/await)
    /*
        async : 비동기 요청코드가 포함된 함수에 작성하는 키워드
        - 이 키워드가 붙은 함수는 항상 Promise객체를 반환함 
          (Promise : 비동기 데이터가 돌아올 것을 약속하는 객체)

        - async가 포함된 함수에서 
          명시적으로 Promise 객체반환 구문을 작성하지 않을 경우
          자동으로 Promise.resolve()형태로 반환된다.
          (약속했던 결과가 돌아옴 == Promise.resolve())
          (fetch API에서 첫번째 then에 사용되는 매개변수 response)

        await : 비동기 요청을 동기식 요청으로 변환
        - async가 작성된 함수내에서만 사용가능
        - await 키워드가 붙은 함수가 종료될 때까지 코드해석을 일시중지(동기식)
    */

    // /getSerivceKey 요청에 대한 응답이 돌아올 때까지 대기(await)
    // -> 응답이 돌아오면 response1변수에 
    //    응답결과(첫번째 then의 response)가 저장됨 
    const response1 = await fetch("/getServiceKey", {method : "POST"});

    // 응답데이터를 text형태로 파싱될 때까지 대기
    // -> serviceKey에 서버에서 조회한 값이 저장됨 
    const serviceKey = await response1.text();

    // console.log(serviceKey);
    
    // 요청주소 조합(주소 + 쿼리스트링)
    let url = 'http://apis.data.go.kr/B552584/ArpltnInforInqireSvc/getCtprvnRltmMesureDnsty';

    url += `?serviceKey=${serviceKey}`;
    url += `&sidoName=${cityName}`;
    url += `&returnType=json`;
    url += `&pageNo=1`;
    url += `&numOfRows=1`;

    // fetch API(Ajax)를 이용해서 공공데이터 조회 -> 동기식으로 변경
    try{
        const response2 = await fetch(url);

        if(!response2.ok) throw new Error("공공데이터 조회 실패");

        const data = await response2.json();

        // 필요한 데이터만 추출
        const item = data.response.body.items[0];
        console.log(item);

        // 화면에 출력
        const pm10Grade = document.getElementById("pm10Grade");
        const pm10GradeText = document.getElementById("pm10GradeText");
        const pm10Value = document.getElementById("pm10Value");

        const coGrade = document.getElementById("coGrade");
        const coGradeText = document.getElementById("coGradeText");
        const coValue = document.getElementById("coValue");

        // 이모지/등급 배열
        // 윈도우 + .
        const gradeEmoji = ['😄','😐','😷','🤢'];
        const gradeText = ['좋음','보통','나쁨','매우나쁨'];

        pm10Grade.innerText = gradeEmoji[item.pm10Grade-1];
        pm10GradeText.innerText = gradeText[item.pm10Grade-1];
        pm10Value.innerText = `미세먼지 농도 : ${item['pm10Value']}㎍/㎥`;

        coGrade.innerText = gradeEmoji[item.coGrade-1];
        coGradeText.innerText = gradeText[item.coGrade-1];
        coValue.innerText = `미세먼지 농도 : ${item['coValue']}㎍/㎥`;

    } catch(err){

        console.error(err);
    }

}

// 조회버튼 클릭시
document.getElementById("selectBtn").addEventListener("click", ()=>{

    const cityName = document.getElementById("cityName").value;
    getAirQuality(cityName);

})


// 페이지 로딩 완료시
// DOM 엑세스 타이밍에 처리 실행
document.addEventListener('DOMContentLoaded', () => {
    getAirQuality('서울');

});


// -------------------------------------------
// Java부분 select 변경 후 조회 클릭시 
document.getElementById("selectBtn2").addEventListener("click", ()=>{

   // 선택된 도시명
   const cityName = document.getElementById("cityName2").value;

   location.href = location.pathname + "?cityName=" + cityName;

})