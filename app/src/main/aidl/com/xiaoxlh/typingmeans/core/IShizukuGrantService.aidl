package com.xiaoxlh.typingmeans.core;

interface IShizukuGrantService {
    void destroy() = 16777114;
    boolean grantWriteSecureSettings(String packageName) = 1;
}
