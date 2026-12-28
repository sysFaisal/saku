package com.saku.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.saku.backend.dto.res.IconResponse;
import com.saku.backend.entity.Icon;
import com.saku.backend.entity.enums.IconCategory;
import com.saku.backend.exception.NotFoundException;
import com.saku.backend.repository.IconRepository;

@Service
public class IconService {

    private final IconRepository iconRepository;

    public IconService(IconRepository iconRepository) {
        this.iconRepository = iconRepository;
    }

    public List<IconResponse> getIcons(IconCategory category) {
        List<Icon> icons = (category == null)
                ? iconRepository.findAllByOrderByIdAsc()
                : iconRepository.findAllByCategoryOrderByIdAsc(category);
        return icons.stream().map(this::toResponse).toList();
    }

    public Icon getIconById(Integer iconId) {
        return iconRepository.findById(iconId)
                .orElseThrow(() -> new NotFoundException("Icon tidak ditemukan"));
    }

    public IconResponse toResponse(Icon icon) {
        return new IconResponse(icon.getId(), icon.getName(), icon.getCategory());
    }
}
