#!/system/bin/sh
# FDL (Flash Download) Mode Script for Unisoc/Spreadtrum
# This script is for Unisoc/Spreadtrum devices to enter FDL mode
#
# FDL is the low-level bootloader staging mode for Unisoc chips
# FDL1 loads first-stage bootloader, FDL2 loads main firmware
#
# Usage: ./fdl_unisoc.sh [fdl]
# FDL: fdl1 (default), fdl2, preloader

FDL_MODE=${1:-fdl1}

echo "[FDL] Attempting to enter Unisoc/Spreadtrum mode (FDL: $FDL_MODE)..."

# Method 1: Standard FDL reboot
echo "[FDL] Method 1: Reboot to FDL..."
reboot $FDL_MODE

# Alternative methods for Unisoc/Spreadtrum
case $FDL_MODE in
    fdl1)
        echo "[FDL] Using Flash Download Mode 1 (FDL1)"
        echo "[FDL] VID: 1782  PID: 4d00"
        # FDL1 - First stage download
        ;;
    fdl2)
        echo "[FDL] Using Flash Download Mode 2 (FDL2)"
        echo "[FDL] VID: 1782  PID: 4d01"
        # FDL2 - Main firmware download
        ;;
    preloader)
        echo "[FDL] Using Preloader Mode"
        # Preloader mode
        ;;
    *)
        echo "[FDL] Unknown FDL mode: $FDL_MODE"
        ;;
esac

echo "[FDL] Device should now be in $FDL_MODE mode"
echo "[FDL] Connect via Unisoc tools (preadloader, scd_tool)"
echo "[FDL] Push FDL1/FDL2 binaries to device memory"