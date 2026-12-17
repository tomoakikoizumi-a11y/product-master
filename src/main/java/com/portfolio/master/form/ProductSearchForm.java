package com.portfolio.master.form;

import com.portfolio.master.domain.Category;

/** 一覧画面の検索条件。 */
public class ProductSearchForm {

    private String productCode;
    private String productName;
    private Category category;
    /** null: すべて / true: 有効のみ / false: 無効のみ */
    private Boolean active;

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
