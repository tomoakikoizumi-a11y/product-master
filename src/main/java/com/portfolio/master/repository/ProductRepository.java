package com.portfolio.master.repository;

import com.portfolio.master.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /** 削除済みを除いて1件取得する。 */
    Optional<Product> findByIdAndDeletedFalse(Long id);

    /** 商品コードの重複チェック用（論理削除済みも含めて一意とする）。 */
    boolean existsByProductCode(String productCode);
}
