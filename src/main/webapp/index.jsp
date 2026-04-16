<%-- 
    Document   : index
    Created on : 15/04/2026, 10:32:13 p. m.
    Author     : USUARIO
--%>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    response.sendRedirect(request.getContextPath() + "/AuthServlet?accion=login");
%>