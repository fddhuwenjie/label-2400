package dao;

import entity.Reservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDao extends BaseDao {
    private static final Logger logger = LoggerFactory.getLogger(ReservationDao.class);

    public boolean hasConflict(int roomId, Timestamp startTime, Timestamp endTime) {
        return hasConflictExcluding(roomId, startTime, endTime, -1);
    }

    public boolean hasConflictExcluding(int roomId, Timestamp startTime, Timestamp endTime, int excludeId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql;
            if (excludeId > 0) {
                sql = "SELECT COUNT(*) FROM meeting_reservation WHERE room_id = ? AND id != ? AND status IN (0, 1) AND NOT (end_time <= ? OR start_time >= ?)";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, roomId);
                pstmt.setInt(2, excludeId);
                pstmt.setTimestamp(3, startTime);
                pstmt.setTimestamp(4, endTime);
            } else {
                sql = "SELECT COUNT(*) FROM meeting_reservation WHERE room_id = ? AND status IN (0, 1) AND NOT (end_time <= ? OR start_time >= ?)";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, roomId);
                pstmt.setTimestamp(2, startTime);
                pstmt.setTimestamp(3, endTime);
            }
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("检测时间冲突失败", e);
            throw new RuntimeException("检测时间冲突失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return false;
    }

    public List<Reservation> findConflicts(int roomId, Timestamp startTime, Timestamp endTime) {
        return findConflictsExcluding(roomId, startTime, endTime, -1);
    }

    public List<Reservation> findConflictsExcluding(int roomId, Timestamp startTime, Timestamp endTime, int excludeId) {
        List<Reservation> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql;
            if (excludeId > 0) {
                sql = "SELECT r.id, r.room_id, r.topic, r.attendees, r.start_time, r.end_time, r.status, r.created_at, m.name AS room_name " +
                        "FROM meeting_reservation r LEFT JOIN meetingRoom m ON r.room_id = m.id " +
                        "WHERE r.room_id = ? AND r.id != ? AND r.status IN (0, 1) AND NOT (r.end_time <= ? OR r.start_time >= ?)";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, roomId);
                pstmt.setInt(2, excludeId);
                pstmt.setTimestamp(3, startTime);
                pstmt.setTimestamp(4, endTime);
            } else {
                sql = "SELECT r.id, r.room_id, r.topic, r.attendees, r.start_time, r.end_time, r.status, r.created_at, m.name AS room_name " +
                        "FROM meeting_reservation r LEFT JOIN meetingRoom m ON r.room_id = m.id " +
                        "WHERE r.room_id = ? AND r.status IN (0, 1) AND NOT (r.end_time <= ? OR r.start_time >= ?)";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, roomId);
                pstmt.setTimestamp(2, startTime);
                pstmt.setTimestamp(3, endTime);
            }
            rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("查询冲突预约失败", e);
            throw new RuntimeException("查询冲突预约失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return list;
    }

    public boolean add(Reservation reservation) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConnection();
            String sql = "INSERT INTO meeting_reservation (room_id, topic, attendees, start_time, end_time, status) VALUES (?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, reservation.getRoomId());
            pstmt.setString(2, reservation.getTopic());
            pstmt.setInt(3, reservation.getAttendees());
            pstmt.setTimestamp(4, new Timestamp(reservation.getStartTime().getTime()));
            pstmt.setTimestamp(5, new Timestamp(reservation.getEndTime().getTime()));
            pstmt.setInt(6, reservation.getStatus() != null ? reservation.getStatus() : 0);
            int rows = pstmt.executeUpdate();
            logger.info("添加预约{}, 影响行数: {}", rows > 0 ? "成功" : "失败", rows);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("添加预约失败", e);
            throw new RuntimeException("添加预约失败", e);
        } finally {
            closeAll(conn, pstmt, null);
        }
    }

    public Reservation findNextMeeting(int roomId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT r.id, r.room_id, r.topic, r.attendees, r.start_time, r.end_time, r.status, r.created_at, m.name AS room_name " +
                    "FROM meeting_reservation r LEFT JOIN meetingRoom m ON r.room_id = m.id " +
                    "WHERE r.room_id = ? AND r.status IN (0, 1) AND r.start_time > NOW() ORDER BY r.start_time ASC LIMIT 1";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, roomId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            logger.error("查询下一场会议失败, roomId={}", roomId, e);
            throw new RuntimeException("查询下一场会议失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return null;
    }

    public int updateReservationsToInUse() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConnection();
            String sql = "UPDATE meeting_reservation SET status = 1 WHERE status = 0 AND start_time <= NOW() AND end_time > NOW()";
            pstmt = conn.prepareStatement(sql);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                logger.info("将{}条预约状态更新为使用中", rows);
            }
            return rows;
        } catch (SQLException e) {
            logger.error("更新预约状态为使用中失败", e);
            throw new RuntimeException("更新预约状态为使用中失败", e);
        } finally {
            closeAll(conn, pstmt, null);
        }
    }

    public int updateReservationsToFinished() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = getConnection();
            String sql = "UPDATE meeting_reservation SET status = 2 WHERE status IN (0, 1) AND end_time <= NOW()";
            pstmt = conn.prepareStatement(sql);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                logger.info("将{}条预约状态更新为已结束", rows);
            }
            return rows;
        } catch (SQLException e) {
            logger.error("更新预约状态为已结束失败", e);
            throw new RuntimeException("更新预约状态为已结束失败", e);
        } finally {
            closeAll(conn, pstmt, null);
        }
    }

    public List<Integer> findRoomIdsWithActiveInUseReservations() {
        List<Integer> roomIds = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT DISTINCT room_id FROM meeting_reservation WHERE status = 1";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                roomIds.add(rs.getInt("room_id"));
            }
        } catch (SQLException e) {
            logger.error("查询使用中的会议室失败", e);
            throw new RuntimeException("查询使用中的会议室失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return roomIds;
    }

    public List<Integer> findRoomIdsWithActiveReservedReservations() {
        List<Integer> roomIds = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            conn = getConnection();
            String sql = "SELECT DISTINCT room_id FROM meeting_reservation WHERE status = 0";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                roomIds.add(rs.getInt("room_id"));
            }
        } catch (SQLException e) {
            logger.error("查询已预约的会议室失败", e);
            throw new RuntimeException("查询已预约的会议室失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return roomIds;
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setRoomId(rs.getInt("room_id"));
        r.setTopic(rs.getString("topic"));
        r.setAttendees(rs.getInt("attendees"));
        r.setStartTime(rs.getTimestamp("start_time"));
        r.setEndTime(rs.getTimestamp("end_time"));
        r.setStatus(rs.getInt("status"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setRoomName(rs.getString("room_name"));
        return r;
    }
}
