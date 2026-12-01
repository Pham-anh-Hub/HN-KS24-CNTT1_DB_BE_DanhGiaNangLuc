-- F2. Doanh thu theo phòng chiếu (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;
-- : room_name, so_suat (số suất chiếu của phòng, mỗi suất đếm một
# lần), doanh_thu (tổng total_amount). Phòng chưa có vé CONFIRMED thì
# doanh_thu bằng 0, không để NULL.

select room_name, count(s.id) as so_suat, coalesce(sum(total_amount), 0) as doanh_thu
from rooms r join showtimes s on r.id = s.room_id
join bookings b on s.id = b.showtime_id
where b.status = 'CONFIRMED'
order by doanh_thu desc, room_name asc;