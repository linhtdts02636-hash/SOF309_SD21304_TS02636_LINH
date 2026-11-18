package com.poly.sof309.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;

public final class ControllerTestSupport {
    public static final ObjectMapper MAPPER = new ObjectMapper();

    private ControllerTestSupport() {}

    public static HttpServletRequest mockRequest(String uri, String method) {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        Map<String, Object> sessionAttrs = new HashMap<>();

        when(req.getRequestURI()).thenReturn(uri);
        when(req.getMethod()).thenReturn(method);
        when(req.getSession()).thenReturn(session);
        when(req.getSession(anyBoolean())).thenReturn(session);

        // simple in-memory session behavior
        doAnswer(inv -> {
            sessionAttrs.put(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
        when(session.getAttribute(anyString())).thenAnswer(inv -> sessionAttrs.get(inv.getArgument(0)));
        doAnswer(inv -> {
            sessionAttrs.clear();
            return null;
        }).when(session).invalidate();

        return req;
    }

    public static void setQueryParam(HttpServletRequest req, String name, String value) {
        when(req.getParameter(name)).thenReturn(value);
    }

    public static void setJsonBody(HttpServletRequest req, Object body) throws Exception {
        byte[] bytes = body == null ? new byte[0] : MAPPER.writeValueAsBytes(body);
        ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
        ServletInputStream sis = new ServletInputStream() {
            @Override public boolean isFinished() { return bais.available() == 0; }
            @Override public boolean isReady() { return true; }
            @Override public void setReadListener(ReadListener readListener) {}
            @Override public int read() { return bais.read(); }
        };
        when(req.getInputStream()).thenReturn(sis);
        when(req.getReader()).thenReturn(new BufferedReader(new InputStreamReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8)));
    }

    public static void setRawBody(HttpServletRequest req, String raw) throws Exception {
        byte[] bytes = raw == null ? new byte[0] : raw.getBytes(StandardCharsets.UTF_8);
        when(req.getReader()).thenReturn(new BufferedReader(new InputStreamReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8)));
    }

    public static ResponseHolder mockResponse() throws Exception {
        HttpServletResponse resp = mock(HttpServletResponse.class);
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        when(resp.getWriter()).thenReturn(pw);
        final int[] status = {200};
        doAnswer(inv -> { status[0] = inv.getArgument(0); return null; }).when(resp).setStatus(anyInt());
        when(resp.getStatus()).thenAnswer(inv -> status[0]);
        return new ResponseHolder(resp, sw, status);
    }

    public static void inject(Object target, String fieldName, Object value) {
        try {
            Field f = findField(target.getClass(), fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static Object getStaticField(Class<?> clazz, String fieldName) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try { return c.getDeclaredField(fieldName); }
            catch (NoSuchFieldException ignored) { c = c.getSuperclass(); }
        }
        throw new NoSuchFieldException(fieldName);
    }

    public static class ResponseHolder {
        public final HttpServletResponse resp;
        public final StringWriter bodyWriter;
        final int[] status;
        public ResponseHolder(HttpServletResponse resp, StringWriter bodyWriter, int[] status) {
            this.resp = resp; this.bodyWriter = bodyWriter; this.status = status;
        }
        public int getStatus() { return status[0]; }
        public String getBody() { return bodyWriter.toString(); }
    }
}