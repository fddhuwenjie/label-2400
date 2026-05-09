package servlet;

import service.MeetingRoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 删除会议室信息的Servlet（Ajax异步请求）
 */
public class DeleteServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(DeleteServlet.class);
    private MeetingRoomService meetingRoomService = new MeetingRoomService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        logger.info("收到删除会议室请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        
        PrintWriter out = response.getWriter();
        
        try {
            // 获取要删除的会议室ID
            String idStr = request.getParameter("id");
            logger.debug("删除参数: id={}", idStr);
            
            int id = Integer.parseInt(idStr);
            
            // 调用Service删除会议室
            boolean result = meetingRoomService.delete(id);
            logger.info("删除会议室结果: {}, id={}", result ? "成功" : "失败", id);
            
            // 返回JSON格式的响应
            if (result) {
                out.print("{\"success\":true,\"message\":\"删除成功！\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"删除失败！\"}");
            }
        } catch (NumberFormatException e) {
            logger.warn("删除参数格式错误: {}", request.getParameter("id"));
            out.print("{\"success\":false,\"message\":\"参数格式错误\"}");
        } catch (Exception e) {
            logger.error("删除会议室异常", e);
            out.print("{\"success\":false,\"message\":\"删除失败：" + e.getMessage() + "\"}");
        } finally {
            out.flush();
            out.close();
        }
    }
}
