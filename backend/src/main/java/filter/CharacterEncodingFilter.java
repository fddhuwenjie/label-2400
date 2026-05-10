package filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * 字符编码过滤器
 */
@WebFilter("/*")
public class CharacterEncodingFilter implements Filter {
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // 设置请求和响应编码
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        // 只对非 JSON 响应设置 HTML content type
        String uri = ((javax.servlet.http.HttpServletRequest) request).getRequestURI();
        if (!uri.contains("delete") && !uri.contains("checkConflict") && !uri.contains("reserve")) {
            response.setContentType("text/html;charset=UTF-8");
        }
        
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
