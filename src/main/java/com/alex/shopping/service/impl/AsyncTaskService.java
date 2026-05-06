package com.alex.shopping.service.impl;

import com.alex.shopping.util.EmailUtil;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * @author story
 * @version 1.0
 * @date 13/09/2021 21:53
 */
@Service
public class AsyncTaskService {

    @Async
    public void sendVerifyCode(String email,String code) throws Exception {
        EmailUtil.sendVerifyCode(email,code);
    }

}
