package com.doureview.modules.auth.sms;

public interface SmsProvider {

    void sendCode(String mobile, String code, SmsCodeScene scene);
}
