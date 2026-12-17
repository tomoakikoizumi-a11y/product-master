package com.portfolio.master.exception;

/** 商品コードが既に使用されている場合の例外。 */
public class DuplicateProductCodeException extends RuntimeException {
    public DuplicateProductCodeException(String code) {
        super("商品コード「" + code + "」は既に使用されています");
    }
}
