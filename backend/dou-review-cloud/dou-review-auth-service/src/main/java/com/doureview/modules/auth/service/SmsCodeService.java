package com.doureview.modules.auth.service;

import com.doureview.modules.auth.sms.SmsCodeScene;

public interface SmsCodeService {

    void sendCode(String mobile, SmsCodeScene scene);

    void consumeCode(String mobile, SmsCodeScene scene, String code);
}
