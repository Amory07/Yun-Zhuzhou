package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.vo.Vos;
import com.zhuzhou.yun.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "全文检索", description = "景点、攻略与非遗统一检索；ES 未安装时走 MySQL+Redis 适配层")
@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @Operation(summary = "统一检索", description = "示例 keyword=炎帝陵&type=all；type 取 all/spot/content")
    @GetMapping
    public R<Vos.SearchVO> search(@Valid Dtos.SearchRequest req) { return R.ok(searchService.search(req)); }

    @Operation(summary = "热门搜索词", description = "取搜索次数前 10")
    @GetMapping("/hot")
    public R<List<String>> hot() { return R.ok(searchService.hotKeywords()); }
}
