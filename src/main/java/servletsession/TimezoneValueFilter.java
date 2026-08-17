package servletsession;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.DateTimeException;
import java.time.ZoneId;

@WebFilter(value = "/time")
public class TimezoneValueFilter extends HttpFilter {
    @Override
    protected void doFilter(
            HttpServletRequest req,
            HttpServletResponse res,
            FilterChain chain
    ) throws ServletException, IOException {
        String timezone = req.getParameter("timezone");

        // Pass the filter and set UTC by default in TimeServlet if there is no timezone parameter in the request

        if (timezone == null) {
            chain.doFilter(req, res);
        }

        // Before validating the timezone parameter check for whitespaces as
        // there could be '+' char replaced by ' ' in the request URL

        timezone = timezone.replace(' ', '+');

        try {
            ZoneId.of(timezone);
            chain.doFilter(req, res);
        } catch (DateTimeException _) {
            res.setStatus(400);
            res.setContentType("text/html; charset=UTF-8");
            res.getWriter().write("<h1>Invalid timezone</h1>");
            res.getWriter().close();
        }
    }
}
