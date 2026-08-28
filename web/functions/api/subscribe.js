/**
 * Cloudflare Pages Function —— 预注册邮箱收集
 * 路由：POST /api/subscribe
 *
 * 依赖一个绑定名为 SUBSCRIBERS 的 KV namespace（见 web/README.md）。
 * 未绑定时返回 503，前端会提示"稍后再试"，页面其余部分不受影响。
 *
 * 隐私：只存邮箱、语言、时间戳与来源 IP 的哈希（用于粗略防刷，不可反解）。
 * 不使用 cookie，不做追踪。
 */
export async function onRequestPost({ request, env }) {
  const json = (body, status) =>
    new Response(JSON.stringify(body), {
      status,
      headers: { 'Content-Type': 'application/json', 'Cache-Control': 'no-store' },
    });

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

async function sha256(text) {
  const buf = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(text));
  return [...new Uint8Array(buf)].map((b) => b.toString(16).padStart(2, '0')).join('').slice(0, 16);
}
