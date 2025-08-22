function showForm(action) {
    let formHtml = "";
    let prioritySelect = `
        <label>Priority:</label>
        <select name="priority" required>
            <option value="High">High</option>
            <option value="Medium">Medium</option>
            <option value="Low">Low</option>
        </select><br>
    `;

    if (action === "create") {
        formHtml = `
            <form method="post" action="${contextPath}/UserOperationServlet">
                <input type="hidden" name="action" value="create">
                <label>Username:</label> 
                <input type="text" name="targetUser" required><br>
                
                <label>Password:</label> 
                <input type="password" name="password" required><br>
                
                ${prioritySelect}
                
                <button type="submit">Send Request</button>
            </form>`;
    } else if (action === "delete") {
        formHtml = `
            <form method="post" action="${contextPath}/UserOperationServlet">
                <input type="hidden" name="action" value="delete">
                <label>Username:</label> 
                <input type="text" name="targetUser" required><br>
                
                ${prioritySelect}
                
                <button type="submit">Send Request</button>
            </form>`;
    } else if (action === "update") {
        formHtml = `
            <form method="post" action="${contextPath}/UserOperationServlet">
                <input type="hidden" name="action" value="update">
                <label>Username:</label> 
                <input type="text" name="targetUser" required><br>
                
                <label>New Password:</label> 
                <input type="password" name="newpassword" required><br>
                
                ${prioritySelect}
                
                <button type="submit">Send Request</button>
            </form>`;
    }
    document.getElementById("formContainer").innerHTML = formHtml;
}
