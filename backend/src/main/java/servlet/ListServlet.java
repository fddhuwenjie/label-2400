package servlet;

import entity.MeetingRoom;
import entity.Reservation;
import service.MeetingRoomService;
import service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ListServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ListServlet.class);
    private MeetingRoomService meetingRoomService = new MeetingRoomService();
    private ReservationService reservationService = new ReservationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logger.info("收到会议室列表查询请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            List<MeetingRoom> roomList = meetingRoomService.findAll();

            int[] statusCounts = meetingRoomService.countByStatus();

            Map<Integer, Reservation> nextMeetings = reservationService.findNextMeetings(roomList);

            request.setAttribute("roomList", roomList);
            request.setAttribute("freeCount", statusCounts[0]);
            request.setAttribute("reservedCount", statusCounts[1]);
            request.setAttribute("inuseCount", statusCounts[2]);
            request.setAttribute("nextMeetings", nextMeetings);

            logger.info("查询成功，转发到list.jsp");
            request.getRequestDispatcher("/list.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("查询会议室列表异常", e);
            throw e;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
