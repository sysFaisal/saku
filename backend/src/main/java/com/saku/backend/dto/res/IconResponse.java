package com.saku.backend.dto.res;

import com.saku.backend.entity.enums.IconCategory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IconResponse {
    private Integer id;
    private String name;
    private IconCategory category;
}
