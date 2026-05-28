package com.warehouse.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "stock_movement", indexes = {
    @Index(name = "idx_stock_movement_inventory", columnList = "inventory_id"),
    @Index(name = "idx_stock_movement_status", columnList = "status"),
    @Index(name = "idx_stock_movement_from_location", columnList = "from_location_id"),
    @Index(name = "idx_stock_movement_to_location", columnList = "to_location_id")
})
public class StockMovement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id", nullable = false, foreignKey = @ForeignKey(name = "fk_stock_movement_inventory"))
    private Inventory inventory;

    @Column(nullable = false)
    private String sku;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_location_id", foreignKey = @ForeignKey(name = "fk_stock_movement_from_location"))
    private ShelfLocation fromLocation;

    @Column(name = "from_location_code")
    private String fromLocationCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_location_id", nullable = false, foreignKey = @ForeignKey(name = "fk_stock_movement_to_location"))
    private ShelfLocation toLocation;

    @Column(name = "to_location_code", nullable = false)
    private String toLocationCode;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private MovementStatus status;

    @Column(name = "operator_name")
    private String operatorName;

    private String remark;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum MovementStatus {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
