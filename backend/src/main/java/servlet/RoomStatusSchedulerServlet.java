package servlet;

import service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RoomStatusSchedulerServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(RoomStatusSchedulerServlet.class);
    private ScheduledExecutorService scheduler;
    private ReservationService reservationService = new ReservationService();

    @Override
    public void init() throws ServletException {
        logger.info("会议室状态定时调度器初始化，每60秒检查一次");
        scheduler = Executors.newSingleThreadScheduledExecutor(new java.util.concurrent.ThreadFactory() {
            private final java.util.concurrent.atomic.AtomicInteger counter = new java.util.concurrent.atomic.AtomicInteger(0);
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "room-status-scheduler-" + counter.incrementAndGet());
                t.setDaemon(true);
                return t;
            }
        });

        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                try {
                    logger.debug("开始执行会议室状态同步任务");
                    reservationService.syncRoomStatuses();
                    logger.debug("会议室状态同步任务完成");
                } catch (Exception e) {
                    logger.error("会议室状态同步任务异常", e);
                }
            }
        }, 0, 60, TimeUnit.SECONDS);

        logger.info("会议室状态定时调度器已启动");
    }

    @Override
    public void destroy() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
            logger.info("会议室状态定时调度器已关闭");
        }
    }
}
