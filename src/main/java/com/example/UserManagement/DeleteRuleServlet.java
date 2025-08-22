package com.example.UserManagement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.*;

@WebServlet("/DeleteRuleServlet")
public class DeleteRuleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ruleIdStr = request.getParameter("ruleId");

        if (ruleIdStr == null || ruleIdStr.isEmpty()) {
            response.sendRedirect("manage_rules.jsp?error=InvalidRuleId");
            return;
        }

        int ruleId = Integer.parseInt(ruleIdStr);

        Connection con = null;
        PreparedStatement psReq = null, ps1 = null, ps2 = null, ps3 = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/user_management", "root", "Mathu@27");

            

            ps1 = con.prepareStatement("DELETE FROM rule_actions WHERE rule_id=?");
            ps1.setInt(1, ruleId);
            int r1 = ps1.executeUpdate();
            

            ps2 = con.prepareStatement("DELETE FROM rule_priorities WHERE rule_id=?");
            ps2.setInt(1, ruleId);
            int r2 = ps2.executeUpdate();
           
            try {
                ps3 = con.prepareStatement("DELETE FROM rules WHERE rule_id=?");
                ps3.setInt(1, ruleId);
                int rows = ps3.executeUpdate();
                System.out.println("rules deleted = " + rows);
            } catch (SQLException e) {
                System.out.println("Exception while deleting from rules: " + e.getMessage());
                e.printStackTrace();
            }

            response.sendRedirect(request.getContextPath() + "/jsp/manage_rules.jsp?success=RuleDeleted");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/jsp/manage_rules.jsp?error=DeleteFailed");

        } finally {
            try { if (psReq != null) psReq.close(); } catch (Exception e) {}
            try { if (ps1 != null) ps1.close(); } catch (Exception e) {}
            try { if (ps2 != null) ps2.close(); } catch (Exception e) {}
            try { if (ps3 != null) ps3.close(); } catch (Exception e) {}
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
}
