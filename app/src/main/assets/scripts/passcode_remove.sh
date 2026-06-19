#!/system/bin/sh
# Passcode Removal Script
# WARNING: Use only on devices you own!

echo "[PASSCODE] Starting passcode removal..."

# Remove lock pattern key
if [ -f /data/system/gesture.key ]; then
    echo "[PASSCODE] Removing gesture.key..."
    rm -f /data/system/gesture.key
fi

# Remove password key
if [ -f /data/system/password.key ]; then
    echo "[PASSCODE] Removing password.key..."
    rm -f /data/system/password.key
fi

# Remove PIN key
if [ -f /data/system/pin.key ]; then
    echo "[PASSCODE] Removing pin.key..."
    rm -f /data/system/pin.key
fi

# Remove locksettings database
if [ -f /data/system/locksettings.db ]; then
    echo "[PASSCODE] Removing locksettings.db..."
    rm -f /data/system/locksettings.db
fi

if [ -f /data/system/locksettings.db-shm ]; then
    rm -f /data/system/locksettings.db-shm
fi

if [ -f /data/system/locksettings.db-wal ]; then
    rm -f /data/system/locksettings.db-wal
fi

# Disable lock via settings
echo "[PASSCODE] Disabling lock screen..."
settings put secure lock_screen_locked 0
settings put secure lockscreen.password_type 0
settings put secure lockscreen.password_type_alternate 0

# Disable biometric
echo "[PASSCODE] Disabling biometric..."
settings put secure biometric_was_enabled 0

echo "[PASSCODE] Removing fingerprint data..."
rm -rf /data/system/fingerprint*

# Force stop launcher to apply changes
echo "[PASSCODE] Restarting system UI..."
am kill-all

echo "[PASSCODE] Passcode removal completed"
echo "[PASSCODE] Reboot device to apply changes"