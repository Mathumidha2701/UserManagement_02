<%@ page import="java.util.*" %>
<%@ page import="com.example.UserManagement.UserManager" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Manage Users</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        .form-container { margin-top: 20px; display: none; padding: 15px; border: 1px solid #ccc; width: 300px; }
        select, input, button { margin: 8px 0; padding: 5px; width: 100%; }
        .action-btn { margin: 10px; padding: 10px 20px; }
    </style>
    <script>
        function showForm(actionType) {
            document.getElementById("formContainer").style.display = "block";
            document.getElementById("actionType").value = actionType;
            document.getElementById("formTitle").innerText = actionType === "add" ? "Add User" : "Delete User";
        }
    </script>
</head>
<body>

    <h2>Manage Users</h2>
    <button class="action-btn" onclick="showForm('add')">Add User</button>
    <button class="action-btn" onclick="showForm('delete')">Delete User</button>

    <div id="formContainer" class="form-container">
        <h3 id="formTitle"></h3>
        <form action="<%= request.getContextPath() %>/ManageUsersServlet" method="post">

            <label>Select Local User:</label>
            <select name="localuser" required>
                <%
                    // Fetch local users from UserManager API
                    UserManager um = new UserManager();
                    List<String> localUsers = um.listAllUsers();
                    for(String lu : localUsers) {
                %>
                        <option value="<%= lu %>"><%= lu %></option>
                <%
                    }
                %>
            </select>

            <input type="hidden" id="actionType" name="actionType" />
            <button type="submit">Submit</button>
        </form>
    </div>

</body>
</html>
