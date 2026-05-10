<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="entity.MeetingRoom" %>
<%@ page import="dao.MeetingRoomDao" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>预约会议室</title>
    <script src="js/jquery-1.12.4.min.js"></script>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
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
        @keyframes float {
            0%, 100% { transform: translateY(0) scale(1); opacity: 0.08; }
            50% { transform: translateY(-20px) scale(1.05); opacity: 0.12; }
        }
        .container {
            width: 100%;
            max-width: 560px;
            background: rgba(255, 255, 255, 0.95);
            padding: 50px 40px;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            backdrop-filter: blur(10px);
            position: relative;
            z-index: 1;
            animation: fadeIn 0.6s ease;
        }
        @keyframes fadeIn { from { opacity: 0; transform: translateY(30px); } to { opacity: 1; transform: translateY(0); } }
        h1 {
            text-align: center;
            color: #333;
            margin-bottom: 40px;
            font-size: 28px;
            font-weight: 600;
        }
        .form-group { margin-bottom: 24px; }
        label {
            display: block;
            margin-bottom: 10px;
            color: #444;
            font-weight: 600;
            font-size: 14px;
        }
        select, input[type="text"], input[type="number"], input[type="datetime-local"] {
            width: 100%;
            padding: 14px 18px;
            border: 2px solid #e0e0e0;
            border-radius: 10px;
            font-size: 15px;
            transition: all 0.3s ease;
            background: #fafafa;
            font-family: inherit;
        }
        input:focus, select:focus {
            outline: none;
            border-color: #667eea;
            background: #fff;
            box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
        }
        select {
            cursor: pointer;
            appearance: none;
            background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23667eea' d='M6 8L1 3h10z'/%3E%3C/svg%3E");
            background-repeat: no-repeat;
            background-position: right 16px center;
        }
        .room-info {
            font-size: 12px;
            color: #888;
            margin-top: 6px;
        }
        .conflict-box {
            display: none;
            background: #fff3e0;
            border: 2px solid #ff9800;
            border-radius: 10px;
            padding: 16px;
            margin-bottom: 24px;
            animation: shake 0.3s ease;
        }
        .conflict-box .conflict-title {
            color: #e65100;
            font-weight: 600;
            font-size: 14px;
            margin-bottom: 8px;
        }
        .conflict-box .conflict-item {
            font-size: 13px;
            color: #555;
            padding: 6px 0;
            border-bottom: 1px solid #ffe0b2;
        }
        .conflict-box .conflict-item:last-child { border-bottom: none; }
        .ok-box {
            display: none;
            background: #e8f5e9;
            border: 2px solid #4caf50;
            border-radius: 10px;
            padding: 12px 16px;
            margin-bottom: 24px;
            color: #2e7d32;
            font-weight: 600;
            font-size: 14px;
        }
        .error { color: #e53935; font-size: 12px; margin-top: 8px; display: none; }
        .btn-group { display: flex; gap: 16px; margin-top: 36px; }
        .btn {
            flex: 1;
            padding: 14px 24px;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            font-size: 15px;
            font-weight: 600;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            transition: all 0.3s ease;
        }
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
        }
        .btn-primary:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6);
        }
        .btn-primary:disabled {
            opacity: 0.5;
            cursor: not-allowed;
        }
        .btn-secondary {
            background: #f5f5f5;
            color: #666;
            border: 2px solid #e0e0e0;
        }
        .btn-secondary:hover { background: #eee; transform: translateY(-2px); }
        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            25% { transform: translateX(-5px); }
            75% { transform: translateX(5px); }
        }
        .checking-hint {
            display: none;
            color: #667eea;
            font-size: 13px;
            margin-top: 8px;
        }
    </style>
