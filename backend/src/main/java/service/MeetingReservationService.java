package service;

import dao.MeetingReservationDao;
import entity.MeetingReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;

/**
 * 会议室预约业务逻辑类
 */
public class MeetingReservationService {
    private static final Logger logger = LoggerFactory.getLogger(MeetingReservationService.class);
    private MeetingReservationDao reservationDao = new MeetingReservationDao();

    /**
     * 检查时间冲突
     */
    public List<MeetingReservation> checkConflict(int roomId, Date startTime, Date endTime, Integer excludeId) {
        logger.debug("Service层: 检查时间冲突 - roomId={}, startTime={}, endTime={}", roomId, startTime, endTime);
        return reservationDao.checkConflict(roomId, startTime, endTime, excludeId);
    }

    /**
     * 添加预约
     */
    public boolean add(MeetingReservation reservation) {
        logger.info("Service层: 添加预约 - topic={}", reservation.getTopic());
        
        if (reservation.getStartTime() == null || reservation.getEndTime() == null) {
            throw new IllegalArgumentException("开始时间和结束时间不能为空");
        }
        
        if (reservation.getStartTime().after(reservation.getEndTime())) {
            throw new IllegalArgumentException("开始时间不能晚于结束时间");
        }
        
        if (reservation.getAttendees() == null || reservation.getAttendees() < 1) {
            throw new IllegalArgumentException("参会人数必须大于0");
        }
        
        List<MeetingReservation> conflicts = checkConflict(
                reservation.getRoomId(), 
                reservation.getStartTime(), 
                reservation.getEndTime(), 
                null
        );
        
        if (!conflicts.isEmpty()) {
            throw new RuntimeException("时间冲突，无法预约");
        }
        
        return reservationDao.add(reservation);
    }

    /**
     * 查询某个会议室的下一场会议
     */
    public MeetingReservation findNextReservation(int roomId) {
        logger.debug("Service层: 查询会议室{}的下一场会议", roomId);
        return reservationDao.findNextReservation(roomId);
    }

    /**
     * 查询所有需要更新状态的预约
     */
    public List<MeetingReservation> findReservationsForStatusUpdate() {
        logger.debug("Service层: 查询需要更新状态的预约");
        return reservationDao.findReservationsForStatusUpdate();
    }

    /**
     * 更新预约状态
     */
    public boolean updateStatus(int id, int status) {
        logger.info("Service层: 更新预约状态 - id={}, status={}", id, status);
        return reservationDao.updateStatus(id, status);
    }

    /**
     * 根据预约ID查询所属会议室ID
     */
    public Integer findRoomIdByReservationId(int id) {
        return reservationDao.findRoomIdByReservationId(id);
    }
}
