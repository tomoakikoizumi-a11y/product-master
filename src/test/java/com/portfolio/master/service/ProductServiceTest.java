package com.portfolio.master.service;

import com.portfolio.master.domain.Category;
import com.portfolio.master.domain.Product;
import com.portfolio.master.exception.DuplicateProductCodeException;
import com.portfolio.master.exception.ProductNotFoundException;
import com.portfolio.master.form.ProductForm;
import com.portfolio.master.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private static final ZoneId JST = ZoneId.of("Asia/Tokyo");
    private static final Clock FIXED = Clock.fixed(Instant.parse("2026-04-01T00:00:00Z"), JST);

    @Mock
    ProductRepository repository;

    ProductService service;

    @BeforeEach
    void setUp() {
        service = new ProductService(repository, FIXED);
    }

    private ProductForm validForm() {
        ProductForm f = new ProductForm();
        f.setProductCode("FD-0100");
        f.setProductName("  テスト商品  ");
        f.setCategory(Category.FOOD);
        f.setUnitPrice(100);
        f.setStock(10);
        f.setDescription("   ");
        return f;
    }

    private Product existing(int version) {
        Product p = new Product();
        p.setId(1L);
        p.setProductCode("FD-0001");
        p.setProductName("既存商品");
        p.setCategory(Category.FOOD);
        p.setUnitPrice(500);
        p.setStock(3);
        p.setVersion(version);
        return p;
    }

    @Test
    @DisplayName("登録: 入力値を整形し、登録日時・登録者を設定して保存する")
    void create_success() {
        when(repository.existsByProductCode("FD-0100")).thenReturn(false);
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product saved = service.create(validForm());

        assertThat(saved.getProductCode()).isEqualTo("FD-0100");
        assertThat(saved.getProductName()).isEqualTo("テスト商品");   // 前後の空白を除去
        assertThat(saved.getDescription()).isNull();                 // 空白のみはnull扱い
        assertThat(saved.getCreatedAt()).isEqualTo(LocalDateTime.of(2026, 4, 1, 9, 0));
        assertThat(saved.getCreatedBy()).isEqualTo("system");
    }

    @Test
    @DisplayName("登録: 商品コードが重複している場合は例外")
    void create_duplicate() {
        when(repository.existsByProductCode("FD-0100")).thenReturn(true);

        assertThatThrownBy(() -> service.create(validForm()))
                .isInstanceOf(DuplicateProductCodeException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("更新: 画面を開いた後に他者が更新していた場合は楽観ロックエラー")
    void update_versionMismatch() {
        when(repository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(existing(3)));
        ProductForm form = validForm();
        form.setId(1L);
        form.setVersion(2);

        assertThatThrownBy(() -> service.update(form))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("更新: 商品コードは変更されない")
    void update_keepsProductCode() {
        Product p = existing(0);
        when(repository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(p));
        when(repository.saveAndFlush(p)).thenReturn(p);
        ProductForm form = validForm();
        form.setId(1L);
        form.setVersion(0);
        form.setProductCode("XX-9999");

        Product updated = service.update(form);

        assertThat(updated.getProductCode()).isEqualTo("FD-0001");
        assertThat(updated.getProductName()).isEqualTo("テスト商品");
        assertThat(updated.getUpdatedAt()).isEqualTo(LocalDateTime.of(2026, 4, 1, 9, 0));
    }

    @Test
    @DisplayName("削除: 物理削除せず削除フラグを立てる")
    void delete_logical() {
        Product p = existing(0);
        when(repository.findByIdAndDeletedFalse(1L)).thenReturn(Optional.of(p));

        service.delete(1L, 0);

        assertThat(p.isDeleted()).isTrue();
        verify(repository).saveAndFlush(p);
        verify(repository, never()).delete(any(Product.class));
    }

    @Test
    @DisplayName("参照: 存在しない・削除済みのIDは例外")
    void findById_notFound() {
        when(repository.findByIdAndDeletedFalse(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L)).isInstanceOf(ProductNotFoundException.class);
    }
}
