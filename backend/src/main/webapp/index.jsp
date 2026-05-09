<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // 转发到ListServlet处理
    request.getRequestDispatcher("/list").forward(request, response);
%>
