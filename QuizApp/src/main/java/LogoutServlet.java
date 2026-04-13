import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. Grab the current session, but don't create a new one if it doesn't exist (false)
        HttpSession session = request.getSession(false);
        
        // 2. If a session exists, completely destroy it
        if (session != null) {
            session.invalidate(); 
        }
        
        // 3. Kick the user back to the login screen
        response.sendRedirect("login.html");
    }
}
