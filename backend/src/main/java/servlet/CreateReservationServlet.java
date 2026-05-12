package servlet;

import entity.MeetingReservation;
import entity.MeetingRoom;
import service.MeetingReservationService;
import service.MeetingRoomService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 创建预约Servlet
 */
public class CreateReservationServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(CreateReservationServlet.class);
    private MeetingReservationService reservationService = new MeetingReservationService();
    private MeetingRoomService meetingRoomService = new MeetingRoomService();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logger.info("收到创建预约请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();
        PrintWriter out = response.getWriter();

        try {
            String roomIdStr = request.getParameter("roomId");
            String topic = request.getParameter("topic");
            String attendeesStr = request.getParameter("attendees");
            String startTimeStr = request.getParameter("startTime");
            String endTimeStr = request.getParameter("endTime");

            logger.debug("预约参数: roomId={}, topic={}, attendees={}, startTime={}, endTime={}",
                    roomIdStr, topic, attendeesStr, startTimeStr, endTimeStr);

            if (roomIdStr == null || roomIdStr.isEmpty()) {
                result.put("success", false);
                result.put("message", "请选择会议室");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            if (topic == null || topic.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入会议主题");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            if (attendeesStr == null || attendeesStr.isEmpty()) {
                result.put("success", false);
                result.put("message", "请输入参会人数");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            if (startTimeStr == null || startTimeStr.isEmpty() || endTimeStr == null || endTimeStr.isEmpty()) {
                result.put("success", false);
                result.put("message", "请选择开始时间和结束时间");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            int roomId = Integer.parseInt(roomIdStr);
            int attendees = Integer.parseInt(attendeesStr);

            MeetingRoom room = meetingRoomService.findById(roomId);
            if (room == null) {
                result.put("success", false);
                result.put("message", "会议室不存在");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            if (attendees > room.getCapacity()) {
                result.put("success", false);
                result.put("message", "参会人数超过会议室容量（最多" + room.getCapacity() + "人）");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date startTime = sdf.parse(startTimeStr);
            Date endTime = sdf.parse(endTimeStr);

            if (startTime.after(endTime)) {
                result.put("success", false);
                result.put("message", "开始时间不能晚于结束时间");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            if (endTime.before(new Date())) {
                result.put("success", false);
                result.put("message", "结束时间不能早于当前时间");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            List<MeetingReservation> conflicts = reservationService.checkConflict(roomId, startTime, endTime, null);
            if (!conflicts.isEmpty()) {
                result.put("success", false);
                result.put("message", "时间冲突，该时间段已被预约");
                result.put("conflicts", conflicts);
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            MeetingReservation reservation = new MeetingReservation();
            reservation.setRoomId(roomId);
            reservation.setTopic(topic.trim());
            reservation.setAttendees(attendees);
            reservation.setStartTime(startTime);
            reservation.setEndTime(endTime);
            reservation.setStatus(0);

            boolean success = reservationService.add(reservation);

            if (success) {
                meetingRoomService.updateStatus(roomId, 1);
            }

            result.put("success", success);
            result.put("message", success ? "预约成功" : "预约失败");
            result.put("reservationId", reservation.getId());

        } catch (NumberFormatException e) {
            logger.error("参数格式错误", e);
            result.put("success", false);
            result.put("message", "参数格式错误");
        } catch (Exception e) {
            logger.error("创建预约异常", e);
            result.put("success", false);
            result.put("message", e.getMessage() != null ? e.getMessage() : "创建预约失败");
        }

        out.print(objectMapper.writeValueAsString(result));
        out.flush();
    }
}
