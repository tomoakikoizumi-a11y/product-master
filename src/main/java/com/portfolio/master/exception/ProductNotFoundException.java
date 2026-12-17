package com.portfolio.master.exception;

/** 指定した商品が存在しない（または削除済み）場合の例外。 */
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id) {
        super("商品が見つかりません（ID: " + id + "）");
    }
}
