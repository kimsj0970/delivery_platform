package com.delivery.dispatch.application.service;

import com.delivery.dispatch.application.dto.result.OpenCallResultV1;
import com.delivery.dispatch.domain.repository.DispatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 열린 콜 조회. 콜 알림(웹소켓) 서버를 뺐으므로 라이더는 이 조회로 새 콜을 확인한다
 */
@Service
@RequiredArgsConstructor
public class DispatchQueryServiceV1 {

    private static final int MAX_SIZE = 100;

    private final DispatchRepository dispatchRepository;

    @Transactional(readOnly = true)
    public List<OpenCallResultV1> readOpenCalls(int size) {
        int limited = Math.max(1, Math.min(size, MAX_SIZE));
        return dispatchRepository.findOpen(limited).stream()
                .map(OpenCallResultV1::from)
                .toList();
    }
}
