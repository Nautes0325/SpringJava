package com.spring.main.collection;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Java Collection Framework 베스트 프랙티스 가이드
 *
 * 이 클래스는 List, Map, Set, Iterator의 올바른 사용법과
 * 각 상황에 맞는 적절한 Collection 선택 방법을 설명합니다.
 */
public class CollectionBestPractices {

    // ========================================
    // 1. LIST 사용법 및 베스트 프랙티스
    // ========================================

    /**
     * ArrayList vs LinkedList 선택 가이드:
     *
     * ArrayList 사용 시기:
     * - 인덱스로 빠른 접근이 필요할 때 (O(1))
     * - 데이터를 순차적으로 추가할 때
     * - 읽기 작업이 많을 때
     *
     * LinkedList 사용 시기:
     * - 리스트 중간에 삽입/삭제가 빈번할 때
     * - Queue나 Deque로 사용할 때
     */
    public List<Product> createArrayListExample() {
        // Best Practice: 인터페이스 타입으로 선언 (다형성 활용)
        List<Product> products = new ArrayList<>();

        // 초기 용량을 알고 있다면 지정하여 성능 최적화
        List<Product> optimizedList = new ArrayList<>(100);

        products.add(new Product("P001", "노트북", 1500000, "전자제품", 10));
        products.add(new Product("P002", "마우스", 35000, "전자제품", 50));
        products.add(new Product("P003", "키보드", 89000, "전자제품", 30));

        return products;
    }

    /**
     * List에서 요소 검색하기
     * Stream API를 활용한 현대적인 방법
     */
    public Optional<Product> findProductByName(List<Product> products, String name) {
        // Best Practice: Stream API와 Optional 사용
        return products.stream()
                .filter(p -> p.getName().equals(name))
                .findFirst();
    }

    /**
     * List 정렬하기
     * Comparator를 활용한 다양한 정렬 방법
     */
    public List<Product> sortProductsByPrice(List<Product> products) {
        // Best Practice: 원본 리스트를 수정하지 않고 새 리스트 반환
        return products.stream()
                .sorted(Comparator.comparingDouble(Product::getPrice))
                .collect(Collectors.toList());
    }

    /**
     * List를 불변으로 만들기
     * 외부에 노출할 때는 불변 리스트로 반환하는 것이 안전합니다.
     */
    public List<Product> getUnmodifiableList(List<Product> products) {
        // Best Practice: 방어적 복사 후 불변 리스트 반환
        return Collections.unmodifiableList(new ArrayList<>(products));
    }

    // ========================================
    // 2. MAP 사용법 및 베스트 프랙티스
    // ========================================

    /**
     * HashMap vs TreeMap vs LinkedHashMap 선택 가이드:
     *
     * HashMap 사용 시기:
     * - 가장 빠른 조회 성능이 필요할 때 (평균 O(1))
     * - 순서가 중요하지 않을 때
     *
     * TreeMap 사용 시기:
     * - 키의 정렬된 순서가 필요할 때
     * - 범위 검색이 필요할 때
     *
     * LinkedHashMap 사용 시기:
     * - 삽입 순서를 유지해야 할 때
     * - 캐시 구현 시 (LRU 캐시)
     */
    public Map<String, Product> createProductMap(List<Product> products) {
        // Best Practice: 인터페이스 타입으로 선언
        Map<String, Product> productMap = new HashMap<>();

        // Best Practice: putIfAbsent를 사용하여 중복 방지
        for (Product product : products) {
            productMap.putIfAbsent(product.getId(), product);
        }

        return productMap;
    }

    /**
     * Stream을 사용한 Map 생성
     * 더 간결하고 함수형 프로그래밍 스타일
     */
    public Map<String, Product> createProductMapWithStream(List<Product> products) {
        // Best Practice: Stream의 Collectors.toMap 사용
        return products.stream()
                .collect(Collectors.toMap(
                        Product::getId,           // 키 매퍼
                        product -> product,       // 값 매퍼
                        (existing, replacement) -> existing  // 중복 키 처리
                ));
    }

    /**
     * 카테고리별로 상품 그룹화
     * groupingBy를 활용한 데이터 집계
     */
    public Map<String, List<Product>> groupProductsByCategory(List<Product> products) {
        // Best Practice: Collectors.groupingBy 사용
        return products.stream()
                .collect(Collectors.groupingBy(Product::getCategory));
    }

    /**
     * Map 순회하기 - 다양한 방법
     */
    public void iterateMapExamples(Map<String, Product> productMap) {
        // 방법 1: entrySet() 사용 (가장 효율적)
        // Best Practice: 키와 값을 모두 사용할 때
        for (Map.Entry<String, Product> entry : productMap.entrySet()) {
            String id = entry.getKey();
            Product product = entry.getValue();
            System.out.println(id + " -> " + product.getName());
        }

        // 방법 2: forEach 람다 사용 (Java 8+)
        // Best Practice: 간결한 코드가 필요할 때
        productMap.forEach((id, product) ->
                System.out.println(id + " -> " + product.getName()));

        // 방법 3: keySet() 사용
        // 주의: 값을 가져올 때 추가 조회 필요 (비효율적)
        for (String id : productMap.keySet()) {
            Product product = productMap.get(id);  // 추가 조회 발생
            System.out.println(id + " -> " + product.getName());
        }
    }

