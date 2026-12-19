package com.chaozheng.glim.ui.ambience

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chaozheng.glim.data.CatRepository
import com.chaozheng.glim.design.AmbiencePackLayer
import com.chaozheng.glim.design.BreathScene
import com.chaozheng.glim.design.BreathingGlow
import com.chaozheng.glim.design.GlimAmbience
import com.chaozheng.glim.design.GlimColors
import com.chaozheng.glim.design.GlimPaper
import com.chaozheng.glim.design.cozy.squishyClick
import com.chaozheng.glim.design.drawArtworkContain
import com.chaozheng.glim.design.paperDrop
import com.chaozheng.glim.design.parseAmbienceColor
import com.chaozheng.glim.domain.ambience.AmbienceCatalog
import com.chaozheng.glim.domain.ambience.AmbienceIds
import com.chaozheng.glim.domain.ambience.AmbiencePack
import com.chaozheng.glim.domain.ambience.AmbienceStore
import com.chaozheng.glim.domain.ambience.canSelectAmbience
import com.chaozheng.glim.domain.pro.Entitlements
import com.chaozheng.glim.domain.room.RoomCatalog
import com.chaozheng.glim.domain.room.RoomDecorConfig
import com.chaozheng.glim.domain.room.RoomIds
import com.chaozheng.glim.domain.room.RoomPropIds
import com.chaozheng.glim.domain.room.RoomSpec
import com.chaozheng.glim.domain.room.RoomStore
import com.chaozheng.glim.domain.room.canSelectRoom
import com.chaozheng.glim.domain.room.resolveEffectiveWeather
import com.chaozheng.glim.domain.sound.BgmIds
import com.chaozheng.glim.domain.sound.SoundCatalog
import com.chaozheng.glim.domain.sound.SoundStore
import com.chaozheng.glim.domain.sound.SoundscapeIds
import com.chaozheng.glim.domain.sound.canSelectBgm
import com.chaozheng.glim.domain.sound.canSelectSoundscape
import com.chaozheng.glim.domain.sound.resolveSoundscapeId
import com.chaozheng.glim.model.SkinIds
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.chaozheng.glim.ui.sound.SyncDualTrackSoundscape
import com.chaozheng.glim.shared.generated.resources.sound_bgm_sub
import com.chaozheng.glim.shared.generated.resources.sound_bgm_toggle
import com.chaozheng.glim.shared.generated.resources.sound_master_sub
import com.chaozheng.glim.shared.generated.resources.sound_master_toggle
import com.chaozheng.glim.shared.generated.resources.sound_section_title
import com.chaozheng.glim.shared.generated.resources.sound_sfx_sub
import com.chaozheng.glim.shared.generated.resources.sound_sfx_toggle
import com.chaozheng.glim.shared.generated.resources.sound_track_auto
import com.chaozheng.glim.shared.generated.resources.sound_track_courtyard
import com.chaozheng.glim.shared.generated.resources.sound_track_fireplace
import com.chaozheng.glim.shared.generated.resources.sound_track_rain
import com.chaozheng.glim.shared.generated.resources.sound_track_snow
import com.chaozheng.glim.shared.generated.resources.sound_track_study
import com.chaozheng.glim.shared.generated.resources.sound_volume_ambience
import com.chaozheng.glim.shared.generated.resources.sound_volume_bgm
import com.chaozheng.glim.shared.generated.resources.Res
import com.chaozheng.glim.shared.generated.resources.account_back
import com.chaozheng.glim.shared.generated.resources.ambience_current
import com.chaozheng.glim.shared.generated.resources.ambience_fireflies
import com.chaozheng.glim.shared.generated.resources.ambience_fireflies_sub
import com.chaozheng.glim.shared.generated.resources.ambience_fireplace
import com.chaozheng.glim.shared.generated.resources.ambience_fireplace_sub
import com.chaozheng.glim.shared.generated.resources.ambience_locked
import com.chaozheng.glim.shared.generated.resources.ambience_locked_hint
import com.chaozheng.glim.shared.generated.resources.ambience_none
import com.chaozheng.glim.shared.generated.resources.ambience_none_sub
import com.chaozheng.glim.shared.generated.resources.ambience_rain
import com.chaozheng.glim.shared.generated.resources.ambience_rain_sub
import com.chaozheng.glim.shared.generated.resources.ambience_snow
import com.chaozheng.glim.shared.generated.resources.ambience_snow_sub
import com.chaozheng.glim.shared.generated.resources.ambience_sub
import com.chaozheng.glim.shared.generated.resources.ambience_title
import com.chaozheng.glim.shared.generated.resources.room_firefly_courtyard
import com.chaozheng.glim.shared.generated.resources.room_firefly_courtyard_sub
import com.chaozheng.glim.shared.generated.resources.room_fireplace_cabin
import com.chaozheng.glim.shared.generated.resources.room_fireplace_cabin_sub
import com.chaozheng.glim.shared.generated.resources.room_preview_day
import com.chaozheng.glim.shared.generated.resources.room_preview_night
import com.chaozheng.glim.shared.generated.resources.room_prop_corner_lamp
import com.chaozheng.glim.shared.generated.resources.room_prop_cushion
import com.chaozheng.glim.shared.generated.resources.room_prop_flat_rug
import com.chaozheng.glim.shared.generated.resources.room_prop_floor_none
import com.chaozheng.glim.shared.generated.resources.room_prop_trace
import com.chaozheng.glim.shared.generated.resources.room_prop_wall_plant
import com.chaozheng.glim.shared.generated.resources.room_pure_paper
import com.chaozheng.glim.shared.generated.resources.room_pure_paper_sub
import com.chaozheng.glim.shared.generated.resources.room_rainy_window
import com.chaozheng.glim.shared.generated.resources.room_rainy_window_sub
import com.chaozheng.glim.shared.generated.resources.room_section_decor
import com.chaozheng.glim.shared.generated.resources.room_section_themes
import com.chaozheng.glim.shared.generated.resources.room_section_weather
import com.chaozheng.glim.shared.generated.resources.room_snowy_attic
import com.chaozheng.glim.shared.generated.resources.room_snowy_attic_sub
import com.chaozheng.glim.shared.generated.resources.room_sunlit_study
import com.chaozheng.glim.shared.generated.resources.room_sunlit_study_sub
import com.chaozheng.glim.ui.room.GlimRoomBackdrop
import com.chaozheng.glim.ui.skins.catDisplayImageRes
import com.chaozheng.glim.ui.skins.layeredCatAssetForHome
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource

