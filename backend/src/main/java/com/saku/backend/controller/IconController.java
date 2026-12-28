package com.saku.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.saku.backend.dto.res.IconResponse;
import com.saku.backend.dto.res.WebResponse;
import com.saku.backend.entity.enums.IconCategory;
import com.saku.backend.service.IconService;

@RestController
@RequestMapping("/api/v1/icons")
public class IconController {

    private final IconService iconService;

    public IconController(IconService iconService) {
        this.iconService = iconService;
    }

    @GetMapping
    public ResponseEntity<WebResponse<List<IconResponse>>> getIcons(
            @RequestParam(required = false) IconCategory category) {
        List<IconResponse> data = iconService.getIcons(category);
        return ResponseEntity.ok(new WebResponse<>(
                HttpStatus.OK.value(),
                "Berhasil mengambil daftar icon",
                data
        ));
    }
}
