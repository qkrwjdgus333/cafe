package com.cafe.cafe.controller.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.cafe.cafe.config.JacksonConfig;
import com.cafe.cafe.exception.BusinessException;
import com.cafe.cafe.exception.ErrorCode;
import com.cafe.cafe.service.SettlementService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SettlementController.class)
@Import(JacksonConfig.class)
class SettlementErrorTest {

        private static final String URL = "/api/settlements";
        // data.sql의 아메리카노 ID. 서비스는 가짜라서 실제 존재 여부는 상관없다.
        private static final String MENU_ID = "01a1dc74-bb00-7000-8000-000000000011";

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private SettlementService settlementService;

        @Test
        @DisplayName("서비스가 미래 날짜 예외를 던지면 400과 FUTURE_DATE_NOT_ALLOWED를 내려준다")
        void futureDateIsBadRequest() throws Exception {
                // given
                String requestBody = settlementRequest("2099-01-01", 3);
                given(settlementService.settle(any()))
                        .willThrow(new BusinessException(ErrorCode.FUTURE_DATE_NOT_ALLOWED));

                // when
                ResultActions result = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

                // then
                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.code").value("FUTURE_DATE_NOT_ALLOWED"))
                        .andExpect(jsonPath("$.message").value("미래 날짜로는 정산할 수 없습니다"));
        }

        @Test
        @DisplayName("서비스가 이미 정산 예외를 던지면 409와 ALREADY_SETTLED를 내려준다")
        void alreadySettledIsConflict() throws Exception {
                // give
                String requestBody = settlementRequest("2026-11-03", 3);
                given(settlementService.settle(any()))
                        .willThrow(new BusinessException(ErrorCode.ALREADY_SETTLED));

                // when
                ResultActions result = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

                // then
                result.andExpect(status().isConflict())
                        .andExpect(jsonPath("$.code").value("ALREADY_SETTLED"))
                        .andExpect(jsonPath("$.message").value("이미 정산된 날짜입니다"));
        }

        @Test
        @DisplayName("달력에 없는 날짜(2026-02-30)는 400 INVALID_DATE이고 서비스까지 도달하지 않는다")
        void nonExistentDateIsInvalidDate() throws Exception {
                // given
                String requestBody = settlementRequest("2026-02-30", 3);

                // when
                ResultActions result = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

                // then
                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.code").value("INVALID_DATE"))
                        .andExpect(jsonPath("$.message").value("날짜 형식이 올바르지 않습니다 (yyyy-MM-dd)"));
                then(settlementService).shouldHaveNoInteractions();
        }

        @Test
        @DisplayName("슬래시 구분 날짜(2026/11/03)는 400 INVALID_DATE이다")
        void slashDateFormatIsInvalidDate() throws Exception {
                // given
                String requestBody = settlementRequest("2026/11/03", 3);

                // when
                ResultActions result = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

                // then
                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.code").value("INVALID_DATE"));
        }

        @Test
        @DisplayName("수량이 9999를 넘으면 400 INVALID_REQUEST이고 메시지에 필드 경로가 담긴다")
        void quantityOverMaxIsInvalidRequest() throws Exception {
                // given
                String requestBody = settlementRequest("2026-11-03", 10000);

                // when
                ResultActions result = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

                // then
                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                        .andExpect(jsonPath("$.message").value(containsString("items[0].quantity")));
        }

        @Test
        @DisplayName("예상치 못한 예외는 500 INTERNAL_ERROR로 내려주고 내부 메시지를 노출하지 않는다")
        void unexpectedExceptionHidesInternalMessage() throws Exception {
                // given
                String requestBody = settlementRequest("2026-11-03", 3);
                given(settlementService.settle(any()))
                        .willThrow(new RuntimeException("Duplicate entry '2026-11-03' for key 'settlement.settlement_date'"));

                // when
                ResultActions result = mockMvc.perform(post(URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody));

                // then
                result.andExpect(status().isInternalServerError())
                        .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                        .andExpect(jsonPath("$.message").value("서버 오류가 발생했습니다"))
                        .andExpect(content().string(not(containsString("Duplicate entry"))));
        }

        @Test
        @DisplayName("POST만 있는 주소에 GET을 보내면 500이 아니라 스프링 기본 405이다")
        void getOnPostOnlyUrlIsMethodNotAllowed() throws Exception {
                // given

                // when
                ResultActions result = mockMvc.perform(get(URL));

                // then
                result.andExpect(status().isMethodNotAllowed())
                        .andExpect(content().string(not(containsString("INTERNAL_ERROR"))));
        }

        private String settlementRequest(String date, int quantity) {
                return """
                {
                  "settlementDate": "%s",
                  "takeout": false,
                  "items": [
                    { "menuId": "%s", "quantity": %d }
                  ]
                }
                """.formatted(date, MENU_ID, quantity);
        }
}