package servlet;

import dao.BaseDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import java.sql.*;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 会议室状态自动更新 Servlet
 * 容器启动时自动初始化，使用 ScheduledExecutorService 每 60 秒检查一次
 * 状态流转逻辑：
 *   - 预约开始时间到达时：会议室状态 1->2（已预约->使用中），预约状态 0->1
 *   - 预约结束时间到达时：会议室状态 2->0（使用中->空闲），预约状态 1->2
 */
public class RoomStatusUpdateServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RoomStatusUpdateServlet.class);
    private ScheduledExecutorService scheduler;

    @Override
    public void init() throws ServletException {
        logger.info("========== 会议室状态自动更新 Servlet 初始化 ==========");

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "RoomStatusUpdater");
            t.setDaemon(true);
            return t;
        });

        scheduler.scheduleAtFixedRate(this::updateRoomStatuses, 0, 60, TimeUnit.SECONDS);

        logger.info("定时任务已启动，每 60 秒执行一次状态检查");
    }

    /**
     * 更新所有会议室和预约的状态
     */
    private void updateRoomStatuses() {
        logger.debug("========== 开始执行状态更新检查 ==========");
        logger.debug("当前时间: {}", new Date());

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = BaseDao.getStaticConnection();
            conn.setAutoCommit(false);

            updateStartedReservations(conn);
            updateEndedReservations(conn);
            updateRoomStatusBasedOnReservations(conn);

            conn.commit();
            logger.debug("状态更新检查完成");
        } catch (Exception e) {
            logger.error("状态更新异常", e);
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException rollbackEx) {
                logger.error("回滚失败", rollbackEx);
            }
        } finally {
            BaseDao.closeStaticResources(conn, pstmt, rs);
        }
    }

    /**
     * 更新已经开始但状态还是"已预约"的预约
     * 预约状态：0(已预约) -> 1(进行中)
     */
    private void updateStartedReservations(Connection conn) throws SQLException {
        String sql = "UPDATE meeting_reservation SET status = 1 " +
                "WHERE status = 0 AND start_time <= NOW()";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                logger.info("已更新 {} 个预约状态为：进行中", rows);
            }
        }
    }

    /**
     * 更新已经结束但状态还是"进行中"的预约
     * 预约状态：1(进行中) -> 2(已结束)
     */
    private void updateEndedReservations(Connection conn) throws SQLException {
        String sql = "UPDATE meeting_reservation SET status = 2 " +
                "WHERE status = 1 AND end_time <= NOW()";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                logger.info("已更新 {} 个预约状态为：已结束", rows);
            }
        }
    }

    /**
     * 根据预约状态更新会议室状态
     * 会议室状态：
     *   - 有进行中的预约：2(使用中)
     *   - 没有进行中的预约但有已预约的：1(已预约)
     *   - 没有活动预约：0(空闲)
     */
    private void updateRoomStatusBasedOnReservations(Connection conn) throws SQLException {
        String sql = "SELECT id FROM meetingRoom";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int roomId = rs.getInt("id");
                int newStatus = calculateRoomStatus(conn, roomId);
                updateRoomStatus(conn, roomId, newStatus);
            }
        }
    }

    /**
     * 计算会议室应该是什么状态
     */
    private int calculateRoomStatus(Connection conn, int roomId) throws SQLException {
        String inProgressSql = "SELECT COUNT(*) FROM meeting_reservation " +
                "WHERE room_id = ? AND status = 1";
        try (PreparedStatement pstmt = conn.prepareStatement(inProgressSql)) {
            pstmt.setInt(1, roomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return 2;
                }
            }
        }

        String reservedSql = "SELECT COUNT(*) FROM meeting_reservation " +
                "WHERE room_id = ? AND status = 0 AND start_time > NOW()";
        try (PreparedStatement pstmt = conn.prepareStatement(reservedSql)) {
            pstmt.setInt(1, roomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return 1;
                }
            }
        }

        return 0;
    }

    /**
     * 更新会议室状态（仅在状态变化时）
     */
    private void updateRoomStatus(Connection conn, int roomId, int newStatus) throws SQLException {
        String checkSql = "SELECT status FROM meetingRoom WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
            pstmt.setInt(1, roomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int currentStatus = rs.getInt("status");
                    if (currentStatus != newStatus) {
                        String updateSql = "UPDATE meetingRoom SET status = ? WHERE id = ?";
                        try (PreparedStatement updatePstmt = conn.prepareStatement(updateSql)) {
                            updatePstmt.setInt(1, newStatus);
                            updatePstmt.setInt(2, roomId);
                            int rows = updatePstmt.executeUpdate();
                            if (rows > 0) {
                                logger.info("会议室 {} 状态更新: {} -> {}",
                                        roomId, getStatusText(currentStatus), getStatusText(newStatus));
                            }
                        }
                    }
                }
            }
        }
    }

    private String getStatusText(int status) {
        switch (status) {
            case 0: return "空闲";
            case 1: return "已预约";
            case 2: return "使用中";
            default: return "未知";
        }
    }

    @Override
    public void destroy() {
        logger.info("========== 销毁会议室状态自动更新 Servlet ==========");
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            logger.info("定时任务已停止");
        }
    }
}
