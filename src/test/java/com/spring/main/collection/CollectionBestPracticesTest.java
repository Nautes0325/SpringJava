package com.spring.main.collection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CollectionBestPractices 클래스의 단위 테스트
 *
 * JUnit 5를 사용하여 Collection Framework의 다양한 사용법을 테스트합니다.
 * @Nested를 사용하여 테스트를 논리적으로 그룹화했습니다.
 */
class CollectionBestPracticesTest {

    // 테스트 대상 객체
    private CollectionBestPractices collectionBestPractices;

    // 테스트용 샘플 데이터
    private List<Product> sampleProducts;

    /**
     * 각 테스트 실행 전에 호출됩니다.
     * 테스트 환경을 초기화합니다.
     */
    @BeforeEach
    void setUp() {
        collectionBestPractices = new CollectionBestPractices();

        // 테스트용 샘플 상품 데이터 생성
        sampleProducts = new ArrayList<>();
        sampleProducts.add(new Product("P001", "노트북", 1500000, "전자제품", 10));
        sampleProducts.add(new Product("P002", "마우스", 35000, "전자제품", 50));
        sampleProducts.add(new Product("P003", "책상", 250000, "가구", 5));
        sampleProducts.add(new Product("P004", "의자", 180000, "가구", 0));  // 재고 없음
        sampleProducts.add(new Product("P005", "키보드", 89000, "전자제품", 30));
    }

    // ========================================
    // LIST 관련 테스트
    // ========================================
    @Nested
    @DisplayName("List 사용법 테스트")
    class ListTests {

        @Test
        @DisplayName("ArrayList 생성 및 요소 추가")
        void createArrayListExample_ShouldCreateListWithProducts() {
            // When: ArrayList 생성 메서드 호출
            List<Product> products = collectionBestPractices.createArrayListExample();

            // Then: 리스트가 올바르게 생성되었는지 검증
            assertNotNull(products, "리스트가 null이면 안됩니다");
            assertEquals(3, products.size(), "상품 3개가 있어야 합니다");
            assertEquals("노트북", products.get(0).getName(), "첫 번째 상품은 노트북이어야 합니다");
        }

        @Test
        @DisplayName("상품명으로 검색 - 존재하는 상품")
        void findProductByName_WhenProductExists_ShouldReturnProduct() {
            // When: 존재하는 상품명으로 검색
            Optional<Product> result = collectionBestPractices.findProductByName(sampleProducts, "마우스");

            // Then: Optional이 값을 포함하는지 검증
            assertTrue(result.isPresent(), "상품이 존재해야 합니다");
            assertEquals("P002", result.get().getId(), "ID가 P002여야 합니다");
            assertEquals(35000, result.get().getPrice(), "가격이 35000이어야 합니다");
        }

        @Test
        @DisplayName("상품명으로 검색 - 존재하지 않는 상품")
        void findProductByName_WhenProductNotExists_ShouldReturnEmpty() {
            // When: 존재하지 않는 상품명으로 검색
            Optional<Product> result = collectionBestPractices.findProductByName(sampleProducts, "태블릿");

            // Then: Optional이 비어있는지 검증
            assertTrue(result.isEmpty(), "존재하지 않는 상품은 빈 Optional을 반환해야 합니다");
        }

        @Test
        @DisplayName("가격순 정렬")
        void sortProductsByPrice_ShouldSortAscending() {
            // When: 가격순으로 정렬
            List<Product> sorted = collectionBestPractices.sortProductsByPrice(sampleProducts);

            // Then: 올바르게 정렬되었는지 검증
            assertEquals(5, sorted.size(), "모든 상품이 포함되어야 합니다");
            assertEquals("마우스", sorted.get(0).getName(), "가장 저렴한 상품이 첫 번째여야 합니다");
            assertEquals("노트북", sorted.get(4).getName(), "가장 비싼 상품이 마지막이어야 합니다");

            // 원본 리스트가 변경되지 않았는지 확인
            assertEquals("노트북", sampleProducts.get(0).getName(), "원본 리스트는 변경되지 않아야 합니다");
        }

        @Test
        @DisplayName("불변 리스트 생성")
        void getUnmodifiableList_ShouldReturnImmutableList() {
            // When: 불변 리스트 생성
            List<Product> unmodifiable = collectionBestPractices.getUnmodifiableList(sampleProducts);

            // Then: 수정 시도 시 예외가 발생하는지 검증
            assertThrows(UnsupportedOperationException.class, () -> {
                unmodifiable.add(new Product("P006", "모니터", 500000, "전자제품", 15));
            }, "불변 리스트에 요소 추가 시 예외가 발생해야 합니다");

            assertThrows(UnsupportedOperationException.class, () -> {
                unmodifiable.remove(0);
            }, "불변 리스트에서 요소 제거 시 예외가 발생해야 합니다");
        }
    }

