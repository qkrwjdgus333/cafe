package com.cafe.cafe.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Settlement {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "settlement_id")
    private UUID id;

    @Column(name = "settlement_date",unique = true, nullable = false)
    private LocalDate settlementDate;

    @Column(nullable = false)
    private LocalDateTime settledAt;

    @OneToMany(mappedBy = "settlement", cascade = CascadeType.ALL)
    private List<SettlementItem> items = new ArrayList<>();


    public static Settlement create(LocalDate settlementDate, LocalDateTime settledAt){
    Settlement settlement = new Settlement();
    settlement.settlementDate = settlementDate;
    settlement.settledAt = settledAt;

    return settlement;
    }

    public void addItem(Menu menu, boolean takeout, int quantity) {
            SettlementItem item = new SettlementItem(this, menu, takeout, quantity);
            this.items.add(item);
    }

}


