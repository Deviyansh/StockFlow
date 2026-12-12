package com.stockflow.model;import java.math.BigDecimal;import java.time.Instant;import java.util.UUID;public record OrderView(UUID id,BigDecimal totalAmount,String status,Instant createdAt){}
