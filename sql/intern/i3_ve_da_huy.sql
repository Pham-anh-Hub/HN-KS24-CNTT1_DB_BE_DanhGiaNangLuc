-- I3. Danh sách vé đã huỷ (xem đề). Viết MỘT câu SELECT bên dưới, kết thúc bằng dấu ;

select customer_id, full_name, email, title, created_at
from bookings b join customers c on c.id = b.customer_id
join showtimes s on b.showtime_id = s.id
join movies m on s.movie_id = m.id
where b.status = 'CANCELLED'
order by created_at desc;