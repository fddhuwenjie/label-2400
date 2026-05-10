package entity;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Reservation {
    private Integer id;
    private Integer roomId;
    private String topic;
    private Integer attendees;
    private Date startTime;
    private Date endTime;
    private Integer status;
    private Date createdAt;
    private String roomName;

    public Reservation() {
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

    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "已预约";
            case 1: return "使用中";
            case 2: return "已结束";
            default: return "未知";
        }
    }

    public String getFormattedStartTime() {
        if (startTime == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(startTime);
    }

    public String getFormattedEndTime() {
        if (endTime == null) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(endTime);
    }
}
