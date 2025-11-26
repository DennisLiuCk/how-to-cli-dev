package com.example.store.service.impl;

import com.example.store.domain.dto.request.CreateStoreRequest;
import com.example.store.domain.dto.request.UpdateStoreRequest;
import com.example.store.domain.dto.request.UpdateStoreStatusRequest;
import com.example.store.domain.dto.response.StoreResponse;
import com.example.store.domain.entity.Store;
import com.example.store.domain.entity.StoreStatus;
import com.example.store.exception.DuplicateStoreException;
import com.example.store.exception.InvalidStatusTransitionException;
import com.example.store.exception.StoreNotFoundException;
import com.example.store.repository.StoreRepository;
import com.example.store.service.StoreService;
import com.example.store.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 店家服務實作
 *
 * 注意事項：
 * - 所有修改操作都需要使用 @Transactional
 * - 狀態變更需遵循狀態機規則
 * - 例外統一由 GlobalExceptionHandler 處理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoreRepository storeRepository;
    private final UserService userService;

    @Override
    @Transactional
    public StoreResponse createStore(CreateStoreRequest request) {
        log.info("Creating store for owner: {}", request.getOwnerId());

        // 1. 驗證擁有者存在
        validateOwner(request.getOwnerId());

        // 2. 檢查是否已有同名店家
        checkDuplicateName(request.getName());

        // 3. 建立店家實體
        Store store = buildStore(request);

        // 4. 儲存店家
        Store savedStore = storeRepository.save(store);

        log.info("Store created successfully: {}", savedStore.getId());

        return StoreResponse.from(savedStore);
    }

    @Override
    @Transactional(readOnly = true)
    public StoreResponse getStoreById(Long storeId) {
        Store store = findStoreById(storeId);
        return StoreResponse.from(store);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StoreResponse> getStores(Pageable pageable) {
        return storeRepository.findByStatusNot(StoreStatus.CLOSED, pageable)
                .map(StoreResponse::from);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StoreResponse> getStoresByOwnerId(Long ownerId) {
        List<Store> stores = storeRepository.findByOwnerId(ownerId);

        return stores.stream()
                .map(StoreResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public StoreResponse updateStore(Long storeId, UpdateStoreRequest request) {
        Store store = findStoreById(storeId);

        // 檢查店家是否可以編輯
        if (store.getStatus() == StoreStatus.CLOSED) {
            throw new IllegalStateException("Cannot update a closed store");
        }

        // 更新欄位
        updateStoreFields(store, request);

        Store updatedStore = storeRepository.save(store);

        log.info("Store {} updated successfully", storeId);

        return StoreResponse.from(updatedStore);
    }

    @Override
    @Transactional
    public StoreResponse updateStoreStatus(Long storeId, UpdateStoreStatusRequest request) {
        Store store = findStoreById(storeId);

        // 驗證狀態轉換是否合法
        validateStatusTransition(store.getStatus(), request.getStatus());

        store.setStatus(request.getStatus());
        Store updatedStore = storeRepository.save(store);

        log.info("Store {} status updated to {}", storeId, request.getStatus());

        return StoreResponse.from(updatedStore);
    }

    @Override
    @Transactional
    public void closeStore(Long storeId) {
        Store store = findStoreById(storeId);

        if (store.getStatus() == StoreStatus.CLOSED) {
            log.warn("Store {} is already closed", storeId);
            return;
        }

        store.setStatus(StoreStatus.CLOSED);
        storeRepository.save(store);

        log.info("Store {} closed successfully", storeId);
    }

    // ==================== Private Methods ====================

    private Store findStoreById(Long storeId) {
        return storeRepository.findById(storeId)
                .orElseThrow(() -> new StoreNotFoundException("Store not found: " + storeId));
    }

    private void validateOwner(Long ownerId) {
        if (!userService.existsById(ownerId)) {
            throw new IllegalArgumentException("Owner not found: " + ownerId);
        }
    }

    private void checkDuplicateName(String name) {
        if (storeRepository.existsByName(name)) {
            throw new DuplicateStoreException("Store with name already exists: " + name);
        }
    }

    private Store buildStore(CreateStoreRequest request) {
        return Store.builder()
                .ownerId(request.getOwnerId())
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .status(StoreStatus.PENDING_REVIEW)
                .rating(BigDecimal.ZERO)
                .totalReviews(0)
                .openingTime(request.getOpeningTime())
                .closingTime(request.getClosingTime())
                .isFeatured(false)
                .build();
    }

    private void updateStoreFields(Store store, UpdateStoreRequest request) {
        if (request.getName() != null) {
            // 如果要改名，檢查是否重複
            if (!store.getName().equals(request.getName())) {
                checkDuplicateName(request.getName());
            }
            store.setName(request.getName());
        }
        if (request.getDescription() != null) {
            store.setDescription(request.getDescription());
        }
        if (request.getAddress() != null) {
            store.setAddress(request.getAddress());
        }
        if (request.getPhone() != null) {
            store.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            store.setEmail(request.getEmail());
        }
        if (request.getOpeningTime() != null) {
            store.setOpeningTime(request.getOpeningTime());
        }
        if (request.getClosingTime() != null) {
            store.setClosingTime(request.getClosingTime());
        }
    }

    private void validateStatusTransition(StoreStatus current, StoreStatus next) {
        // 狀態轉換規則
        // PENDING_REVIEW -> ACTIVE, CLOSED
        // ACTIVE -> SUSPENDED, CLOSED
        // SUSPENDED -> ACTIVE, CLOSED
        // CLOSED -> (不可轉換)

        if (current == StoreStatus.CLOSED) {
            throw new InvalidStatusTransitionException(
                    "Cannot change status of a closed store");
        }

        boolean validTransition = switch (current) {
            case PENDING_REVIEW -> next == StoreStatus.ACTIVE || next == StoreStatus.CLOSED;
            case ACTIVE -> next == StoreStatus.SUSPENDED || next == StoreStatus.CLOSED;
            case SUSPENDED -> next == StoreStatus.ACTIVE || next == StoreStatus.CLOSED;
            default -> false;
        };

        if (!validTransition) {
            throw new InvalidStatusTransitionException(
                    String.format("Invalid status transition: %s -> %s", current, next));
        }
    }
}
