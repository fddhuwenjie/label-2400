package dao;

import entity.MeetingReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 会议室预约数据访问类
 */
public class MeetingReservationDao extends BaseDao {
    private static final Logger logger = LoggerFactory.getLogger(MeetingReservationDao.class);

    /**
     * 检查时间冲突（数据库层面检测）
     * NOT (end_time <= ? OR start_time >= ?) 等价于 end_time > ? AND start_time < ?
     * 即：新预约的开始时间小于已有预约的结束时间，且新预约的结束时间大于已有预约的开始时间
     */
    public List<MeetingReservation> checkConflict(int roomId, Date startTime, Date endTime, Integer excludeId) {
        logger.debug("检查会议室{}的时间冲突: {} - {}", roomId, startTime, endTime);
        List<MeetingReservation> conflicts = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT r.id, r.room_id, r.topic, r.attendees, r.start_time, r.end_time, r.status, r.created_at ");
            sql.append("FROM meeting_reservation r ");
            sql.append("WHERE r.room_id = ? AND r.status != 2 ");
            sql.append("AND NOT (r.end_time <= ? OR r.start_time >= ?) ");
            if (excludeId != null) {
                sql.append("AND r.id != ? ");
            }
            sql.append("ORDER BY r.start_time");

            pstmt = conn.prepareStatement(sql.toString());
            pstmt.setInt(1, roomId);
            pstmt.setTimestamp(2, new Timestamp(startTime.getTime()));
            pstmt.setTimestamp(3, new Timestamp(endTime.getTime()));
            if (excludeId != null) {
                pstmt.setInt(4, excludeId);
            }

            rs = pstmt.executeQuery();
            while (rs.next()) {
                MeetingReservation reservation = extractReservation(rs);
                conflicts.add(reservation);
            }
            logger.debug("发现{}个时间冲突", conflicts.size());
        } catch (SQLException e) {
            logger.error("检查时间冲突失败", e);
            throw new RuntimeException("检查时间冲突失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return conflicts;
    }

    /**
     * 添加预约
     */
    public boolean add(MeetingReservation reservation) {
        logger.info("添加预约: roomId={}, topic={}, startTime={}, endTime={}",
                reservation.getRoomId(), reservation.getTopic(), reservation.getStartTime(), reservation.getEndTime());
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            String sql = "INSERT INTO meeting_reservation (room_id, topic, attendees, start_time, end_time, status) VALUES (?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, reservation.getRoomId());
            pstmt.setString(2, reservation.getTopic());
            pstmt.setInt(3, reservation.getAttendees());
            pstmt.setTimestamp(4, new Timestamp(reservation.getStartTime().getTime()));
            pstmt.setTimestamp(5, new Timestamp(reservation.getEndTime().getTime()));
            pstmt.setInt(6, reservation.getStatus() != null ? reservation.getStatus() : 0);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    reservation.setId(rs.getInt(1));
                }
            }
            logger.info("添加预约{}，影响行数: {}", rows > 0 ? "成功" : "失败", rows);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("添加预约失败", e);
            throw new RuntimeException("添加预约失败", e);
        } finally {
            closeAll(conn, pstmt, null);
        }
    }

    /**
     * 查询某个会议室的下一场会议
     */
    public MeetingReservation findNextReservation(int roomId) {
        logger.debug("查询会议室{}的下一场会议", roomId);
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        MeetingReservation reservation = null;

        try {
            conn = getConnection();
            String sql = "SELECT r.id, r.room_id, r.topic, r.attendees, r.start_time, r.end_time, r.status, r.created_at " +
                         "FROM meeting_reservation r " +
                         "WHERE r.room_id = ? AND r.status IN (0, 1) " +
                         "ORDER BY r.start_time ASC LIMIT 1";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, roomId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                reservation = extractReservation(rs);
            }
        } catch (SQLException e) {
            logger.error("查询下一场会议失败", e);
            throw new RuntimeException("查询下一场会议失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return reservation;
    }

    /**
     * 查询所有需要更新状态的预约（用于后台定时任务）
     */
    public List<MeetingReservation> findReservationsForStatusUpdate() {
        logger.debug("查询需要更新状态的预约");
        List<MeetingReservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            String sql = "SELECT r.id, r.room_id, r.topic, r.attendees, r.start_time, r.end_time, r.status, r.created_at " +
                         "FROM meeting_reservation r " +
                         "WHERE r.status IN (0, 1) " +
                         "ORDER BY r.start_time";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                MeetingReservation reservation = extractReservation(rs);
                list.add(reservation);
            }
        } catch (SQLException e) {
            logger.error("查询需要更新状态的预约失败", e);
            throw new RuntimeException("查询需要更新状态的预约失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 更新预约状态
     */
    public boolean updateStatus(int id, int status) {
        logger.info("更新预约状态: id={}, status={}", id, status);
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            String sql = "UPDATE meeting_reservation SET status = ? WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, status);
            pstmt.setInt(2, id);

            int rows = pstmt.executeUpdate();
            logger.info("更新预约状态{}，影响行数: {}", rows > 0 ? "成功" : "失败", rows);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("更新预约状态失败", e);
            throw new RuntimeException("更新预约状态失败", e);
        } finally {
            closeAll(conn, pstmt, null);
        }
    }

    /**
     * 根据预约ID查询所属会议室ID
     */
    public Integer findRoomIdByReservationId(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            String sql = "SELECT room_id FROM meeting_reservation WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("room_id");
            }
        } catch (SQLException e) {
            logger.error("查询会议室ID失败", e);
            throw new RuntimeException("查询会议室ID失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return null;
    }

    /**
     * 从ResultSet提取预约对象
     */
    private MeetingReservation extractReservation(ResultSet rs) throws SQLException {
        MeetingReservation reservation = new MeetingReservation();
        reservation.setId(rs.getInt("id"));
        reservation.setRoomId(rs.getInt("room_id"));
        reservation.setTopic(rs.getString("topic"));
        reservation.setAttendees(rs.getInt("attendees"));
        reservation.setStartTime(rs.getTimestamp("start_time"));
        reservation.setEndTime(rs.getTimestamp("end_time"));
        reservation.setStatus(rs.getInt("status"));
        reservation.setCreatedAt(rs.getTimestamp("created_at"));
        return reservation;
    }
}
