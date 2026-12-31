package com.logistics.api.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("t_order")
public class OrderEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long shipperId;
    private Long driverId;
    private String originCity;
    private String destinationCity;
    private String cargoName;
    private String cargoType;
    private BigDecimal weight;
    private BigDecimal volume;
    private BigDecimal distanceKm;
    private BigDecimal estimatedPrice;
    private BigDecimal aiPriceLow;
    private BigDecimal aiPriceHigh;
    private BigDecimal dealPrice;
    private BigDecimal etaHours;
    private String delayRisk;
    private String escrowState;
    private String state;
    private String remark;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Long getShipperId() { return shipperId; }
    public void setShipperId(Long shipperId) { this.shipperId = shipperId; }
    public Long getDriverId() { return driverId; }
    public void setDriverId(Long driverId) { this.driverId = driverId; }
    public String getOriginCity() { return originCity; }
    public void setOriginCity(String originCity) { this.originCity = originCity; }
    public String getDestinationCity() { return destinationCity; }
    public void setDestinationCity(String destinationCity) { this.destinationCity = destinationCity; }
    public String getCargoName() { return cargoName; }
    public void setCargoName(String cargoName) { this.cargoName = cargoName; }
    public String getCargoType() { return cargoType; }
    public void setCargoType(String cargoType) { this.cargoType = cargoType; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
    public BigDecimal getVolume() { return volume; }
    public void setVolume(BigDecimal volume) { this.volume = volume; }
    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }
    public BigDecimal getEstimatedPrice() { return estimatedPrice; }
    public void setEstimatedPrice(BigDecimal estimatedPrice) { this.estimatedPrice = estimatedPrice; }
    public BigDecimal getAiPriceLow() { return aiPriceLow; }
    public void setAiPriceLow(BigDecimal aiPriceLow) { this.aiPriceLow = aiPriceLow; }
    public BigDecimal getAiPriceHigh() { return aiPriceHigh; }
    public void setAiPriceHigh(BigDecimal aiPriceHigh) { this.aiPriceHigh = aiPriceHigh; }
    public BigDecimal getDealPrice() { return dealPrice; }
    public void setDealPrice(BigDecimal dealPrice) { this.dealPrice = dealPrice; }
    public BigDecimal getEtaHours() { return etaHours; }
    public void setEtaHours(BigDecimal etaHours) { this.etaHours = etaHours; }
    public String getDelayRisk() { return delayRisk; }
    public void setDelayRisk(String delayRisk) { this.delayRisk = delayRisk; }
    public String getEscrowState() { return escrowState; }
    public void setEscrowState(String escrowState) { this.escrowState = escrowState; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
