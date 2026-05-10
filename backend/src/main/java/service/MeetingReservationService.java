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
        logger.debug("Service层: 检查时间冲突 roomId={}", roomId);
        return reservationDao.checkConflict(roomId, startTime, endTime, excludeId);
    }

    /**
     * 添加预约
     */
    public boolean add(MeetingReservation reservation) {
        logger.info("Service层: 添加预约 - {}", reservation.getTopic());
        validateAndClean(reservation);

        List<MeetingReservation> conflicts = checkConflict(
                reservation.getRoomId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                null
        );

        if (!conflicts.isEmpty()) {
            logger.warn("预约存在时间冲突，无法添加");
            throw new RuntimeException("时间冲突：该会议室在所选时间段已有预约");
        }

        return reservationDao.add(reservation);
    }

    /**
     * 查询会议室的下一场会议
     */
    public MeetingReservation findNextReservation(int roomId) {
        logger.debug("Service层: 查询会议室{}的下一场会议", roomId);
        return reservationDao.findNextReservation(roomId);
    }

    /**
     * 查询所有预约
     */
    public List<MeetingReservation> findAll() {
        logger.debug("Service层: 查询所有预约");
        return reservationDao.findAll();
    }

    /**
     * 更新预约状态
     */
    public boolean updateStatus(int id, int status) {
        logger.info("Service层: 更新预约状态 id={}, status={}", id, status);
        return reservationDao.updateStatus(id, status);
    }

    /**
     * 数据清洗和校验
     */
    private void validateAndClean(MeetingReservation reservation) {
        if (reservation.getTopic() != null) {
            reservation.setTopic(reservation.getTopic().trim());
        }

        if (reservation.getTopic() == null || reservation.getTopic().isEmpty()) {
            throw new RuntimeException("会议主题不能为空");
        }

        if (reservation.getRoomId() == null) {
            throw new RuntimeException("请选择会议室");
        }

        if (reservation.getStartTime() == null || reservation.getEndTime() == null) {
            throw new RuntimeException("请选择开始时间和结束时间");
        }

        if (reservation.getStartTime().after(reservation.getEndTime()) ||
                reservation.getStartTime().equals(reservation.getEndTime())) {
            throw new RuntimeException("结束时间必须晚于开始时间");
        }

        if (reservation.getAttendees() == null || reservation.getAttendees() < 1) {
            reservation.setAttendees(1);
        }

        if (reservation.getStatus() == null) {
            reservation.setStatus(0);
        }
    }
}
