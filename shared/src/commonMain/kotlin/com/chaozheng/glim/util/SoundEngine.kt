package com.chaozheng.glim.util

/**
 * 跨端前台双轨音频播放引擎（环境声景循环 + 可选舒缓 BGM 循环 + 极轻单次交互音效）。
 *
 * - iOS：`AVAudioSessionCategoryAmbient` + `AVAudioPlayer`（尊重物理静音键、不打断用户音乐、无需后台音频权限）
 * - Android：`MediaPlayer` + `cacheDir/glim_audio` 缓存文件（零第三方依赖）
 * - 任何平台异常均内部吞掉降级为静音，绝不阻塞或崩溃专注主流程。
 */
expect object SoundEngine {
    /** 启动或更新环境白噪音循环；[trackId] 为 null 时淡出停止。 */
    fun setAmbientLoop(trackId: String?, audioBytes: ByteArray?, volume: Float)

    /** 仅更新环境白噪音音量（不重启播放）。 */
    fun setAmbientVolume(volume: Float)

    /** 启动或更新背景轻音乐循环；[trackId] 为 null 时淡出停止。 */
    fun setBgmLoop(trackId: String?, audioBytes: ByteArray?, volume: Float)

    /** 仅更新背景轻音乐音量（不重启播放）。 */
    fun setBgmVolume(volume: Float)

    /** 播放极轻单次微音效（如轻抚猫咪呼噜、结算风铃）。 */
    fun playMicroSfx(sfxId: String, audioBytes: ByteArray, volume: Float = 0.55f)

    /** 停止所有循环音轨（离开专注页/装扮页或切后台时调用）。 */
    fun stopAllLoops()
}
