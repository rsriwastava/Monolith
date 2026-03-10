package com.quantlab.core.model;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.time.Instant;


@Entity
@Table(name = "modify_order_logs")
@Getter
@Setter
public class ModifyOrderLogs extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE ,generator = "modify_order_logs_sequence")
    @SequenceGenerator(name = "modify_order_logs_sequence",initialValue = 1000,allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "modify_date_time", nullable = false)
    private Instant modifyDateTime;

    //divide by 1000 for decimal precision
    @Column(name = "modify_price", nullable = false)
    private Long modifyPrice;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "signal_id", nullable = false)
    private Long signalId;

    @Column(name = "leg_id", nullable = false)
    private Long legId;

    @Column(name = "modify_count", nullable = false)
    private Integer modifyCount;

    @Column(name = "user_id", nullable = false)
    private String userId;

    // XTS or TR
    @Column(name = "user_type", nullable = false)
    private String userType;

    @Column(name = "remarks", nullable = true)
    private String remarks;
}
