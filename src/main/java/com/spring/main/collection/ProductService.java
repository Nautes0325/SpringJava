package com.spring.main.collection;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 상품 관리 서비스
 *
 * 실제 서비스 레이어에서 Collection Framework를 사용하는 예제입니다.
 * Spring의 @Service 어노테이션을 사용하여 빈으로 등록됩니다.
 */
@Service
public class ProductService {

    // 상품 저장소 (실제로는 Repository를 주입받아 사용)
    // Best Practice: Map을 사용하여 ID 기반 빠른 조회 (O(1))
    private final Map<String, Product> productRepository = new HashMap<>();

    // 카테고리별 상품 캐시 (성능 최적화용)
    // Best Practice: LinkedHashMap으로 삽입 순서 유지
    private final Map<String, List<Product>> categoryCache = new LinkedHashMap<>();

    /**
     * 상품 추가
     * Map의 put 연산을 사용합니다.
     */
    public Product addProduct(Product product) {
        if (product == null || product.getId() == null) {
            throw new IllegalArgumentException("상품 정보가 유효하지 않습니다.");
        }

        // Best Practice: putIfAbsent로 중복 방지
        Product existing = productRepository.putIfAbsent(product.getId(), product);
        if (existing != null) {
            throw new IllegalStateException("이미 존재하는 상품 ID입니다: " + product.getId());
        }

        // 캐시 무효화
        invalidateCategoryCache();

        return product;
    }

    /**
     * 여러 상품 일괄 추가
     * List를 순회하며 Map에 추가합니다.
     */
    public List<Product> addProducts(List<Product> products) {
        // Best Practice: null 체크와 빈 리스트 체크
        if (products == null || products.isEmpty()) {
            return Collections.emptyList();
        }

        List<Product> addedProducts = new ArrayList<>();

        // Best Practice: forEach 대신 for-each 사용 (예외 처리 용이)
        for (Product product : products) {
            try {
                addProduct(product);
                addedProducts.add(product);
            } catch (IllegalStateException e) {
                // 중복 상품은 스킵하고 로깅
                System.err.println("상품 추가 실패: " + e.getMessage());
            }
        }

        return addedProducts;
    }

    /**
     * ID로 상품 조회
     * Map의 get 연산 (O(1) 성능)
     */
    public Optional<Product> findById(String id) {
        // Best Practice: Optional로 null 안전성 확보
        return Optional.ofNullable(productRepository.get(id));
    }

    /**
     * 모든 상품 조회
     * Map의 values()를 List로 변환
     */
    public List<Product> findAll() {
        // Best Practice: 새 ArrayList로 방어적 복사
        return new ArrayList<>(productRepository.values());
    }

    /**
     * 카테고리별 상품 조회
     * Map과 Stream을 조합한 필터링
     */
    public List<Product> findByCategory(String category) {
        // Best Practice: 캐시 활용으로 성능 최적화
        return categoryCache.computeIfAbsent(category, cat ->
                productRepository.values().stream()
                        .filter(p -> cat.equals(p.getCategory()))
                        .collect(Collectors.toList())
        );
    }

    /**
     * 가격 범위로 상품 검색
     * Stream의 filter를 활용한 조건부 검색
     */
    public List<Product> findByPriceRange(double minPrice, double maxPrice) {
        // Best Practice: Stream으로 복잡한 조건 처리
        return productRepository.values().stream()
                .filter(p -> p.getPrice() >= minPrice && p.getPrice() <= maxPrice)
                .sorted(Comparator.comparingDouble(Product::getPrice))  // 가격순 정렬
                .collect(Collectors.toList());
    }

    /**
     * 재고가 부족한 상품 조회
     * Stream과 Comparator를 활용
     */
    public List<Product> findLowStockProducts(int threshold) {
        return productRepository.values().stream()
                .filter(p -> p.getStock() <= threshold)
                .sorted(Comparator.comparingInt(Product::getStock))  // 재고 적은 순
                .collect(Collectors.toList());
    }

