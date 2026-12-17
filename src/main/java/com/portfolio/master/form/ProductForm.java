package com.portfolio.master.form;

import com.portfolio.master.domain.Category;
import com.portfolio.master.domain.Product;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 登録・編集画面の入力フォーム。
 * <p>
 * エンティティを画面に直接バインドせず、フォームクラスで受けることで
 * 想定外の項目（削除フラグ・監査項目など）を書き換えられないようにしている。
 */
public class ProductForm {

    /** 新規登録時は null。 */
    private Long id;

    /** 楽観ロック用。編集画面を開いた時点のバージョンを hidden で保持する。 */
    private Integer version;

    @NotBlank(groups = OnCreate.class)
    @Pattern(regexp = "^[A-Z]{2}-[0-9]{4}$", message = "「AB-1234」の形式（英大文字2桁-数字4桁）で入力してください",
            groups = OnCreate.class)
    private String productCode;

    @NotBlank
    @Size(max = 100, message = "{max}文字以内で入力してください")
    private String productName;

    @NotNull(message = "選択してください")
    private Category category;

    @NotNull
    @Min(0)
    @Max(9_999_999)
    private Integer unitPrice;

    @NotNull
    @Min(0)
    @Max(999_999)
    private Integer stock;

    @Size(max = 500, message = "{max}文字以内で入力してください")
    private String description;

    private boolean active = true;

    /** 新規登録時のみ適用するバリデーショングループ（商品コードは登録後に変更不可）。 */
    public interface OnCreate {
    }

    public static ProductForm from(Product p) {
        ProductForm f = new ProductForm();
        f.id = p.getId();
        f.version = p.getVersion();
        f.productCode = p.getProductCode();
        f.productName = p.getProductName();
        f.category = p.getCategory();
        f.unitPrice = p.getUnitPrice();
        f.stock = p.getStock();
        f.description = p.getDescription();
        f.active = p.isActive();
        return f;
    }

    /** 画面から変更可能な項目だけをエンティティへ反映する。 */
    public void applyTo(Product p) {
        p.setProductName(trim(productName));
        p.setCategory(category);
        p.setUnitPrice(unitPrice);
        p.setStock(stock);
        p.setDescription(emptyToNull(description));
        p.setActive(active);
    }

    public boolean isCreateMode() {
        return id == null;
    }

    private static String trim(String s) {
        return s == null ? null : s.strip();
    }

    private static String emptyToNull(String s) {
        String t = trim(s);
        return (t == null || t.isEmpty()) ? null : t;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public Integer getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Integer unitPrice) { this.unitPrice = unitPrice; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
