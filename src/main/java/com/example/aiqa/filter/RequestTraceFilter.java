package com.example.aiqa.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;


import java.io.IOException;
@Slf4j
@WebFilter(filterName = "requestTraceFilter", urlPatterns = "/*")//拦截所有请求
public class RequestTraceFilter implements Filter {

    //private static final Logger log = LoggerFactory.getLogger(RequestTraceFilter.class);

    // 初始化方法，web服务器启动的时候执行，只执行一次
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        log.info("RequestTraceFilter initialized");
    }

    // 拦截到请求之后执行，会执行多次
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {
        long startTime = System.currentTimeMillis();
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        String method = request.getMethod();
        String uri = request.getRequestURI();

        log.info("Filter request start | method: {} | uri: {}", method, uri);

        try {
            //放行操作
            filterChain.doFilter(servletRequest, servletResponse);
        } finally {
            long cost = System.currentTimeMillis() - startTime;
            log.info("Filter request end | method: {} | uri: {} | cost: {}ms", method, uri, cost);
        }
    }

    // 销毁方法，web服务器关闭的时候执行，只执行一次
    @Override
    public void destroy() {
        log.info("RequestTraceFilter destroyed");
    }
}
