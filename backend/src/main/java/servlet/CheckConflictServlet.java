package servlet;

import entity.MeetingReservation;
import service.MeetingReservationService;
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
 * 冲突检测Servlet
 */
public class CheckConflictServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(CheckConflictServlet.class);
    private MeetingReservationService reservationService = new MeetingReservationService();
    private ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logger.info("收到冲突检测请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        Map<String, Object> result = new HashMap<>();
        PrintWriter out = response.getWriter();

        try {
            String roomIdStr = request.getParameter("roomId");
            String startTimeStr = request.getParameter("startTime");
            String endTimeStr = request.getParameter("endTime");

            logger.debug("冲突检测参数: roomId={}, startTime={}, endTime={}", roomIdStr, startTimeStr, endTimeStr);

            if (roomIdStr == null || roomIdStr.isEmpty()) {
                result.put("hasConflict", false);
                result.put("message", "请选择会议室");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            if (startTimeStr == null || startTimeStr.isEmpty() || endTimeStr == null || endTimeStr.isEmpty()) {
                result.put("hasConflict", false);
                result.put("message", "请选择开始时间和结束时间");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            int roomId = Integer.parseInt(roomIdStr);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            Date startTime = sdf.parse(startTimeStr);
            Date endTime = sdf.parse(endTimeStr);

            if (startTime.after(endTime)) {
                result.put("hasConflict", true);
                result.put("message", "开始时间不能晚于结束时间");
                out.print(objectMapper.writeValueAsString(result));
                return;
            }

            List<MeetingReservation> conflicts = reservationService.checkConflict(roomId, startTime, endTime, null);

            result.put("hasConflict", !conflicts.isEmpty());
            if (!conflicts.isEmpty()) {
                result.put("message", "该时间段已被预约");
                result.put("conflicts", conflicts);
            } else {
                result.put("message", "该时间段可用");
            }

            logger.debug("冲突检测结果: hasConflict={}", !conflicts.isEmpty());

        } catch (Exception e) {
            logger.error("冲突检测异常", e);
            result.put("hasConflict", false);
            result.put("message", "检测失败: " + e.getMessage());
        }

        out.print(objectMapper.writeValueAsString(result));
        out.flush();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
