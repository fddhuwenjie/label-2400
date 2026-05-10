<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="entity.MeetingRoom" %>
<%@ page import="service.MeetingRoomService" %>
<%
    MeetingRoomService roomService = new MeetingRoomService();
    List<MeetingRoom> roomList = roomService.findAll();
    String selectedRoomId = request.getParameter("roomId");
    MeetingRoom selectedRoom = null;
    if (selectedRoomId != null && !selectedRoomId.isEmpty()) {
        selectedRoom = roomService.findById(Integer.parseInt(selectedRoomId));
    }
%>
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
            padding: 40px 20px;
        }
        .container {
            max-width: 600px;
            margin: 0 auto;
            background: rgba(255, 255, 255, 0.98);
            padding: 40px;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
        }
        h1 {
            color: #333;
            font-size: 26px;
            font-weight: 600;
            margin-bottom: 30px;
            text-align: center;
        }
        .form-group {
            margin-bottom: 24px;
        }
        label {
            display: block;
            color: #555;
            font-weight: 500;
            margin-bottom: 8px;
            font-size: 14px;
        }
        input, select {
            width: 100%;
            padding: 12px 16px;
            border: 2px solid #e0e0e0;
            border-radius: 10px;
            font-size: 14px;
            transition: all 0.3s ease;
            outline: none;
        }
        input:focus, select:focus {
            border-color: #667eea;
            box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
        }
        .time-group {
            display: flex;
            gap: 16px;
        }
        .time-item {
            flex: 1;
        }
        .btn-group {
            display: flex;
            gap: 12px;
            margin-top: 30px;
        }
        .btn {
            flex: 1;
            padding: 14px 24px;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            font-size: 15px;
            font-weight: 500;
            transition: all 0.3s ease;
        }
        .btn-primary {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
        }
        .btn-primary:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
        }
        .btn-primary:disabled {
            background: #ccc;
            cursor: not-allowed;
        }
        .btn-secondary {
            background: #f5f5f5;
            color: #666;
        }
        .btn-secondary:hover {
            background: #eee;
        }
        .conflict-warning {
            background: #fff3e0;
            border: 2px solid #ff9800;
            border-radius: 10px;
            padding: 16px;
            margin-top: 16px;
            display: none;
        }
        .conflict-warning.show {
            display: block;
            animation: shake 0.3s ease;
        }
        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            25% { transform: translateX(-5px); }
            75% { transform: translateX(5px); }
        }
        .conflict-title {
            color: #e65100;
            font-weight: 600;
            margin-bottom: 10px;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .conflict-item {
            background: #fff;
            padding: 12px;
            border-radius: 8px;
            margin-bottom: 8px;
            border-left: 4px solid #ff9800;
        }
        .conflict-item:last-child {
            margin-bottom: 0;
        }
        .conflict-topic {
            font-weight: 600;
            color: #333;
            margin-bottom: 4px;
        }
        .conflict-time {
            font-size: 13px;
            color: #666;
        }
        .checking {
            color: #667eea;
            font-size: 13px;
            margin-top: 8px;
            display: none;
        }
        .checking.show {
            display: block;
        }
        .back-link {
            display: inline-block;
            color: #667eea;
            text-decoration: none;
            margin-bottom: 20px;
            font-size: 14px;
        }
        .back-link:hover {
            text-decoration: underline;
        }
        .modal-overlay {
            display: none;
            position: fixed;
            top: 0; left: 0;
            width: 100%; height: 100%;
            background: rgba(0,0,0,0.5);
            z-index: 1000;
            justify-content: center;
            align-items: center;
        }
        .modal-overlay.show { display: flex; }
        .modal-box {
            background: #fff;
            border-radius: 16px;
            padding: 30px;
            width: 400px;
            max-width: 90%;
            text-align: center;
            box-shadow: 0 20px 60px rgba(0,0,0,0.3);
        }
        .modal-icon { font-size: 48px; margin-bottom: 16px; }
        .modal-title { font-size: 18px; font-weight: 600; color: #333; margin-bottom: 10px; }
        .modal-msg { font-size: 14px; color: #666; margin-bottom: 24px; }
        .modal-btn {
            padding: 12px 40px;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-size: 14px;
            font-weight: 500;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
        }
        .modal-btn:hover { transform: translateY(-2px); }
    </style>
</head>
<body>
    <div class="container">
        <a href="list" class="back-link">&larr; 返回会议室列表</a>
        <h1>预约会议室</h1>

        <form id="reservationForm">
            <div class="form-group">
                <label>选择会议室 *</label>
                <select id="roomId" name="roomId" required>
                    <option value="">请选择会议室</option>
                    <% for (MeetingRoom room : roomList) { %>
                        <option value="<%= room.getId() %>"
                            <%= (selectedRoom != null && selectedRoom.getId().equals(room.getId())) ? "selected" : %>>
                            <%= room.getName() %> (容纳<%= room.getCapacity() %>人)
                        </option>
                    <% } %>
                </select>
            </div>

            <div class="form-group">
                <label>会议主题 *</label>
                <input type="text" id="topic" name="topic" placeholder="请输入会议主题" maxlength="200" required>
            </div>

            <div class="form-group">
                <label>参会人数</label>
                <input type="number" id="attendees" name="attendees" min="1" value="1" required>
            </div>

            <div class="form-group time-group">
                <div class="time-item">
                    <label>开始时间 *</label>
                    <input type="datetime-local" id="startTime" name="startTime" required>
                </div>
                <div class="time-item">
                    <label>结束时间 *</label>
                    <input type="datetime-local" id="endTime" name="endTime" required>
                </div>
            </div>

            <div class="checking" id="checking">⏳ 正在检查时间冲突...</div>

            <div class="conflict-warning" id="conflictWarning">
                <div class="conflict-title">
                    ⚠️ 时间冲突
                </div>
                <div id="conflictList"></div>
            </div>

            <div class="btn-group">
                <button type="button" class="btn btn-secondary" onclick="location.href='list'">取消</button>
                <button type="submit" class="btn btn-primary" id="submitBtn" disabled>提交预约</button>
            </div>
        </form>
    </div>

    <div class="modal-overlay" id="resultModal">
        <div class="modal-box">
            <div class="modal-icon" id="resultIcon">✅</div>
            <div class="modal-title" id="resultTitle">操作成功</div>
            <div class="modal-msg" id="resultMsg"></div>
            <button class="modal-btn" onclick="handleModalClose()">确定</button>
        </div>
    </div>

    <script>
        var hasConflict = true;
        var checkTimeout = null;

        function initDateTimeDefaults() {
            var now = new Date();
            now.setMinutes(0, 0, 0);
            var nextHour = new Date(now.getTime() + 60 * 60 * 1000);
            var twoHoursLater = new Date(now.getTime() + 2 * 60 * 60 * 1000);
            $('#startTime').val(formatDateTime(nextHour));
            $('#endTime').val(formatDateTime(twoHoursLater));
        }

        function formatDateTime(date) {
            var year = date.getFullYear();
            var month = String(date.getMonth() + 1).padStart(2, '0');
            var day = String(date.getDate()).padStart(2, '0');
            var hours = String(date.getHours()).padStart(2, '0');
            var minutes = String(date.getMinutes()).padStart(2, '0');
            return year + '-' + month + '-' + day + 'T' + hours + ':' + minutes;
        }

        function convertToDisplayFormat(datetimeLocal) {
            if (!datetimeLocal) return '';
            return datetimeLocal.replace('T', ' ');
        }

        function checkConflict() {
            var roomId = $('#roomId').val();
            var startTime = $('#startTime').val();
            var endTime = $('#endTime').val();

            if (!roomId || !startTime || !endTime) {
                hasConflict = true;
                $('#conflictWarning').removeClass('show');
                $('#checking').removeClass('show');
                $('#submitBtn').prop('disabled', true);
                return;
            }

            if (new Date(endTime) <= new Date(startTime)) {
                hasConflict = true;
                $('#conflictWarning').addClass('show');
                $('#conflictList').html('<div class="conflict-item"><div class="conflict-topic">时间无效</div><div class="conflict-time">结束时间必须晚于开始时间</div></div>');
                $('#checking').removeClass('show');
                $('#submitBtn').prop('disabled', true);
                return;
            }

            $('#checking').addClass('show');
            $('#conflictWarning').removeClass('show');

            if (checkTimeout) {
                clearTimeout(checkTimeout);
            }

            checkTimeout = setTimeout(function() {
                $.ajax({
                    url: 'reservation/checkConflict',
                    type: 'POST',
                    data: {
                        roomId: roomId,
                        startTime: convertToDisplayFormat(startTime),
                        endTime: convertToDisplayFormat(endTime)
                    },
                    dataType: 'json',
                    success: function(result) {
                        $('#checking').removeClass('show');
                        if (result.success && !result.hasConflict) {
                            hasConflict = false;
                            $('#conflictWarning').removeClass('show');
                            $('#submitBtn').prop('disabled', false);
                        } else {
                            hasConflict = true;
                            $('#conflictWarning').addClass('show');
                            var html = '';
                            if (result.conflicts && result.conflicts.length > 0) {
                                for (var i = 0; i < result.conflicts.length; i++) {
                                    var c = result.conflicts[i];
                                    html += '<div class="conflict-item">' +
                                        '<div class="conflict-topic">' + c.topic + '</div>' +
                                        '<div class="conflict-time">' + c.startTime + ' ~ ' + c.endTime + '</div>' +
                                        '</div>';
                                }
                            } else {
                                html = '<div class="conflict-item"><div class="conflict-topic">' + (result.message || '时间冲突') + '</div></div>';
                            }
                            $('#conflictList').html(html);
                            $('#submitBtn').prop('disabled', true);
                        }
                    },
                    error: function() {
                        $('#checking').removeClass('show');
                        hasConflict = true;
                        $('#submitBtn').prop('disabled', true);
                    }
                });
            }, 300);
        }

        function showResult(success, msg) {
            $('#resultIcon').text(success ? '✅' : '❌');
            $('#resultTitle').text(success ? '预约成功' : '预约失败');
            $('#resultMsg').text(msg);
            $('#resultModal').addClass('show');
        }

        function handleModalClose() {
            $('#resultModal').removeClass('show');
            if ($('#resultTitle').text() === '预约成功') {
                location.href = 'list';
            }
        }

        $(document).ready(function() {
            initDateTimeDefaults();

            $('#roomId, #startTime, #endTime').on('change input', function() {
                checkConflict();
            });

            checkConflict();

            $('#reservationForm').on('submit', function(e) {
                e.preventDefault();
                if (hasConflict) {
                    return;
                }

                $('#submitBtn').prop('disabled', true).text('提交中...');

                var formData = {
                    roomId: $('#roomId').val(),
                    topic: $('#topic').val(),
                    attendees: $('#attendees').val(),
                    startTime: convertToDisplayFormat($('#startTime').val()),
                    endTime: convertToDisplayFormat($('#endTime').val())
                };

                $.ajax({
                    url: 'reservation/add',
                    type: 'POST',
                    data: formData,
                    dataType: 'json',
                    headers: {
                        'Accept': 'application/json'
                    },
                    success: function(result) {
                        showResult(result.success, result.message);
                        if (!result.success) {
                            $('#submitBtn').prop('disabled', false).text('提交预约');
                        }
                    },
                    error: function(xhr) {
                        try {
                            var result = JSON.parse(xhr.responseText);
                            showResult(false, result.message || '预约失败');
                        } catch (e) {
                            showResult(false, '网络错误，请稍后重试');
                        }
                        $('#submitBtn').prop('disabled', false).text('提交预约');
                    }
                });
            });
        });
    </script>
</body>
</html>
