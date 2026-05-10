package service;

import dao.MeetingRoomDao;
import entity.MeetingRoom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;

/**
 * 会议室业务逻辑类
 */
public class MeetingRoomService {
    private static final Logger logger = LoggerFactory.getLogger(MeetingRoomService.class);
    private MeetingRoomDao meetingRoomDao = new MeetingRoomDao();

    /**
     * 查询所有会议室信息，按容纳人数降序排列
     */
    public List<MeetingRoom> findAll() {
        logger.debug("Service层: 查询所有会议室");
        return meetingRoomDao.findAll();
    }

    /**
     * 统计各状态数量
     */
    public int[] countByStatus() {
        logger.debug("Service层: 统计各状态数量");
        return meetingRoomDao.countByStatus();
    }

    /**
     * 添加会议室信息
     */
    public boolean add(MeetingRoom room) {
        logger.info("Service层: 添加会议室 - {}", room.getName());
        // 数据清洗：确保字段值合法
        validateAndClean(room);
        return meetingRoomDao.add(room);
    }

    /**
     * 根据ID查询会议室
     */
    public entity.MeetingRoom findById(int id) {
        logger.debug("Service层: 根据ID查询会议室 - id={}", id);
        return meetingRoomDao.findById(id);
    }

    /**
     * 更新会议室状态
     */
    public boolean updateStatus(int id, int status) {
        logger.info("Service层: 更新会议室状态 - id={}, status={}", id, status);
        if (status < 0 || status > 2) {
            status = 0;
        }
        return meetingRoomDao.updateStatus(id, status);
    }

    /**
     * 删除会议室信息
     */
    public boolean delete(int id) {
        logger.info("Service层: 删除会议室 - id={}", id);
        return meetingRoomDao.delete(id);
    }

    /**
     * 数据清洗和校验
     */
    private void validateAndClean(MeetingRoom room) {
        if (room.getName() != null) {
            room.setName(room.getName().trim());
        }
        if (room.getDepartment() != null) {
            room.setDepartment(room.getDepartment().trim());
        }
        // 确保容纳人数为正数
        if (room.getCapacity() == null || room.getCapacity() < 0) {
            room.setCapacity(0);
        }
        // 确保状态值在有效范围内
        // 状态码：0=空闲中, 1=已预约, 2=使用中
        if (room.getStatus() != null) {
            int status = room.getStatus();
            if (status != 0 && status != 1 && status != 2) {
                room.setStatus(0);
            }
        }
    }
}
