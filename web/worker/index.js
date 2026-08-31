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

    if (url.pathname === '/api/subscribe') {
      if (request.method !== 'POST') return json({ error: 'method_not_allowed' }, 405);
      return handleSubscribe(request, env);
    }

    // 兜底：交回静态资源（含 404 页）
    return env.ASSETS.fetch(request);
  },
};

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
