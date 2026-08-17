package servletsession;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Stream;

@WebServlet(value = "/time")
public class TimeServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(TimeServlet.class.getName());
    private static final String TIMEZONE_UTC = "UTC";
    private static final String DATE_TIME_FORMAT = "dd.MM.yyyy HH:mm:ss";
    private static final String COOKIE_TIMEZONE = "lastTimezone";
    private static final String PARAM_TIMEZONE = "timezone";
    private TemplateEngine templateEngine;
    private ClassLoaderTemplateResolver resolver;

    // If you use Smart Tomcat plugin, don't forget to set the classpath to
    // GoItJavaDevTestTask11.main instead of GoItJavaDevTestTask11 so that
    // Thymeleaf template resolver runs correctly

    @Override
    public void init() {
        // Setup Thymeleaf template engine and file template resolver here

        templateEngine = new TemplateEngine();

        resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML5"); // TemplateMode.HTML
        resolver.setCharacterEncoding("UTF-8");
        resolver.setOrder(templateEngine.getTemplateResolvers().size());
        resolver.setCacheable(false);

        templateEngine.addTemplateResolver(resolver);

        LOGGER.info("TimeServlet init done");
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String timezoneParam = req.getParameter(PARAM_TIMEZONE);
        String timezone = TIMEZONE_UTC;
        Cookie[] cookies;
        Optional<Cookie> cookieOptional;

        // Try to get pre-saved timezone value from cookies
        // if there is no timezone parameter in URL

        if (timezoneParam == null) {
            cookies = req.getCookies();
            if (cookies != null) {
                cookieOptional = Stream.of(cookies)
                        .filter(cookie -> cookie.getName().equals(COOKIE_TIMEZONE))
                        .findAny();

                Cookie timezoneCookie = cookieOptional.orElse(new Cookie(COOKIE_TIMEZONE, TIMEZONE_UTC));
                timezone = timezoneCookie.getValue();
            }
        } else {
            // Also check for whitespaces as the '+' char is changed by ' ' in the request URL

            timezone = timezoneParam.replace(' ', '+');
        }

        // Set cookies if the client doesn't have them initially

        if (timezoneParam != null) {
            res.setHeader("Set-Cookie", COOKIE_TIMEZONE + "=" + timezone);
        }

        // Write the formatted date and time response and close the writer

        String dateTime = LocalDateTime.now(ZoneId.of(timezone)).format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT));
        Context context = new Context(req.getLocale(), Map.of(
                "datetime", dateTime, "timezone", timezone
        ));
        res.setContentType("text/html; charset=UTF-8");
        templateEngine.process("datetime", context, res.getWriter());

        res.getWriter().close();
    }
}
