package com.tcs.aadesh.interceptor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ApiLoggingInterceptor implements HandlerInterceptor {

	private static final Logger log = LoggerFactory.getLogger(ApiLoggingInterceptor.class);

	private static final String START_TIME = ApiLoggingInterceptor.class.getName() + ".startTime";
	private static final String REQUEST_ID = ApiLoggingInterceptor.class.getName() + ".requestId";
	
	private static final DateTimeFormatter HIT_TIME_FORMAT =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {

		String requestId = UUID.randomUUID().toString().substring(0, 8);
		request.setAttribute(REQUEST_ID, requestId);
		request.setAttribute(START_TIME, System.nanoTime());
		
		String hitTime = LocalDateTime.now().format(HIT_TIME_FORMAT);
		
		log.info("[Api-Request] [Uri : {}] [Method : {}] [Handler : {}] [Timestamp : {}]",
				route(request),
				request.getMethod(),
				handlerName(handler),
				hitTime);

		return true;
	}

	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
			Exception ex) {

		Long start = (Long) request.getAttribute(START_TIME);
		long durationMs = start == null ? -1 : (System.nanoTime() - start) / 1_000_000;
		
		log.info("[Api-Response] [Uri : {}] [Method : {}] [Handler : {}] [Status : {}] [Duration : {} ms]{}",
		        route(request),
		        request.getMethod(),
		        handlerName(handler),
		        response.getStatus(),
		        durationMs,
		        ex != null ? " [Error: " + ex.getClass().getSimpleName() + "]" : "");
	}

	private String route(HttpServletRequest request) {
		Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
		return pattern != null ? pattern.toString() : request.getRequestURI();
	}

	private String handlerName(Object handler) {
		return handler instanceof HandlerMethod hm
				? hm.getBeanType().getSimpleName() + "." + hm.getMethod().getName()
				: "-";
	}
}

