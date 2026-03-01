package com.example.rpc;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

/**
 * RPC 回放过滤器 - 从请求头解析 mock 数据并设置到上下文
 * 回放请求需携带 X-Replay-Mock-Data (base64 编码的 RpcInvocation 列表 JSON)
 */
@Component
@Order(0)
public class RpcReplayFilter implements Filter {

    private static final String REPLAY_MOCK_HEADER = "X-Replay-Mock-Data";

    private static final Logger log = LoggerFactory.getLogger(RpcReplayFilter.class);

    private final ObjectMapper objectMapper;

    public RpcReplayFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest)) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String mockData = httpRequest.getHeader(REPLAY_MOCK_HEADER);

        try {
            if (mockData != null && !mockData.isEmpty()) {
                byte[] decoded = Base64.getDecoder().decode(mockData);
                String json = new String(decoded, StandardCharsets.UTF_8);
                List<RpcInvocation> mocks = objectMapper.readValue(json,
                        new TypeReference<List<RpcInvocation>>() {});
                RpcRecordingContext.setReplayMode(true);
                RpcRecordingContext.setMockInvocations(mocks);
                log.debug("RPC replay mode enabled with {} mock invocations", mocks.size());
            }
            chain.doFilter(request, response);
        } finally {
            RpcRecordingContext.clear();
        }
    }
}
