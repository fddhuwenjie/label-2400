package servlet;

import entity.MeetingReservation;
import entity.MeetingRoom;
import service.MeetingReservationService;
import service.MeetingRoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 会议室状态自动流转定时任务Servlet
 * 容器启动时自动初始化，每60秒检查一次预约状态并更新会议室状态
 */
public class RoomStatusSchedulerServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RoomStatusSchedulerServlet.class);
    private ScheduledExecutorService scheduler;
    private MeetingReservationService reservationService = new MeetingReservationService();
    private MeetingRoomService meetingRoomService = new MeetingRoomService();

    @Override
    public void init() throws ServletException {
        logger.info("初始化会议室状态自动流转定时任务...");
        
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "RoomStatusScheduler");
            thread.setDaemon(true);
            return thread;
        });

        scheduler.scheduleAtFixedRate(this::updateRoomStatuses, 0, 60, TimeUnit.SECONDS);
        
        logger.info("会议室状态自动流转定时任务已启动，每60秒执行一次");
    }

    /**
     * 更新所有会议室状态
     */
    private void updateRoomStatuses() {
        try {
            logger.debug("开始执行会议室状态更新任务...");
            
            Date now = new Date();
            
            Map<Integer, MeetingRoom> roomStatusMap = new HashMap<>();
            List<MeetingRoom> allRooms = meetingRoomService.findAll();
            for (MeetingRoom room : allRooms) {
                room.setStatus(0);
                roomStatusMap.put(room.getId(), room);
            }

            List<MeetingReservation> reservations = reservationService.findReservationsForStatusUpdate();
            logger.debug("共查询到{}个进行中或待开始的预约", reservations.size());

            for (MeetingReservation reservation : reservations) {
                int reservationId = reservation.getId();
                int roomId = reservation.getRoomId();
                Date startTime = reservation.getStartTime();
                Date endTime = reservation.getEndTime();
                int currentStatus = reservation.getStatus();

                if (currentStatus == 0 && now.after(startTime) && now.before(endTime)) {
                    logger.info("预约{}已开始，状态更新为进行中", reservationId);
                    reservationService.updateStatus(reservationId, 1);
                    currentStatus = 1;
                }
                
                if (currentStatus == 1 && now.after(endTime)) {
                    logger.info("预约{}已结束，状态更新为已结束", reservationId);
                    reservationService.updateStatus(reservationId, 2);
                    currentStatus = 2;
                }

                if (currentStatus != 2) {
                    MeetingRoom room = roomStatusMap.get(roomId);
                    if (room != null) {
                        if (currentStatus == 1) {
                            room.setStatus(2);
                        } else if (currentStatus == 0 && room.getStatus() == 0) {
                            room.setStatus(1);
                        }
                    }
                }
            }

            for (MeetingRoom room : roomStatusMap.values()) {
                MeetingRoom currentRoom = meetingRoomService.findById(room.getId());
                if (currentRoom != null && !Objects.equals(currentRoom.getStatus(), room.getStatus())) {
                    logger.info("会议室{}状态更新: {} -> {}", 
                            room.getName(), 
                            currentRoom.getStatusText(), 
                            getStatusText(room.getStatus()));
                    meetingRoomService.updateStatus(room.getId(), room.getStatus());
                }
            }

            logger.debug("会议室状态更新任务执行完成");

        } catch (Exception e) {
            logger.error("执行会议室状态更新任务失败", e);
        }
    }

    private String getStatusText(int status) {
        switch (status) {
            case 0: return "空闲中";
            case 1: return "已预约";
            case 2: return "使用中";
            default: return "未知";
        }
    }

    @Override
    public void destroy() {
        logger.info("销毁会议室状态自动流转定时任务...");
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
        }
        logger.info("会议室状态自动流转定时任务已销毁");
    }
}
