package com.americanproducts.f4dualcontrol.core.interfaces;

import com.americanproducts.f4dualcontrol.data.other.MemoryInfoEntity;

public interface MemoryInfoChangedCallback {
    void onMemoryInfoChanged(MemoryInfoEntity memoryInfo, boolean isM1);
}
