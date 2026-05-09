<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>操作结果</title>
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
                radial-gradient(circle at 80% 20%, rgba(255,255,255,0.15) 0%, transparent 40%);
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
        .bg-shape:nth-child(1) { width: 250px; height: 250px; top: 10%; left: -5%; animation-delay: 0s; }
        .bg-shape:nth-child(2) { width: 180px; height: 180px; bottom: 10%; right: -3%; animation-delay: -5s; }
        .bg-shape:nth-child(3) { width: 120px; height: 120px; top: 50%; right: 10%; animation-delay: -10s; }
        @keyframes float {
            0%, 100% { transform: translateY(0) scale(1); opacity: 0.08; }
            50% { transform: translateY(-20px) scale(1.05); opacity: 0.12; }
        }
        .container {
            width: 100%;
            max-width: 420px;
            background: rgba(255, 255, 255, 0.95);
            padding: 50px 40px;
            border-radius: 20px;
            box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
            text-align: center;
            position: relative;
            z-index: 1;
        }
        .icon {
            font-size: 72px;
            margin-bottom: 24px;
        }
        .icon-success {
            animation: bounce 0.6s ease;
        }
        .icon-fail {
            animation: shake 0.5s ease;
        }
        .message {
            font-size: 22px;
            font-weight: 600;
            margin-bottom: 32px;
        }
        .success {
            color: #2e7d32;
        }
        .fail {
            color: #c62828;
        }
        .btn {
            padding: 14px 40px;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            font-size: 15px;
            font-weight: 600;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            transition: all 0.3s ease;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
        }
        .btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6);
        }
        @keyframes bounce {
            0%, 100% { transform: scale(1); }
            50% { transform: scale(1.2); }
        }
        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            25% { transform: translateX(-10px); }
            75% { transform: translateX(10px); }
        }
        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(30px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .container {
            animation: fadeIn 0.6s ease;
        }
    </style>
</head>
<body>
    <div class="bg-shapes">
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
        <div class="bg-shape"></div>
    </div>
    <div class="container">
        <%
            String message = (String) request.getAttribute("message");
            Boolean success = (Boolean) request.getAttribute("success");
            String redirectUrl = success != null && success ? "list" : "add.jsp";
            String cssClass = success != null && success ? "success" : "fail";
            String iconClass = success != null && success ? "icon-success" : "icon-fail";
            String icon = success != null && success ? "✅" : "❌";
        %>
        <div class="icon <%= iconClass %>"><%= icon %></div>
        <div class="message <%= cssClass %>"><%= message %></div>
        <a href="<%= redirectUrl %>" class="btn">确定</a>
    </div>
</body>
</html>
