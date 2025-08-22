package com.example.UserManagement;



import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.sql.*;

@WebServlet("/RuleServlet")
public class RuleServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        int ruleId = Integer.parseInt(req.getParameter("ruleId"));
        String relation = req.getParameter("relation");
        String actions = req.getParameter("actions");       
        String priorities = req.getParameter("priorities"); 
        String approver1 = req.getParameter("approver1");
        String approver2 = req.getParameter("approver2");
        String executor  = req.getParameter("executor");

        
        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/user_management", "root", "Mathu@27")) {

           
        	PreparedStatement ps1 = con.prepareStatement(
        		    "UPDATE rules SET relation=?, approver1=?, approver2=?, executor=? WHERE rule_id=?");
        		ps1.setString(1, relation);
        		ps1.setString(2, approver1);
        		ps1.setString(3, approver2);
        		ps1.setString(4, executor);
        		ps1.setInt(5, ruleId);
        		ps1.executeUpdate();


           
            PreparedStatement ps2 = con.prepareStatement("DELETE FROM rule_actions WHERE rule_id=?");
            ps2.setInt(1, ruleId);
            ps2.executeUpdate();
            if (actions != null && !actions.isEmpty()) {
                for (String actId : actions.split(",")) {
                    PreparedStatement ins = con.prepareStatement("INSERT INTO rule_actions(rule_id, action_id) VALUES (?, ?)");
                    ins.setInt(1, ruleId);
                    ins.setInt(2, Integer.parseInt(actId));
                    ins.executeUpdate();
                }
            }

       
            PreparedStatement ps3 = con.prepareStatement("DELETE FROM rule_priorities WHERE rule_id=?");
            ps3.setInt(1, ruleId);
            ps3.executeUpdate();
            if (priorities != null && !priorities.isEmpty()) {
                for (String prId : priorities.split(",")) {
                    PreparedStatement ins = con.prepareStatement("INSERT INTO rule_priorities(rule_id, priority_id) VALUES (?, ?)");
                    ins.setInt(1, ruleId);
                    ins.setInt(2, Integer.parseInt(prId));
                    ins.executeUpdate();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        res.sendRedirect(req.getContextPath() + "/jsp/manage_rules.jsp");
    }
}
