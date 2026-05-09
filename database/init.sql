-- 会议室管理系统数据库初始化脚本
-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS meeting_room_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE meeting_room_db;

-- 创建会议室表
DROP TABLE IF EXISTS meetingRoom;

CREATE TABLE meetingRoom (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '会议室编号',
    name VARCHAR(100) NOT NULL COMMENT '会议室名称',
    capacity INT NOT NULL COMMENT '容纳人数',
    department VARCHAR(100) NOT NULL COMMENT '所属部门',
    status INT DEFAULT 0 COMMENT '状态：0-空闲中，1-已预约，2-使用中',
    CONSTRAINT chk_capacity CHECK (capacity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会议室信息表';

-- 插入测试数据（至少4条）
INSERT INTO meetingRoom (name, capacity, department, status) VALUES
('大会议室A', 50, '行政部', 0),
('中会议室B', 30, '技术部', 1),
('小会议室C', 15, '市场部', 2),
('培训室D', 100, '人力资源部', 0),
('洽谈室E', 8, '销售部', 1),
('视频会议室F', 20, '研发部', 0);
