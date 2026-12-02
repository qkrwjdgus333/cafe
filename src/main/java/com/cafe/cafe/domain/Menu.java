package com.cafe.cafe.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Menu {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "menu_id")
    private UUID id;

    @Column(name = "menu_name", unique = true, nullable = false, length = 50)
    private String name;

    @Column(name = "image_url")
    private String url;
}
