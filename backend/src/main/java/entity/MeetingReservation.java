package entity;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 会议室预约实体类
 */
public class MeetingReservation {
    private Integer id;
    private Integer roomId;
    private String topic;
    private Integer attendees;
    private Date startTime;
    private Date endTime;
    private Integer status;
    private Date createdAt;

    private String roomName;

    public MeetingReservation() {
    }

    public MeetingReservation(Integer id, Integer roomId, String topic, Integer attendees,
                              Date startTime, Date endTime, Integer status, Date createdAt) {
        this.id = id;
        this.roomId = roomId;
        this.topic = topic;
        this.attendees = attendees;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Integer getAttendees() {
        return attendees;
    }

    public void setAttendees(Integer attendees) {
        this.attendees = attendees;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getStartTimeText() {
        if (startTime == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(startTime);
    }

    public String getEndTimeText() {
        if (endTime == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return sdf.format(endTime);
    }

    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "已预约";
            case 1: return "进行中";
            case 2: return "已结束";
            case 3: return "已取消";
            default: return "未知";
        }
    }
}
