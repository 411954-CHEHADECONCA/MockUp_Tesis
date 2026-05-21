package com.tesis.mockup.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
public class MacroService {

    @Value("${app.macro.mep-rate:1450.00}")
    private BigDecimal mepRate;

    @Value("${app.macro.ipc-rate:2.5}")
    private BigDecimal ipcRate;

    public BigDecimal getMepRate() {
        return mepRate;
    }

    public BigDecimal getIpcRate() {
        return ipcRate;
    }
}
