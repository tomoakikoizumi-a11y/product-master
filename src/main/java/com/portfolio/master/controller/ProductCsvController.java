package com.portfolio.master.controller;

import com.portfolio.master.domain.Product;
import com.portfolio.master.form.ProductSearchForm;
import com.portfolio.master.service.ProductService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** 検索結果のCSVダウンロード。Excelで文字化けしないようBOM付きUTF-8で出力する。 */
@RestController
public class ProductCsvController {

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    private static final DateTimeFormatter FILE_DT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final ProductService service;

    public ProductCsvController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/products/csv")
    public ResponseEntity<byte[]> download(@ModelAttribute ProductSearchForm searchForm) {
        List<Product> products = service.searchAll(searchForm);

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("商品コード,商品名,カテゴリ,単価,在庫数,状態,説明,更新日時,更新者\r\n");
        for (Product p : products) {
            sb.append(String.join(",",
                    csv(p.getProductCode()),
                    csv(p.getProductName()),
                    csv(p.getCategory().getLabel()),
                    String.valueOf(p.getUnitPrice()),
                    String.valueOf(p.getStock()),
                    csv(p.isActive() ? "有効" : "無効"),
                    csv(p.getDescription()),
                    csv(p.getUpdatedAt().format(DT)),
                    csv(p.getUpdatedBy())))
              .append("\r\n");
        }

        String fileName = "products_" + LocalDateTime.now().format(FILE_DT) + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName, StandardCharsets.UTF_8).build().toString())
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** ダブルクォート・カンマ・改行を含む値をCSVの規則に従ってエスケープする。 */
    static String csv(String value) {
        if (value == null) {
            return "";
        }
        // Excelで数式として解釈される値（CSVインジェクション）を無害化
        String v = value;
        if (!v.isEmpty() && "=+-@".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
