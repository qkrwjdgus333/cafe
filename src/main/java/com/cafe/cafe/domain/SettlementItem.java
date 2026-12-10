package com.cafe.cafe.domain;

import java.util.UUID;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity 
@Getter 
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = @UniqueConstraint (columnNames = {"settlement_id", "menu_id", "takeout"}))
public class SettlementItem {

    SettlementItem(Settlement settlement, Menu menu, boolean takeout, int quantity) {
        this.settlement = settlement;
        this.menu = menu;
        this.takeout = takeout;
        this.quantity = quantity;
    }

    @Id 
    @UuidGenerator (style = UuidGenerator.Style.VERSION_7)
    @Column(name = "settlement_item_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "settlement_id", nullable = false)
    private Settlement settlement;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn (name = "menu_id", nullable = false)
    private Menu menu;

    @Column(nullable = false)
    private boolean takeout;

    @Column(nullable = false)
    private int quantity;
    
}
