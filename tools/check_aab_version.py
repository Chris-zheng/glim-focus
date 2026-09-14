# -*- coding: utf-8 -*-
"""读出 .aab 里真实的 versionCode / versionName。

为什么需要它：
`aapt2 dump badging` **读不了 AAB**（只会报 "could not identify format of APK"），
所以在命令行上你没法直接确认手上这个 .aab 到底是 code 几 ——
而 Play 只会告诉你「Version code 2 has already been used」，
不会告诉你「你手上这个文件也是 2」。

AAB 里的 AndroidManifest.xml 是 protobuf，不是文本，这里做一次最小解析：
找到 resource_id 为 0x0101021B / 0x0101021C 的属性（android:versionCode / versionName）。

用法：
    python tools/check_aab_version.py androidApp/build/outputs/bundle/release/androidApp-release.aab
"""
import io, os, sys, zipfile

VERSION_CODE_ID = 0x0101021B   # android:versionCode
VERSION_NAME_ID = 0x0101021C   # android:versionName


def force_utf8_output():
    """把输出编码与控制台代码页都切到 UTF-8。

    为什么必须有这一步：本工具的 stdout 在 Windows 上默认是本地代码页
    （本机实测为 cp1252，中文机器上会是 cp936），一 print 中文就
    UnicodeEncodeError 直接崩 —— 而它偏偏是被安排在「上传前 30 秒核对」
    那一步运行的，崩溃点正好在最不能出错的地方。

    两件事都要做，缺一不可：
    - reconfigure 让 Python **写得出** UTF-8 字节；
    - SetConsoleOutputCP 让控制台**显示得对**，否则字节对了屏幕上仍是乱码。
    """
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8", errors="replace")
        except (AttributeError, ValueError, OSError):
            pass          # 非文本流（某些 IDE / 重定向）或老版本 Python
    if os.name == "nt":
        try:
            import ctypes
            ctypes.windll.kernel32.SetConsoleOutputCP(65001)
        except Exception:
            pass          # 没有真实控制台（被管道接管）时忽略


def read_varint(buf, i):
    shift, val = 0, 0
    while True:
        if i >= len(buf):
            raise ValueError("truncated varint")
        b = buf[i]
        i += 1
        val |= (b & 0x7F) << shift
        if not (b & 0x80):
            return val, i
        shift += 7
        if shift > 63:
            raise ValueError("varint too long")


def decode(buf):
    """解出一层的字段：[(field_no, wire_type, value)]，value 是 int 或 bytes。
    解不通就返回 None —— 递归会误入字符串，那是预期内的，不是错误。"""
    out, i, n = [], 0, len(buf)
    try:
        while i < n:
            key, i = read_varint(buf, i)
            field, wire = key >> 3, key & 7
            if wire == 0:
                v, i = read_varint(buf, i)
            elif wire == 2:
                ln, i = read_varint(buf, i)
                if i + ln > n:
                    return None
                v, i = buf[i:i + ln], i + ln
            elif wire == 5:
                if i + 4 > n:
                    return None
                v, i = buf[i:i + 4], i + 4
            elif wire == 1:
                if i + 8 > n:
                    return None
                v, i = buf[i:i + 8], i + 8
            else:
                return None        # group / 未知 wire type
            out.append((field, wire, v))
    except (IndexError, ValueError):
        return None
    return out


def find_attrs(buf, depth=0):
    """递归收集「带 resource_id 的属性」消息。
    AAB 里 android:* 属性的字段号是 5（不是 aapt2 源码里的 3），
    这是对着真实 manifest 的字节核对出来的，别凭记忆改。"""
    if depth > 12 or not buf:
        return []
    fields = decode(buf)
    if fields is None:
        return []
    found = []
    for field, wire, value in fields:
        if wire == 2 and isinstance(value, bytes):
            found += find_attrs(value, depth + 1)
    ids = [v for f, w, v in fields if f == 5 and w == 0]
    if any(i in (VERSION_CODE_ID, VERSION_NAME_ID) for i in ids):
        found.append(fields)
    return found


def attr_value(fields):
    """属性值：字段 3 是字符串形式（"2" / "1.0"），拿不到时退回去解编译后的整数"""
    for f, w, v in fields:
        if f == 3 and w == 2:
            s = v.decode("utf-8", "replace").strip()
            if s:
                return s
    for f, w, v in fields:
        if f == 4 and w == 2:            # compiled_item → prim → int
            for f2, w2, v2 in (decode(v) or []):
                if w2 == 2:
                    for f3, w3, v3 in (decode(v2) or []):
                        if w3 == 0:
                            return str(v3)
    return None


def main():
    force_utf8_output()
    path = sys.argv[1] if len(sys.argv) > 1 else \
        "androidApp/build/outputs/bundle/release/androidApp-release.aab"
    if not os.path.exists(path):
        sys.exit("找不到文件：%s" % path)
    with zipfile.ZipFile(path) as z:
        buf = z.read("base/manifest/AndroidManifest.xml")

    result = {}
    for fields in find_attrs(buf):
        ids = [v for f, w, v in fields if f == 5 and w == 0]
        val = attr_value(fields)
        for rid in ids:
            if rid == VERSION_CODE_ID:
                result["versionCode"] = val
            elif rid == VERSION_NAME_ID:
                result["versionName"] = val

    code = result.get("versionCode")
    name = result.get("versionName")
    print("文件      : %s" % path)
    print("versionCode: %s" % (code if code is not None else "解析失败"))
    print("versionName: %s" % (name if name is not None else "解析失败"))
    if code is None:
        sys.exit(2)
    return int(code)


if __name__ == "__main__":
    sys.exit(0 if main() is not None else 1)
