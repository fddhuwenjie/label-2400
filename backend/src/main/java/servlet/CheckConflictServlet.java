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
import java.util.List;
import java.util.Map;

public class CheckConflictServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(CheckConflictServlet.class);
    private ReservationService reservationService = new ReservationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        PrintWriter out = response.getWriter();
        try {
            String roomIdStr = request.getParameter("roomId");
            String startTime = request.getParameter("startTime");
            String endTime = request.getParameter("endTime");

            logger.debug("冲突检测: roomId={}, startTime={}, endTime={}", roomIdStr, startTime, endTime);

            if (roomIdStr == null || roomIdStr.isEmpty() || startTime == null || startTime.isEmpty() || endTime == null || endTime.isEmpty()) {
                out.print("{\"conflict\":false,\"valid\":false,\"message\":\"参数不完整\"}");
                out.flush();
                out.close();
                return;
            }

            int roomId = Integer.parseInt(roomIdStr);
            Map<String, Object> result = reservationService.checkConflict(roomId, startTime, endTime);

            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"conflict\":").append(result.get("conflict")).append(",");
            json.append("\"valid\":").append(result.get("valid")).append(",");
            json.append("\"message\":\"").append(escapeJson(String.valueOf(result.get("message")))).append("\"");

            if (result.containsKey("conflicts")) {
                @SuppressWarnings("unchecked")
                List<Reservation> conflicts = (List<Reservation>) result.get("conflicts");
                json.append(",\"conflicts\":[");
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                for (int i = 0; i < conflicts.size(); i++) {
                    Reservation r = conflicts.get(i);
                    if (i > 0) json.append(",");
                    json.append("{");
                    json.append("\"topic\":\"").append(escapeJson(r.getTopic())).append("\",");
                    json.append("\"startTime\":\"").append(r.getStartTime() != null ? sdf.format(r.getStartTime()) : "").append("\",");
                    json.append("\"endTime\":\"").append(r.getEndTime() != null ? sdf.format(r.getEndTime()) : "").append("\",");
                    json.append("\"roomName\":\"").append(escapeJson(r.getRoomName() != null ? r.getRoomName() : "")).append("\",");
                    json.append("\"attendees\":").append(r.getAttendees());
                    json.append("}");
                }
                json.append("]");
            }

            json.append("}");
            out.print(json.toString());
        } catch (NumberFormatException e) {
            out.print("{\"conflict\":false,\"valid\":false,\"message\":\"会议室编号格式错误\"}");
        } catch (Exception e) {
            logger.error("冲突检测异常", e);
            out.print("{\"conflict\":false,\"valid\":false,\"message\":\"系统错误\"}");
        } finally {
            out.flush();
            out.close();
        }
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }
}
