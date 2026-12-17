package com.portfolio.master.controller;

import com.portfolio.master.repository.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ProductRepository repository;

    @Test
    @DisplayName("未ログインはログイン画面へリダイレクト")
    void anonymousRedirectsToLogin() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("一般ユーザーは一覧を参照できるが登録画面は403")
    void userCannotCreate() throws Exception {
        mvc.perform(get("/products")).andExpect(status().isOk()).andExpect(view().name("products/list"));
        mvc.perform(get("/products/new")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("入力エラーがあれば入力画面に戻る")
    void confirmValidationError() throws Exception {
        mvc.perform(post("/products/new/confirm").with(csrf())
                        .param("productCode", "abc")
                        .param("productName", "")
                        .param("unitPrice", "-1"))
                .andExpect(status().isOk())
                .andExpect(view().name("products/form"))
                .andExpect(model().attributeHasFieldErrors("productForm",
                        "productCode", "productName", "category", "unitPrice", "stock"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("重複した商品コードは確認画面に進めない")
    void confirmDuplicateCode() throws Exception {
        mvc.perform(post("/products/new/confirm").with(csrf())
                        .param("productCode", "FD-0001").param("productName", "x")
                        .param("category", "FOOD").param("unitPrice", "1").param("stock", "1"))
                .andExpect(view().name("products/form"))
                .andExpect(model().attributeHasFieldErrorCode("productForm", "productCode", "duplicate"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("入力 → 確認 → 登録 → 完了画面へリダイレクト（PRG）")
    void createFlow() throws Exception {
        mvc.perform(post("/products/new/confirm").with(csrf())
                        .param("productCode", "FD-0999").param("productName", "新商品")
                        .param("category", "FOOD").param("unitPrice", "1000").param("stock", "5"))
                .andExpect(view().name("products/confirm"))
                .andExpect(content().string(containsString("新商品")));

        mvc.perform(post("/products/new").with(csrf())
                        .param("productCode", "FD-0999").param("productName", "新商品")
                        .param("category", "FOOD").param("unitPrice", "1000").param("stock", "5"))
                .andExpect(redirectedUrl("/products/complete"))
                .andExpect(flash().attribute("action", "登録"));

        assertThat(repository.existsByProductCode("FD-0999")).isTrue();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("古いバージョンで削除しようとすると楽観ロックエラーで一覧へ戻る")
    void deleteWithStaleVersion() throws Exception {
        Long id = repository.findAll().getFirst().getId();
        mvc.perform(post("/products/{id}/delete", id).with(csrf()).param("version", "99"))
                .andExpect(redirectedUrl("/products"))
                .andExpect(flash().attributeExists("errorMessage"));
        assertThat(repository.findByIdAndDeletedFalse(id)).isPresent();
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("CSRFトークンなしのPOSTは403画面となり登録されない")
    void postWithoutCsrf() throws Exception {
        mvc.perform(post("/products/new")
                        .param("productCode", "FD-0998").param("productName", "x")
                        .param("category", "FOOD").param("unitPrice", "1").param("stock", "1"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
        assertThat(repository.existsByProductCode("FD-0998")).isFalse();
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("存在しない商品は404画面")
    void notFound() throws Exception {
        mvc.perform(get("/products/{id}", 99999)).andExpect(status().isNotFound()).andExpect(view().name("error/404"));
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("CSV出力はBOM付きUTF-8でヘッダー行を含む")
    void csv() throws Exception {
        byte[] body = mvc.perform(get("/products/csv").param("category", "DRINK"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        String text = new String(body, java.nio.charset.StandardCharsets.UTF_8);
        assertThat(text).startsWith("\uFEFF商品コード,");
        assertThat(text.lines().count()).isEqualTo(1 + 5);
    }
}
