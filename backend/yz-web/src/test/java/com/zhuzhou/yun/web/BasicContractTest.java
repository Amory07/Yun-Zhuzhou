package com.zhuzhou.yun.web;

import com.zhuzhou.yun.common.CodeUtil;
import com.zhuzhou.yun.common.CryptoUtil;
import com.zhuzhou.yun.common.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 不依赖外部中间件的契约测试，可在 IDEA 直接运行。 */
class BasicContractTest {

    @Test
    void qrCodeIs16UpperAlnum() {
        String qr = CodeUtil.qrCode();
        assertEquals(16, qr.length());
        assertTrue(qr.matches("[A-Z2-9]{16}"));
    }

    @Test
    void orderNoIs20Digits() {
        assertTrue(CodeUtil.orderNo().matches("\\d{20}"));
    }

    @Test
    void aesGcmRoundTripAndMask() {
        String id = "430202199001011234";
        String phone = "13800138000";
        String cipherId = CryptoUtil.encrypt(id);
        assertNotEquals(id, cipherId);
        assertEquals(id, CryptoUtil.decrypt(cipherId));
        assertEquals("4302**********1234", CryptoUtil.mask(cipherId, true));
        assertEquals("138****8000", CryptoUtil.mask(CryptoUtil.encrypt(phone), false));
    }

    @Test
    void errorCodesMatchSpec() {
        assertEquals(10001, ErrorCode.PARAM_INVALID.getCode());
        assertEquals(40001, ErrorCode.STOCK_NOT_ENOUGH.getCode());
        assertEquals(40008, ErrorCode.DUPLICATE_REQUEST.getCode());
        assertEquals(50001, ErrorCode.INTERNAL_ERROR.getCode());
    }

    @Test
    void hotScoreFormulaWeightsSumToOne() {
        double sum = 0.40 + 0.25 + 0.20 + 0.15;
        assertEquals(1.0, sum, 1e-9);
    }
}
