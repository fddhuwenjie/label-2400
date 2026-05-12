package servlet;

import entity.MeetingRoom;
import service.MeetingRoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 预约页面Servlet
 */
public class ReservationFormServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ReservationFormServlet.class);
    private MeetingRoomService meetingRoomService = new MeetingRoomService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logger.info("收到预约页面请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        try {
            List<MeetingRoom> roomList = meetingRoomService.findAll();
            request.setAttribute("roomList", roomList);

            String roomIdParam = request.getParameter("roomId");
            if (roomIdParam != null && !roomIdParam.isEmpty()) {
                request.setAttribute("selectedRoomId", Integer.parseInt(roomIdParam));
            }

            logger.info("转发到预约页面");
            request.getRequestDispatcher("/reserve.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("预约页面异常", e);
            throw e;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
