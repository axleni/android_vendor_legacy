# ==========================================================
# Konfigurasi Umum LegacyOS (common.mk)
# ==========================================================

PRODUCT_PACKAGES += \
    SystemUILegacyOverlay \
    SettingsLegacyOverlay \
    FrameworkLegacyOverlay \
    LegacyVault \
    LegacyGameSpace

# Salin Boot Animation ke /system/media/bootanimation.zip
PRODUCT_COPY_FILES += \
    vendor/legacy/bootanimation/bootanimation.zip:$(TARGET_COPY_OUT_SYSTEM)/media/bootanimation.zip

# Salin seluruh aset audio klasik ke /system/media/audio/
PRODUCT_COPY_FILES += \
    $(call find-copy-subdir-files,*,vendor/legacy/media/audio,$(TARGET_COPY_OUT_SYSTEM)/media/audio)

# Ubah nama final
LINEAGE_VERSION := LegacyOS-17.0-$(shell date -u +%Y%m%d)-X00TD
