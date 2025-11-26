package com.example.store.controller;

import com.example.store.domain.dto.request.CreateStoreRequest;
import com.example.store.domain.dto.request.UpdateStoreRequest;
import com.example.store.domain.dto.request.UpdateStoreStatusRequest;
import com.example.store.domain.dto.response.StoreResponse;
import com.example.store.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 店家 REST API Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    /**
     * 建立新店家
     *
     * @param request 建立店家請求
     * @return 店家回應
     */
    @PostMapping
    public ResponseEntity<StoreResponse> createStore(
            @Valid @RequestBody CreateStoreRequest request) {

        log.info("Creating store for owner: {}", request.getOwnerId());

        StoreResponse response = storeService.createStore(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 根據 ID 取得店家
     *
     * @param storeId 店家 ID
     * @return 店家回應
     */
    @GetMapping("/{storeId}")
    public ResponseEntity<StoreResponse> getStore(@PathVariable Long storeId) {
        log.info("Getting store: {}", storeId);

        StoreResponse response = storeService.getStoreById(storeId);

        return ResponseEntity.ok(response);
    }

    /**
     * 取得店家列表 (分頁)
     *
     * @param pageable 分頁參數
     * @return 店家列表
     */
    @GetMapping
    public ResponseEntity<Page<StoreResponse>> getStores(Pageable pageable) {
        log.info("Getting stores, page: {}, size: {}", pageable.getPageNumber(), pageable.getPageSize());

        Page<StoreResponse> responses = storeService.getStores(pageable);

        return ResponseEntity.ok(responses);
    }

    /**
     * 根據擁有者 ID 取得店家列表
     *
     * @param ownerId 擁有者 ID
     * @return 店家列表
     */
    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<java.util.List<StoreResponse>> getStoresByOwner(
            @PathVariable Long ownerId) {

        log.info("Getting stores for owner: {}", ownerId);

        java.util.List<StoreResponse> responses = storeService.getStoresByOwnerId(ownerId);

        return ResponseEntity.ok(responses);
    }

    /**
     * 更新店家資訊
     *
     * @param storeId 店家 ID
     * @param request 更新店家請求
     * @return 更新後的店家
     */
    @PutMapping("/{storeId}")
    public ResponseEntity<StoreResponse> updateStore(
            @PathVariable Long storeId,
            @Valid @RequestBody UpdateStoreRequest request) {

        log.info("Updating store: {}", storeId);

        StoreResponse response = storeService.updateStore(storeId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * 更新店家狀態
     *
     * @param storeId 店家 ID
     * @param request 更新狀態請求
     * @return 更新後的店家
     */
    @PutMapping("/{storeId}/status")
    public ResponseEntity<StoreResponse> updateStoreStatus(
            @PathVariable Long storeId,
            @Valid @RequestBody UpdateStoreStatusRequest request) {

        log.info("Updating store {} status to {}", storeId, request.getStatus());

        StoreResponse response = storeService.updateStoreStatus(storeId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * 停用店家
     *
     * @param storeId 店家 ID
     * @return 無內容
     */
    @DeleteMapping("/{storeId}")
    public ResponseEntity<Void> closeStore(@PathVariable Long storeId) {
        log.info("Closing store: {}", storeId);

        storeService.closeStore(storeId);

        return ResponseEntity.noContent().build();
    }
}
