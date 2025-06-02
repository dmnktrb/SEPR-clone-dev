package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

import at.ac.tuwien.sepr.groupphase.backend.entity.MerchProduct;

import java.time.LocalDateTime;
import java.util.List;

public class MyMerchandiseDto {
    Long orderId;
    List<SimpleMerchProductDto> merchProducts;
    Long totalPrice;
    LocalDateTime orderDate;

    public MyMerchandiseDto(Long orderId, List<SimpleMerchProductDto> merchProducts, Long totalPrice, LocalDateTime orderDate) {
        this.merchProducts = merchProducts;
        this.orderId = orderId;
        this.totalPrice = totalPrice;
        this.orderDate = orderDate;
    }


    public Long getOrderId() {
        return orderId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }


    public List<SimpleMerchProductDto> getMerchProducts() {
        return merchProducts;
    }

    public Long getTotalPrice() {
        return totalPrice;
    }
}
