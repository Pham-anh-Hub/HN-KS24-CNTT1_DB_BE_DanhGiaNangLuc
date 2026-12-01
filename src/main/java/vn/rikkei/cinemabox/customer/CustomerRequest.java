package vn.rikkei.cinemabox.customer;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class CustomerRequest {
    @NotNull(message = "Vui lòng không để trống tên người dùng ")
    private String fullName;
    @NotNull(message = "Vui lòng không để trống email người dùng")
    private String email;
    private String phone;

    @Pattern(regexp = "^(STANDARD|GOLD)$", message = "memberLevel chỉ nhận STANDARD hoặc GOLD")
    private String memberLevel;

    public CustomerRequest(String fullName, String email, String phone, String memberLevel) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.memberLevel = memberLevel;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMemberLevel() {
        return memberLevel;
    }

    public void setMemberLevel(String memberLevel) {
        this.memberLevel = memberLevel;
    }
}
