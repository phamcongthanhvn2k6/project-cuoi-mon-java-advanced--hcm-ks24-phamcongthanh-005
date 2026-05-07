package service.booking;

import dao.booking.FeedbackDAO;

public class FeedbackService {
    private final FeedbackDAO feedbackDAO;

    public FeedbackService() {
        this.feedbackDAO = new FeedbackDAO();
    }

    /**
     * Gửi đánh giá cho một cuộc họp đã kết thúc
     */
    public boolean submit(int bookingId, int rating, String comment) {
        if (rating < 1 || rating > 5) return false;
        return feedbackDAO.save(bookingId, rating, comment);
    }

    /**
     * Lấy điểm đánh giá trung bình của một phòng họp
     */
    public double getAverageRating(int roomId) {
        return feedbackDAO.getAverageRatingByRoom(roomId);
    }
}
