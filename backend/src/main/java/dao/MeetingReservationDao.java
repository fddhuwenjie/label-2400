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
     * 检查时间冲突（SQL级别的时间范围重叠判断）
     * 使用 NOT (end_time <= ? OR start_time >= ?) 来检测时间重叠
     * @param roomId 会议室ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param excludeId 需要排除的预约ID（用于更新时）
     * @return 冲突的预约列表
     */
    public List<MeetingReservation> checkConflict(int roomId, Date startTime, Date endTime, Integer excludeId) {
        logger.debug("检查时间冲突: roomId={}, startTime={}, endTime={}", roomId, startTime, endTime);
        List<MeetingReservation> conflicts = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT r.id, r.room_id, r.topic, r.attendees, r.start_time, r.end_time, r.status, r.created_at ");
            sql.append("FROM meeting_reservation r ");
            sql.append("WHERE r.room_id = ? ");
            sql.append("AND r.status IN (0, 1) ");
            sql.append("AND NOT (r.end_time <= ? OR r.start_time >= ?) ");
            if (excludeId != null) {
                sql.append("AND r.id != ? ");
            }

            pstmt = conn.prepareStatement(sql.toString());
            int idx = 1;
            pstmt.setInt(idx++, roomId);
            pstmt.setTimestamp(idx++, new Timestamp(startTime.getTime()));
            pstmt.setTimestamp(idx++, new Timestamp(endTime.getTime()));
            if (excludeId != null) {
                pstmt.setInt(idx++, excludeId);
            }

            logger.debug("执行冲突检测SQL: {}", sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                MeetingReservation res = new MeetingReservation();
                res.setId(rs.getInt("id"));
                res.setRoomId(rs.getInt("room_id"));
                res.setTopic(rs.getString("topic"));
                res.setAttendees(rs.getInt("attendees"));
                res.setStartTime(rs.getTimestamp("start_time"));
                res.setEndTime(rs.getTimestamp("end_time"));
                res.setStatus(rs.getInt("status"));
                res.setCreatedAt(rs.getTimestamp("created_at"));
                conflicts.add(res);
            }
            logger.info("冲突检测完成，发现{}个冲突", conflicts.size());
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
                reservation.getRoomId(), reservation.getTopic(),
                reservation.getStartTime(), reservation.getEndTime());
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
     * 查询会议室的下一场未开始的会议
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
                    "WHERE r.room_id = ? AND r.status = 0 " +
                    "AND r.start_time > NOW() " +
                    "ORDER BY r.start_time ASC " +
                    "LIMIT 1";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, roomId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                reservation = new MeetingReservation();
                reservation.setId(rs.getInt("id"));
                reservation.setRoomId(rs.getInt("room_id"));
                reservation.setTopic(rs.getString("topic"));
                reservation.setAttendees(rs.getInt("attendees"));
                reservation.setStartTime(rs.getTimestamp("start_time"));
                reservation.setEndTime(rs.getTimestamp("end_time"));
                reservation.setStatus(rs.getInt("status"));
                reservation.setCreatedAt(rs.getTimestamp("created_at"));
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
     * 查询所有预约（带会议室名称）
     */
    public List<MeetingReservation> findAll() {
        logger.debug("查询所有预约");
        List<MeetingReservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            String sql = "SELECT r.id, r.room_id, r.topic, r.attendees, r.start_time, r.end_time, r.status, r.created_at, " +
                    "m.name as room_name " +
                    "FROM meeting_reservation r " +
                    "LEFT JOIN meetingRoom m ON r.room_id = m.id " +
                    "ORDER BY r.start_time DESC";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                MeetingReservation res = new MeetingReservation();
                res.setId(rs.getInt("id"));
                res.setRoomId(rs.getInt("room_id"));
                res.setTopic(rs.getString("topic"));
                res.setAttendees(rs.getInt("attendees"));
                res.setStartTime(rs.getTimestamp("start_time"));
                res.setEndTime(rs.getTimestamp("end_time"));
                res.setStatus(rs.getInt("status"));
                res.setCreatedAt(rs.getTimestamp("created_at"));
                res.setRoomName(rs.getString("room_name"));
                list.add(res);
            }
            logger.info("查询预约列表成功，共{}条记录", list.size());
        } catch (SQLException e) {
            logger.error("查询预约列表失败", e);
            throw new RuntimeException("查询预约列表失败", e);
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
}
