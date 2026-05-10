package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import entity.MeetingReservation;
import entity.MeetingRoom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.MeetingReservationService;
import service.MeetingRoomService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 添加会议室预约的 Servlet
 */
public class ReservationAddServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ReservationAddServlet.class);
    private MeetingReservationService reservationService = new MeetingReservationService();
    private MeetingRoomService roomService = new MeetingRoomService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String roomIdStr = request.getParameter("roomId");
        if (roomIdStr != null && !roomIdStr.isEmpty()) {
            MeetingRoom room = roomService.findById(Integer.parseInt(roomIdStr));
            request.setAttribute("room", room);
        }
        request.getRequestDispatcher("/reservation.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logger.info("收到添加预约请求");
        request.setCharacterEncoding("UTF-8");

        String accept = request.getHeader("Accept");
        boolean isAjax = accept != null && accept.contains("application/json");

        if (isAjax) {
            handleAjaxRequest(request, response);
        } else {
            handleFormRequest(request, response);
        }
    }

    private void handleAjaxRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();
        PrintWriter out = response.getWriter();
        ObjectMapper mapper = new ObjectMapper();

        try {
            MeetingReservation reservation = buildReservation(request);
            boolean success = reservationService.add(reservation);

            if (success) {
                MeetingRoom room = roomService.findById(reservation.getRoomId());
                if (room != null && room.getStatus() == 0) {
                    roomService.updateStatus(reservation.getRoomId(), 1);
                }
                result.put("success", true);
                result.put("message", "预约成功！");
            } else {
                result.put("success", false);
                result.put("message", "预约失败，请稍后重试");
            }
        } catch (Exception e) {
            logger.error("添加预约异常", e);
            result.put("success", false);
            result.put("message", e.getMessage());
        }

        out.print(mapper.writeValueAsString(result));
        out.flush();
    }

    private void handleFormRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            MeetingReservation reservation = buildReservation(request);
            boolean success = reservationService.add(reservation);

            if (success) {
                MeetingRoom room = roomService.findById(reservation.getRoomId());
                if (room != null && room.getStatus() == 0) {
                    roomService.updateStatus(reservation.getRoomId(), 1);
                }
                request.setAttribute("success", true);
                request.setAttribute("message", "预约成功！");
            } else {
                request.setAttribute("success", false);
                request.setAttribute("message", "预约失败，请稍后重试");
            }
        } catch (Exception e) {
            logger.error("添加预约异常", e);
            request.setAttribute("success", false);
            request.setAttribute("message", e.getMessage());
        }
        request.getRequestDispatcher("/result.jsp").forward(request, response);
    }

    private MeetingReservation buildReservation(HttpServletRequest request) throws Exception {
        MeetingReservation reservation = new MeetingReservation();

        String roomIdStr = request.getParameter("roomId");
        String topic = request.getParameter("topic");
        String attendeesStr = request.getParameter("attendees");
        String startTimeStr = request.getParameter("startTime");
        String endTimeStr = request.getParameter("endTime");

        if (roomIdStr == null || roomIdStr.isEmpty()) {
            throw new RuntimeException("请选择会议室");
        }
        reservation.setRoomId(Integer.parseInt(roomIdStr));

        if (topic == null || topic.trim().isEmpty()) {
            throw new RuntimeException("请输入会议主题");
        }
        reservation.setTopic(topic);

        if (attendeesStr != null && !attendeesStr.isEmpty()) {
            reservation.setAttendees(Integer.parseInt(attendeesStr));
        } else {
            reservation.setAttendees(1);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        if (startTimeStr != null && !startTimeStr.isEmpty()) {
            reservation.setStartTime(sdf.parse(startTimeStr));
        }
        if (endTimeStr != null && !endTimeStr.isEmpty()) {
            reservation.setEndTime(sdf.parse(endTimeStr));
        }

        reservation.setStatus(0);
        return reservation;
    }
}
