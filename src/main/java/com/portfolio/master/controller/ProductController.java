package com.portfolio.master.controller;

import com.portfolio.master.domain.Product;
import com.portfolio.master.exception.DuplicateProductCodeException;
import com.portfolio.master.form.ProductForm;
import com.portfolio.master.form.ProductSearchForm;
import com.portfolio.master.service.ProductService;
import jakarta.validation.groups.Default;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Set;

/**
 * 商品マスターの画面コントローラー。
 * <p>
 * 登録・更新は「入力 → 確認 → 完了」の3画面構成。
 * 完了後はリダイレクト（PRGパターン）して、ブラウザ更新による二重登録を防いでいる。
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    /** 並び替えを許可する項目（任意の項目名でのソートによるエラーを防ぐ）。 */
    private static final Set<String> SORTABLE = Set.of(
            "productCode", "productName", "category", "unitPrice", "stock", "updatedAt");
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // ===================== 一覧・検索 =====================

    @GetMapping
    public String list(@ModelAttribute("searchForm") ProductSearchForm searchForm,
                       @PageableDefault(size = 10, sort = "productCode") Pageable pageable,
                       Model model) {
        Pageable safe = sanitize(pageable);
        Page<Product> page = service.search(searchForm, safe);
        Sort.Order order = safe.getSort().iterator().next();

        model.addAttribute("page", page);
        model.addAttribute("sortProperty", order.getProperty());
        model.addAttribute("sortDirection", order.getDirection().name().toLowerCase());
        // ページングリンク・ソートリンク・CSV出力で検索条件を引き継ぐためのURL
        model.addAttribute("searchUrl", searchUrl(searchForm, "/products").queryParam("size", safe.getPageSize())
                .encode().toUriString());
        model.addAttribute("pageUrl", searchUrl(searchForm, "/products").queryParam("size", safe.getPageSize())
                .queryParam("sort", order.getProperty() + "," + order.getDirection().name().toLowerCase())
                .encode().toUriString());
        model.addAttribute("csvUrl", searchUrl(searchForm, "/products/csv").encode().toUriString());
        return "products/list";
    }

    // ===================== 詳細 =====================

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("product", service.findById(id));
        return "products/detail";
    }

    // ===================== 新規登録 =====================

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        return "products/form";
    }

    @PostMapping("/new/confirm")
    public String confirmCreate(@Validated({Default.class, ProductForm.OnCreate.class}) ProductForm productForm,
                                BindingResult result) {
        if (!result.hasFieldErrors("productCode") && service.isCodeInUse(productForm.getProductCode())) {
            result.rejectValue("productCode", "duplicate", "この商品コードは既に使用されています");
        }
        if (result.hasErrors()) {
            return "products/form";
        }
        return "products/confirm";
    }

    /** 確認画面の「戻る」ボタン。入力内容を保持したまま入力画面へ戻る。 */
    @PostMapping(path = "/new", params = "back")
    public String backToCreate(ProductForm productForm) {
        return "products/form";
    }

    @PostMapping("/new")
    public String create(@Validated({Default.class, ProductForm.OnCreate.class}) ProductForm productForm,
                         BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "products/form";
        }
        try {
            Product saved = service.create(productForm);
            return redirectToComplete(ra, saved, "登録");
        } catch (DuplicateProductCodeException e) {
            result.rejectValue("productCode", "duplicate", "この商品コードは既に使用されています");
            return "products/form";
        }
    }

    // ===================== 編集 =====================

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("productForm", ProductForm.from(service.findById(id)));
        return "products/form";
    }

    @PostMapping("/{id}/edit/confirm")
    public String confirmUpdate(@PathVariable Long id, @Validated ProductForm productForm, BindingResult result) {
        productForm.setId(id);
        restoreProductCode(productForm);
        if (result.hasErrors()) {
            return "products/form";
        }
        return "products/confirm";
    }

    @PostMapping(path = "/{id}/edit", params = "back")
    public String backToEdit(@PathVariable Long id, ProductForm productForm) {
        productForm.setId(id);
        restoreProductCode(productForm);
        return "products/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Validated ProductForm productForm, BindingResult result,
                         RedirectAttributes ra) {
        productForm.setId(id);
        restoreProductCode(productForm);
        if (result.hasErrors()) {
            return "products/form";
        }
        Product saved = service.update(productForm);
        return redirectToComplete(ra, saved, "更新");
    }

    // ===================== 削除 =====================

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @RequestParam Integer version, RedirectAttributes ra) {
        Product product = service.findById(id);
        service.delete(id, version);
        ra.addFlashAttribute("successMessage",
                "商品「" + product.getProductCode() + " " + product.getProductName() + "」を削除しました。");
        return "redirect:/products";
    }

    // ===================== 完了 =====================

    @GetMapping("/complete")
    public String complete(Model model) {
        // フラッシュ属性が無い（＝完了画面を直接開いた・再読み込みした）場合は一覧へ
        if (!model.containsAttribute("completedProductId")) {
            return "redirect:/products";
        }
        return "products/complete";
    }

    // ===================== private =====================

    private String redirectToComplete(RedirectAttributes ra, Product saved, String action) {
        ra.addFlashAttribute("completedProductId", saved.getId());
        ra.addFlashAttribute("completedProductCode", saved.getProductCode());
        ra.addFlashAttribute("completedProductName", saved.getProductName());
        ra.addFlashAttribute("action", action);
        return "redirect:/products/complete";
    }

    /** 商品コードは変更不可のため、画面から送られた値は使わずDBの値で上書きする。 */
    private void restoreProductCode(ProductForm form) {
        form.setProductCode(service.findById(form.getId()).getProductCode());
    }

    private Pageable sanitize(Pageable pageable) {
        Sort.Order order = pageable.getSort().stream()
                .filter(o -> SORTABLE.contains(o.getProperty()))
                .findFirst()
                .orElse(Sort.Order.asc("productCode"));
        Sort sort = Sort.by(order);
        if (!order.getProperty().equals("productCode")) {
            sort = sort.and(Sort.by("productCode")); // 同値時の並び順を安定させる
        }
        int size = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
        return PageRequest.of(pageable.getPageNumber(), size, sort);
    }

    private UriComponentsBuilder searchUrl(ProductSearchForm f, String path) {
        UriComponentsBuilder b = UriComponentsBuilder.fromPath(path);
        if (StringUtils.hasText(f.getProductCode())) b.queryParam("productCode", f.getProductCode());
        if (StringUtils.hasText(f.getProductName())) b.queryParam("productName", f.getProductName());
        if (f.getCategory() != null) b.queryParam("category", f.getCategory().name());
        if (f.getActive() != null) b.queryParam("active", f.getActive());
        return b;
    }
}
