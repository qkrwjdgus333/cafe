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
public class Ingredient {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "ingredient_id")
    private UUID id;

    @Column(name = "ingredient_name", nullable = false, unique = true, length = 50)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "ingredient_type", nullable = false, length=20)
    private IngredientType type;

    @Column(nullable = false, length = 10)
    private String unit;

    @Column(nullable = false)
    private int amount;

    @Column(nullable = false)
    private int safeAmount;

    public boolean isShortage() {
        return this.amount < this.safeAmount;
    }

    public StockStatus stockStatus(){
        return isShortage() ? StockStatus.SHORTAGE : StockStatus.NORMAL;
    }

    public void decrease(int usedAmount) {
        this.amount = Math.max(0, this.amount - usedAmount);
    }

    public int lackAmount() {
        return this.safeAmount - this.amount;
    }
}
