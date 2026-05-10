<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="entity.MeetingRoom" %>
<%@ page import="entity.MeetingReservation" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>会议室信息列表</title>
    <script src="js/jquery-1.12.4.min.js"></script>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 40px 20px;
            position: relative;
            overflow-x: hidden;
        }
        body::before {
            content: "";
            position: fixed;
            top: -50%; left: -50%;
            width: 200%; height: 200%;
            background: 
                radial-gradient(circle at 20% 80%, rgba(255,255,255,0.1) 0%, transparent 50%),
                radial-gradient(circle at 80% 20%, rgba(255,255,255,0.15) 0%, transparent 40%),
                radial-gradient(circle at 40% 40%, rgba(255,255,255,0.05) 0%, transparent 60%);
            animation: bgFloat 20s ease-in-out infinite;
            pointer-events: none;
            z-index: 0;
        }
        @keyframes bgFloat {
            0%, 100% { transform: translate(0, 0) rotate(0deg); }
            33% { transform: translate(2%, 2%) rotate(1deg); }
            66% { transform: translate(-1%, 1%) rotate(-1deg); }
        }
        .bg-shapes { position: fixed; top: 0; left: 0; width: 100%; height: 100%; pointer-events: none; z-index: 0; overflow: hidden; }
        .bg-shape { position: absolute; border-radius: 50%; background: rgba(255,255,255,0.08); animation: float 15s ease-in-out infinite; }
        .bg-shape:nth-child(1) { width: 300px; height: 300px; top: 10%; left: -5%; animation-delay: 0s; }
        .bg-shape:nth-child(2) { width: 200px; height: 200px; top: 60%; right: -3%; animation-delay: -5s; }
        .bg-shape:nth-child(3) { width: 150px; height: 150px; bottom: 10%; left: 20%; animation-delay: -10s; }
        .bg-shape:nth-child(4) { width: 100px; height: 100px; top: 30%; right: 15%; animation-delay: -7s; }
        .bg-shape:nth-child(5) { width: 80px; height: 80px; bottom: 30%; right: 30%; animation-delay: -3s; }
        @keyframes float {
            0%, 100% { transform: translateY(0) scale(1); opacity: 0.08; }
            50% { transform: translateY(-20px) scale(1.05); opacity: 0.12; }
        }
        .container {
            max-width: 1100px; margin: 0 auto;
            background: rgba(255, 255, 255, 0.95);
            padding: 40px; border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            position: relative; z-index: 1;
            animation: fadeIn 0.6s ease;
        }
        @keyframes fadeIn { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
        .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 2px solid #eee; }
        h1 { color: #333; font-size: 28px; font-weight: 600; }
        .btn { padding: 12px 28px; border: none; border-radius: 8px; cursor: pointer; font-size: 14px; font-weight: 500; text-decoration: none; display: inline-flex; align-items: center; transition: all 0.3s ease; }
        .btn-primary { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4); }
        .btn-primary:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6); }
        .btn-success { background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%); color: #fff; padding: 8px 16px; font-size: 13px; }
        .btn-success:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(56, 239, 125, 0.4); }
        .next-meeting {
            background: linear-gradient(135deg, #fff3e0 0%, #ffe0b2 100%);
            color: #e65100;
            padding: 8px 12px;
            border-radius: 8px;
            font-size: 12px;
            text-align: left;
        }
        .next-meeting .topic { font-weight: 600; margin-bottom: 2px; }
        .next-meeting .time { font-size: 11px; opacity: 0.85; }
        .no-meeting { color: #999; font-size: 12px; }
        .btn-danger { background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%); color: #fff; padding: 8px 16px; font-size: 13px; }
        .btn-danger:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(238, 90, 90, 0.4); }
        .table-wrapper { overflow-x: hidden; border-radius: 12px; box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08); }
        table { width: 100%; border-collapse: collapse; background: #fff; table-layout: fixed; }
        th { background: #f8f9fa; color: #333; padding: 18px 20px; text-align: center; font-weight: 600; font-size: 14px; border-bottom: 2px solid #e9ecef; }
        td { padding: 16px 20px; text-align: center; border-bottom: 1px solid #f0f0f0; font-size: 14px; color: #555; }
        tbody tr { transition: background-color 0.3s ease; }
        tbody tr:nth-child(odd) { background-color: #fafbff; }
        tbody tr:nth-child(even) { background-color: #fff; }
        tbody tr:hover { background-color: #f0f4ff; }
        .room-name { font-weight: 600; color: #333; }
        .capacity { background: #e8f4fd; color: #1976d2; padding: 6px 14px; border-radius: 20px; font-weight: 600; display: inline-block; }
        .status { padding: 6px 16px; border-radius: 20px; font-weight: 600; font-size: 12px; display: inline-block; }
        .status-free { background: linear-gradient(135deg, #a8e6cf 0%, #88d8b0 100%); color: #1b5e20; }
        .status-reserved { background: linear-gradient(135deg, #ffeaa7 0%, #fdcb6e 100%); color: #e65100; }
        .status-inuse { background: linear-gradient(135deg, #fab1a0 0%, #e17055 100%); color: #c62828; }
        .empty-msg { text-align: center; padding: 60px 40px; color: #999; font-size: 16px; }
        .stats { display: flex; gap: 20px; margin-bottom: 30px; }
        .stat-card { flex: 1; padding: 20px; border-radius: 12px; text-align: center; }
        .stat-card.free { background: linear-gradient(135deg, #d4fc79 0%, #96e6a1 100%); }
        .stat-card.reserved { background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%); }
        .stat-card.inuse { background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%); }
        .stat-number { font-size: 32px; font-weight: 700; color: #333; }
        .stat-label { font-size: 13px; color: #666; margin-top: 4px; }
        /* 模态框样式 */
        .modal-overlay { display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); z-index: 1000; justify-content: center; align-items: center; }
        .modal-overlay.show { display: flex; }
        .modal-box { background: #fff; border-radius: 16px; padding: 30px; width: 400px; max-width: 90%; text-align: center; box-shadow: 0 20px 60px rgba(0,0,0,0.3); animation: modalIn 0.3s ease; }
        @keyframes modalIn { from { opacity: 0; transform: scale(0.9); } to { opacity: 1; transform: scale(1); } }
        .modal-icon { font-size: 48px; margin-bottom: 16px; }
        .modal-title { font-size: 18px; font-weight: 600; color: #333; margin-bottom: 10px; }
        .modal-msg { font-size: 14px; color: #666; margin-bottom: 24px; }
        .modal-btns { display: flex; gap: 12px; justify-content: center; }
        .modal-btn { padding: 10px 28px; border: none; border-radius: 8px; cursor: pointer; font-size: 14px; font-weight: 500; transition: all 0.3s ease; }
        .modal-btn-cancel { background: #f5f5f5; color: #666; }
        .modal-btn-cancel:hover { background: #eee; }
        .modal-btn-confirm { background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%); color: #fff; }
        .modal-btn-confirm:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(238,90,90,0.4); }
        .modal-btn-ok { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
        .modal-btn-ok:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(102,126,234,0.4); }
    </style>
</head>
<body>
    <div class="bg-shapes">
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
    </div>
    <%
        List<MeetingRoom> roomList = (List<MeetingRoom>) request.getAttribute("roomList");
        Map<Integer, MeetingReservation> nextMeetingMap = (Map<Integer, MeetingReservation>) request.getAttribute("nextMeetingMap");
        Integer freeCount = (Integer) request.getAttribute("freeCount");
        Integer reservedCount = (Integer) request.getAttribute("reservedCount");
        Integer inuseCount = (Integer) request.getAttribute("inuseCount");
        if (freeCount == null) freeCount = 0;
        if (reservedCount == null) reservedCount = 0;
        if (inuseCount == null) inuseCount = 0;
    %>
    
    <div class="container">
        <div class="header">
            <h1>会议室管理系统</h1>
            <a href="add.jsp" class="btn btn-primary">添加</a>
        </div>
        
        <div class="stats">
            <div class="stat-card free">
                <div class="stat-number"><%= freeCount %></div>
                <div class="stat-label">空闲中</div>
            </div>
            <div class="stat-card reserved">
                <div class="stat-number"><%= reservedCount %></div>
                <div class="stat-label">已预约</div>
            </div>
            <div class="stat-card inuse">
                <div class="stat-number"><%= inuseCount %></div>
                <div class="stat-label">使用中</div>
            </div>
        </div>
        
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>编号</th>
                        <th>会议室名称</th>
                        <th>容纳人数</th>
                        <th>所属部门</th>
                        <th>状态</th>
                        <th>下一场会议</th>
                        <th>操作</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        if (roomList != null && !roomList.isEmpty()) {
                            for (MeetingRoom room : roomList) {
                                String statusClass = "";
                                if (room.getStatus() == 0) statusClass = "status-free";
                                else if (room.getStatus() == 1) statusClass = "status-reserved";
                                else if (room.getStatus() == 2) statusClass = "status-inuse";

                                MeetingReservation nextMeeting = null;
                                if (nextMeetingMap != null) {
                                    nextMeeting = nextMeetingMap.get(room.getId());
                                }
                    %>
                    <tr id="row_<%= room.getId() %>">
                        <td><%= room.getId() %></td>
                        <td class="room-name"><%= room.getName() %></td>
                        <td><span class="capacity"><%= room.getCapacity() %> 人</span></td>
                        <td><%= room.getDepartment() %></td>
                        <td><span class="status <%= statusClass %>"><%= room.getStatusText() %></span></td>
                        <td>
                            <% if (nextMeeting != null) { %>
                                <div class="next-meeting">
                                    <div class="topic"><%= nextMeeting.getTopic() %></div>
                                    <div class="time"><%= nextMeeting.getStartTimeText() %></div>
                                </div>
                            <% } else { %>
                                <span class="no-meeting">暂无预约</span>
                            <% } %>
                        </td>
                        <td>
                            <a href="reservation/add?roomId=<%= room.getId() %>" class="btn btn-success" style="margin-right: 8px;">预约</a>
                            <button class="btn btn-danger" onclick="deleteRoom(<%= room.getId() %>, '<%= room.getName() %>')">删除</button>
                        </td>
                    </tr>
                    <%
                            }
                        } else {
                    %>
                    <tr>
                        <td colspan="7" class="empty-msg">暂无会议室信息</td>
                    </tr>
                    <%
                        }
                    %>
                </tbody>
            </table>
        </div>
    </div>

    <!-- 删除确认模态框 -->
    <div class="modal-overlay" id="deleteModal">
        <div class="modal-box">
            <div class="modal-icon">⚠️</div>
            <div class="modal-title">确认删除</div>
            <div class="modal-msg">确定要删除会议室 "<span id="deleteRoomName"></span>" 吗？</div>
            <div class="modal-btns">
                <button class="modal-btn modal-btn-cancel" onclick="closeModal()">取消</button>
                <button class="modal-btn modal-btn-confirm" onclick="confirmDelete()">确定</button>
            </div>
        </div>
    </div>

    <!-- 结果提示模态框 -->
    <div class="modal-overlay" id="resultModal">
        <div class="modal-box">
            <div class="modal-icon" id="resultIcon">✅</div>
            <div class="modal-title" id="resultTitle">操作成功</div>
            <div class="modal-msg" id="resultMsg"></div>
            <div class="modal-btns">
                <button class="modal-btn modal-btn-ok" onclick="closeResultModal()">确定</button>
            </div>
        </div>
    </div>

    <script>
        var deleteId = null;
        
        // 打开删除确认模态框
        function deleteRoom(id, name) {
            deleteId = id;
            $("#deleteRoomName").text(name);
            $("#deleteModal").addClass("show");
        }
        
        // 关闭删除确认模态框
        function closeModal() {
            $("#deleteModal").removeClass("show");
            deleteId = null;
        }
        
        // 显示结果模态框
        function showResult(success, msg) {
            $("#resultIcon").text(success ? "✅" : "❌");
            $("#resultTitle").text(success ? "删除成功" : "删除失败");
            $("#resultMsg").text(msg);
            $("#resultModal").addClass("show");
        }
        
        // 关闭结果模态框并刷新页面
        function closeResultModal() {
            $("#resultModal").removeClass("show");
            location.reload();
        }
        
        // 确认删除
        function confirmDelete() {
            if (deleteId === null) return;
            $.ajax({
                url: "delete",
                type: "POST",
                data: { id: deleteId },
                dataType: "json",
                success: function(result) {
                    closeModal();
                    showResult(result.success, result.success ? "会议室删除成功！" : result.message);
                },
                error: function() {
                    closeModal();
                    showResult(false, "删除请求失败，请稍后重试");
                }
            });
        }
        
        // 点击遮罩层关闭模态框
        $("#deleteModal").click(function(e) {
            if (e.target === this) closeModal();
        });
    </script>
</body>
</html>
