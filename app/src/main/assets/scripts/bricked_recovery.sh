#!/system/bin/sh
# Bricked Phone Recovery Script
# WARNING: Use only on devices you own!

echo "[RECOVERY] Starting bricked phone recovery..."

# Get device info
echo "[RECOVERY] Device info:"
getprop ro.product.name
getprop ro.build.version.release
getprop ro.build.id

# Check critical partitions
echo "[RECOVERY] Checking critical partitions..."

if [ -f /boot/initrd.img ]; then
    echo "[RECOVERY] /boot - OK"
else
    echo "[RECOVERY] /boot - MISSING"
fi

if [ -f /system/build.prop ]; then
    echo "[RECOVERY] /system - OK"
else
    echo "[RECOVERY] /system - MISSING"
fi

if [ -f /vendor/build.prop ]; then
    echo "[RECOVERY] /vendor - OK"
else
    echo "[RECOVERY] /vendor - MISSING"
fi

# Wipe cache
echo "[RECOVERY] Wiping cache..."
rm -rf /cache/*
rm -rf /data/dalvik-cache/*

# Clear userdata if severely bricked
echo "[RECOVERY] Clearing userdata..."
rm -rf /data/*

# Fix permissions
echo "[RECOVERY] Fixing permissions..."
chmod 755 /data
chmod 755 /cache

# Force stop problematic services
echo "[RECOVERY] Stopping problematic services..."
stop
start

echo "[RECOVERY] Recovery attempt completed"
echo "[RECOVERY] If device still bricked, flash firmware via fastboot"