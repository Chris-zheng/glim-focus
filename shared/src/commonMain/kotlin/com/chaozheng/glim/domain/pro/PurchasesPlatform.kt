package com.chaozheng.glim.domain.pro

/**
 * 当前平台该用哪个 public SDK key。
 *
 * 做成 expect/actual 而不是在初始化处写 `if (isIos)`：粘反 key 的症状是
 * 「初始化不报错，offerings 永远为空」（见 [PurchasesConfig.looksValid] 的注释），
 * 而这种写法让两端各自只可能看到自己那一个值。
 */
expect fun purchasesPublicKey(): String

/** 日志与自检页用的平台名。*/
expect fun purchasesPlatformName(): String