    // ========================================
    // MAP 관련 테스트
    // ========================================
    @Nested
    @DisplayName("Map 사용법 테스트")
    class MapTests {

        @Test
        @DisplayName("List를 Map으로 변환")
        void createProductMap_ShouldConvertListToMap() {
            // When: List를 Map으로 변환
            Map<String, Product> productMap = collectionBestPractices.createProductMap(sampleProducts);

            // Then: Map이 올바르게 생성되었는지 검증
            assertEquals(5, productMap.size(), "모든 상품이 Map에 포함되어야 합니다");
            assertTrue(productMap.containsKey("P001"), "P001 키가 존재해야 합니다");
            assertEquals("노트북", productMap.get("P001").getName(), "P001의 값이 노트북이어야 합니다");
        }

        @Test
        @DisplayName("Stream을 사용한 Map 생성")
        void createProductMapWithStream_ShouldWorkSameAsTraditional() {
            // When: Stream을 사용하여 Map 생성
            Map<String, Product> streamMap = collectionBestPractices.createProductMapWithStream(sampleProducts);

            // Then: 기존 방법과 동일한 결과인지 검증
            Map<String, Product> traditionalMap = collectionBestPractices.createProductMap(sampleProducts);
            assertEquals(traditionalMap.size(), streamMap.size(), "두 Map의 크기가 같아야 합니다");
            assertEquals(traditionalMap.keySet(), streamMap.keySet(), "두 Map의 키 집합이 같아야 합니다");
        }

        @Test
        @DisplayName("카테고리별 그룹화")
        void groupProductsByCategory_ShouldGroupCorrectly() {
            // When: 카테고리별로 그룹화
            Map<String, List<Product>> grouped = collectionBestPractices.groupProductsByCategory(sampleProducts);

            // Then: 올바르게 그룹화되었는지 검증
            assertEquals(2, grouped.size(), "2개의 카테고리가 있어야 합니다");
            assertTrue(grouped.containsKey("전자제품"), "전자제품 카테고리가 있어야 합니다");
            assertTrue(grouped.containsKey("가구"), "가구 카테고리가 있어야 합니다");
            assertEquals(3, grouped.get("전자제품").size(), "전자제품은 3개여야 합니다");
            assertEquals(2, grouped.get("가구").size(), "가구는 2개여야 합니다");
        }

        @Test
        @DisplayName("Map의 getOrDefault 사용")
        void mapAdvancedOperations_GetOrDefault_ShouldReturnDefaultValue() {
            // Given: 빈 Map
            Map<String, Integer> countMap = new HashMap<>();

            // When & Then: 존재하지 않는 키에 대해 기본값 반환
            int count = countMap.getOrDefault("nonexistent", 100);
            assertEquals(100, count, "존재하지 않는 키는 기본값을 반환해야 합니다");

            // 존재하는 키에 대해 실제 값 반환
            countMap.put("apple", 5);
            count = countMap.getOrDefault("apple", 100);
            assertEquals(5, count, "존재하는 키는 실제 값을 반환해야 합니다");
        }

        @Test
        @DisplayName("Map의 merge 사용")
        void mapMerge_ShouldCombineValues() {
            // Given: Map 초기화
            Map<String, Integer> countMap = new HashMap<>();
            countMap.put("apple", 3);

            // When: merge로 값 업데이트
            countMap.merge("apple", 2, Integer::sum);
            countMap.merge("banana", 1, Integer::sum);

            // Then: 값이 올바르게 병합되었는지 검증
            assertEquals(5, countMap.get("apple"), "apple은 3+2=5여야 합니다");
            assertEquals(1, countMap.get("banana"), "banana는 새로 추가되어 1이어야 합니다");
        }
    }

    // ========================================
    // ITERATOR 관련 테스트
    // ========================================
    @Nested
    @DisplayName("Iterator 사용법 테스트")
    class IteratorTests {

