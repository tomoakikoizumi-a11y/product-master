package com.portfolio.master.repository;

import com.portfolio.master.domain.Category;
import com.portfolio.master.domain.Product;
import com.portfolio.master.form.ProductSearchForm;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.stream.Stream;

/** 一覧画面の検索条件を組み立てる。未入力の条件は無視する。 */
public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> from(ProductSearchForm form) {
        return Specification.allOf(Stream.of(
                        notDeleted(),
                        codeStartsWith(form.getProductCode()),
                        nameContains(form.getProductName()),
                        categoryIs(form.getCategory()),
                        activeIs(form.getActive()))
                .filter(Objects::nonNull)
                .toList());
    }

    static Specification<Product> notDeleted() {
        return (root, query, cb) -> cb.isFalse(root.get("deleted"));
    }

    static Specification<Product> codeStartsWith(String code) {
        if (!StringUtils.hasText(code)) {
            return null;
        }
        return (root, query, cb) -> cb.like(cb.upper(root.get("productCode")),
                escape(code.trim().toUpperCase()) + "%", '\\');
    }

    static Specification<Product> nameContains(String name) {
        if (!StringUtils.hasText(name)) {
            return null;
        }
        return (root, query, cb) -> cb.like(root.get("productName"), "%" + escape(name.trim()) + "%", '\\');
    }

    static Specification<Product> categoryIs(Category category) {
        if (category == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("category"), category);
    }

    static Specification<Product> activeIs(Boolean active) {
        if (active == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("active"), active);
    }

    /** LIKE検索のワイルドカード文字をエスケープする。 */
    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
