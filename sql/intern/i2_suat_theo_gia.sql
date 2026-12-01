-- I2. Suất chiếu giá từ 90.000 đến 110.000
-- còn ghế (xem đề). Viết MỘT câu SELECT bên dưới,
-- kết thúc bằng dấu ;
select title, room_name, start_time, price from showtimes
where price >= 90000 and price <= 100 and available_seats >= 1
order by price desc, start_time asc;
