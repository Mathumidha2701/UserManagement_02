package com.example.UserManagement;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet("/ManageRulesServlet")
public class ManageRulesServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String ruleName = request.getParameter("rule_name");
        String approver1 = request.getParameter("approver1");
        String approver2 = request.getParameter("approver2");
        String executor = request.getParameter("executor");

        String[] conditionTypes = request.getParameterValues("conditionType[]");
        String[] conditionValues = request.getParameterValues("conditionValue[]");
        String[] relations = request.getParameterValues("relation[]");

        List<String> actions = new ArrayList<>();
        List<String> priorities = new ArrayList<>();
        String factorRelation = "OR"; 

        
        for (int i = 0; i < conditionTypes.length; i++) {
            if ("action".equals(conditionTypes[i])) {
                actions.add(conditionValues[i]);
            } else if ("priority".equals(conditionTypes[i])) {
                priorities.add(conditionValues[i]);
            }
        }

        
        for (int i = 0; i < relations.length; i++) {
            if (i + 1 < conditionTypes.length) {
                String current = conditionTypes[i];
                String next = conditionTypes[i + 1];
                if (!current.equals(next)) {
                    
                    factorRelation = relations[i];
                    break;
                }
            }
        }

        Connection con = null;
        PreparedStatement psRule = null;
        PreparedStatement psAction = null;
        PreparedStatement psPriority = null;

        try {
        	Class.forName("com.mysql.cj.jdbc.Driver");
        	con = DriverManager.getConnection("jdbc:mysql://localhost:3306/user_management", "root", "Mathu@27");

        	
        	PreparedStatement psUser = con.prepareStatement("SELECT user_id FROM users WHERE username = ?");

        	int approver1Id = 0, approver2Id = 0, executorId = 0;

        	
        	psUser.setString(1, approver1);
        	ResultSet rsUser = psUser.executeQuery();
        	if (rsUser.next()) {
        	    approver1Id = rsUser.getInt("user_id");
        	}
        	rsUser.close();

       
        	psUser.setString(1, approver2);
        	rsUser = psUser.executeQuery();
        	if (rsUser.next()) {
        	    approver2Id = rsUser.getInt("user_id");
        	}
        	rsUser.close();

        	
        	psUser.setString(1, executor);
        	rsUser = psUser.executeQuery();
        	if (rsUser.next()) {
        	    executorId = rsUser.getInt("user_id");
        	}
        	rsUser.close();
        	psUser.close();

        	
        	psRule = con.prepareStatement(
        	    "INSERT INTO rules (rule_name, relation, approver1, approver2, executor) VALUES (?, ?, ?, ?, ?)", 
        	    Statement.RETURN_GENERATED_KEYS
        	);
        	psRule.setString(1, ruleName);
        	psRule.setString(2, factorRelation);
        	psRule.setInt(3, approver1Id);
        	psRule.setInt(4, approver2Id);
        	psRule.setInt(5, executorId);
        	psRule.executeUpdate();

        	
        	ResultSet rs = psRule.getGeneratedKeys();
        	int ruleId = 0;
        	if (rs.next()) {
        	    ruleId = rs.getInt(1);
        	}


         
            psAction = con.prepareStatement("SELECT action_id FROM actions WHERE action_name = ?");
            PreparedStatement psInsertAction = con.prepareStatement("INSERT INTO rule_actions (rule_id, action_id) VALUES (?, ?)");

            for (String action : actions) {
                psAction.setString(1, action);
                ResultSet rsAction = psAction.executeQuery();
                if (rsAction.next()) {
                    int actionId = rsAction.getInt("action_id");
                    psInsertAction.setInt(1, ruleId);
                    psInsertAction.setInt(2, actionId);
                    psInsertAction.executeUpdate();
                }
                rsAction.close();
            }
            psAction.close();
            psInsertAction.close();

            
            psPriority = con.prepareStatement("SELECT priority_id FROM priorities WHERE priority_name = ?");
            PreparedStatement psInsertPriority = con.prepareStatement("INSERT INTO rule_priorities (rule_id, priority_id) VALUES (?, ?)");

            for (String priority : priorities) {
                psPriority.setString(1, priority);
                ResultSet rsPriority = psPriority.executeQuery();
                if (rsPriority.next()) {
                    int priorityId = rsPriority.getInt("priority_id");
                    psInsertPriority.setInt(1, ruleId);
                    psInsertPriority.setInt(2, priorityId);
                    psInsertPriority.executeUpdate();
                }
                rsPriority.close();
            }
            psPriority.close();
            psInsertPriority.close();


            response.sendRedirect(request.getContextPath() + "/jsp/manage_rules.jsp");

        } catch (Exception e) {
        	e.printStackTrace();
            response.getWriter().println("Error: " + e.getMessage());
        } finally {
            try { if (psRule != null) psRule.close(); } catch (Exception e) {}
            try { if (psAction != null) psAction.close(); } catch (Exception e) {}
            try { if (psPriority != null) psPriority.close(); } catch (Exception e) {}
            try { if (con != null) con.close(); } catch (Exception e) {}
        }
    }
}
