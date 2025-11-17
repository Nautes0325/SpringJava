package com.spring.main.collection;

import java.util.Objects;

/**
 * 상품 엔티티 클래스
 * Collection Framework 예제에서 사용할 도메인 객체입니다.
 */
public class Product {

    private String id;          // 상품 고유 ID
    private String name;        // 상품명
    private double price;       // 가격
    private String category;    // 카테고리
    private int stock;          // 재고 수량

    // 기본 생성자
    public Product() {
    }

    // 모든 필드를 초기화하는 생성자
    public Product(String id, String name, double price, String category, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.stock = stock;
    }

    // Getter와 Setter 메서드들
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    /**
     * equals와 hashCode는 HashMap, HashSet 등에서
     * 객체를 올바르게 비교하기 위해 반드시 구현해야 합니다.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", category='" + category + '\'' +
                ", stock=" + stock +
                '}';
    }
}
