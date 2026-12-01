package vn.rikkei.cinemabox.booking;

/** Ngoại lệ khi suất chiếu không còn đủ số ghế trống. */
public class NotEnoughSeatsException extends RuntimeException {

    public NotEnoughSeatsException(String message) {
        super(message);
    }
}
