<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="entity.MeetingRoom" %>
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
            position: relative;
            overflow-x: hidden;
        }
        .container {
            max-width: 600px;
            margin: 0 auto;
            background: rgba(255, 255, 255, 0.95);
            padding: 40px;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            position: relative;
            z-index: 1;
            animation: fadeIn 0.6s ease;
        }
        @keyframes fadeIn { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
        .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 2px solid #eee; }
        h1 { color: #333; font-size: 24px; font-weight: 600; }
        .btn-back { padding: 10px 20px; background: #f5f5f5; color: #666; border: none; border-radius: 8px; cursor: pointer; text-decoration: none; font-size: 14px; transition: all 0.3s ease; }
        .btn-back:hover { background: #e8e8e8; }
        .form-group { margin-bottom: 24px; }
        .form-label { display: block; margin-bottom: 8px; color: #333; font-weight: 600; font-size: 14px; }
        .form-input {
            width: 100%;
            padding: 12px 16px;
            border: 2px solid #e8e8e8;
            border-radius: 8px;
            font-size: 14px;
            transition: all 0.3s ease;
            outline: none;
        }
        .form-input:focus { border-color: #667eea; box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1); }
        .form-select {
            width: 100%;
            padding: 12px 16px;
            border: 2px solid #e8e8e8;
            border-radius: 8px;
            font-size: 14px;
            transition: all 0.3s ease;
            outline: none;
            background: #fff;
            cursor: pointer;
        }
        .form-select:focus { border-color: #667eea; box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1); }
        .time-row { display: flex; gap: 16px; }
        .time-col { flex: 1; }
        .btn-submit {
            width: 100%;
            padding: 14px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            border: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s ease;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
        }
        .btn-submit:hover { transform: translateY(-2px); box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6); }
        .btn-submit:disabled {
            background: #ccc;
            cursor: not-allowed;
            transform: none;
            box-shadow: none;
        }
        .conflict-alert {
            display: none;
            padding: 16px;
            background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
            color: #fff;
            border-radius: 8px;
            margin-bottom: 24px;
            animation: slideIn 0.3s ease;
        }
        .conflict-alert.show { display: block; }
        @keyframes slideIn { from { opacity: 0; transform: translateY(-10px); } to { opacity: 1; transform: translateY(0); } }
        .conflict-title { font-weight: 600; margin-bottom: 8px; }
        .conflict-item { padding: 8px 12px; background: rgba(255,255,255,0.2); border-radius: 4px; margin-top: 8px; font-size: 13px; }
        .success-alert {
            display: none;
            padding: 16px;
            background: linear-gradient(135deg, #a8e6cf 0%, #88d8b0 100%);
            color: #1b5e20;
            border-radius: 8px;
            margin-bottom: 24px;
            text-align: center;
            font-weight: 600;
        }
        .success-alert.show { display: block; }
        .loading {
            display: none;
            text-align: center;
            padding: 20px;
            color: #666;
        }
        .loading.show { display: block; }
        .capacity-hint { font-size: 12px; color: #999; margin-top: 4px; }
        .error-text { color: #ee5a5a; font-size: 12px; margin-top: 4px; display: none; }
        .error-text.show { display: block; }
    </style>
</head>
<body>
    <%
        List<MeetingRoom> roomList = (List<MeetingRoom>) request.getAttribute("roomList");
        Integer selectedRoomId = (Integer) request.getAttribute("selectedRoomId");
    %>
    
    <div class="container">
        <div class="header">
            <h1>预约会议室</h1>
            <a href="list" class="btn-back">返回列表</a>
        </div>

        <div class="success-alert" id="successAlert">
            ✅ 预约成功！正在返回列表页...
        </div>

        <div class="conflict-alert" id="conflictAlert">
            <div class="conflict-title">⚠️ 时间冲突</div>
            <div id="conflictList"></div>
        </div>

        <form id="reservationForm">
            <div class="form-group">
                <label class="form-label">选择会议室</label>
                <select class="form-select" id="roomId" name="roomId" required>
                    <option value="">请选择会议室</option>
                    <%
                        if (roomList != null) {
                            for (MeetingRoom room : roomList) {
                                String selected = "";
                                if (selectedRoomId != null && selectedRoomId.equals(room.getId())) {
                                    selected = "selected";
                                }
                    %>
                    <option value="<%= room.getId() %>" data-capacity="<%= room.getCapacity() %>" <%= selected %>>
                        <%= room.getName() %> (最多<%= room.getCapacity() %>人)
                    </option>
                    <%
                            }
                        }
                    %>
                </select>
            </div>

            <div class="form-group">
                <label class="form-label">会议主题</label>
                <input type="text" class="form-input" id="topic" name="topic" placeholder="请输入会议主题" required>
                <div class="error-text" id="topicError">请输入会议主题</div>
            </div>

            <div class="form-group">
                <label class="form-label">参会人数</label>
                <input type="number" class="form-input" id="attendees" name="attendees" placeholder="请输入参会人数" min="1" required>
                <div class="capacity-hint" id="capacityHint"></div>
                <div class="error-text" id="attendeesError">请输入有效的参会人数</div>
            </div>

            <div class="form-group">
                <label class="form-label">预约时间</label>
                <div class="time-row">
                    <div class="time-col">
                        <input type="datetime-local" class="form-input" id="startTime" name="startTime" required>
                    </div>
                    <div class="time-col">
                        <input type="datetime-local" class="form-input" id="endTime" name="endTime" required>
                    </div>
                </div>
                <div class="error-text" id="timeError">请选择有效的时间范围</div>
            </div>

            <div class="loading" id="loading">正在提交预约...</div>

            <button type="submit" class="btn-submit" id="submitBtn">确认预约</button>
        </form>
    </div>

    <script>
        $(function() {
            var checkingConflict = false;
            var hasConflict = false;
            var conflictCheckTimer = null;

            function setMinDateTime() {
                var now = new Date();
                now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
                var minDateTime = now.toISOString().slice(0, 16);
                $('#startTime').attr('min', minDateTime);
                $('#endTime').attr('min', minDateTime);
            }
            setMinDateTime();

            $('#roomId').change(function() {
                var capacity = $(this).find('option:selected').data('capacity');
                if (capacity) {
                    $('#capacityHint').text('该会议室最多可容纳 ' + capacity + ' 人');
                    $('#attendees').attr('max', capacity);
                } else {
                    $('#capacityHint').text('');
                    $('#attendees').removeAttr('max');
                }
                scheduleConflictCheck();
            });

            $('#startTime, #endTime').change(function() {
                var startTime = $('#startTime').val();
                var endTime = $('#endTime').val();
                if (startTime && endTime) {
                    $('#endTime').attr('min', startTime);
                }
                scheduleConflictCheck();
            });

            function scheduleConflictCheck() {
                if (conflictCheckTimer) {
                    clearTimeout(conflictCheckTimer);
                }
                conflictCheckTimer = setTimeout(checkConflict, 500);
            }

            function checkConflict() {
                var roomId = $('#roomId').val();
                var startTime = $('#startTime').val();
                var endTime = $('#endTime').val();

                if (!roomId || !startTime || !endTime) {
                    hideConflictAlert();
                    updateSubmitButton();
                    return;
                }

                var startDate = new Date(startTime);
                var endDate = new Date(endTime);
                if (startDate >= endDate) {
                    showConflictAlert('结束时间必须晚于开始时间', []);
                    updateSubmitButton();
                    return;
                }

                checkingConflict = true;
                updateSubmitButton();

                var formattedStartTime = formatDateTime(startTime);
                var formattedEndTime = formatDateTime(endTime);

                $.ajax({
                    url: 'checkConflict',
                    type: 'POST',
                    data: {
                        roomId: roomId,
                        startTime: formattedStartTime,
                        endTime: formattedEndTime
                    },
                    dataType: 'json',
                    success: function(result) {
                        if (result.hasConflict) {
                            showConflictAlert(result.message, result.conflicts);
                        } else {
                            hideConflictAlert();
                        }
                    },
                    error: function() {
                        hideConflictAlert();
                    },
                    complete: function() {
                        checkingConflict = false;
                        updateSubmitButton();
                    }
                });
            }

            function formatDateTime(datetimeStr) {
                var parts = datetimeStr.split('T');
                return parts[0] + ' ' + parts[1] + ':00';
            }

            function showConflictAlert(message, conflicts) {
                hasConflict = true;
                var html = '<div>' + message + '</div>';
                if (conflicts && conflicts.length > 0) {
                    for (var i = 0; i < conflicts.length; i++) {
                        var c = conflicts[i];
                        html += '<div class="conflict-item">';
                        html += '📌 ' + c.topic + '<br>';
                        html += '🕐 ' + c.startTimeStr + ' ~ ' + c.endTimeStr;
                        html += '</div>';
                    }
                }
                $('#conflictList').html(html);
                $('#conflictAlert').addClass('show');
            }

            function hideConflictAlert() {
                hasConflict = false;
                $('#conflictAlert').removeClass('show');
            }

            function updateSubmitButton() {
                var disabled = hasConflict || checkingConflict;
                $('#submitBtn').prop('disabled', disabled);
            }

            function validateForm() {
                var isValid = true;

                var topic = $('#topic').val().trim();
                if (!topic) {
                    $('#topicError').addClass('show');
                    isValid = false;
                } else {
                    $('#topicError').removeClass('show');
                }

                var attendees = parseInt($('#attendees').val());
                var maxAttendees = parseInt($('#attendees').attr('max'));
                if (!attendees || attendees < 1 || (maxAttendees && attendees > maxAttendees)) {
                    $('#attendeesError').addClass('show');
                    isValid = false;
                } else {
                    $('#attendeesError').removeClass('show');
                }

                var startTime = $('#startTime').val();
                var endTime = $('#endTime').val();
                if (!startTime || !endTime || new Date(startTime) >= new Date(endTime)) {
                    $('#timeError').addClass('show');
                    isValid = false;
                } else {
                    $('#timeError').removeClass('show');
                }

                return isValid;
            }

            $('#reservationForm').submit(function(e) {
                e.preventDefault();

                if (!validateForm()) {
                    return;
                }

                if (hasConflict || checkingConflict) {
                    return;
                }

                $('#loading').addClass('show');
                $('#submitBtn').prop('disabled', true);

                var formattedStartTime = formatDateTime($('#startTime').val());
                var formattedEndTime = formatDateTime($('#endTime').val());

                $.ajax({
                    url: 'createReservation',
                    type: 'POST',
                    data: {
                        roomId: $('#roomId').val(),
                        topic: $('#topic').val().trim(),
                        attendees: $('#attendees').val(),
                        startTime: formattedStartTime,
                        endTime: formattedEndTime
                    },
                    dataType: 'json',
                    success: function(result) {
                        if (result.success) {
                            $('#successAlert').addClass('show');
                            $('#reservationForm').hide();
                            setTimeout(function() {
                                window.location.href = 'list';
                            }, 2000);
                        } else {
                            alert('预约失败: ' + (result.message || '未知错误'));
                        }
                    },
                    error: function() {
                        alert('预约请求失败，请稍后重试');
                    },
                    complete: function() {
                        $('#loading').removeClass('show');
                        $('#submitBtn').prop('disabled', false);
                    }
                });
            });

            if ($('#roomId').val()) {
                $('#roomId').change();
            }
        });
    </script>
</body>
</html>
