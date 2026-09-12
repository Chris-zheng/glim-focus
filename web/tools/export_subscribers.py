# -*- coding: utf-8 -*-
"""导出邮件订阅名单（上线当天要给这些人发通知）。

官网上写着「留个邮箱，上线那天我们通知你一次」—— 这是一句承诺。
名单存在 Cloudflare KV 里，但**没有任何读出来和发信的机制**，
所以这个脚本是兑现那句承诺的第一步。

用法：
    python web/tools/export_subscribers.py            # → 打印 BCC 用的一行
    python web/tools/export_subscribers.py --csv out.csv

输出不进 git：名单是用户数据，artwork/store 的规矩同样适用。
"""
import argparse, json, subprocess, sys

NAMESPACE_ID = "817b9e70e05f485a861367fb4fcdc035"   # SUBSCRIBERS，见 wrangler.jsonc


def run(args):
    p = subprocess.run(args, capture_output=True, text=True)
    if p.returncode != 0:
        sys.exit("命令失败: %s\n%s" % (" ".join(args), p.stderr.strip()))
    return p.stdout


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--csv", help="同时写一份 CSV（含语言与订阅时间）")
    a = ap.parse_args()

    keys = json.loads(run([
        "npx", "wrangler", "kv", "key", "list",
        "--namespace-id", NAMESPACE_ID, "--remote",
    ]))

    rows = []
    for k in keys:
        name = k["name"]
        if not name.startswith("sub:"):
            continue
        raw = run([
            "npx", "wrangler", "kv", "key", "get", name,
            "--namespace-id", NAMESPACE_ID, "--remote",
        ])
        try:
            rows.append(json.loads(raw))
        except json.JSONDecodeError:
            # 早期可能存过非 JSON，别让一条坏数据废掉整份名单
            rows.append({"email": name[4:], "lang": "", "at": ""})

    rows.sort(key=lambda r: r.get("at", ""))
    print("共 %d 位订阅者\n" % len(rows))

    # 按语言分组：中英两版通知信内容不同，不要混在一封里群发
    for lang in ("zh", "en", ""):
        group = [r for r in rows if (r.get("lang") or "").lower().startswith(lang)] if lang \
            else [r for r in rows if not r.get("lang")]
        if not group:
            continue
        print("--- lang=%s（%d 位）BCC 用 ---" % (lang or "未知", len(group)))
        print(", ".join(r["email"] for r in group))
        print()

    if a.csv:
        import csv
        with open(a.csv, "w", newline="", encoding="utf-8") as f:
            w = csv.writer(f)
            w.writerow(["email", "lang", "at"])
            for r in rows:
                w.writerow([r.get("email", ""), r.get("lang", ""), r.get("at", "")])
        print("已写出 %s —— 注意：这是用户数据，不要提交进 git。" % a.csv)


if __name__ == "__main__":
    main()
