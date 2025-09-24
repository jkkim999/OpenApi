package edu.og.api.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.og.api.dto.ItemDto;
import lombok.extern.slf4j.Slf4j;

@PropertySource("classpath:/config.properties")
@Slf4j // Logger log 필드 자동 생성 (lombok 제공) 
@Controller // 컨트롤러 역할 명시 + Bean 등록
public class MainController {
   
   // 서비스 키 얻어오기
   @Value("${api.serviceKey}")
   private String serviceKey;
   
   @GetMapping("/")
   public String mainPage(
         @RequestParam(name="cityName", required=false, defaultValue="서울") String cityName,
         Model model
         
         ) {
      
      // Server(Java)에서 공공데이터 요청하기
      
      // 시도별 미세먼지 농도 조회 요청 주소
      String url = "http://apis.data.go.kr/B552584/ArpltnInforInqireSvc/getCtprvnRltmMesureDnsty";
      
      // 파라미터 : serviceKey(필드 @PropertySource("classpath:/config.properties") 여기서 가지고 옴), 
      //      sidoName(매개변수),
      //         returnType, numOfRows, pageNo
            
            
            
      String returnType = "json";
      int numOfRows = 1;
      int pageNo = 1;
            
      UriComponentsBuilder uriBuilder 
         = UriComponentsBuilder.fromHttpUrl(url)
         .queryParam("serviceKey", serviceKey)   // k : v 형식이다. 이거 js에 있다.
         .queryParam("sidoName", cityName)
         .queryParam("returnType", returnType)
         .queryParam("numOfRows", numOfRows)
         .queryParam("pageNo", pageNo);
      
      // -> 자동으로 url + 쿼리스트링이 합쳐진 주소가 생성
      
      String uriString = uriBuilder.build().toUriString();
      log.debug("uriString : {}", uriString);
      
      // 요청 헤더
      HttpHeaders headers = new HttpHeaders(); // Js에서의 요청 header이다.
      headers.set("Content-Type", "application/json");
      
      // Http 요청 헤더와 바디를 묶어주는 객체
      HttpEntity<String> entity = new HttpEntity<>(headers);
      // HttpEntity<String> == String으로 타입이 제한된 HttpEntity
      
      // RestTemplate
      // - Spring 제공 HTTP 클라이언트
      // - Spring에서 외부로 HTTP 요청을 보내고 응답을 받는 역할의 객체
      RestTemplate restTemplate = new RestTemplate();
      
      
      try {
         ResponseEntity<String> response
         = restTemplate.exchange(
               uriString, // 요청 주소 + 쿼리스트링
               HttpMethod.GET, // get 방식 요청
               entity, // HTTP 헤더, 바디
               String.class // 응답 데이터의 형태  (text나 json 같은 것.)
               // String 파싱이면 text랑 똑같다.
               
               );
         
         String responseBody = response.getBody();
         
         log.debug("responseBody : {}", responseBody);
         
         
         // Jackson 라이브러리
         // -> Java에서 JSON을 다룰 수 있게 해주는 라이브러리
         
         // Jackson data-bind 라이브러리
         // -> JSON 데이터를 Java 객체(Map, DTO)로 반환할 수 있는 라이브러리
         
         // spring-starter-web dependency에 Jackson data-bind 포함되어 있음
         
         // JSON을 쉽게 다루거나 변환할 수 있는 객체
         ObjectMapper objectMapper = new ObjectMapper();
         
         JsonNode rootNode = objectMapper.readTree(responseBody);
         
         // json 데이터 중 items 찾기
         // 개발자도구에서 보면 k : v 형식으로 response 안에서 body 안에서 items
         // 이렇게 타고 타고 들어갈 수 있다. 그렇게 원하는 데이터를 고르는 거다.
         JsonNode itemNode = rootNode.path("response").path("body").path("items");
         
         // 찾은 items를 List형태로 전환
         List<ItemDto> items
         = objectMapper.readValue(itemNode.toString(), // items JSON 반환(문자열)
               
               
               // TypeReference = 추상 클래스 -> 객체 생성 불가능
               // -> 미완성된 메소드 오버라이딩
               new TypeReference<List<ItemDto>>() {});         
         // items JSON 데이터를 읽어올 때 List<ItemDto>를 참조해서 형변환
         
         log.debug("items.get(0) : {}", items.get(0)); // items의 0번째 인덱스를 가져오겠다.
         
         // 데이터 가공
         String[] gradeEmoji = {"😄", "😐", "😷", "🤢"};
           String[] gradeText = {"좋음", "보통", "나쁨", "매우나쁨"};
           
           ItemDto item = items.get(0);
        
         model.addAttribute("pm10Grade", gradeEmoji[item.getPm10Grade() - 1]);
         model.addAttribute("pm10GradeText", gradeText[item.getPm10Grade() - 1]);
         model.addAttribute("pm10Value",                
               String.format("미세먼지 농도 : %s ㎍/㎥", item.getPm10Value()));
         
         model.addAttribute("coGrade", gradeEmoji[item.getCoGrade() - 1]);
         model.addAttribute("coGradeText", gradeText[item.getCoGrade() - 1]);
         model.addAttribute("coValue",  // coValue 이거 key값임. html에서 쓸 수 있음               
               String.format("일산화탄소 농도 : %s ㎍/㎥", item.getCoValue()));
         
         
         
         
         
      }catch(Exception e){
         e.printStackTrace();
      }
      
      
      
      // classpath:templates/main.html -> forward
      
      return "main";
   }
   
   @PostMapping("/getServiceKey")
   public ResponseEntity<?> getServiceKey(){
      /* ResponseEntity : @ResponseBody + 응답 상태 코드
       * 
       *  - HTTP 응답을 표현할 수 있는 객체
       *  - 비동기 응답 서비스(RESTful API)에서 유용하게 사용
       * 
       *  @ResponseBody만 하면 항상 200번 즉, ok가 뜬다.
       *  그래서 응답 상태 코드로 500번이 나올 경우나 다른 경우도 나올 수 있게끔.
       *  제어한다.
       *  
       *  ResponseEntity<?> -> ?는 아무거나 들어갈 수 있다는 뜻.
       * 
       * 
       * */
      
      try {
         
         return new ResponseEntity<String>(serviceKey, HttpStatus.OK);
         
      }catch (Exception e){
         
         return new ResponseEntity<String>("에러", HttpStatus.INTERNAL_SERVER_ERROR);
         
      }
      
   }
   

}
