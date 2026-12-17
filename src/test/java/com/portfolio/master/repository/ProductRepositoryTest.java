package com.portfolio.master.repository;

import com.portfolio.master.domain.Category;
import com.portfolio.master.domain.Product;
import com.portfolio.master.form.ProductSearchForm;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

/** Flywayで投入したサンプルデータ（30件）に対して検索条件を検証する。 */
@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    ProductRepository repository;

    private Page<Product> search(ProductSearchForm f) {
        return repository.findAll(ProductSpecifications.from(f), PageRequest.of(0, 100, Sort.by("productCode")));
    }

    @Test
    @DisplayName("条件なし: 全件取得できる")
    void noCondition() {
        assertThat(search(new ProductSearchForm()).getTotalElements()).isEqualTo(30);
    }

    @Test
    @DisplayName("商品コード: 前方一致・大文字小文字を区別しない")
    void codePrefix() {
        ProductSearchForm f = new ProductSearchForm();
        f.setProductCode("st");
        assertThat(search(f).getContent()).isNotEmpty()
                .allSatisfy(p -> assertThat(p.getProductCode()).startsWith("ST-"));
    }

    @Test
    @DisplayName("商品名・カテゴリ: 複数条件はAND")
    void nameAndCategory() {
        ProductSearchForm f = new ProductSearchForm();
        f.setProductName("ボールペン");
        f.setCategory(Category.STATIONERY);
        assertThat(search(f).getContent()).extracting(Product::getProductCode).containsExactly("ST-0001");
    }

    @Test
    @DisplayName("LIKEのワイルドカード文字はエスケープされる")
    void wildcardEscaped() {
        ProductSearchForm f = new ProductSearchForm();
        f.setProductName("%");
        assertThat(search(f).getTotalElements()).isZero();
    }

    @Test
    @DisplayName("論理削除された商品は検索結果に含まれない")
    void excludesDeleted() {
        Product p = repository.findAll(Sort.by("productCode")).getFirst();
        p.setDeleted(true);
        repository.saveAndFlush(p);

        assertThat(search(new ProductSearchForm()).getTotalElements()).isEqualTo(29);
        assertThat(repository.findByIdAndDeletedFalse(p.getId())).isEmpty();
        assertThat(repository.existsByProductCode(p.getProductCode())).isTrue(); // コードは再利用不可
    }
}
