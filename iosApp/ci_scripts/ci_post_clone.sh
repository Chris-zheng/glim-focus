#!/bin/sh
# Xcode Cloud：克隆完成后执行（必须与 iosApp.xcodeproj 同级的 ci_scripts/ 目录）。
#
# 为什么需要：工程的 Run Script 阶段会执行 ./gradlew :shared:embedAndSignAppleFrameworkForXcode，
# 而 Xcode Cloud 的机器上没有 JDK —— /usr/bin/java 只是个找不到运行时就退出的桩，
# 表现为「Command PhaseScriptExecution failed with a nonzero exit code」。
#
# 做法：下载 Temurin JDK（与本地开发机一致的 25），解压到 ~/Library/Java/JavaVirtualMachines。
# 放在这里 /usr/libexec/java_home 与 /usr/bin/java 能自动找到，
# 因此之后的构建阶段不需要继承本脚本的环境变量（Xcode Cloud 各阶段之间环境变量不共享）。
set -eu

JDK_MAJOR=25

case "$(uname -m)" in
  arm64) ARCH=aarch64 ;;
  *)     ARCH=x64 ;;
esac

JVM_DIR="$HOME/Library/Java/JavaVirtualMachines"
JDK_DIR="$JVM_DIR/temurin-$JDK_MAJOR.jdk"

if [ -x "$JDK_DIR/Contents/Home/bin/java" ]; then
  echo "[ci_post_clone] JDK already present: $JDK_DIR"
else
  API="https://api.adoptium.net/v3"
  TMP="$(mktemp -d)"

  echo "[ci_post_clone] Downloading Temurin $JDK_MAJOR ($ARCH)"
  curl -fsSL --retry 3 -o "$TMP/jdk.tar.gz" \
    "$API/binary/latest/$JDK_MAJOR/ga/mac/$ARCH/jdk/hotspot/normal/eclipse"

  # 校验 SHA-256（从同一 API 取官方校验和）
  EXPECTED="$(curl -fsSL --retry 3 \
    "$API/assets/latest/$JDK_MAJOR/hotspot?architecture=$ARCH&image_type=jdk&os=mac&vendor=eclipse" \
    | /usr/bin/python3 -c 'import sys, json; print(json.load(sys.stdin)[0]["binary"]["package"]["checksum"])')"
  ACTUAL="$(shasum -a 256 "$TMP/jdk.tar.gz" | cut -d' ' -f1)"
  if [ "$EXPECTED" != "$ACTUAL" ]; then
    echo "[ci_post_clone] JDK checksum mismatch: expected $EXPECTED, got $ACTUAL" >&2
    exit 1
  fi

  mkdir -p "$TMP/x" "$JVM_DIR"
  tar -xzf "$TMP/jdk.tar.gz" -C "$TMP/x"
  # 压缩包顶层是 jdk-<version>/Contents/Home
  mv "$TMP/x"/jdk-* "$JDK_DIR"
  rm -rf "$TMP"
fi

JAVA_HOME="$JDK_DIR/Contents/Home"

# 双保险：即便 java_home 没扫到用户目录，Gradle 也会用这个 JDK 跑构建
mkdir -p "$HOME/.gradle"
echo "org.gradle.java.home=$JAVA_HOME" >> "$HOME/.gradle/gradle.properties"

"$JAVA_HOME/bin/java" -version
/usr/libexec/java_home -v "$JDK_MAJOR" || echo "[ci_post_clone] warning: java_home did not list the JDK; relying on org.gradle.java.home"
