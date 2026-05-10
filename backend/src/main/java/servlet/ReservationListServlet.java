package servlet;

import entity.MeetingReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.MeetingReservationService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 预约列表 Servlet
 */
public class ReservationListServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ReservationListServlet.class);
    private MeetingReservationService reservationService = new MeetingReservationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logger.info("收到预约列表查询请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            List<MeetingReservation> reservationList = reservationService.findAll();
            request.setAttribute("reservationList", reservationList);
            logger.info("查询预约列表成功，共{}条记录", reservationList.size());
        } catch (Exception e) {
            logger.error("查询预约列表异常", e);
            request.setAttribute("error", e.getMessage());
        }

        request.getRequestDispatcher("/reservation-list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
