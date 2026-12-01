package vn.rikkei.cinemabox.booking;

import lombok.*;
import vn.rikkei.cinemabox.customer.Customer;

import java.time.LocalDateTime;

// { "id": 3, "customerName": "Nguy n Văn An",
//ễ
//ỏ
//  "movieTitle": "Hành Tinh Cát Đ ", "startTime": "2026-12-04T20:30:00",
//  "quantity": 2, "totalAmount": 180000, "status": "CANCELLED" }

public class BookingDetailResponse {
    private Long id;
    private String customerName;
    private String movieTitle;
    private LocalDateTime startTime;
    private Integer quantity;
    private Long totalAmount;
    private String status;

    public BookingDetailResponse(Long id, String customerName, String movieTitle, LocalDateTime startTime, Integer quantity, Long totalAmount, String status) {
        this.id = id;
        this.customerName = customerName;
        this.movieTitle = movieTitle;
        this.startTime = startTime;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
    }



    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Long getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Long totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}