    /**
     * Map의 getOrDefault와 computeIfAbsent 사용법
     */
    public void mapAdvancedOperations(Map<String, Integer> countMap) {
        String key = "apple";

        // Best Practice: getOrDefault로 null 체크 회피
        int count = countMap.getOrDefault(key, 0);

        // Best Practice: computeIfAbsent로 값이 없을 때만 계산
        countMap.computeIfAbsent(key, k -> 0);

        // Best Practice: merge로 값 업데이트
        countMap.merge(key, 1, Integer::sum);
    }

    // ========================================
    // 3. ITERATOR 사용법 및 베스트 프랙티스
    // ========================================

    /**
     * Iterator를 사용한 안전한 요소 제거
     *
     * 중요: 컬렉션을 순회하면서 요소를 제거할 때는
     * 반드시 Iterator를 사용해야 ConcurrentModificationException을 피할 수 있습니다.
     */
    public List<Product> removeOutOfStockProducts(List<Product> products) {
        // Best Practice: 수정 가능한 새 리스트 생성
        List<Product> mutableList = new ArrayList<>(products);

        // Iterator를 사용한 안전한 제거
        Iterator<Product> iterator = mutableList.iterator();
        while (iterator.hasNext()) {
            Product product = iterator.next();
            if (product.getStock() <= 0) {
                // Best Practice: Iterator.remove()로 안전하게 제거
                iterator.remove();
            }
        }

        return mutableList;
    }

    /**
     * 잘못된 방법 - ConcurrentModificationException 발생!
     * 이 코드는 절대 사용하면 안 됩니다.
     */
    public void wrongWayToRemove(List<Product> products) {
        // 절대 하지 말 것!
        // for (Product product : products) {
        //     if (product.getStock() <= 0) {
        //         products.remove(product);  // ConcurrentModificationException!
        //     }
        // }
    }

    /**
     * Stream을 사용한 필터링 (Iterator의 대안)
     * Java 8 이상에서는 이 방법이 더 권장됩니다.
     */
    public List<Product> filterInStockProducts(List<Product> products) {
        // Best Practice: Stream filter 사용
        return products.stream()
                .filter(p -> p.getStock() > 0)
                .collect(Collectors.toList());
    }

    /**
     * ListIterator 사용법 - 양방향 순회 가능
     */
    public void listIteratorExample(List<Product> products) {
        ListIterator<Product> listIterator = products.listIterator();

        // 순방향 순회
        while (listIterator.hasNext()) {
            int index = listIterator.nextIndex();
            Product product = listIterator.next();
            System.out.println("Index " + index + ": " + product.getName());

            // Best Practice: ListIterator로 순회 중 수정 가능
            if (product.getPrice() > 100000) {
                listIterator.set(new Product(
                        product.getId(),
                        product.getName() + " [고가]",
                        product.getPrice(),
                        product.getCategory(),
                        product.getStock()
                ));
            }
        }

        // 역방향 순회
        while (listIterator.hasPrevious()) {
            Product product = listIterator.previous();
            System.out.println("Reverse: " + product.getName());
        }
    }

    // ========================================
    // 4. COLLECTION 선택 가이드
    // ========================================

    /**
     * 상황별 적절한 Collection 선택:
     *
     * 1. 순서가 있는 데이터 저장 -> List
     *    - 빠른 인덱스 접근 필요 -> ArrayList
     *    - 잦은 삽입/삭제 -> LinkedList
     *
     * 2. 중복 없는 데이터 저장 -> Set
     *    - 빠른 조회 -> HashSet
     *    - 정렬된 순서 -> TreeSet
     *    - 삽입 순서 유지 -> LinkedHashSet
     *
     * 3. 키-값 쌍 저장 -> Map
     *    - 빠른 조회 -> HashMap
     *    - 정렬된 키 -> TreeMap
     *    - 삽입 순서 유지 -> LinkedHashMap
     *
     * 4. 스레드 안전 필요 시:
     *    - List -> CopyOnWriteArrayList 또는 Collections.synchronizedList()
     *    - Map -> ConcurrentHashMap
     *    - Set -> CopyOnWriteArraySet 또는 Collections.synchronizedSet()
     */

    /**
     * Set 사용 예제 - 중복 제거
     */
    public Set<String> getUniqueCategories(List<Product> products) {
        // Best Practice: HashSet으로 중복 제거 (O(1) 조회)
        return products.stream()
                .map(Product::getCategory)
                .collect(Collectors.toSet());
    }

    /**
     * Queue 사용 예제 - FIFO 처리
     */
    public Queue<Product> createProductQueue(List<Product> products) {
        // Best Practice: LinkedList를 Queue로 사용
        Queue<Product> queue = new LinkedList<>(products);

        // 큐 연산
        // queue.offer(product);  // 추가
        // queue.poll();          // 제거 및 반환
        // queue.peek();          // 조회만

        return queue;
    }

    /**
     * Deque 사용 예제 - 양방향 큐 (스택으로도 사용 가능)
     */
    public Deque<Product> createProductStack() {
        // Best Practice: ArrayDeque를 Stack 대신 사용
        // Stack 클래스는 오래된 구현이므로 ArrayDeque 권장
        Deque<Product> stack = new ArrayDeque<>();

        // 스택 연산
        // stack.push(product);   // 추가
        // stack.pop();           // 제거 및 반환
        // stack.peek();          // 조회만

        return stack;
    }
}
