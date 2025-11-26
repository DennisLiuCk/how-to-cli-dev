package com.example.store.service;

import com.example.store.domain.dto.request.CreateStoreRequest;
import com.example.store.domain.dto.request.UpdateStoreRequest;
import com.example.store.domain.dto.request.UpdateStoreStatusRequest;
import com.example.store.domain.dto.response.StoreResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 店家服務介面
 */
public interface StoreService {

    /**
     * 建立新店家
     *
     * @param request 建立店家請求
     * @return 店家回應
     */
    StoreResponse createStore(CreateStoreRequest request);

    /**
     * 根據 ID 取得店家
     *
     * @param storeId 店家 ID
     * @return 店家回應
     */
    StoreResponse getStoreById(Long storeId);

    /**
     * 取得店家列表 (分頁)
     *
     * @param pageable 分頁參數
     * @return 店家分頁結果
     */
    Page<StoreResponse> getStores(Pageable pageable);

    /**
     * 根據擁有者 ID 取得店家列表
     *
     * @param ownerId 擁有者 ID
     * @return 店家列表
     */
    List<StoreResponse> getStoresByOwnerId(Long ownerId);

    /**
     * 更新店家資訊
     *
     * @param storeId 店家 ID
     * @param request 更新店家請求
     * @return 更新後的店家
     */
    StoreResponse updateStore(Long storeId, UpdateStoreRequest request);

    /**
     * 更新店家狀態
     *
     * @param storeId 店家 ID
     * @param request 更新狀態請求
     * @return 更新後的店家
     */
    StoreResponse updateStoreStatus(Long storeId, UpdateStoreStatusRequest request);

    /**
     * 關閉店家
     *
     * @param storeId 店家 ID
     */
    void closeStore(Long storeId);
}