/**
 * 房间与氛围装扮页（6 层水彩房间 + 模块化室内配饰 + 窗外天气混搭）。
 *
 * 延续两条产品原则：
 * 1. **锁着的房间/天气也能实时试看**：点击 Glim+ 房间或天气立即在上方真实猫咪剧场里生效预览，只是不落盘；
 * 2. **卖环境，不卖猫**：所有皮肤和成长照旧免费；未解锁时默认免费暖阳窗边书房与纯纸手账照常可用。
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalResourceApi::class)
@Composable
fun AmbienceScreen(
    onBack: () -> Unit,
    catRepository: CatRepository? = null,
) {
    val isPro = remember { Entitlements.isPro() }
    val systemDark = isSystemInDarkTheme()
    val cat = catRepository?.observeCat()?.collectAsState(initial = null)?.value
    val form = cat?.formLevel ?: 3
    val awakened = cat?.awakened ?: true
    val skinId = cat?.currentSkinId ?: SkinIds.MAINE_COON

    var selectedRoomId by remember { mutableStateOf(RoomStore.activeRoomId(isPro)) }
    var previewRoomId by remember { mutableStateOf(selectedRoomId) }
    var decor by remember { mutableStateOf(RoomStore.decorConfig(isPro)) }
    var previewDecor by remember { mutableStateOf(decor) }

    var selectedAmbienceId by remember { mutableStateOf(AmbienceStore.activeId(isPro)) }
    var previewAmbienceId by remember { mutableStateOf(selectedAmbienceId) }
    var previewNight by remember { mutableStateOf(systemDark) }

    val initialSound = remember { SoundStore.load() }
    var soundEnabled by remember { mutableStateOf(initialSound.enabled) }
    var previewSoundscapeId by remember { mutableStateOf(initialSound.soundscapeId) }
    var ambienceVolume by remember { mutableStateOf(initialSound.ambienceVolume) }
    var previewBgmId by remember { mutableStateOf(initialSound.bgmId) }
    var bgmVolume by remember { mutableStateOf(initialSound.bgmVolume) }
    var sfxEnabled by remember { mutableStateOf(initialSound.sfxEnabled) }
    var isForeground by remember { mutableStateOf(true) }

    LifecycleEventEffect(Lifecycle.Event.ON_START) { isForeground = true }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { isForeground = false }

    val previewRoom = RoomCatalog.byId(previewRoomId) ?: RoomCatalog.defaultRoom
    val previewPack = AmbienceCatalog.byId(previewAmbienceId) ?: AmbienceCatalog.none
    val previewWeather = resolveEffectiveWeather(previewRoom, previewPack)
    // 装扮页实时试听：允许未解锁 Glim+ 音轨在当前页免费试听，切走不落盘
    val effectivePreviewSoundscape = resolveSoundscapeId(
        enabled = soundEnabled,
        savedId = previewSoundscapeId,
        room = previewRoom,
        weather = previewWeather,
        isPro = true,
    )
    SyncDualTrackSoundscape(
        enabled = soundEnabled && isForeground,
        soundscapeId = effectivePreviewSoundscape,
        ambienceVolume = ambienceVolume,
        bgmId = if (soundEnabled) previewBgmId else BgmIds.OFF,
        bgmVolume = bgmVolume,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        TextButton(onClick = onBack) { Text(stringResource(Res.string.account_back)) }
        Text(
            text = stringResource(Res.string.ambience_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.ambience_sub),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
        )

        Spacer(Modifier.height(14.dp))
        RoomStagePreviewCard(
            room = previewRoom,
            decor = previewDecor,
            pack = previewPack,
            form = form,
            awakened = awakened,
            skinId = skinId,
            traceIntentId = cat?.lastIntentId,
            night = previewNight,
            onToggleNight = { previewNight = !previewNight },
        )

        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(
                Res.string.ambience_current,
                stringResource(roomNameOf(selectedRoomId)) + " · " + stringResource(nameOf(selectedAmbienceId)),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
        )

        // —— 一、房间场景 ——
        Spacer(Modifier.height(18.dp))
        SectionHeader(stringResource(Res.string.room_section_themes))
        Spacer(Modifier.height(8.dp))
        RoomCatalog.all.forEachIndexed { index, room ->
            val unlocked = canSelectRoom(room, isPro)
            SelectionRow(
                index = index,
                dotColor = Color(if (previewNight) room.lighting.skyNightBottomHex else room.lighting.skyDayTopHex),
                title = stringResource(roomNameOf(room.id)),
                subtitle = stringResource(roomSubOf(room.id)),
                unlocked = unlocked,
                isSelected = room.id == selectedRoomId,
                isPreviewing = room.id == previewRoomId,
                onClick = {
                    previewRoomId = room.id
                    if (unlocked) {
                        selectedRoomId = room.id
                        RoomStore.selectRoom(room.id)
                    }
                },
            )
            Spacer(Modifier.height(8.dp))
        }

        // —— 二、模块化室内配饰（非纯纸模式可配） ——
        if (!previewRoom.isPurePaper) {
            Spacer(Modifier.height(14.dp))
            SectionHeader(stringResource(Res.string.room_section_decor))
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DecorToggleChip(
                    label = stringResource(Res.string.room_prop_wall_plant),
                    selected = previewDecor.wallPropId == RoomPropIds.WALL_HANGING_PLANT,
                    onClick = {
                        val next = if (previewDecor.wallPropId == RoomPropIds.NONE) {
                            RoomPropIds.WALL_HANGING_PLANT
                        } else RoomPropIds.NONE
                        previewDecor = previewDecor.copy(wallPropId = next)
                        decor = decor.copy(wallPropId = next)
                        RoomStore.setWallProp(next)
                    },
                )
                DecorToggleChip(
                    label = stringResource(Res.string.room_prop_corner_lamp),
                    selected = previewDecor.cornerPropId == RoomPropIds.CORNER_PLANT_LAMP,
                    onClick = {
                        val next = if (previewDecor.cornerPropId == RoomPropIds.NONE) {
                            RoomPropIds.CORNER_PLANT_LAMP
                        } else RoomPropIds.NONE
                        previewDecor = previewDecor.copy(cornerPropId = next)
                        decor = decor.copy(cornerPropId = next)
                        RoomStore.setCornerProp(next)
                    },
                )
                DecorToggleChip(
                    label = stringResource(Res.string.room_prop_trace),
                    selected = previewDecor.showTraceProp,
                    onClick = {
                        val next = !previewDecor.showTraceProp
                        previewDecor = previewDecor.copy(showTraceProp = next)
                        decor = decor.copy(showTraceProp = next)
                        RoomStore.setShowTraceProp(next)
                    },
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DecorToggleChip(
                    label = stringResource(Res.string.room_prop_flat_rug),
                    selected = previewDecor.floorPropId == RoomPropIds.FLOOR_FLAT_RUG,
                    onClick = {
                        previewDecor = previewDecor.copy(floorPropId = RoomPropIds.FLOOR_FLAT_RUG)
                        decor = decor.copy(floorPropId = RoomPropIds.FLOOR_FLAT_RUG)
                        RoomStore.setFloorProp(RoomPropIds.FLOOR_FLAT_RUG)
                    },
                )
                DecorToggleChip(
                    label = stringResource(Res.string.room_prop_cushion),
                    selected = previewDecor.floorPropId == RoomPropIds.FLOOR_CUSHION_CREAM,
                    locked = !isPro,
                    onClick = {
                        previewDecor = previewDecor.copy(floorPropId = RoomPropIds.FLOOR_CUSHION_CREAM)
                        if (isPro) {
                            decor = decor.copy(floorPropId = RoomPropIds.FLOOR_CUSHION_CREAM)
                            RoomStore.setFloorProp(RoomPropIds.FLOOR_CUSHION_CREAM)
                        }
                    },
                )
                DecorToggleChip(
                    label = stringResource(Res.string.room_prop_floor_none),
                    selected = previewDecor.floorPropId == RoomPropIds.NONE,
                    onClick = {
                        previewDecor = previewDecor.copy(floorPropId = RoomPropIds.NONE)
                        decor = decor.copy(floorPropId = RoomPropIds.NONE)
                        RoomStore.setFloorProp(RoomPropIds.NONE)
                    },
                )
            }
        }

        // —— 三、窗外天气混搭 ——
        Spacer(Modifier.height(18.dp))
        SectionHeader(stringResource(Res.string.room_section_weather))
        Spacer(Modifier.height(8.dp))
        AmbienceCatalog.all.forEachIndexed { index, pack ->
            val unlocked = canSelectAmbience(pack, isPro)
            SelectionRow(
                index = index,
                dotColor = pack.tintHex?.let { parseAmbienceColor(it) } ?: GlimAmbience.glow(false),
                title = stringResource(nameOf(pack.id)),
                subtitle = stringResource(subOf(pack.id)),
                unlocked = unlocked,
                isSelected = pack.id == selectedAmbienceId,
                isPreviewing = pack.id == previewAmbienceId,
                onClick = {
                    previewAmbienceId = pack.id
                    if (unlocked) {
                        selectedAmbienceId = pack.id
                        AmbienceStore.select(pack.id)
                    }
                },
            )
            Spacer(Modifier.height(8.dp))
        }

        // —— 四、房间声景与轻音乐（Phase 2B 前台双轨混音） ——
        Spacer(Modifier.height(18.dp))
        SectionHeader(stringResource(Res.string.sound_section_title))
        Spacer(Modifier.height(8.dp))

        SoundToggleCard(
            title = stringResource(Res.string.sound_master_toggle),
            subtitle = stringResource(Res.string.sound_master_sub),
            checked = soundEnabled,
            onCheckedChange = { next ->
                soundEnabled = next
                SoundStore.setEnabled(next)
            },
        )
        Spacer(Modifier.height(10.dp))

        if (soundEnabled) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SoundCatalog.soundscapes.forEach { spec ->
                    val unlocked = canSelectSoundscape(spec, isPro)
                    DecorToggleChip(
                        label = stringResource(soundscapeNameOf(spec.id)),
                        selected = previewSoundscapeId == spec.id,
                        locked = !unlocked,
                        onClick = {
                            previewSoundscapeId = spec.id
                            if (unlocked) {
                                SoundStore.setSoundscapeId(spec.id)
                            }
                        },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            VolumeSliderRow(
                label = stringResource(Res.string.sound_volume_ambience),
                value = ambienceVolume,
                onValueChange = { vol ->
                    ambienceVolume = vol
                    SoundStore.setAmbienceVolume(vol)
                },
            )
            Spacer(Modifier.height(10.dp))

            val feltPiano = SoundCatalog.bgmById(BgmIds.FELT_PIANO)
            val bgmUnlocked = feltPiano?.let { canSelectBgm(it, isPro) } ?: false
            SoundToggleCard(
                title = stringResource(Res.string.sound_bgm_toggle),
                subtitle = stringResource(Res.string.sound_bgm_sub),
                checked = previewBgmId == BgmIds.FELT_PIANO,
                badge = if (!bgmUnlocked) "Glim+" else null,
                onCheckedChange = { next ->
                    val nextId = if (next) BgmIds.FELT_PIANO else BgmIds.OFF
                    previewBgmId = nextId
                    if (bgmUnlocked || nextId == BgmIds.OFF) {
                        SoundStore.setBgmId(nextId)
                    }
                },
            )
            if (previewBgmId == BgmIds.FELT_PIANO) {
                Spacer(Modifier.height(8.dp))
                VolumeSliderRow(
                    label = stringResource(Res.string.sound_volume_bgm),
                    value = bgmVolume,
                    onValueChange = { vol ->
                        bgmVolume = vol
                        SoundStore.setBgmVolume(vol)
                    },
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        SoundToggleCard(
            title = stringResource(Res.string.sound_sfx_toggle),
            subtitle = stringResource(Res.string.sound_sfx_sub),
            checked = sfxEnabled,
            onCheckedChange = { next ->
                sfxEnabled = next
                SoundStore.setSfxEnabled(next)
            },
        )
        Spacer(Modifier.height(12.dp))

        if (!isPro) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.ambience_locked_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            )
        }
        Spacer(Modifier.height(32.dp))
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun RoomStagePreviewCard(
    room: RoomSpec,
    decor: RoomDecorConfig,
    pack: AmbiencePack,
    form: Int,
    awakened: Boolean,
    skinId: String,
    traceIntentId: String?,
    night: Boolean,
    onToggleNight: () -> Unit,
) {
    val weather = resolveEffectiveWeather(room, pack)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(if (night) Color(0xFF171A23) else Color(0xFFF2EADF)),
    ) {
        if (!room.isPurePaper) {
            GlimRoomBackdrop(
                roomSpec = room,
                decor = decor,
                catAsset = layeredCatAssetForHome(form, awakened, skinId),
                night = night,
                weather = weather,
                showTraceProp = true,
                traceIntentId = traceIntentId,
                breathScene = BreathScene.HOME_IDLE,
                maxShift = 10.dp,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val paper = if (night) Color(0xFF171A23) else Color(0xFFF2EADF)
            val scenePaper = if (night) Color(0xFF4A4550) else Color(0xFFF2EADF)
            val catBmp = imageResource(catDisplayImageRes(form, awakened, skinId))
            Canvas(Modifier.fillMaxSize()) {
                drawRect(paper)
                drawArtworkContain(catBmp, Rect(0f, 0f, size.width, size.height), scenePaper)
            }
            BreathingGlow(
                intensity = 0.35f,
                glowColor = pack.tintHex?.let { parseAmbienceColor(it) } ?: GlimAmbience.glow(night),
                modifier = Modifier.fillMaxSize(),
            )
            AmbiencePackLayer(pack = pack, modifier = Modifier.fillMaxSize())
        }

        // 右上角：一键切换日间 / 夜间实时试看
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(50))
                .background(if (night) Color(0x99252635) else Color(0xCCFFFDF8))
                .border(
                    width = 1.dp,
                    color = if (night) Color(0x33F5ECDF) else Color(0x26756A63),
                    shape = RoundedCornerShape(50),
                )
                .squishyClick(onClick = onToggleNight)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = stringResource(if (night) Res.string.room_preview_night else Res.string.room_preview_day),
                style = MaterialTheme.typography.labelSmall,
                color = if (night) Color(0xFFF5ECDF) else Color(0xFF2D2725),
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
    )
}

@Composable
private fun DecorToggleChip(
    label: String,
    selected: Boolean,
    locked: Boolean = false,
    onClick: () -> Unit,
) {
    val bg = if (selected) GlimColors.CreamOrange.copy(alpha = 0.24f) else GlimPaper.cardFill()
    val borderColor = if (selected) GlimColors.CreamOrangeDark else GlimColors.CardBorderWarm
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .squishyClick(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (locked) {
            Text(
                text = "Glim+",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun SelectionRow(
    index: Int,
    dotColor: Color,
    title: String,
    subtitle: String,
    unlocked: Boolean,
    isSelected: Boolean,
    isPreviewing: Boolean,
    onClick: () -> Unit,
) {
    val border = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isPreviewing -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .paperDrop(index)
            .clip(RoundedCornerShape(16.dp))
            .background(GlimPaper.cardFill())
            .border(1.dp, border, RoundedCornerShape(16.dp))
            .squishyClick(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            )
        }
        if (!unlocked) {
            Text(
                text = stringResource(Res.string.ambience_locked),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
            )
        } else if (isSelected) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(border),
            )
        }
    }
}

private fun roomNameOf(id: String): StringResource = when (id) {
    RoomIds.PURE_PAPER -> Res.string.room_pure_paper
    RoomIds.RAINY_WINDOW -> Res.string.room_rainy_window
    RoomIds.SNOWY_ATTIC -> Res.string.room_snowy_attic
    RoomIds.FIREFLY_COURTYARD -> Res.string.room_firefly_courtyard
    RoomIds.FIREPLACE_CABIN -> Res.string.room_fireplace_cabin
    else -> Res.string.room_sunlit_study
}

private fun roomSubOf(id: String): StringResource = when (id) {
    RoomIds.PURE_PAPER -> Res.string.room_pure_paper_sub
    RoomIds.RAINY_WINDOW -> Res.string.room_rainy_window_sub
    RoomIds.SNOWY_ATTIC -> Res.string.room_snowy_attic_sub
    RoomIds.FIREFLY_COURTYARD -> Res.string.room_firefly_courtyard_sub
    RoomIds.FIREPLACE_CABIN -> Res.string.room_fireplace_cabin_sub
    else -> Res.string.room_sunlit_study_sub
}

private fun nameOf(id: String): StringResource = when (id) {
    AmbienceIds.RAIN -> Res.string.ambience_rain
    AmbienceIds.SNOW -> Res.string.ambience_snow
    AmbienceIds.FIREFLIES -> Res.string.ambience_fireflies
    AmbienceIds.FIREPLACE -> Res.string.ambience_fireplace
    else -> Res.string.ambience_none
}

private fun subOf(id: String): StringResource = when (id) {
    AmbienceIds.RAIN -> Res.string.ambience_rain_sub
    AmbienceIds.SNOW -> Res.string.ambience_snow_sub
    AmbienceIds.FIREFLIES -> Res.string.ambience_fireflies_sub
    AmbienceIds.FIREPLACE -> Res.string.ambience_fireplace_sub
    else -> Res.string.ambience_none_sub
}

private fun soundscapeNameOf(id: String): StringResource = when (id) {
    SoundscapeIds.RAIN_WINDOW -> Res.string.sound_track_rain
    SoundscapeIds.STUDY_QUIET -> Res.string.sound_track_study
    SoundscapeIds.SNOW_WIND -> Res.string.sound_track_snow
    SoundscapeIds.NIGHT_COURTYARD -> Res.string.sound_track_courtyard
    SoundscapeIds.FIREPLACE -> Res.string.sound_track_fireplace
    else -> Res.string.sound_track_auto
}

@Composable
private fun SoundToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    badge: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GlimPaper.cardFill())
            .border(1.dp, GlimColors.CardBorderWarm, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (badge != null) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GlimColors.PaperLight,
                checkedTrackColor = GlimColors.CreamOrangeDark,
            ),
        )
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GlimPaper.cardFill())
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
            )
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = GlimColors.CreamOrangeDark,
                activeTrackColor = GlimColors.CreamOrangeDark,
                inactiveTrackColor = GlimColors.CardBorderWarm,
            ),
        )
    }
}
