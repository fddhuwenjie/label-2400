<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>添加会议室</title>
    <script src="js/jquery-1.12.4.min.js"></script>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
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
            top: -50%;
            left: -50%;
            width: 200%;
            height: 200%;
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
        .bg-shapes {
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            pointer-events: none;
            z-index: 0;
            overflow: hidden;
        }
        .bg-shape {
            position: absolute;
            border-radius: 50%;
            background: rgba(255,255,255,0.08);
            animation: float 15s ease-in-out infinite;
        }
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
            max-width: 500px;
            background: rgba(255, 255, 255, 0.95);
            padding: 50px 40px;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            backdrop-filter: blur(10px);
            position: relative;
            z-index: 1;
        }
        h1 {
            text-align: center;
            color: #333;
            margin-bottom: 40px;
            font-size: 28px;
            font-weight: 600;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 12px;
        }
        h1::before {
            content: "➕";
            font-size: 28px;
        }
        .form-group {
            margin-bottom: 24px;
        }
        label {
            display: block;
            margin-bottom: 10px;
            color: #444;
            font-weight: 600;
            font-size: 14px;
        }
        label::before {
            margin-right: 6px;
        }
        .label-name::before { content: "🏷️"; }
        .label-capacity::before { content: "👥"; }
        .label-department::before { content: "🏢"; }
        .label-status::before { content: "📊"; }
        
        input[type="text"],
        input[type="number"],
        select {
            width: 100%;
            padding: 14px 18px;
            border: 2px solid #e0e0e0;
            border-radius: 10px;
            font-size: 15px;
            transition: all 0.3s ease;
            background: #fafafa;
        }
        input:focus, select:focus {
            outline: none;
            border-color: #667eea;
            background: #fff;
            box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
        }
        input::placeholder {
            color: #aaa;
        }
        select {
            cursor: pointer;
            appearance: none;
            background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%23667eea' d='M6 8L1 3h10z'/%3E%3C/svg%3E");
            background-repeat: no-repeat;
            background-position: right 16px center;
        }
        .error {
            color: #e53935;
            font-size: 12px;
            margin-top: 8px;
            display: none;
            padding-left: 4px;
        }
        .error::before {
            content: "⚠️ ";
        }
        .btn-group {
            display: flex;
            gap: 16px;
            margin-top: 36px;
        }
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
        .btn-primary:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6);
        }
        .btn-secondary {
            background: #f5f5f5;
            color: #666;
            border: 2px solid #e0e0e0;
        }
        .btn-secondary:hover {
            background: #eee;
            transform: translateY(-2px);
        }
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(30px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .container {
            animation: fadeIn 0.6s ease;
        }
        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            25% { transform: translateX(-5px); }
            75% { transform: translateX(5px); }
        }
        .shake {
            animation: shake 0.3s ease;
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
        <h1>添加会议室</h1>
        <%
            String error = (String) request.getAttribute("error");
            if (error != null && !error.isEmpty()) {
        %>
        <div style="background: #ffebee; color: #c62828; padding: 12px 16px; border-radius: 8px; margin-bottom: 20px; text-align: center;">
            ⚠️ <%= error %>
        </div>
        <%
            }
        %>
        <form id="addForm" action="add" method="post">
            <div class="form-group">
                <label for="name" class="label-name">会议室名称</label>
                <input type="text" id="name" name="name" placeholder="请输入会议室名称">
                <div class="error" id="nameError">会议室名称不能为空</div>
            </div>
            <div class="form-group">
                <label for="capacity" class="label-capacity">容纳人数</label>
                <input type="number" id="capacity" name="capacity" placeholder="请输入容纳人数" min="1">
                <div class="error" id="capacityError">容纳人数必须是大于0的数字</div>
            </div>
            <div class="form-group">
                <label for="department" class="label-department">所属部门</label>
                <input type="text" id="department" name="department" placeholder="请输入所属部门">
                <div class="error" id="departmentError">所属部门不能为空</div>
            </div>
            <div class="form-group">
                <label for="status" class="label-status">会议室状态</label>
                <select id="status" name="roomStatus">
                    <option value="0">🟢 空闲中</option>
                    <option value="1">🟡 已预约</option>
                    <option value="2">🔴 使用中</option>
                </select>
            </div>
            <div class="btn-group">
                <a href="list" class="btn btn-secondary">← 返回</a>
                <button type="submit" class="btn btn-primary">✓ 新增</button>
            </div>
        </form>
    </div>

    <script>
        $(document).ready(function() {
            $("#addForm").submit(function(e) {
                var isValid = true;
                $(".error").hide();
                $("input").removeClass("shake");
                
                var name = $.trim($("#name").val());
                if (name === "") {
                    $("#nameError").show();
                    $("#name").addClass("shake");
                    isValid = false;
                }
                
                var capacity = $.trim($("#capacity").val());
                if (capacity === "" || isNaN(capacity) || parseInt(capacity) <= 0) {
                    $("#capacityError").show();
                    $("#capacity").addClass("shake");
                    isValid = false;
                }
                
                var department = $.trim($("#department").val());
                if (department === "") {
                    $("#departmentError").show();
                    $("#department").addClass("shake");
                    isValid = false;
                }
                
                if (!isValid) {
                    e.preventDefault();
                    return false;
                }
                return true;
            });
            
            $("input").on("input", function() {
                $(this).removeClass("shake");
                $(this).siblings(".error").hide();
            });
        });
    </script>
</body>
</html>