        @Test
        @DisplayName("Iterator를 사용한 안전한 요소 제거")
        void removeOutOfStockProducts_ShouldRemoveZeroStockItems() {
            // Given: 재고가 0인 상품이 포함된 리스트
            // P004 (의자)의 재고가 0

            // When: 재고 없는 상품 제거
            List<Product> result = collectionBestPractices.removeOutOfStockProducts(sampleProducts);

            // Then: 재고 없는 상품이 제거되었는지 검증
            assertEquals(4, result.size(), "재고 있는 상품 4개만 남아야 합니다");
            assertFalse(result.stream().anyMatch(p -> p.getId().equals("P004")),
                    "P004 (재고 0)은 제거되어야 합니다");

            // 원본 리스트는 변경되지 않아야 함
            assertEquals(5, sampleProducts.size(), "원본 리스트는 변경되지 않아야 합니다");
        }

        @Test
        @DisplayName("Stream filter를 사용한 필터링")
        void filterInStockProducts_ShouldReturnOnlyInStock() {
            // When: Stream을 사용하여 재고 있는 상품만 필터링
            List<Product> inStock = collectionBestPractices.filterInStockProducts(sampleProducts);

            // Then: 재고 있는 상품만 반환되는지 검증
            assertEquals(4, inStock.size(), "재고 있는 상품 4개만 반환되어야 합니다");
            assertTrue(inStock.stream().allMatch(p -> p.getStock() > 0),
                    "모든 상품의 재고가 0보다 커야 합니다");
        }

        @Test
        @DisplayName("ConcurrentModificationException 회피")
        void iterator_ShouldAvoidConcurrentModificationException() {
            // Given: 수정 가능한 리스트
            List<Product> mutableList = new ArrayList<>(sampleProducts);

            // When & Then: Iterator를 사용하면 예외가 발생하지 않음
            assertDoesNotThrow(() -> {
                Iterator<Product> iterator = mutableList.iterator();
                while (iterator.hasNext()) {
                    Product product = iterator.next();
                    if (product.getStock() == 0) {
                        iterator.remove();  // 안전한 제거
                    }
                }
            }, "Iterator를 사용하면 ConcurrentModificationException이 발생하지 않습니다");

            assertEquals(4, mutableList.size(), "재고 없는 상품이 제거되어야 합니다");
        }
    }

    // ========================================
    // SET 관련 테스트
    // ========================================
    @Nested
    @DisplayName("Set 사용법 테스트")
    class SetTests {

        @Test
        @DisplayName("중복 없는 카테고리 추출")
        void getUniqueCategories_ShouldReturnDistinctCategories() {
            // When: 고유한 카테고리 추출
            Set<String> categories = collectionBestPractices.getUniqueCategories(sampleProducts);

            // Then: 중복 없이 카테고리가 추출되었는지 검증
            assertEquals(2, categories.size(), "고유한 카테고리는 2개여야 합니다");
            assertTrue(categories.contains("전자제품"), "전자제품이 포함되어야 합니다");
            assertTrue(categories.contains("가구"), "가구가 포함되어야 합니다");
        }
    }

    // ========================================
    // QUEUE 및 DEQUE 관련 테스트
    // ========================================
    @Nested
    @DisplayName("Queue/Deque 사용법 테스트")
    class QueueTests {

        @Test
        @DisplayName("Queue 생성 및 FIFO 동작")
        void createProductQueue_ShouldBehaveAsFIFO() {
            // When: Queue 생성
            Queue<Product> queue = collectionBestPractices.createProductQueue(sampleProducts);

            // Then: FIFO 동작 검증
            assertEquals(5, queue.size(), "모든 상품이 큐에 있어야 합니다");

            Product first = queue.poll();
            assertEquals("P001", first.getId(), "첫 번째로 poll된 상품은 P001이어야 합니다");

            Product second = queue.peek();
            assertEquals("P002", second.getId(), "peek은 P002를 반환해야 합니다");
            assertEquals(4, queue.size(), "peek은 큐 크기를 변경하지 않습니다");
        }

        @Test
        @DisplayName("Deque를 Stack으로 사용")
        void createProductStack_ShouldBehaveAsLIFO() {
            // When: Stack(Deque) 생성
            Deque<Product> stack = collectionBestPractices.createProductStack();

            // Then: LIFO 동작 검증
            Product product1 = new Product("P001", "상품1", 1000, "카테고리", 10);
            Product product2 = new Product("P002", "상품2", 2000, "카테고리", 20);

            stack.push(product1);
            stack.push(product2);

            assertEquals("P002", stack.peek().getId(), "마지막에 push한 상품이 top에 있어야 합니다");
            assertEquals("P002", stack.pop().getId(), "pop은 마지막에 push한 상품을 반환해야 합니다");
            assertEquals("P001", stack.pop().getId(), "두 번째 pop은 첫 번째 상품을 반환해야 합니다");
            assertTrue(stack.isEmpty(), "모두 pop하면 스택이 비어야 합니다");
        }
    }
}
