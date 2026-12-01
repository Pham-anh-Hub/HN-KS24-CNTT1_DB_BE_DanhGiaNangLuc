-- F1. Lệnh CREATE TABLE promotions (xem đề).
-- Chỉ tạo bảng promotions, không sửa bảng có sẵn.
create table promotions (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(20) unique not null ,
    discount_percent  int check ( discount_percent >=1 and discount_percent <=50) not null ,
    constraint fk_movie_id foreign key (movie_id) references movies(id),
    valid_from date not null ,
    valid_to date not null ,
    created_at datetime not null default (current_timestamp)
);