    /**
     * 상품 정보 수정
     * Map의 replace 연산을 사용합니다.
     */
    public Product updateProduct(Product product) {
        if (product == null || product.getId() == null) {
            throw new IllegalArgumentException("상품 정보가 유효하지 않습니다.");
        }

        // Best Practice: replace로 존재 여부 확인과 동시에 업데이트
        Product previous = productRepository.replace(product.getId(), product);
        if (previous == null) {
            throw new NoSuchElementException("상품을 찾을 수 없습니다: " + product.getId());
        }

        // 캐시 무효화
        invalidateCategoryCache();

        return product;
    }

    /**
     * 상품 삭제
     * Map의 remove 연산
     */
    public boolean deleteProduct(String id) {
        Product removed = productRepository.remove(id);
        if (removed != null) {
            invalidateCategoryCache();
            return true;
        }
        return false;
    }

    /**
     * 재고 감소 (주문 처리용)
     * Map의 compute 연산을 활용
     */
    public Product decreaseStock(String productId, int quantity) {
        // Best Practice: compute로 원자적 업데이트
        Product updated = productRepository.compute(productId, (id, product) -> {
            if (product == null) {
                throw new NoSuchElementException("상품을 찾을 수 없습니다: " + id);
            }
            if (product.getStock() < quantity) {
                throw new IllegalStateException("재고가 부족합니다. 현재 재고: " + product.getStock());
            }
            product.setStock(product.getStock() - quantity);
            return product;
        });

        return updated;
    }

    /**
     * 카테고리별 상품 수 통계
     * groupingBy와 counting을 활용
     */
    public Map<String, Long> getProductCountByCategory() {
        // Best Practice: Collectors.groupingBy로 집계
        return productRepository.values().stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        TreeMap::new,  // 정렬된 결과를 위해 TreeMap 사용
                        Collectors.counting()
                ));
    }

    /**
     * 카테고리별 평균 가격
     * groupingBy와 averagingDouble을 활용
     */
    public Map<String, Double> getAveragePriceByCategory() {
        return productRepository.values().stream()
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        Collectors.averagingDouble(Product::getPrice)
                ));
    }

    /**
     * 가장 비싼 상품 N개 조회
     * Stream의 sorted와 limit 활용
     */
    public List<Product> getTopExpensiveProducts(int limit) {
        // Best Practice: reversed()로 내림차순 정렬
        return productRepository.values().stream()
                .sorted(Comparator.comparingDouble(Product::getPrice).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 상품명으로 검색 (부분 일치)
     * Stream의 filter와 String 메서드 활용
     */
    public List<Product> searchByName(String keyword) {
        // Best Practice: 대소문자 무시 검색
        String lowerKeyword = keyword.toLowerCase();
        return productRepository.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    /**
     * Iterator를 사용한 만료 상품 제거
     * 재고가 0이고 특정 조건을 만족하는 상품 제거
     */
    public int removeExpiredProducts() {
        int removedCount = 0;

        // Best Practice: Iterator를 사용한 안전한 제거
        Iterator<Map.Entry<String, Product>> iterator =
                productRepository.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<String, Product> entry = iterator.next();
            Product product = entry.getValue();

            // 재고가 0인 상품 제거
            if (product.getStock() == 0) {
                iterator.remove();
                removedCount++;
            }
        }

        if (removedCount > 0) {
            invalidateCategoryCache();
        }

        return removedCount;
    }

    /**
     * 캐시 무효화
     * 데이터 변경 시 호출되어 캐시를 클리어합니다.
     */
    private void invalidateCategoryCache() {
        categoryCache.clear();
    }

    /**
     * 전체 상품 수 조회
     */
    public int getTotalProductCount() {
        return productRepository.size();
    }

    /**
     * 전체 재고 가치 계산
     * Stream의 mapToDouble과 sum 활용
     */
    public double getTotalInventoryValue() {
        // Best Practice: mapToDouble로 primitive stream 사용하여 성능 최적화
        return productRepository.values().stream()
                .mapToDouble(p -> p.getPrice() * p.getStock())
                .sum();
    }

    /**
     * 저장소 초기화 (테스트용)
     */
    public void clearAll() {
        productRepository.clear();
        categoryCache.clear();
    }
}
