/**
 * Glim Focus 官网 Worker（Workers Static Assets 模式）
 *
 * 静态文件由 assets 绑定直接命中；只有匹配不到静态资源的路径才会进到这里，
 * 因此本 Worker 只需处理 /api/* 与规范重定向。
 */

/** 规范域名：www 与子域重定向到它（保留路径与查询串） */
const CANONICAL_HOST = 'glim-app.online';
const REDIRECT_HOSTS = new Set(['www.glim-app.online']);

/**
 * 商店地址。
 *
 * 这两个链接**在上架之前就已经确定**（App Store 建了 App 记录就有数字 ID，
 * Play 的地址直接由包名推出），只是在发布前访问会 404。
 * 所以二维码不必等上架才能印 —— 让它指向 /dl，由这里决定落点即可。
 */
const APP_STORE_URL = 'https://apps.apple.com/app/id6803034794';
const PLAY_URL = 'https://play.google.com/store/apps/details?id=com.chaozheng.glim';

/**
 * 各端是否已经上架。**这是全站唯一需要在发布当天改的开关。**
 *
 * 置 false 时 /dl 把人送回官网下载区，而不是送进一个 404 的商店页。
 * 二维码因此可以现在就印、现在就发，图永远不用重做。
 *
 * 2026-09-21：双端均已上架，置 true。
 */
const LIVE = { ios: true, android: true };

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const host = url.hostname;

    // 规范重定向：www → 根域（301 保留路径/查询）；workers.dev 预览不重定向
    if (REDIRECT_HOSTS.has(host)) {
      url.hostname = CANONICAL_HOST;
      return new Response(null, {
        status: 301,
        headers: { Location: url.toString() },
      });
    }

    // /dl → 按平台分流到商店；/dl/ios、/dl/android 强制指定（用于文案里点名平台的场合）
    if (url.pathname === '/dl' || url.pathname.startsWith('/dl/')) {
      return handleDownload(url, request);
    }

    if (url.pathname === '/api/status') {
      // 官网页面的上线状态：下载区的文案、按钮文案与按钮落点都跟着它走。
      // 这样「上架」这件事全站只有一个开关（下面的 LIVE），
      // 上架当天不会出现「Worker 翻好了、页面还写着即将上线」这种半截状态。
      //
      // 商店地址也一并下发，而不是在 index.html 里再抄一份 ——
      // 抄两份就会有一天只改了一处（App Store 的 ID 尤其没人记得住）。
      return json({
        ios: LIVE.ios,
        android: LIVE.android,
        iosUrl: APP_STORE_URL,
        androidUrl: PLAY_URL,
      });
    }

    // 兜底：交回静态资源（含 404 页）
    return env.ASSETS.fetch(request);
  },
};

/**
 * 下载分流。
 *
 * 落点只有两种：商店、官网下载区（未上架）。**不按地区区分。**
 * 大陆安卓用户打不开 Play，这一点由页面上的文案说明，不在这里改落点 ——
 * 国内渠道是以后的事（A-10），在那之前少一层地区逻辑就少一处要同步的状态。
 *
 * 一律 302 而不是 301：301 会被浏览器长期缓存，
 * 上架当天把 LIVE 翻成 true 之后，扫过码的人会一直停在旧落点上。
 */
function handleDownload(url, request) {
  const forced = url.pathname.slice(4); // '' | 'ios' | 'android'
  const ua = (request.headers.get('User-Agent') || '').toLowerCase();

  const platform =
    forced === 'ios' || forced === 'android'
      ? forced
      : /iphone|ipad|ipod/.test(ua) ? 'ios'
      : /android/.test(ua) ? 'android'
      : 'other';

  const home = `https://${CANONICAL_HOST}/`;

  if (platform === 'ios') {
    return redirect(LIVE.ios ? APP_STORE_URL : home);
  }
  if (platform === 'android') {
    return redirect(LIVE.android ? PLAY_URL : home);
  }
  // 桌面与识别不出的 UA：回官网，让人自己选
  return redirect(home);
}

function redirect(location) {
  return new Response(null, {
    status: 302,
    headers: { Location: location, 'Cache-Control': 'no-store' },
  });
}

function json(body, status) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json', 'Cache-Control': 'no-store' },
  });
}
