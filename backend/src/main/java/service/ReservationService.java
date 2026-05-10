package service;

import dao.MeetingRoomDao;
import dao.ReservationDao;
import entity.MeetingRoom;
import entity.Reservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReservationService {
    private static final Logger logger = LoggerFactory.getLogger(ReservationService.class);
    private ReservationDao reservationDao = new ReservationDao();
    private MeetingRoomDao meetingRoomDao = new MeetingRoomDao();

    public boolean reserve(Reservation reservation) {
        logger.info("预约会议室: roomId={}, topic={}, attendees={}", reservation.getRoomId(), reservation.getTopic(), reservation.getAttendees());

        if (reservation.getTopic() == null || reservation.getTopic().trim().isEmpty()) {
            throw new IllegalArgumentException("会议主题不能为空");
        }
        if (reservation.getAttendees() == null || reservation.getAttendees() <= 0) {
            throw new IllegalArgumentException("参会人数必须大于0");
        }
        if (reservation.getStartTime() == null || reservation.getEndTime() == null) {
            throw new IllegalArgumentException("开始时间和结束时间不能为空");
        }
        if (!reservation.getEndTime().after(reservation.getStartTime())) {
            throw new IllegalArgumentException("结束时间必须晚于开始时间");
        }

        MeetingRoom room = findRoomById(reservation.getRoomId());
        if (room == null) {
            throw new IllegalArgumentException("会议室不存在");
        }
        if (reservation.getAttendees() > room.getCapacity()) {
            throw new IllegalArgumentException("参会人数超过会议室容量（最大" + room.getCapacity() + "人）");
        }

        Timestamp startTs = new Timestamp(reservation.getStartTime().getTime());
        Timestamp endTs = new Timestamp(reservation.getEndTime().getTime());

        if (reservationDao.hasConflict(reservation.getRoomId(), startTs, endTs)) {
            throw new IllegalArgumentException("该时间段与已有预约冲突");
        }

        reservation.setStatus(0);
        boolean result = reservationDao.add(reservation);
        if (result) {
            meetingRoomDao.updateStatus(reservation.getRoomId(), 1);
            logger.info("预约成功，会议室状态已更新为已预约");
        }
        return result;
    }

    public Map<String, Object> checkConflict(int roomId, String startTime, String endTime) {
        Map<String, Object> result = new HashMap<>();
        try {
            Timestamp startTs = Timestamp.valueOf(startTime);
            Timestamp endTs = Timestamp.valueOf(endTime);

            if (!endTs.after(startTs)) {
                result.put("conflict", false);
                result.put("valid", false);
                result.put("message", "结束时间必须晚于开始时间");
                return result;
            }

            boolean hasConflict = reservationDao.hasConflict(roomId, startTs, endTs);
            result.put("conflict", hasConflict);
            result.put("valid", true);

            if (hasConflict) {
                List<Reservation> conflicts = reservationDao.findConflicts(roomId, startTs, endTs);
                result.put("message", "该时间段与已有预约冲突");
                result.put("conflicts", conflicts);
            } else {
                result.put("message", "该时间段可用");
            }
        } catch (IllegalArgumentException e) {
            result.put("conflict", false);
            result.put("valid", false);
            result.put("message", "时间格式不正确");
        }
        return result;
    }

    public Map<Integer, Reservation> findNextMeetings(List<MeetingRoom> rooms) {
        Map<Integer, Reservation> nextMeetings = new HashMap<>();
        for (MeetingRoom room : rooms) {
            try {
                Reservation next = reservationDao.findNextMeeting(room.getId());
                if (next != null) {
                    nextMeetings.put(room.getId(), next);
                }
            } catch (Exception e) {
                logger.warn("查询会议室{}的下一场会议失败", room.getId(), e);
            }
        }
        return nextMeetings;
    }

    public void syncRoomStatuses() {
        logger.debug("开始同步会议室状态");

        reservationDao.updateReservationsToFinished();
        reservationDao.updateReservationsToInUse();

        List<Integer> inUseRoomIds = reservationDao.findRoomIdsWithActiveInUseReservations();
        List<Integer> reservedRoomIds = reservationDao.findRoomIdsWithActiveReservedReservations();

        List<MeetingRoom> allRooms = meetingRoomDao.findAll();
        for (MeetingRoom room : allRooms) {
            int newStatus;
            if (inUseRoomIds.contains(room.getId())) {
                newStatus = 2;
            } else if (reservedRoomIds.contains(room.getId())) {
                newStatus = 1;
            } else {
                newStatus = 0;
            }
            if (room.getStatus() != newStatus) {
                meetingRoomDao.updateStatus(room.getId(), newStatus);
                logger.info("会议室{}状态变更: {} -> {}", room.getName(), room.getStatus(), newStatus);
            }
        }
    }

    private MeetingRoom findRoomById(int id) {
        List<MeetingRoom> rooms = meetingRoomDao.findAll();
        for (MeetingRoom room : rooms) {
            if (room.getId() == id) {
                return room;
            }
        }
        return null;
    }
}
