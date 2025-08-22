package com.example.UserManagement;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/UserOperationServlet")
public class UserOperationServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String targetUser = request.getParameter("target_user");
        String fullname = request.getParameter("fullname");
        String password = request.getParameter("password");
        String newPassword = request.getParameter("newPassword");
        int actionId = Integer.parseInt(request.getParameter("action_id"));
        String priorityStr = request.getParameter("priority_id");
        int priorityId = Integer.parseInt(request.getParameter("priority_id"));

        
        HttpSession session = request.getSession();
     
        String username = (String) request.getParameter("username");

       
        int requesterId = -1;
        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/user_management", "root", "Mathu@27")) {

            PreparedStatement ps = con.prepareStatement("SELECT user_id FROM users WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                requesterId = rs.getInt("user_id");
                
            } else {
                
                response.sendRedirect("login.jsp");
                return;
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new ServletException(e);
        }

        try (PrintWriter out = response.getWriter()) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/user_management", "root", "Mathu@27")) {

               
                String sql = "SELECT r.rule_id, r.relation, r.approver1, r.approver2, r.executor " +
                             "FROM rules r " +
                             "LEFT JOIN rule_actions ra ON r.rule_id = ra.rule_id " +
                             "LEFT JOIN rule_priorities rp ON r.rule_id = rp.rule_id " +
                             "WHERE ( (r.relation='AND' AND ra.action_id=? AND rp.priority_id=?) " +
                             "     OR (r.relation='OR' AND (ra.action_id=? OR rp.priority_id=?)) ) " +
                             "ORDER BY r.rule_id ASC LIMIT 1";

                int ruleId = 1;  // Default
                int approver1 = 0, approver2 = 0, executor = 0;

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, actionId);
                    ps.setInt(2, priorityId);
                    ps.setInt(3, actionId);
                    ps.setInt(4, priorityId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            ruleId = rs.getInt("rule_id");
                            approver1 = rs.getInt("approver1");
                            approver2 = rs.getInt("approver2");
                            executor = rs.getInt("executor");
                        } else {
                            
                            String defaultRule = "SELECT rule_id, approver1, approver2, executor FROM rules WHERE rule_id=1";
                            try (PreparedStatement psDef = con.prepareStatement(defaultRule);
                                 ResultSet rsDef = psDef.executeQuery()) {
                                if (rsDef.next()) {
                                    ruleId = rsDef.getInt("rule_id");
                                    approver1 = rsDef.getInt("approver1");
                                    approver2 = rsDef.getInt("approver2");
                                    executor = rsDef.getInt("executor");
                                }
                            }
                        }
                    }
                }
               
                
                String insertSql = "INSERT INTO requests " +
                        "(requester_id, target_user, fullname, password, new_password, " +
                        " action_id, priority_id, rule_id, approver1_id, approver2_id, executor_id, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING')";

                try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                    psInsert.setInt(1, requesterId);
                    psInsert.setString(2, targetUser);
                    psInsert.setString(3, fullname);
                    psInsert.setString(4, password);
                    psInsert.setString(5, newPassword);
                    psInsert.setInt(6, actionId);
                    psInsert.setInt(7, priorityId);
                    psInsert.setInt(8, ruleId);
                    psInsert.setInt(9, approver1);
                    psInsert.setInt(10, approver2);
                    psInsert.setInt(11, executor);

                    int rows = psInsert.executeUpdate();
                    if (rows > 0) {
                        out.println("<h3>Request created successfully!</h3>");
                    } else {
                        out.println("<h3>Failed to create request.</h3>");
                    }
                }
                catch (SQLException e) {
                    e.printStackTrace(out);  
                    e.printStackTrace();     	
                }
            }
        } catch (Exception e) {
            throw new ServletException("Error in UserOperationServlet", e);
        }
    }
}
