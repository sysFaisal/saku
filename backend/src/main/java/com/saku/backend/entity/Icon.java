package com.saku.backend.entity;

import com.saku.backend.entity.enums.IconCategory;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "icon")
@Getter
@Setter
@NoArgsConstructor
public class Icon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "name", nullable = false, length = 30)
    @NotNull
    @Size(max = 30)
    private String name;

    /** unrecognised type ICON_CATEGORY — mapped as String, adjust as needed */
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    @NotNull
    private IconCategory category;
}
