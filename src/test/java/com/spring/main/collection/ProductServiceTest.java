package com.spring.main.collection;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ProductService의 Spring 통합 테스트
 *
 * @SpringBootTest를 사용하여 Spring 컨텍스트를 로드하고
 * 의존성 주입을 통해 서비스를 테스트합니다.
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductServiceTest {

    // Spring 의존성 주입
    @Autowired
    private ProductService productService;

    // 테스트용 샘플 데이터
    private Product sampleProduct;

    /**
     * 각 테스트 전에 서비스 상태를 초기화합니다.
     */
    @BeforeEach
    void setUp() {
        // 저장소 초기화
        productService.clearAll();

        // 테스트용 샘플 상품 생성
        sampleProduct = new Product("P001", "노트북", 1500000, "전자제품", 10);
    }

    // ========================================
    // 상품 추가 테스트
    // ========================================
    @Nested
    @DisplayName("상품 추가 기능 테스트")
    class AddProductTests {

        @Test
        @DisplayName("단일 상품 추가 성공")
        void addProduct_WithValidProduct_ShouldSucceed() {
            // When: 상품 추가
            Product added = productService.addProduct(sampleProduct);

            // Then: 추가된 상품 검증
            assertNotNull(added, "추가된 상품이 null이면 안됩니다");
            assertEquals(sampleProduct.getId(), added.getId(), "ID가 일치해야 합니다");
            assertEquals(1, productService.getTotalProductCount(), "총 상품 수가 1이어야 합니다");
        }

        @Test
        @DisplayName("중복 상품 추가 시 예외 발생")
        void addProduct_WithDuplicateId_ShouldThrowException() {
            // Given: 이미 상품이 추가된 상태
            productService.addProduct(sampleProduct);

            // When & Then: 같은 ID로 추가 시도
            assertThrows(IllegalStateException.class, () -> {
                productService.addProduct(sampleProduct);
            }, "중복 ID 추가 시 IllegalStateException이 발생해야 합니다");
        }

        @Test
        @DisplayName("null 상품 추가 시 예외 발생")
        void addProduct_WithNull_ShouldThrowException() {
            // When & Then: null 추가 시도
            assertThrows(IllegalArgumentException.class, () -> {
                productService.addProduct(null);
            }, "null 상품 추가 시 IllegalArgumentException이 발생해야 합니다");
        }

        @Test
        @DisplayName("여러 상품 일괄 추가")
        void addProducts_WithMultipleProducts_ShouldAddAll() {
            // Given: 여러 상품
            List<Product> products = Arrays.asList(
                    new Product("P001", "노트북", 1500000, "전자제품", 10),
                    new Product("P002", "마우스", 35000, "전자제품", 50),
                    new Product("P003", "책상", 250000, "가구", 5)
            );

            // When: 일괄 추가
            List<Product> added = productService.addProducts(products);

            // Then: 모든 상품이 추가되었는지 검증
            assertEquals(3, added.size(), "3개 상품이 모두 추가되어야 합니다");
            assertEquals(3, productService.getTotalProductCount(), "총 상품 수가 3이어야 합니다");
        }

        @Test
        @DisplayName("빈 리스트 추가 시 빈 결과 반환")
        void addProducts_WithEmptyList_ShouldReturnEmpty() {
            // When: 빈 리스트 추가
            List<Product> result = productService.addProducts(Collections.emptyList());

            // Then: 빈 리스트 반환 검증
            assertTrue(result.isEmpty(), "빈 리스트를 반환해야 합니다");
            assertEquals(0, productService.getTotalProductCount(), "상품 수는 0이어야 합니다");
        }
    }

    // ========================================
    // 상품 조회 테스트
    // ========================================
    @Nested
    @DisplayName("상품 조회 기능 테스트")
    class FindProductTests {

        @BeforeEach
        void addSampleProducts() {
            // 테스트용 샘플 데이터 추가
            productService.addProducts(Arrays.asList(
                    new Product("P001", "노트북", 1500000, "전자제품", 10),
                    new Product("P002", "마우스", 35000, "전자제품", 50),
                    new Product("P003", "책상", 250000, "가구", 5),
                    new Product("P004", "의자", 180000, "가구", 3),
                    new Product("P005", "키보드", 89000, "전자제품", 30)
            ));
        }

        @Test
        @DisplayName("ID로 상품 조회 - 존재하는 상품")
        void findById_WhenExists_ShouldReturnProduct() {
            // When: ID로 조회
            Optional<Product> result = productService.findById("P001");

            // Then: 상품이 존재하는지 검증
            assertTrue(result.isPresent(), "상품이 존재해야 합니다");
            assertEquals("노트북", result.get().getName(), "상품명이 노트북이어야 합니다");
        }

        @Test
        @DisplayName("ID로 상품 조회 - 존재하지 않는 상품")
        void findById_WhenNotExists_ShouldReturnEmpty() {
            // When: 존재하지 않는 ID로 조회
            Optional<Product> result = productService.findById("P999");

            // Then: 빈 Optional 반환 검증
            assertTrue(result.isEmpty(), "존재하지 않는 상품은 빈 Optional을 반환해야 합니다");
        }

        @Test
        @DisplayName("모든 상품 조회")
        void findAll_ShouldReturnAllProducts() {
            // When: 모든 상품 조회
            List<Product> all = productService.findAll();

            // Then: 모든 상품이 반환되는지 검증
            assertEquals(5, all.size(), "5개의 상품이 모두 반환되어야 합니다");
        }

        @Test
        @DisplayName("카테고리별 상품 조회")
        void findByCategory_ShouldReturnCorrectProducts() {
            // When: 전자제품 카테고리 조회
            List<Product> electronics = productService.findByCategory("전자제품");

            // Then: 해당 카테고리 상품만 반환되는지 검증
            assertEquals(3, electronics.size(), "전자제품은 3개여야 합니다");
            assertTrue(electronics.stream().allMatch(p -> "전자제품".equals(p.getCategory())),
                    "모든 상품이 전자제품 카테고리여야 합니다");
        }

        @Test
        @DisplayName("가격 범위로 상품 검색")
        void findByPriceRange_ShouldReturnProductsInRange() {
            // When: 50,000 ~ 300,000 가격대 검색
            List<Product> products = productService.findByPriceRange(50000, 300000);

            // Then: 해당 가격대 상품만 반환되는지 검증
            assertEquals(3, products.size(), "가격 범위 내 상품이 3개여야 합니다");
            assertTrue(products.stream().allMatch(p ->
                            p.getPrice() >= 50000 && p.getPrice() <= 300000),
                    "모든 상품이 가격 범위 내에 있어야 합니다");

            // 가격순 정렬 확인
            assertEquals("키보드", products.get(0).getName(), "가장 저렴한 상품이 첫 번째여야 합니다");
        }

        @Test
        @DisplayName("재고 부족 상품 조회")
        void findLowStockProducts_ShouldReturnLowStockItems() {
            // When: 재고가 10개 이하인 상품 조회
            List<Product> lowStock = productService.findLowStockProducts(10);

            // Then: 재고 부족 상품이 반환되는지 검증
            assertEquals(3, lowStock.size(), "재고 10개 이하인 상품이 3개여야 합니다");

            // 재고 적은 순 정렬 확인
            assertTrue(lowStock.get(0).getStock() <= lowStock.get(1).getStock(),
                    "재고 적은 순으로 정렬되어야 합니다");
        }

        @Test
        @DisplayName("상품명 검색 (부분 일치)")
        void searchByName_ShouldFindPartialMatches() {
            // When: "보" 키워드로 검색
            List<Product> results = productService.searchByName("보");

            // Then: 키보드만 검색되는지 확인
            assertEquals(1, results.size(), "키보드 1개가 검색되어야 합니다");
            assertEquals("키보드", results.get(0).getName());

            // When: 대소문자 무시 검색
            productService.addProduct(new Product("P006", "LAPTOP", 2000000, "전자제품", 5));
            List<Product> laptopResults = productService.searchByName("laptop");
            assertEquals(1, laptopResults.size(), "대소문자 무시하고 검색되어야 합니다");
        }

        @Test
        @DisplayName("가장 비싼 상품 N개 조회")
        void getTopExpensiveProducts_ShouldReturnMostExpensive() {
            // When: 가장 비싼 상품 3개 조회
            List<Product> topProducts = productService.getTopExpensiveProducts(3);

            // Then: 가격 내림차순으로 정렬되었는지 검증
            assertEquals(3, topProducts.size(), "3개의 상품이 반환되어야 합니다");
            assertEquals("노트북", topProducts.get(0).getName(), "가장 비싼 상품은 노트북이어야 합니다");
            assertTrue(topProducts.get(0).getPrice() > topProducts.get(1).getPrice(),
                    "가격 내림차순으로 정렬되어야 합니다");
        }
    }

    // ========================================
    // 상품 수정 및 삭제 테스트
    // ========================================
    @Nested
    @DisplayName("상품 수정/삭제 기능 테스트")
    class UpdateDeleteTests {

        @BeforeEach
        void addSampleProduct() {
            productService.addProduct(sampleProduct);
        }

        @Test
        @DisplayName("상품 정보 수정")
        void updateProduct_ShouldUpdateCorrectly() {
            // Given: 수정할 상품 정보
            Product updated = new Product("P001", "게이밍 노트북", 2500000, "전자제품", 5);

            // When: 상품 수정
            Product result = productService.updateProduct(updated);

            // Then: 수정 결과 검증
            assertEquals("게이밍 노트북", result.getName(), "상품명이 수정되어야 합니다");
            assertEquals(2500000, result.getPrice(), "가격이 수정되어야 합니다");

            // 저장소에서도 수정되었는지 확인
            Optional<Product> fromRepo = productService.findById("P001");
            assertTrue(fromRepo.isPresent());
            assertEquals("게이밍 노트북", fromRepo.get().getName());
        }

        @Test
        @DisplayName("존재하지 않는 상품 수정 시 예외 발생")
        void updateProduct_WhenNotExists_ShouldThrowException() {
            // Given: 존재하지 않는 상품
            Product nonExistent = new Product("P999", "없는상품", 0, "없음", 0);

            // When & Then: 수정 시도
            assertThrows(NoSuchElementException.class, () -> {
                productService.updateProduct(nonExistent);
            }, "존재하지 않는 상품 수정 시 예외가 발생해야 합니다");
        }

        @Test
        @DisplayName("상품 삭제")
        void deleteProduct_ShouldRemoveProduct() {
            // When: 상품 삭제
            boolean deleted = productService.deleteProduct("P001");

            // Then: 삭제 결과 검증
            assertTrue(deleted, "삭제가 성공해야 합니다");
            assertEquals(0, productService.getTotalProductCount(), "상품 수가 0이어야 합니다");
            assertTrue(productService.findById("P001").isEmpty(), "삭제된 상품을 조회할 수 없어야 합니다");
        }

        @Test
        @DisplayName("존재하지 않는 상품 삭제 시 false 반환")
        void deleteProduct_WhenNotExists_ShouldReturnFalse() {
            // When: 존재하지 않는 상품 삭제
            boolean result = productService.deleteProduct("P999");

            // Then: false 반환 검증
            assertFalse(result, "존재하지 않는 상품 삭제는 false를 반환해야 합니다");
        }

        @Test
        @DisplayName("재고 감소")
        void decreaseStock_ShouldDecreaseCorrectly() {
            // When: 재고 3개 감소
            Product result = productService.decreaseStock("P001", 3);

            // Then: 재고가 감소되었는지 검증
            assertEquals(7, result.getStock(), "재고가 10에서 7로 감소해야 합니다");
        }

        @Test
        @DisplayName("재고 부족 시 예외 발생")
        void decreaseStock_WhenInsufficientStock_ShouldThrowException() {
            // When & Then: 재고보다 많은 수량 감소 시도
            assertThrows(IllegalStateException.class, () -> {
                productService.decreaseStock("P001", 100);
            }, "재고 부족 시 IllegalStateException이 발생해야 합니다");
        }
    }

    // ========================================
    // 통계 및 집계 테스트
    // ========================================
    @Nested
    @DisplayName("통계 및 집계 기능 테스트")
    class StatisticsTests {

        @BeforeEach
        void addSampleProducts() {
            productService.addProducts(Arrays.asList(
                    new Product("P001", "노트북", 1500000, "전자제품", 10),
                    new Product("P002", "마우스", 35000, "전자제품", 50),
                    new Product("P003", "책상", 250000, "가구", 5),
                    new Product("P004", "의자", 180000, "가구", 3)
            ));
        }

        @Test
        @DisplayName("카테고리별 상품 수 통계")
        void getProductCountByCategory_ShouldReturnCorrectCounts() {
            // When: 카테고리별 상품 수 조회
            Map<String, Long> counts = productService.getProductCountByCategory();

            // Then: 통계 검증
            assertEquals(2, counts.size(), "2개의 카테고리가 있어야 합니다");
            assertEquals(2L, counts.get("전자제품"), "전자제품은 2개여야 합니다");
            assertEquals(2L, counts.get("가구"), "가구는 2개여야 합니다");

            // TreeMap이므로 키가 정렬되어 있어야 함
            List<String> keys = new ArrayList<>(counts.keySet());
            assertEquals("가구", keys.get(0), "TreeMap이므로 가구가 먼저 나와야 합니다");
        }

        @Test
        @DisplayName("카테고리별 평균 가격")
        void getAveragePriceByCategory_ShouldCalculateCorrectly() {
            // When: 카테고리별 평균 가격 조회
            Map<String, Double> avgPrices = productService.getAveragePriceByCategory();

            // Then: 평균 가격 검증
            // 전자제품: (1500000 + 35000) / 2 = 767500
            assertEquals(767500.0, avgPrices.get("전자제품"), 0.01,
                    "전자제품 평균 가격이 올바르게 계산되어야 합니다");

            // 가구: (250000 + 180000) / 2 = 215000
            assertEquals(215000.0, avgPrices.get("가구"), 0.01,
                    "가구 평균 가격이 올바르게 계산되어야 합니다");
        }

        @Test
        @DisplayName("전체 재고 가치 계산")
        void getTotalInventoryValue_ShouldCalculateCorrectly() {
            // When: 전체 재고 가치 계산
            double totalValue = productService.getTotalInventoryValue();

            // Then: 계산 검증
            // P001: 1500000 * 10 = 15000000
            // P002: 35000 * 50 = 1750000
            // P003: 250000 * 5 = 1250000
            // P004: 180000 * 3 = 540000
            // 합계: 18540000
            assertEquals(18540000.0, totalValue, 0.01,
                    "전체 재고 가치가 올바르게 계산되어야 합니다");
        }

        @Test
        @DisplayName("만료 상품 제거 (Iterator 사용)")
        void removeExpiredProducts_ShouldRemoveZeroStockItems() {
            // Given: 재고가 0인 상품 추가
            productService.addProduct(new Product("P005", "단종품", 10000, "기타", 0));

            // When: 만료 상품 제거
            int removedCount = productService.removeExpiredProducts();

            // Then: 제거 결과 검증
            assertEquals(1, removedCount, "1개의 상품이 제거되어야 합니다");
            assertEquals(4, productService.getTotalProductCount(), "총 상품 수가 4여야 합니다");
            assertTrue(productService.findById("P005").isEmpty(), "제거된 상품을 조회할 수 없어야 합니다");
        }
    }
}
