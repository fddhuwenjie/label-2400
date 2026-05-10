package dao;

import entity.MeetingRoom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 会议室数据访问类
 */
public class MeetingRoomDao extends BaseDao {
    private static final Logger logger = LoggerFactory.getLogger(MeetingRoomDao.class);

    /**
     * 查询所有会议室信息，按容纳人数降序排列
     */
    public List<MeetingRoom> findAll() {
        logger.debug("开始查询所有会议室信息");
        List<MeetingRoom> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            String sql = "SELECT id, name, capacity, department, status FROM meetingRoom ORDER BY capacity DESC";
            logger.debug("执行SQL: {}", sql);
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                MeetingRoom room = new MeetingRoom();
                room.setId(rs.getInt("id"));
                room.setName(rs.getString("name"));
                room.setCapacity(rs.getInt("capacity"));
                room.setDepartment(rs.getString("department"));
                room.setStatus(rs.getInt("status"));
                list.add(room);
            }
            logger.info("查询会议室成功，共{}条记录", list.size());
        } catch (SQLException e) {
            logger.error("查询会议室列表失败", e);
            throw new RuntimeException("查询会议室列表失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return list;
    }

    /**
     * 统计各状态数量
     */
    public int[] countByStatus() {
        logger.debug("开始统计各状态会议室数量");
        int[] counts = new int[3]; // 0-空闲, 1-已预约, 2-使用中
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = getConnection();
            String sql = "SELECT status, COUNT(*) as cnt FROM meetingRoom GROUP BY status";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int status = rs.getInt("status");
                int cnt = rs.getInt("cnt");
                if (status >= 0 && status < 3) {
                    counts[status] = cnt;
                }
            }
            logger.info("统计完成: 空闲={}, 已预约={}, 使用中={}", counts[0], counts[1], counts[2]);
        } catch (SQLException e) {
            logger.error("统计会议室状态失败", e);
            throw new RuntimeException("统计会议室状态失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return counts;
    }

    /**
     * 添加会议室信息
     */
    public boolean add(MeetingRoom room) {
        logger.info("添加会议室: name={}, capacity={}, department={}", 
                room.getName(), room.getCapacity(), room.getDepartment());
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            String sql = "INSERT INTO meetingRoom (name, capacity, department, status) VALUES (?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, room.getName());
            pstmt.setInt(2, room.getCapacity());
            pstmt.setString(3, room.getDepartment());
            pstmt.setInt(4, room.getStatus() != null ? room.getStatus() : 0);
            
            int rows = pstmt.executeUpdate();
            logger.info("添加会议室{}，影响行数: {}", rows > 0 ? "成功" : "失败", rows);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("添加会议室失败: {}", room.getName(), e);
            throw new RuntimeException("添加会议室失败", e);
        } finally {
            closeAll(conn, pstmt, null);
        }
    }

    /**
     * 根据ID查询会议室
     */
    public MeetingRoom findById(int id) {
        logger.debug("根据ID查询会议室: id={}", id);
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        MeetingRoom room = null;

        try {
            conn = getConnection();
            String sql = "SELECT id, name, capacity, department, status FROM meetingRoom WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                room = new MeetingRoom();
                room.setId(rs.getInt("id"));
                room.setName(rs.getString("name"));
                room.setCapacity(rs.getInt("capacity"));
                room.setDepartment(rs.getString("department"));
                room.setStatus(rs.getInt("status"));
            }
            logger.debug("查询会议室结果: {}", room != null ? room.getName() : "未找到");
        } catch (SQLException e) {
            logger.error("根据ID查询会议室失败: id={}", id, e);
            throw new RuntimeException("根据ID查询会议室失败", e);
        } finally {
            closeAll(conn, pstmt, rs);
        }
        return room;
    }

    /**
     * 更新会议室状态
     */
    public boolean updateStatus(int id, int status) {
        logger.info("更新会议室状态: id={}, status={}", id, status);
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = getConnection();
            String sql = "UPDATE meetingRoom SET status = ? WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, status);
            pstmt.setInt(2, id);

            int rows = pstmt.executeUpdate();
            logger.info("更新会议室状态{}，影响行数: {}", rows > 0 ? "成功" : "失败", rows);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("更新会议室状态失败: id={}", id, e);
            throw new RuntimeException("更新会议室状态失败", e);
        } finally {
            closeAll(conn, pstmt, null);
        }
    }

    /**
     * 删除会议室信息
     */
    public boolean delete(int id) {
        logger.info("删除会议室: id={}", id);
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = getConnection();
            String sql = "DELETE FROM meetingRoom WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            
            int rows = pstmt.executeUpdate();
            logger.info("删除会议室{}，id={}, 影响行数: {}", rows > 0 ? "成功" : "失败", id, rows);
            return rows > 0;
        } catch (SQLException e) {
            logger.error("删除会议室失败: id={}", id, e);
            throw new RuntimeException("删除会议室失败", e);
        } finally {
            closeAll(conn, pstmt, null);
        }
    }
}
