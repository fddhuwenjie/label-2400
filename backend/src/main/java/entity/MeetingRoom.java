package entity;

/**
 * 会议室实体类
 */
public class MeetingRoom {
    private Integer id;           // 会议室编号
    private String name;          // 会议室名称
    private Integer capacity;     // 容纳人数
    private String department;    // 所属部门
    private Integer status;       // 状态：0-空闲中，1-已预约，2-使用中

    public MeetingRoom() {
    }

    public MeetingRoom(Integer id, String name, Integer capacity, String department, Integer status) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.department = department;
        this.status = status;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * 获取状态文本
     */
    public String getStatusText() {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "空闲中";
            case 1: return "已预约";
            case 2: return "使用中";
            default: return "未知";
        }
    }
}
