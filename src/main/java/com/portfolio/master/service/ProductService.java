package com.portfolio.master.service;

import com.portfolio.master.domain.Product;
import com.portfolio.master.exception.DuplicateProductCodeException;
import com.portfolio.master.exception.ProductNotFoundException;
import com.portfolio.master.form.ProductForm;
import com.portfolio.master.form.ProductSearchForm;
import com.portfolio.master.repository.ProductRepository;
import com.portfolio.master.repository.ProductSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/** 商品マスターの業務ロジック。トランザクション境界はこのクラス。 */
@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository repository;
    private final Clock clock;

    public ProductService(ProductRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Page<Product> search(ProductSearchForm condition, Pageable pageable) {
        return repository.findAll(ProductSpecifications.from(condition), pageable);
    }

    /** CSV出力用。検索条件に一致する全件を商品コード順で返す。 */
    public List<Product> searchAll(ProductSearchForm condition) {
        return repository.findAll(ProductSpecifications.from(condition), Sort.by("productCode"));
    }

    public Product findById(Long id) {
        return repository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public boolean isCodeInUse(String productCode) {
        return productCode != null && repository.existsByProductCode(productCode);
    }

    @Transactional
    public Product create(ProductForm form) {
        if (isCodeInUse(form.getProductCode())) {
            throw new DuplicateProductCodeException(form.getProductCode());
        }
        Product product = new Product();
        product.setProductCode(form.getProductCode());
        form.applyTo(product);
        product.markCreated(currentUser(), now());
        return repository.save(product);
    }

    @Transactional
    public Product update(ProductForm form) {
        Product product = findById(form.getId());
        checkVersion(product, form.getVersion());
        form.applyTo(product);
        product.markUpdated(currentUser(), now());
        // flushして、このタイミングで楽観ロックの競合を検出する
        return repository.saveAndFlush(product);
    }

    /** 論理削除。レコードは残して削除フラグを立てる。 */
    @Transactional
    public void delete(Long id, Integer version) {
        Product product = findById(id);
        checkVersion(product, version);
        product.setDeleted(true);
        product.markUpdated(currentUser(), now());
        repository.saveAndFlush(product);
    }

    /** 画面を開いた時点のバージョンと現在のバージョンが違えば、他者が更新済みと判断する。 */
    private void checkVersion(Product product, Integer expectedVersion) {
        if (!Objects.equals(product.getVersion(), expectedVersion)) {
            throw new ObjectOptimisticLockingFailureException(Product.class, product.getId());
        }
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    private String currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.isAuthenticated()) ? auth.getName() : "system";
    }
}
