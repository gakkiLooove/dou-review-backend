package com.doureview.modules.auth.service.impl;

import com.doureview.common.exception.BizException;
import com.doureview.modules.auth.sms.SmsCodeScene;
import com.doureview.modules.auth.sms.SmsProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SmsCodeServiceImplTest {

    @Test
    void consumeCodeSucceedsWithLatestSentCode() {
        CapturingSmsProvider provider = new CapturingSmsProvider();
        SmsCodeServiceImpl service = new SmsCodeServiceImpl(null, provider);

        service.sendCode("13800009999", SmsCodeScene.LOGIN);

        assertDoesNotThrow(() -> service.consumeCode("13800009999", SmsCodeScene.LOGIN, provider.latestCode));
    }

    @Test
    void sendCodeRejectsFrequentRequests() {
        CapturingSmsProvider provider = new CapturingSmsProvider();
        SmsCodeServiceImpl service = new SmsCodeServiceImpl(null, provider);

        service.sendCode("13800008888", SmsCodeScene.REGISTER);

        assertThrows(BizException.class, () -> service.sendCode("13800008888", SmsCodeScene.REGISTER));
    }

    @Test
    void consumeCodeRejectsWrongCode() {
        SmsCodeServiceImpl service = new SmsCodeServiceImpl(null, new CapturingSmsProvider());

        service.sendCode("13800007777", SmsCodeScene.LOGIN);

        assertThrows(BizException.class, () -> service.consumeCode("13800007777", SmsCodeScene.LOGIN, "000000"));
    }

    private static class CapturingSmsProvider implements SmsProvider {

        private String latestCode;

        @Override
        public void sendCode(String mobile, String code, SmsCodeScene scene) {
            this.latestCode = code;
        }
    }
}
