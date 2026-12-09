package com.example.stocktake.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StocktakeApiIntegrationTest {

    private static final String VALID_BODY = """
            {
              "items": [
                {"itemCode": "BIN-001", "countedQuantity": 95},
                {"itemCode": "BIN-002", "countedQuantity": 46},
                {"itemCode": "BIN-003", "countedQuantity": 0}
              ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    private ResultActions postJson(String json) throws Exception {
        return mockMvc.perform(post("/api/stocktake")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void returnsSeedInventory() throws Exception {
        mockMvc.perform(get("/api/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.areaName").value("器具暂存区"))
                .andExpect(jsonPath("$.items", hasSize(3)))
                .andExpect(jsonPath("$.items[0].itemCode").value("BIN-001"))
                .andExpect(jsonPath("$.items[0].itemName").value("小型周转箱"))
                .andExpect(jsonPath("$.items[0].systemQuantity").value(100))
                .andExpect(jsonPath("$.items[1].itemCode").value("BIN-002"))
                .andExpect(jsonPath("$.items[1].itemName").value("标准托盘"))
                .andExpect(jsonPath("$.items[1].systemQuantity").value(40))
                .andExpect(jsonPath("$.items[2].itemCode").value("BIN-003"))
                .andExpect(jsonPath("$.items[2].itemName").value("可折叠容器"))
                .andExpect(jsonPath("$.items[2].systemQuantity").value(0));
    }

    @Test
    void acceptsValidStocktakeAndReturnsDifferences() throws Exception {
        postJson(VALID_BODY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.areaName").value("器具暂存区"))
                .andExpect(jsonPath("$.results", hasSize(3)))
                .andExpect(jsonPath("$.results[0].itemCode").value("BIN-001"))
                .andExpect(jsonPath("$.results[0].systemQuantity").value(100))
                .andExpect(jsonPath("$.results[0].countedQuantity").value(95))
                .andExpect(jsonPath("$.results[0].difference").value(-5))
                .andExpect(jsonPath("$.results[0].result").value("SHORTAGE"))
                .andExpect(jsonPath("$.results[0].resultLabel").value("盘亏"))
                .andExpect(jsonPath("$.results[1].difference").value(6))
                .andExpect(jsonPath("$.results[1].result").value("SURPLUS"))
                .andExpect(jsonPath("$.results[1].resultLabel").value("盘盈"))
                .andExpect(jsonPath("$.results[2].countedQuantity").value(0))
                .andExpect(jsonPath("$.results[2].difference").value(0))
                .andExpect(jsonPath("$.results[2].result").value("MATCH"))
                .andExpect(jsonPath("$.results[2].resultLabel").value("一致"));
    }

    @Test
    void rejectsMissingItemEvenWhenSystemQuantityIsZero() throws Exception {
        String body = """
                {
                  "items": [
                    {"itemCode": "BIN-001", "countedQuantity": 95},
                    {"itemCode": "BIN-002", "countedQuantity": 46}
                  ]
                }
                """;

        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].itemCode").value("BIN-003"))
                .andExpect(jsonPath("$.errors[0].message").value("未填写实盘数量"));
    }

    @Test
    void rejectsNullCountedQuantity() throws Exception {
        String body = """
                {
                  "items": [
                    {"itemCode": "BIN-001", "countedQuantity": null},
                    {"itemCode": "BIN-002", "countedQuantity": 46},
                    {"itemCode": "BIN-003", "countedQuantity": 0}
                  ]
                }
                """;

        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].itemCode").value("BIN-001"))
                .andExpect(jsonPath("$.errors[0].message").value("未填写实盘数量"));
    }

    @Test
    void rejectsNegativeCountedQuantity() throws Exception {
        String body = """
                {
                  "items": [
                    {"itemCode": "BIN-001", "countedQuantity": 95},
                    {"itemCode": "BIN-002", "countedQuantity": -1},
                    {"itemCode": "BIN-003", "countedQuantity": 0}
                  ]
                }
                """;

        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].itemCode").value("BIN-002"))
                .andExpect(jsonPath("$.errors[0].message").value("实盘数量不能为负数"));
    }

    @Test
    void rejectsNonIntegerCountedQuantity() throws Exception {
        String body = """
                {
                  "items": [
                    {"itemCode": "BIN-001", "countedQuantity": 95},
                    {"itemCode": "BIN-002", "countedQuantity": 46.5},
                    {"itemCode": "BIN-003", "countedQuantity": 0}
                  ]
                }
                """;

        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_FORMAT"))
                .andExpect(jsonPath("$.message", containsString("整数")));
    }

    @Test
    void rejectsNonNumericCountedQuantity() throws Exception {
        String body = """
                {
                  "items": [
                    {"itemCode": "BIN-001", "countedQuantity": 95},
                    {"itemCode": "BIN-002", "countedQuantity": "abc"},
                    {"itemCode": "BIN-003", "countedQuantity": 0}
                  ]
                }
                """;

        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_FORMAT"))
                .andExpect(jsonPath("$.message", containsString("整数")));
    }

    @Test
    void rejectsStringEncodedCountedQuantity() throws Exception {
        String body = """
                {
                  "items": [
                    {"itemCode": "BIN-001", "countedQuantity": 95},
                    {"itemCode": "BIN-002", "countedQuantity": "09"},
                    {"itemCode": "BIN-003", "countedQuantity": 0}
                  ]
                }
                """;

        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_FORMAT"))
                .andExpect(jsonPath("$.message", containsString("整数")));
    }

    @Test
    void rejectsUnknownItemCode() throws Exception {
        String body = """
                {
                  "items": [
                    {"itemCode": "BIN-001", "countedQuantity": 95},
                    {"itemCode": "BIN-002", "countedQuantity": 46},
                    {"itemCode": "BIN-003", "countedQuantity": 0},
                    {"itemCode": "BIN-999", "countedQuantity": 1}
                  ]
                }
                """;

        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].itemCode").value("BIN-999"))
                .andExpect(jsonPath("$.errors[0].message").value("器具编号不存在"));
    }

    @Test
    void rejectsDuplicateItemCode() throws Exception {
        String body = """
                {
                  "items": [
                    {"itemCode": "BIN-001", "countedQuantity": 95},
                    {"itemCode": "BIN-001", "countedQuantity": 96},
                    {"itemCode": "BIN-002", "countedQuantity": 46},
                    {"itemCode": "BIN-003", "countedQuantity": 0}
                  ]
                }
                """;

        postJson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].itemCode").value("BIN-001"))
                .andExpect(jsonPath("$.errors[0].message").value("器具编号重复"));
    }

    @Test
    void rejectsEmptyItems() throws Exception {
        postJson("{\"items\": []}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].message").value("盘点数据不能为空"));
    }

    @Test
    void rejectsMissingBody() throws Exception {
        mockMvc.perform(post("/api/stocktake").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].message").value("盘点数据不能为空"));
    }
}
