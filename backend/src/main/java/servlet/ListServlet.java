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
 * 查询所有会议室信息的Servlet
 */
public class ListServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ListServlet.class);
    private MeetingRoomService meetingRoomService = new MeetingRoomService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        logger.info("收到会议室列表查询请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        try {
            // 查询所有会议室，按容纳人数降序排列
            List<MeetingRoom> roomList = meetingRoomService.findAll();
            
            // 统计各状态数量
            int[] statusCounts = meetingRoomService.countByStatus();
            
            // 将数据存入request域
            request.setAttribute("roomList", roomList);
            request.setAttribute("freeCount", statusCounts[0]);
            request.setAttribute("reservedCount", statusCounts[1]);
            request.setAttribute("inuseCount", statusCounts[2]);
            
            logger.info("查询成功，转发到list.jsp");
            // 转发到列表页面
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
