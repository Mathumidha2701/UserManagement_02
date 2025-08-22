package com.example.UserManagement;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/SysAdminServlet")
public class SysAdminServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        int requestId = Integer.parseInt(request.getParameter("request_id"));
        String sysadminUsername = (String) request.getSession().getAttribute("username");

        boolean success = false;

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            con = DBUtil.getConnection(); 

          
            String fetchReq = "SELECT r.target_user, a.action_name, r.password, r.new_password " +
                              "FROM requests r " +
                              "JOIN actions a ON r.action_id = a.action_id " +
                              "WHERE r.request_id=?";
            ps = con.prepareStatement(fetchReq);
            ps.setInt(1, requestId);
            rs = ps.executeQuery();

            String targetUser = null, actionName = null, password = null, newPassword = null;

            if (rs.next()) {
                targetUser = rs.getString("target_user");
                actionName = rs.getString("action_name").toLowerCase(); // assuming actions stored as Create, Delete, Update
                password = rs.getString("password");
                newPassword = rs.getString("new_password");
            }
            rs.close();
            ps.close();

           
            UserManager um = new UserManager();
            if ("create".equals(actionName)) {
                success = um.createUser(targetUser, password);
            } else if ("delete".equals(actionName)) {
                success = um.deleteUser(targetUser);
            } else if ("change_password".equals(actionName)) {
                success = um.updateUser(targetUser, newPassword);
            }


            String updateSql = "UPDATE requests SET status=?, executor_id=(SELECT user_id FROM users WHERE username=?) , updated_at=NOW() " +
                               "WHERE request_id=?";
            ps = con.prepareStatement(updateSql);
            ps.setString(1, success ? "EXECUTED" : "FAILED");
            ps.setString(2, sysadminUsername);
            ps.setInt(3, requestId);

            int updated = ps.executeUpdate();

            if (updated > 0) {
                response.sendRedirect(request.getContextPath() + "/jsp/sysadmin_dashboard.jsp");
            } else {
                response.getWriter().println("Failed to update request status.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("Error: " + e.getMessage());
        } finally {
            try { if (rs != null) rs.close(); } catch(Exception e) {}
            try { if (ps != null) ps.close(); } catch(Exception e) {}
            try { if (con != null) con.close(); } catch(Exception e) {}
        }
    }
}
