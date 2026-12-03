# ==========================================================
# Konfigurasi Spesifik Perangkat: Asus X00TD (SDM636)
# ==========================================================

LEGACY_VERSION := 1.0
LEGACY_CODENAME := Chronicle

PRODUCT_SYSTEM_PROPERTIES += \
    ro.legacy.version=$(LEGACY_VERSION) \
    ro.legacy.codename=$(LEGACY_CODENAME) \
    ro.legacy.device=X00TD \
    ro.config.ringtone=Legacy_morning.ogg \
    ro.config.notification_sound=Legacy_classic.ogg \
    ro.config.alarm_alert=Legacy_Old_Alarm_Clock.ogg

# Manajemen LMKD agar multitasking tetap stabil di RAM 3GB-6GB
PRODUCT_SYSTEM_PROPERTIES += \
    ro.lmk.low=1001 \
    ro.lmk.medium=800 \
    ro.lmk.critical=0 \
    ro.lmk.critical_upgrade=true \
    ro.lmk.upgrade_pressure=40

# Rendering UI untuk Adreno 509
PRODUCT_SYSTEM_PROPERTIES += \
    debug.hwui.renderer=skiagl \
    ro.surface_flinger.force_hwc_copy_for_virtual_displays=true
