package com.example.stocktake.service;

import com.example.stocktake.domain.InventoryItem;
import com.example.stocktake.domain.InventoryItemRepository;
import com.example.stocktake.domain.StorageArea;
import com.example.stocktake.domain.StocktakeOutcome;
import com.example.stocktake.web.dto.ApiErrorResponse.ItemError;
import com.example.stocktake.web.dto.StocktakeRequest;
import com.example.stocktake.web.dto.StocktakeResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StocktakeServiceTest {

    private final InventoryItemRepository inventoryItemRepository = mock(InventoryItemRepository.class);

    private StocktakeService service;

    @BeforeEach
    void setUp() {
        StorageArea area = new StorageArea("器具暂存区");
        when(inventoryItemRepository.findAllWithArea()).thenReturn(List.of(
                new InventoryItem(area, "BIN-001", "小型周转箱", 100),
                new InventoryItem(area, "BIN-002", "标准托盘", 40),
                new InventoryItem(area, "BIN-003", "可折叠容器", 0)));
        service = new StocktakeService(new InventoryService(inventoryItemRepository));
    }

    private static StocktakeRequest request(Integer bin1, Integer bin2, Integer bin3) {
        return new StocktakeRequest(List.of(
                new StocktakeRequest.Line("BIN-001", bin1),
                new StocktakeRequest.Line("BIN-002", bin2),
                new StocktakeRequest.Line("BIN-003", bin3)));
    }

    @Test
    void computesShortageSurplusAndMatch() {
        StocktakeResponse response = service.submit(request(95, 46, 0));

        assertThat(response.areaName()).isEqualTo("器具暂存区");
        assertThat(response.results()).hasSize(3);

        StocktakeResponse.Result shortage = response.results().get(0);
        assertThat(shortage.itemCode()).isEqualTo("BIN-001");
        assertThat(shortage.itemName()).isEqualTo("小型周转箱");
        assertThat(shortage.systemQuantity()).isEqualTo(100);
        assertThat(shortage.countedQuantity()).isEqualTo(95);
        assertThat(shortage.difference()).isEqualTo(-5);
        assertThat(shortage.result()).isEqualTo(StocktakeOutcome.SHORTAGE);
        assertThat(shortage.resultLabel()).isEqualTo("盘亏");

        StocktakeResponse.Result surplus = response.results().get(1);
        assertThat(surplus.systemQuantity()).isEqualTo(40);
        assertThat(surplus.difference()).isEqualTo(6);
        assertThat(surplus.result()).isEqualTo(StocktakeOutcome.SURPLUS);
        assertThat(surplus.resultLabel()).isEqualTo("盘盈");

        StocktakeResponse.Result match = response.results().get(2);
        assertThat(match.systemQuantity()).isZero();
        assertThat(match.countedQuantity()).isZero();
        assertThat(match.difference()).isZero();
        assertThat(match.result()).isEqualTo(StocktakeOutcome.MATCH);
        assertThat(match.resultLabel()).isEqualTo("一致");
    }

    @Test
    void acceptsZeroAsValidCountedQuantity() {
        StocktakeResponse response = service.submit(request(0, 0, 0));

        assertThat(response.results()).hasSize(3);
        assertThat(response.results().get(0).difference()).isEqualTo(-100);
        assertThat(response.results().get(2).difference()).isZero();
        assertThat(response.results().get(2).result()).isEqualTo(StocktakeOutcome.MATCH);
    }

    @Test
    void rejectsMissingCountedQuantity() {
        StocktakeRequest request = new StocktakeRequest(List.of(
                new StocktakeRequest.Line("BIN-001", 95),
                new StocktakeRequest.Line("BIN-002", 46)));

        assertThatThrownBy(() -> service.submit(request))
                .isInstanceOf(StocktakeValidationException.class)
                .satisfies(ex -> {
                    List<ItemError> errors = ((StocktakeValidationException) ex).getErrors();
                    assertThat(errors).extracting(ItemError::itemCode).containsExactly("BIN-003");
                    assertThat(errors).extracting(ItemError::message).containsExactly("未填写实盘数量");
                });
    }

    @Test
    void treatsNullCountedQuantityAsNotFilledEvenWhenSystemQuantityIsZero() {
        StocktakeRequest request = request(95, 46, null);

        assertThatThrownBy(() -> service.submit(request))
                .isInstanceOf(StocktakeValidationException.class)
                .satisfies(ex -> {
                    List<ItemError> errors = ((StocktakeValidationException) ex).getErrors();
                    assertThat(errors).extracting(ItemError::itemCode).containsExactly("BIN-003");
                    assertThat(errors).extracting(ItemError::message).containsExactly("未填写实盘数量");
                });
    }

    @Test
    void aggregatesErrorsAcrossItems() {
        StocktakeRequest request = new StocktakeRequest(List.of(
                new StocktakeRequest.Line("BIN-001", -1),
                new StocktakeRequest.Line("BIN-002", null)));

        assertThatThrownBy(() -> service.submit(request))
                .isInstanceOf(StocktakeValidationException.class)
                .satisfies(ex -> {
                    List<ItemError> errors = ((StocktakeValidationException) ex).getErrors();
                    assertThat(errors).extracting(ItemError::itemCode)
                            .containsExactly("BIN-001", "BIN-002", "BIN-003");
                    assertThat(errors).extracting(ItemError::message).containsExactly(
                            "实盘数量不能为负数", "未填写实盘数量", "未填写实盘数量");
                });
    }

    @Test
    void rejectsUnknownItemCode() {
        StocktakeRequest request = new StocktakeRequest(List.of(
                new StocktakeRequest.Line("BIN-001", 95),
                new StocktakeRequest.Line("BIN-002", 46),
                new StocktakeRequest.Line("BIN-003", 0),
                new StocktakeRequest.Line("BIN-999", 1)));

        assertThatThrownBy(() -> service.submit(request))
                .isInstanceOf(StocktakeValidationException.class)
                .satisfies(ex -> {
                    List<ItemError> errors = ((StocktakeValidationException) ex).getErrors();
                    assertThat(errors).extracting(ItemError::itemCode).containsExactly("BIN-999");
                    assertThat(errors).extracting(ItemError::message).containsExactly("器具编号不存在");
                });
    }

    @Test
    void rejectsDuplicateItemCode() {
        StocktakeRequest request = new StocktakeRequest(List.of(
                new StocktakeRequest.Line("BIN-001", 95),
                new StocktakeRequest.Line("BIN-001", 96),
                new StocktakeRequest.Line("BIN-002", 46),
                new StocktakeRequest.Line("BIN-003", 0)));

        assertThatThrownBy(() -> service.submit(request))
                .isInstanceOf(StocktakeValidationException.class)
                .satisfies(ex -> {
                    List<ItemError> errors = ((StocktakeValidationException) ex).getErrors();
                    assertThat(errors).extracting(ItemError::itemCode).containsExactly("BIN-001");
                    assertThat(errors).extracting(ItemError::message).containsExactly("器具编号重复");
                });
    }

    @Test
    void rejectsEmptyRequest() {
        assertThatThrownBy(() -> service.submit(null))
                .isInstanceOf(StocktakeValidationException.class)
                .hasMessageContaining("盘点数据校验失败");

        assertThatThrownBy(() -> service.submit(new StocktakeRequest(List.of())))
                .isInstanceOf(StocktakeValidationException.class)
                .satisfies(ex -> assertThat(((StocktakeValidationException) ex).getErrors())
                        .extracting(ItemError::message).containsExactly("盘点数据不能为空"));
    }
}