</head>
<body>
    <div class="bg-shapes">
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
    </div>
    <div class="container">
        <h1>预约会议室</h1>
        <form id="reserveForm">
            <div class="form-group">
                <label for="roomId">选择会议室</label>
                <select id="roomId" name="roomId">
                    <option value="">-- 请选择会议室 --</option>
                    <%
                        MeetingRoomDao roomDao = new MeetingRoomDao();
                        List<MeetingRoom> rooms = roomDao.findAll();
                        for (MeetingRoom room : rooms) {
                    %>
                    <option value="<%= room.getId() %>" data-capacity="<%= room.getCapacity() %>"><%= room.getName() %>（<%= room.getCapacity() %>人）</option>
                    <%
                        }
                    %>
                </select>
                <div class="room-info" id="roomInfo"></div>
            </div>
            <div class="form-group">
                <label for="topic">会议主题</label>
                <input type="text" id="topic" name="topic" placeholder="请输入会议主题">
                <div class="error" id="topicError">会议主题不能为空</div>
            </div>
            <div class="form-group">
                <label for="attendees">参会人数</label>
                <input type="number" id="attendees" name="attendees" placeholder="请输入参会人数" min="1">
                <div class="error" id="attendeesError">参会人数必须大于0</div>
            </div>
            <div class="form-group">
                <label for="startTime">开始时间</label>
                <input type="datetime-local" id="startTime" name="startTime" step="60">
                <div class="error" id="startTimeError">请选择开始时间</div>
            </div>
            <div class="form-group">
                <label for="endTime">结束时间</label>
                <input type="datetime-local" id="endTime" name="endTime" step="60">
                <div class="error" id="endTimeError">请选择结束时间</div>
            </div>

            <div class="checking-hint" id="checkingHint">正在检测时间冲突...</div>
            <div class="ok-box" id="okBox">该时间段可用，可以预约</div>
            <div class="conflict-box" id="conflictBox">
                <div class="conflict-title">该时间段与已有预约冲突：</div>
                <div id="conflictList"></div>
            </div>

            <div class="btn-group">
                <a href="list" class="btn btn-secondary">返回</a>
                <button type="submit" class="btn btn-primary" id="submitBtn" disabled>提交预约</button>
            </div>
        </form>
    </div>

    <script>
        var conflictCheckTimer = null;
        var lastCheckConflict = false;

        function formatDatetimeLocal(val) {
            if (!val || val.length < 16) return "";
            return val.replace("T", " ");
        }

        function checkConflict() {
            var roomId = $("#roomId").val();
            var startTime = formatDatetimeLocal($("#startTime").val());
            var endTime = formatDatetimeLocal($("#endTime").val());

            $("#conflictBox").hide();
            $("#okBox").hide();
            $("#submitBtn").prop("disabled", true);
            lastCheckConflict = true;

            if (!roomId || !startTime || !endTime) {
                return;
            }

            $("#checkingHint").show();

            $.ajax({
                url: "checkConflict",
                type: "POST",
                data: { roomId: roomId, startTime: startTime, endTime: endTime },
                dataType: "json",
                success: function(result) {
                    $("#checkingHint").hide();
                    if (!result.valid) {
                        $("#conflictBox").show();
                        $("#conflictList").html("<div class='conflict-item'>" + result.message + "</div>");
                        $("#submitBtn").prop("disabled", true);
                        lastCheckConflict = true;
                        return;
                    }
                    if (result.conflict) {
                        $("#conflictBox").show();
                        var html = "";
                        if (result.conflicts && result.conflicts.length > 0) {
                            for (var i = 0; i < result.conflicts.length; i++) {
                                var c = result.conflicts[i];
                                html += "<div class='conflict-item'>" +
                                    "主题：" + c.topic + " | 时间：" + c.startTime + " ~ " + c.endTime +
                                    " | 人数：" + c.attendees + "</div>";
                            }
                        } else {
                            html = "<div class='conflict-item'>" + result.message + "</div>";
                        }
                        $("#conflictList").html(html);
                        $("#submitBtn").prop("disabled", true);
                        lastCheckConflict = true;
                    } else {
                        $("#okBox").show();
                        $("#submitBtn").prop("disabled", false);
                        lastCheckConflict = false;
                    }
                },
                error: function() {
                    $("#checkingHint").hide();
                    lastCheckConflict = true;
                }
            });
        }

        function scheduleConflictCheck() {
            if (conflictCheckTimer) {
                clearTimeout(conflictCheckTimer);
            }
            conflictCheckTimer = setTimeout(checkConflict, 500);
        }

        $("#roomId").change(function() {
            var opt = $(this).find("option:selected");
            var cap = opt.data("capacity");
            if (cap) {
                $("#roomInfo").text("最大容纳 " + cap + " 人");
            } else {
                $("#roomInfo").text("");
            }
            scheduleConflictCheck();
        });

        $("#startTime, #endTime").change(function() {
            scheduleConflictCheck();
        });

        $("#reserveForm").submit(function(e) {
            e.preventDefault();

            $(".error").hide();
            var isValid = true;

            if (!$("#roomId").val()) {
                $("#submitBtn").prop("disabled", true);
                return;
            }
            if (!$("#topic").val().trim()) {
                $("#topicError").show();
                isValid = false;
            }
            var attendees = parseInt($("#attendees").val());
            if (!$("#attendees").val() || isNaN(attendees) || attendees <= 0) {
                $("#attendeesError").show();
                isValid = false;
            }
            var cap = parseInt($("#roomId option:selected").data("capacity"));
            if (!isNaN(cap) && attendees > cap) {
                $("#attendeesError").text("参会人数超过会议室容量（最大" + cap + "人）").show();
                isValid = false;
            }
            if (!$("#startTime").val()) {
                $("#startTimeError").show();
                isValid = false;
            }
            if (!$("#endTime").val()) {
                $("#endTimeError").show();
                isValid = false;
            }
            if (!isValid) return;

            if (lastCheckConflict) {
                alert("时间段存在冲突，请重新选择时间");
                return;
            }

            var formData = {
                roomId: $("#roomId").val(),
                topic: $("#topic").val().trim(),
                attendees: $("#attendees").val(),
                startTime: formatDatetimeLocal($("#startTime").val()),
                endTime: formatDatetimeLocal($("#endTime").val())
            };

            $("#submitBtn").prop("disabled", true).text("提交中...");

            $.ajax({
                url: "reserve",
                type: "POST",
                data: formData,
                dataType: "json",
                success: function(result) {
                    if (result.success) {
                        alert("预约成功！");
                        window.location.href = "list";
                    } else {
                        alert(result.message || "预约失败");
                        $("#submitBtn").prop("disabled", false).text("提交预约");
                    }
                },
                error: function() {
                    alert("请求失败，请稍后重试");
                    $("#submitBtn").prop("disabled", false).text("提交预约");
                }
            });
        });

        $("input").on("input", function() {
            $(this).siblings(".error").hide();
        });
    </script>
</body>
</html>
