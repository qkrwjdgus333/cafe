
package com.cafe.cafe.controller.page;
 
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
 
// HTML 화면을 돌려주는 컨트롤러 (JSON을 주는 @RestController와 구분)
@Controller
public class PageController {
 
    // 01 재고 현황 대시보드 → templates/dashboard.html
    @GetMapping("/")
    public String dashboard() {
        return "dashboard";
    }
 
    // 02 마감 정산 판매량 입력 → templates/settlement.html
    @GetMapping("/settlement")
    public String settlement() {
        return "settlement";
    }
 
    // 03 재고 차감 완료 및 부족 알림 → templates/settlement-result.html
    @GetMapping("/settlement/result")
    public String settlementResult() {
        return "settlement-result";
    }
 
    // 04 재료별 재고 → templates/ingredients.html
    @GetMapping("/ingredients")
    public String ingredients() {
        return "ingredients";
    }
}
 