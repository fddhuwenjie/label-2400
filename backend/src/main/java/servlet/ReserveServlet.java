package servlet;

import entity.Reservation;
import service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;

public class ReserveServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ReserveServlet.class);
    private ReservationService reservationService = new ReservationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("reserve.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logger.info("收到预约请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        PrintWriter out = response.getWriter();
        try {
            String roomIdStr = request.getParameter("roomId");
            String topic = request.getParameter("topic");
            String attendeesStr = request.getParameter("attendees");
            String startTime = request.getParameter("startTime");
            String endTime = request.getParameter("endTime");

            logger.debug("预约参数: roomId={}, topic={}, attendees={}, startTime={}, endTime={}",
                    roomIdStr, topic, attendeesStr, startTime, endTime);

            if (roomIdStr == null || roomIdStr.isEmpty()) {
                out.print("{\"success\":false,\"message\":\"请选择会议室\"}");
                out.flush();
                out.close();
                return;
            }
            if (topic == null || topic.trim().isEmpty()) {
                out.print("{\"success\":false,\"message\":\"会议主题不能为空\"}");
                out.flush();
                out.close();
                return;
            }
            if (attendeesStr == null || attendeesStr.isEmpty()) {
                out.print("{\"success\":false,\"message\":\"参会人数不能为空\"}");
                out.flush();
                out.close();
                return;
            }
            if (startTime == null || startTime.isEmpty()) {
                out.print("{\"success\":false,\"message\":\"请选择开始时间\"}");
                out.flush();
                out.close();
                return;
            }
            if (endTime == null || endTime.isEmpty()) {
                out.print("{\"success\":false,\"message\":\"请选择结束时间\"}");
                out.flush();
                out.close();
                return;
            }

            int roomId = Integer.parseInt(roomIdStr);
            int attendees = Integer.parseInt(attendeesStr);

            Reservation reservation = new Reservation();
            reservation.setRoomId(roomId);
            reservation.setTopic(topic.trim());
            reservation.setAttendees(attendees);

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            sdf.setLenient(false);
            reservation.setStartTime(sdf.parse(startTime));
            reservation.setEndTime(sdf.parse(endTime));

            boolean result = reservationService.reserve(reservation);
            logger.info("预约结果: {}, roomId={}", result ? "成功" : "失败", roomId);

            out.print("{\"success\":" + result + ",\"message\":\"" + (result ? "预约成功！" : "预约失败，请重试") + "\"}");
        } catch (IllegalArgumentException e) {
            logger.warn("预约参数校验失败: {}", e.getMessage());
            out.print("{\"success\":false,\"message\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            logger.error("预约异常", e);
            out.print("{\"success\":false,\"message\":\"系统错误，请稍后重试\"}");
        } finally {
            out.flush();
            out.close();
        }
    }
}
