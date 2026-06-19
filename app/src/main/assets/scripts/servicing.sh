#!/system/bin/sh
# Device Servicing Script
# WARNING: Use only on devices you own!

echo "[SERVICING] Starting device servicing..."

# Get IMEI info
echo "[SERVICING] Getting IMEI info..."
service call iphonesubinfo 1 | grep -o -E '[0-9a-f]{8}' | head -n 1

# Get battery info
echo "[SERVICING] Getting battery info..."
dumpsys battery

# Get storage info
echo "[SERVICING] Getting storage info..."
df -h

# Clear dalvik cache
echo "[SERVICING] Clearing dalvik cache..."
rm -rf /data/dalvik-cache/*

# Clear cache partition
echo "[SERVICING] Clearing cache partition..."
rm -rf /cache/*

# Fix permissions
echo "[SERVICING] Fixing system permissions..."
chmod 755 /data
chmod 755 /cache
chmod 644 /system/build.prop

# Clear logcat
echo "[SERVICING] Clearing logs..."
logcat -c

# Force GC
echo "[SERVICING] Running garbage collection..."
dumpsys memcache --full

# Reset battery stats
echo "[SERVICING] Resetting battery stats..."
dumpsys batterystats --reset

# Reset network stats
echo "[SERVICING] Resetting network stats..."
dumpsys netstats --reset

echo "[SERVICING] Servicing completed"
echo "[SERVICING] Device ready for use"