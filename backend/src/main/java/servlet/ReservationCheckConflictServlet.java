package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import entity.MeetingReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.MeetingReservationService;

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
 * 检查预约时间冲突的 Servlet
 */
public class ReservationCheckConflictServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ReservationCheckConflictServlet.class);
    private MeetingReservationService reservationService = new MeetingReservationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logger.info("收到冲突检查请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();
        PrintWriter out = response.getWriter();
        ObjectMapper mapper = new ObjectMapper();

        try {
            String roomIdStr = request.getParameter("roomId");
            String startTimeStr = request.getParameter("startTime");
            String endTimeStr = request.getParameter("endTime");

            logger.debug("冲突检查参数: roomId={}, startTime={}, endTime={}", roomIdStr, startTimeStr, endTimeStr);

            if (roomIdStr == null || roomIdStr.isEmpty() ||
                    startTimeStr == null || startTimeStr.isEmpty() ||
                    endTimeStr == null || endTimeStr.isEmpty()) {
                result.put("success", false);
                result.put("message", "请填写完整的参数");
                out.print(mapper.writeValueAsString(result));
                return;
            }

            int roomId = Integer.parseInt(roomIdStr);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date startTime = sdf.parse(startTimeStr);
            Date endTime = sdf.parse(endTimeStr);

            if (endTime.before(startTime) || endTime.equals(startTime)) {
                result.put("success", false);
                result.put("hasConflict", true);
                result.put("message", "结束时间必须晚于开始时间");
                out.print(mapper.writeValueAsString(result));
                return;
            }

            List<MeetingReservation> conflicts = reservationService.checkConflict(roomId, startTime, endTime, null);

            if (!conflicts.isEmpty()) {
                result.put("success", true);
                result.put("hasConflict", true);
                result.put("message", "该时间段已有预约");

                Map<String, Object>[] conflictArr = new Map[conflicts.size()];
                for (int i = 0; i < conflicts.size(); i++) {
                    MeetingReservation c = conflicts.get(i);
                    Map<String, Object> conflictInfo = new HashMap<>();
                    conflictInfo.put("id", c.getId());
                    conflictInfo.put("topic", c.getTopic());
                    conflictInfo.put("startTime", c.getStartTimeText());
                    conflictInfo.put("endTime", c.getEndTimeText());
                    conflictInfo.put("attendees", c.getAttendees());
                    conflictArr[i] = conflictInfo;
                }
                result.put("conflicts", conflictArr);
            } else {
                result.put("success", true);
                result.put("hasConflict", false);
                result.put("message", "该时间段可以预约");
            }

            logger.info("冲突检查完成，结果: {}", result.get("hasConflict"));
        } catch (Exception e) {
            logger.error("冲突检查异常", e);
            result.put("success", false);
            result.put("message", "检查失败：" + e.getMessage());
        }

        out.print(mapper.writeValueAsString(result));
        out.flush();
    }
}
