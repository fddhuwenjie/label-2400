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
import java.io.PrintWriter;

/**
 * 添加会议室信息的Servlet
 */
public class AddServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(AddServlet.class);
    private MeetingRoomService meetingRoomService = new MeetingRoomService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        // GET请求跳转到列表页
        response.sendRedirect("list");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        logger.info("收到添加会议室请求");
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        // 判断是否为Ajax请求
        String xRequestedWith = request.getHeader("X-Requested-With");
        boolean isAjax = "XMLHttpRequest".equals(xRequestedWith);
        
        try {
            // 获取表单数据
            String name = request.getParameter("name");
            String capacityStr = request.getParameter("capacity");
            String department = request.getParameter("department");
            String statusStr = request.getParameter("roomStatus");
            
            logger.debug("接收参数: name={}, capacity={}, department={}, roomStatus={}", 
                    name, capacityStr, department, statusStr);
            
            // 参数校验
            if (name == null || name.trim().isEmpty()) {
                logger.warn("参数校验失败: 会议室名称为空");
                handleError(request, response, isAjax, "会议室名称不能为空");
                return;
            }
            if (department == null || department.trim().isEmpty()) {
                logger.warn("参数校验失败: 所属部门为空");
                handleError(request, response, isAjax, "所属部门不能为空");
                return;
            }
            
            int capacity;
            try {
                capacity = Integer.parseInt(capacityStr);
                if (capacity <= 0) {
                    logger.warn("参数校验失败: 容纳人数<=0, value={}", capacityStr);
                    handleError(request, response, isAjax, "容纳人数必须是大于0的数字");
                    return;
                }
            } catch (NumberFormatException e) {
                logger.warn("参数校验失败: 容纳人数格式错误, value={}", capacityStr);
                handleError(request, response, isAjax, "容纳人数必须是有效的数字");
                return;
            }
            
            int status = 0;
            if (statusStr != null && !statusStr.isEmpty()) {
                try {
                    status = Integer.parseInt(statusStr);
                    if (status < 0 || status > 2) {
                        status = 0;
                    }
                } catch (NumberFormatException e) {
                    status = 0;
                }
            }
            
            // 创建会议室对象
            MeetingRoom room = new MeetingRoom();
            room.setName(name.trim());
            room.setCapacity(capacity);
            room.setDepartment(department.trim());
            room.setStatus(status);
            
            // 调用Service添加会议室
            boolean result = meetingRoomService.add(room);
            logger.info("添加会议室结果: {}, name={}", result ? "成功" : "失败", name);
            
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                PrintWriter out = response.getWriter();
                if (result) {
                    out.print("{\"success\":true,\"message\":\"添加成功！\"}");
                } else {
                    out.print("{\"success\":false,\"message\":\"添加失败！\"}");
                }
                out.flush();
                out.close();
            } else {
                if (result) {
                    // 成功：跳转到结果页显示成功提示，点击确定后跳转到列表页
                    request.setAttribute("message", "添加成功！");
                    request.setAttribute("success", true);
                    request.getRequestDispatcher("/result.jsp").forward(request, response);
                } else {
                    // 失败：跳转到结果页显示失败提示，点击确定后跳转到添加页
                    request.setAttribute("message", "添加失败，请重试！");
                    request.setAttribute("success", false);
                    request.getRequestDispatcher("/result.jsp").forward(request, response);
                }
            }
        } catch (Exception e) {
            logger.error("添加会议室异常", e);
            handleError(request, response, isAjax, "系统错误，请稍后重试");
        }
    }
    
    private void handleError(HttpServletRequest request, HttpServletResponse response, 
            boolean isAjax, String message) throws ServletException, IOException {
        logger.warn("处理错误: {}", message);
        if (isAjax) {
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.print("{\"success\":false,\"message\":\"" + message + "\"}");
            out.flush();
            out.close();
        } else {
            // 失败时跳回添加页面
            request.setAttribute("error", message);
            request.getRequestDispatcher("/add.jsp").forward(request, response);
        }
    }
}
