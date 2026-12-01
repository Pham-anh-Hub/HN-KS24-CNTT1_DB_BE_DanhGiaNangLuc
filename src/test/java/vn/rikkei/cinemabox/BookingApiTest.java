package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import vn.rikkei.cinemabox.booking.Booking;
import vn.rikkei.cinemabox.booking.BookingRepository;
import vn.rikkei.cinemabox.movie.MovieRepository;
import vn.rikkei.cinemabox.showtime.RoomRepository;
import vn.rikkei.cinemabox.showtime.Showtime;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BookingApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RoomRepository roomRepository;

    private Showtime createTestShowtime(long price, int availableSeats) {
        Showtime showtime = new Showtime();
        showtime.setMovie(movieRepository.findById(1L).orElseThrow());
        showtime.setRoom(roomRepository.findById(1L).orElseThrow());
        showtime.setStartTime(LocalDateTime.of(2026, 12, 10, 19, 0));
        showtime.setPrice(price);
        showtime.setAvailableSeats(availableSeats);
        return showtimeRepository.save(showtime);
    }

    @Test
    void datVeThanhCongStandardVaGoldGiam15PhanTram() throws Exception {
        Showtime showtime = createTestShowtime(85_001L, 10);

        // Khách STANDARD (id=2): 2 * 85001 = 170002
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":2,\"showtimeId\":" + showtime.getId() + ",\"quantity\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerId").value(2))
                .andExpect(jsonPath("$.showtimeId").value(showtime.getId()))
                .andExpect(jsonPath("$.quantity").value(2))
                .andExpect(jsonPath("$.totalAmount").value(170002))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentRef").isNotEmpty())
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        // Khách GOLD (id=1): 1 * 85001 * 85 / 100 = 72250 (làm tròn xuống tới đồng)
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":1,\"showtimeId\":" + showtime.getId() + ",\"quantity\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(72250))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        Showtime updated = showtimeRepository.findById(showtime.getId()).orElseThrow();
        assertEquals(7, updated.getAvailableSeats());
    }

    @Test
    void validationSaiTra400ValidationFailed() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":2,\"showtimeId\":9,\"quantity\":9}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.details[0].field").value("quantity"));
    }

    @Test
    void khachHoacSuatChieuKhongTonTaiTra404() throws Exception {
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":9999,\"showtimeId\":9,\"quantity\":2}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void khongDuGheTra409VaKhongThayDoiDuLieu() throws Exception {
        Showtime showtime = createTestShowtime(80_000L, 2);

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":2,\"showtimeId\":" + showtime.getId() + ",\"quantity\":3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("NOT_ENOUGH_SEATS"));

        assertEquals(2, showtimeRepository.findById(showtime.getId()).orElseThrow().getAvailableSeats());
    }

    @Test
    void thanhToanTuChoiTra402VaHoanTacDuLieu() throws Exception {
        // 5 vé * 250.000 = 1.250.000 > 1.000.000 -> FakePaymentGateway ném PaymentFailedException
        Showtime showtime = createTestShowtime(250_000L, 10);
        long bookingsBefore = bookingRepository.count();

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":2,\"showtimeId\":" + showtime.getId() + ",\"quantity\":5}"))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.status").value(402))
                .andExpect(jsonPath("$.error").value("PAYMENT_FAILED"));

        Showtime after = showtimeRepository.findById(showtime.getId()).orElseThrow();
        assertEquals(10, after.getAvailableSeats());
        assertEquals(bookingsBefore, bookingRepository.count());
    }

    @Test
    void datVeDongThoiNhieuThreadKhongBanVuotGheVaNhatQuan() throws Exception {
        int initialSeats = 10;
        // Giá 250.000: đặt 2 vé = 500.000 (thành công), đặt 5 vé = 1.250.000 (bị từ chối 402)
        Showtime showtime = createTestShowtime(250_000L, initialSeats);

        int totalThreads = 12;
        ExecutorService pool = Executors.newFixedThreadPool(totalThreads);
        CountDownLatch ready = new CountDownLatch(totalThreads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();

        for (int i = 0; i < totalThreads; i++) {
            final int qty = (i % 4 == 0) ? 5 : 2; // 3 request bị từ chối 402, 9 request hợp lệ cần 18 ghế (chỉ 10 ghế trống)
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                MvcResult res = mvc.perform(post("/api/bookings")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"customerId\":2,\"showtimeId\":" + showtime.getId() + ",\"quantity\":" + qty + "}"))
                        .andReturn();
                return res.getResponse().getStatus();
            }));
        }

        ready.await();
        start.countDown();

        int createdCount = 0;
        int conflictCount = 0;
        int paymentFailedCount = 0;
        for (Future<Integer> f : futures) {
            int status = f.get();
            if (status == 201) createdCount++;
            else if (status == 409) conflictCount++;
            else if (status == 402) paymentFailedCount++;
        }
        pool.shutdown();

        Showtime finalShowtime = showtimeRepository.findById(showtime.getId()).orElseThrow();
        List<Booking> confirmed = bookingRepository.findAll().stream()
                .filter(b -> b.getShowtime().getId().equals(showtime.getId()) && "CONFIRMED".equals(b.getStatus()))
                .toList();

        int soldSeats = confirmed.stream().mapToInt(Booking::getQuantity).sum();
        assertTrue(finalShowtime.getAvailableSeats() >= 0);
        assertEquals(initialSeats, finalShowtime.getAvailableSeats() + soldSeats);
        assertEquals(5, createdCount); // 10 ghế / 2 ghế mỗi đơn = đúng 5 đơn thành công
        assertEquals(totalThreads, createdCount + conflictCount + paymentFailedCount);
        for (Booking b : confirmed) {
            assertNotNull(b.getPaymentRef());
        }
    }
}
