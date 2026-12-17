package com.portfolio.master.domain;

/** 商品カテゴリ。DBには列挙子名（例: FOOD）を保存する。 */
public enum Category {
    FOOD("食品"),
    DRINK("飲料"),
    DAILY("日用品"),
    APPLIANCE("家電"),
    STATIONERY("文具");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
