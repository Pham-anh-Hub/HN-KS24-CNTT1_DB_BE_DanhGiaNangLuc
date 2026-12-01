-- F3. Phim bán chạy (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;

select title, count(b.id) as so_luot_dat, sum(b.quantity) as tong_ve
from bookings b join showtimes s on s.id = b.showtime_id and b.status = 'CONFIRMED'
join movies m on m.id = s.movie_id
group by b.id
having count(b.id) >= 2
order by tong_ve desc, title asc;
