/**
 * Glim Focus 官网 Worker（Workers Static Assets 模式）
 *
 * 静态文件由 assets 绑定直接命中；只有匹配不到静态资源的路径才会进到这里，
 * 因此本 Worker 只需处理 /api/* 与规范重定向。
 *
 * 依赖：KV namespace 绑定 SUBSCRIBERS（见 web/README.md）。
 * 未绑定时 /api/subscribe 返回 503，页面其余部分不受影响。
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
 */
const LIVE = { ios: false, android: false };

/**
 * 大陆安卓装不了 Google Play（A-10：首发不做国内应用市场）。
 * 把这些人送到官网留邮箱，而不是送进一个打不开的 Play 页面 ——
 * 扫码的人不会读文案里的平台说明，这里是唯一还能纠正落点的地方。
 */
const CN = 'CN';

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

    if (url.pathname === '/api/subscribe') {
      if (request.method !== 'POST') return json({ error: 'method_not_allowed' }, 405);
      return handleSubscribe(request, env);
    }

    // 兜底：交回静态资源（含 404 页）
    return env.ASSETS.fetch(request);
  },
};

/**
 * 下载分流。
 *
 * 落点只有三种：商店、官网下载区（未上架）、官网留邮箱（大陆安卓）。
 * 一律 302 而不是 301：301 会被浏览器长期缓存，
 * 上架当天把 LIVE 翻成 true 之后，扫过码的人会一直停在旧落点上。
 */
function handleDownload(url, request) {
  const forced = url.pathname.slice(4); // '' | 'ios' | 'android'
  const ua = (request.headers.get('User-Agent') || '').toLowerCase();
  const country = request.headers.get('CF-IPCountry') || '';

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
    // 大陆安卓即使已上架 Play 也装不了，始终导向官网（留邮箱）
    if (country === CN) return redirect(home);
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

async function handleSubscribe(request, env) {
  if (!env.SUBSCRIBERS) return json({ error: 'storage_unbound' }, 503);

  let payload;
  try {
    payload = await request.json();
  } catch {
    return json({ error: 'bad_json' }, 400);
  }

  const email = String(payload?.email ?? '').trim().toLowerCase();
  const lang = String(payload?.lang ?? '').slice(0, 8);

  // 与前端同一套校验；长度上限防止塞入超大字符串
  if (email.length > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)) {
    return json({ error: 'bad_email' }, 400);
  }

  const key = `sub:${email}`;
  if (await env.SUBSCRIBERS.get(key)) return json({ ok: true, duplicate: true }, 409);

  await env.SUBSCRIBERS.put(
    key,
    JSON.stringify({
      email,
      lang,
      at: new Date().toISOString(),
      ipHash: await sha256(request.headers.get('CF-Connecting-IP') ?? ''),
    })
  );

  return json({ ok: true }, 201);
}

/** 来源 IP 的哈希前 16 位，仅用于粗略防刷，不可反解、不用于追踪 */
async function sha256(text) {
  const buf = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(text));
  return [...new Uint8Array(buf)]
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('')
    .slice(0, 16);
}
